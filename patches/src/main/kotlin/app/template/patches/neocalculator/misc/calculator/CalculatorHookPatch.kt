package app.template.patches.neocalculator.misc.calculator

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch

/**
 * The interface that extension code uses. In smali a class inside of another class is written with $,
 * and two $ before the string are needed because Kotlin also uses $ in strings.
 */
internal const val CALCULATOR_INTERFACE =
    $$"Lapp/template/extension/neocalculator/Calculator$CalculatorInterface;"

/**
 * Lets extension code use the calculator screen of the app, which is an obfuscated class.
 *
 * Technique: adding an interface to a class of the app.
 *
 * Extension code cannot use an obfuscated class. Its name is not known when the extension is compiled, and it is
 * different for each app version. Instead, the extension declares an interface with the methods it needs. This patch
 * adds the interface to the class of the app, and implements each method with the obfuscated code.
 * Java can then use the object of the app as if it was made for it:
 *
 *     calculator.patch_pressKey('5');
 *
 * Do not use Java reflection for this. It is slower, needs the obfuscated names,
 * and mistakes are only found when the code runs.
 *
 * This patch is not shown to the user. It does not change what the app does, and only other patches use it.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-addpatchinterface
 */
internal val calculatorHookPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        CreateCalculatorFingerprint.classDef.apply {
            // Method of the app: calls it with the parameters of the interface method.
            addPatchInterface(
                CALCULATOR_INTERFACE,
                "patch_pressKey",
                PressKeyFingerprint.originalMethod
            )

            // Field of the app: returns the field. If the interface method has a parameter
            // and returns nothing, then it sets the field.
            addPatchInterface(
                CALCULATOR_INTERFACE,
                "patch_getDisplay",
                CreateCalculatorFingerprint.instructionMatches.last().fieldReference
            )

            // Smali: for anything else. Can use any v registers. p0 is the class of the app.
            // The key is the unicode number of its character, and 0x232b is the delete key.
            addPatchInterface(
                CALCULATOR_INTERFACE,
                "patch_deleteLastDigit",
                """
                    const/16 v0, 0x232b
                    invoke-virtual { p0, v0 }, ${PressKeyFingerprint.originalMethod}
                    return-void
                """
            )
        }
    }
}
