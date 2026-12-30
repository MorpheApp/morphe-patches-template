package app.template.patches.neocalculator.trial

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * Technique: changing a method that cannot be found with a fingerprint, by using the code that calls it.
 * [ShowTrialBannerFingerprint] explains why it cannot be found. See CopyHistoryPatch for the same with a field.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-how-to-use-fingerprints
 */
@Suppress("unused")
val removeTrialBannerPatch = patch(
    name = "Remove trial banner",
    description = "Removes the trial banner of the display, and shows the app as the full version in the settings."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        // The fingerprint matches the method that calls isTrial(), and the last filter is the call.
        // getMethodCalled() finds the method of that call. It can be changed the same as the method of a fingerprint.
        //
        // The call could also be removed here, but the settings screen calls the same method to show the version.
        // Changing the method itself changes every place that uses it.
        //
        // This only works for methods of the app, and not for methods of Android. If the call is to an interface, then
        // it finds the method of the interface, which has no code to change.
        ShowTrialBannerFingerprint.instructionMatches.last().getMethodCalled().returnEarly(false)
    }
}
