package app.template.patches.neocalculator.display

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.neocalculator.misc.calculator.CALCULATOR_INTERFACE
import app.template.patches.neocalculator.misc.calculator.CreateCalculatorFingerprint
import app.template.patches.neocalculator.misc.calculator.calculatorHookPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/DisplayGesturesPatch;"

/**
 * A new feature that the app does not have.
 *
 * Technique: giving an object of the app to extension code. See [calculatorHookPatch] for how the extension
 * can use an obfuscated class.
 */
@Suppress("unused")
val displayGesturesPatch = patch(
    name = "Display gestures",
    description = "Adds an option to swipe the display to delete the last digit, and to hold it to copy the number."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        calculatorHookPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_display_gestures", "Swipe the display to delete, hold to copy")

        CreateCalculatorFingerprint.let {
            it.method.apply {
                // The instruction that sets the display field: iput-object v2, p0, Lo0;->p:...
                val index = it.instructionMatches.last().index

                // For iput and iget the first register is the value, and the second is the object with the field.
                // The object is the calculator screen. Here it is p0, but take it from the instruction because
                // compilers often copy 'this' to another register or use p0 for something else.
                val calculatorRegister = getInstruction<TwoRegisterInstruction>(index).registerB

                // Add it after the field is set, because the extension uses the field.
                addInstructions(
                    index + 1,
                    "invoke-static { v$calculatorRegister }, $EXTENSION_CLASS->" +
                            "onCalculatorCreated($CALCULATOR_INTERFACE)V"
                )
            }
        }
    }
}
