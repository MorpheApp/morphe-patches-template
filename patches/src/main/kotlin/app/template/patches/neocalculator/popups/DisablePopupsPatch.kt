package app.template.patches.neocalculator.popups

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * Technique: change the method that decides if something is shown, and not the method that shows it.
 *
 * Closing a popup after it opened is visible to the user, and not creating it can crash code that expects it.
 * If the app decides to not show it, then the app is doing something it already does all the time.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-finding-all-methods-a-fingerprint-matches
 */
@Suppress("unused")
val disablePopupsPatch = patch(
    name = "Disable popups",
    description = "Disables the rating, permission, streak, update, bet, outlet and ownership popups, " +
            "and stops the app from changing notification settings back."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        listOf(
            IsRatingPopupDueFingerprint,
            IsPermissionPopupDueFingerprint,
            IsStreakPopupDueFingerprint,
            IsUpdatePopupDueFingerprint
        ).forEach { it.method.returnEarly(false) }

        // Without a version number the app thinks there is no newer version.
        // Before returning null, check that the code calling the method allows it.
        // "as Void?" is only needed because Kotlin does not know which returnEarly() a plain null is for.
        GetLatestVersionFingerprint.method.returnEarly(null as Void?)

        // Find all methods that match, instead of only the first. The range is how many are allowed:
        // if a new app version has more or less of them then the patch fails and must be checked again,
        // instead of changing methods that nobody looked at.
        IsCounterPopupDueFingerprint.matchAll(3..3).forEach { match ->
            match.method.returnEarly(false)
        }

        ChangeNotificationBackFingerprint.method.returnEarly()
    }
}
