package app.template.patches.neocalculator.restrictions

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * Removes limits that Neo+ does not unlock.
 *
 * Technique: returnEarly() with different types. The type of the value must be the same as the
 * return type of the method, so a method that returns a long (J) needs 0L and not 0.
 *
 * Docs: "returnEarly" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val removeRestrictionsPatch = patch(
    name = "Remove calculator restrictions",
    description = "Allows the answer 7, removes the delay of the 8 key, and allows calculating without a connection."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        IsRegionLockedFingerprint.method.returnEarly(false)

        // The app explains the delay in a popup, but only after a key was delayed.
        // Without a delay the popup is never shown, and does not need its own change.
        GetKeyDelayFingerprint.method.returnEarly(0L)

        IsOnlineFingerprint.method.returnEarly(true)
    }
}
