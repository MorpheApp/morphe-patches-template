package app.template.patches.neocalculator.plus

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * START HERE. This is the simplest patch: find one method, and always return the same value.
 *
 * What the app does: Neo+ unlocks the percent key, two themes and two vibration strengths.
 * Each of these features asks the same method if Neo+ is active.
 *
 * What the patch does: that one method always returns true.
 *
 * Tip: Before patching each locked feature, look for the method that all of them call. Changing a feature
 * in one place is less work, and is less likely to break with the next app version.
 *
 * Docs:
 * - Everything a patch can declare:
 *   https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md
 * - returnEarly(), returnLate() and other functions for changing code:
 *   https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused") // No code uses the patch. Morphe finds it because it is public and has a name.
val unlockNeoPlusPatch = patch(
    // Name and description are shown to the user. Write what the user gets, and not how it is done.
    name = "Unlock Neo+",
    description = "Unlocks the percent key, all themes and all vibration strengths."
) {
    // The apps and app versions this patch is for. A patch without this is shown for every app.
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    // Patches that are applied before this one, even if the user did not select them.
    dependsOn(bypassSignatureCheckPatch)

    // Runs when the app is patched. Nothing here runs on the device.
    execute {
        // The app is searched when the fingerprint is used. If nothing matches then the patch fails here.
        //
        // Adds "return true" to the start of the method. The old instructions are still there but never run.
        // Use this only for a method that has nothing else to do than return the value. If the old instructions must
        // still run, such as to save something, then use returnLate() to only change what is returned.
        IsNeoPlusActiveFingerprint.method.returnEarly(true)
    }
}
