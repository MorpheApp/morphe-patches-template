package app.template.patches.neocalculator.popups

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * Technique: changing every use of an Android method in the entire app, without a fingerprint for each of them.
 *
 * Be careful with this. It also changes code of libraries, and code that is added in later app versions.
 * If only some of the calls must change then call the extension instead, see AllowScreenshotsPatch.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-matchallmethodindicesforeach
 */
@Suppress("unused")
val closablePopupsPatch = patch(
    name = "Closable popups",
    description = "Allows closing every popup with the back button, or by tapping outside of it."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        // Popups can be closed unless the app calls setCancelable(false), so remove the call.
        //
        // An instruction can be removed if nothing uses its result. This method returns void (V).
        // Removing a call with a result also needs its move-result to be removed or replaced.
        methodCall(
            smali = "Landroid/app/Dialog;->setCancelable(Z)V"
        ).matchAllMethodIndicesForEach { index ->
            // Goes from the last match of a method to the first, so removing an instruction
            // does not change the index of the matches that are still to come.
            removeInstruction(index)
        }
    }
}
