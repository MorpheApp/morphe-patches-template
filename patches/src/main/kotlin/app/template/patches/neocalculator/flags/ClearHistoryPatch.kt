package app.template.patches.neocalculator.flags

import app.morphe.patcher.patch.patch
import app.morphe.util.insertLiteralOverride
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * The app has a button to clear the history, but it is turned off for everybody.
 *
 * Technique: feature flags. The feature is already in the app, so the patch only has to turn it on.
 *
 * insertLiteralOverride() is not part of Morphe Patcher but of the Morphe patches library, which has more functions for
 * patches: https://github.com/MorpheApp/morphe-patches-library
 */
@Suppress("unused")
val clearHistoryPatch = patch(
    name = "Clear history button",
    description = "Adds a button that clears the history."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        // Finds the method call that uses the number, and changes its result to true. It can
        // also call a method of the extension, to turn the feature on with a setting.
        //
        // Do not change the method that is called to always return true. It is used for all
        // feature flags of the app, and turning on everything at once breaks most apps.
        ClearHistoryFeatureFlagFingerprint.method.insertLiteralOverride(
            CLEAR_HISTORY_FEATURE_FLAG,
            true
        )
    }
}
