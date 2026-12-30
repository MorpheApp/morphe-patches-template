package app.template.patches.neocalculator.share

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * Techniques: calling an obfuscated method of the app, and replacing strings in the entire app.
 *
 * Docs: "replaceStrings" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val cleanSharingPatch = patch(
    name = "Clean sharing",
    description = "Shares only the calculation, without an advertisement, a tracking link or being asked for a tip."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        // Skip the popup, and do what it does after the user declines.
        //
        // Never write an obfuscated name in smali. A matched method can be used as text, and is written as
        // Lu6;->b(Ljava/lang/String;)V with the names of the app version that is patched.
        //
        // Use 'method' to change a method, and 'originalMethod' to only read something from it.
        // The same is true for 'classDef' and 'originalClassDef'.
        ShareButtonPressedFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0, p1 }, ${ShareFingerprint.originalMethod}
                return-void
            """
        )

        // Replaces strings of all classes, and no fingerprint is needed to find them.
        // This must be after ShareFingerprint is used, because that searches for the original string.
        val replaced = replaceStrings(
            string(SHARE_ADVERTISEMENT, StringComparisonType.STARTS_WITH)
        ) { _, _, _ ->
            // Called for each string that starts with it. Return the new string, or null to not change it.
            ""
        }

        if (replaced == 0) throw PatchException("Could not find the share advertisement")
    }
}
