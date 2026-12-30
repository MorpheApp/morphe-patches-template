package app.template.patches.neocalculator.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/PauseHistoryPatch;"

/**
 * A new feature that the app does not have.
 *
 * Technique: skipping a part of a method. The code that saves a calculation is inlined in the middle of the
 * method that also shows the result, so the method cannot return early.
 *
 * Docs: "Labels" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val pauseHistoryPatch = patch(
    name = "Pause history",
    description = "Adds an option to stop saving calculations to the history."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_pause_history", "Pause the history")

        FinishCalculationFingerprint.let {
            val (_, _, ifError, saveHistory) = it.instructionMatches

            it.method.addInstructions(
                // The start of the code to skip.
                ifError.index + 1,
                """
                    invoke-static { }, $EXTENSION_CLASS->pauseHistory()Z
                    move-result t0
                    if-nez t0, :history_saved
                """,
                // A label for an instruction of the app, so the added code can jump to it. This is the first
                // instruction after the code to skip. Use the index it has before anything is added.
                //
                // Only skip code that nothing after it needs. If a register is set in the skipped code and
                // used after it, then the app crashes with a VerifyError as soon as the class is loaded.
                ExternalLabel("history_saved", saveHistory.index + 1)
            )
        }
    }
}
