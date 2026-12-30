package app.template.patches.neocalculator.display

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/LiveResultPatch;"

/**
 * A new feature that the app does not have. Typing 5 + 3 shows "5 + 3 = 8" before the equals key is pressed.
 *
 * Technique: new features. Patches are not limited to changing what an app already does. Find the place where the app
 * has the data that is needed, give it to the extension, and use what the extension returns.
 *
 * Docs: "Labels" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val liveResultPatch = patch(
    name = "Live result",
    description = "Adds an option to show the result while typing."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_live_result", "Show the result while typing")

        ShowCalculationFingerprint.let {
            it.method.apply {
                val moveResultIndex = it.instructionMatches[1].index
                val register = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

                // The instruction after this has a label (:finished), and finished calculations jump to it.
                //
                // addInstructions() adds the code before the label. A jump to the label skips the added
                // code, so this only runs if the calculation is not finished. That is what is wanted here,
                // because the display already shows the result of a finished calculation.
                //
                // Use addInstructionsAtControlFlowLabel() if the code must also run after a jump, see HistoryTimePatch.
                // Always check for a label at the index. Code that runs only some of the time is a common mistake.
                addInstructions(
                    moveResultIndex + 1,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->addResult(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                    """
                )
            }
        }
    }
}
