package app.template.patches.neocalculator.keyboard

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.template.patches.neocalculator.misc.calculator.CALCULATOR_INTERFACE
import app.template.patches.neocalculator.misc.calculator.calculatorHookPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/KeyboardSupportPatch;"

/**
 * A new feature that the app does not have.
 *
 * Technique: adding a method to a class of the app, to override a method of Android. The app does not override
 * dispatchKeyEvent(), so there is no method to change and no fingerprint for it.
 *
 * Before adding a method, read in the Android documentation when it is called. Here onKeyDown() seems like the
 * obvious choice, but it's only called for keys that no view has used. The enter key would then
 * press the button that has focus.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-addmethod
 */
@Suppress("unused")
val keyboardSupportPatch = patch(
    name = "Keyboard support",
    description = "Adds an option to use the calculator with a physical keyboard."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        calculatorHookPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_keyboard", "Use a physical keyboard")

        SetCalculatorFieldFingerprint.let {
            val calculatorField = it.instructionMatches.first().fieldReference

            // Fails if the class already has the method. If a later app version adds it,
            // then change that method with a fingerprint instead.
            it.classDef.apply {
                addMethod(
                    name = "dispatchKeyEvent",
                    accessFlags = listOf(AccessFlags.PUBLIC),
                    returnType = "Z",
                    parameters = listOf("Landroid/view/KeyEvent;"),
                    // A new method can use any v registers, because no other code is in it.
                    //
                    // If the extension did not use the key then do what Android does without this method, such as
                    // going back. invoke-super must use the superclass of the class it is added to.
                    // The superclass is obfuscated, so take it from the class.
                    smali = """
                        iget-object v0, p0, $calculatorField
                        invoke-static { p0, v0, p1 }, $EXTENSION_CLASS->onKeyEvent(Landroid/app/Activity;${CALCULATOR_INTERFACE}Landroid/view/KeyEvent;)Z
                        move-result v0
                        if-eqz v0, :not_handled
                        return v0
                        :not_handled
                        invoke-super { p0, p1 }, $superclass->dispatchKeyEvent(Landroid/view/KeyEvent;)Z
                        move-result v0
                        return v0
                    """
                )
            }
        }
    }
}
