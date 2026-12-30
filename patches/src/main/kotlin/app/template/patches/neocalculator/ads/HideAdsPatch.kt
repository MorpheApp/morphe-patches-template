package app.template.patches.neocalculator.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * The class of the extension code that this patch calls. See extensions/extension/src/main/java.
 */
private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/HideAdsPatch;"

/**
 * Hides ads in two different ways:
 *
 * - Banner and fullscreen ads: The ad is never loaded. Always prefer this if the app works without it,
 *   because it also saves the network traffic and there is no empty space where the ad would be.
 *
 * - Ads in the history: Results and ads are in the same list, so the ads must be removed from the list.
 *   This is done by extension code, which is Java code that the patch adds to the app.
 *
 * The user can turn this off in the settings of the patched app. Without a setting the first
 * way does not need extension code, and returnEarly() is enough. See UnlockNeoPlusPatch.
 *
 * Docs:
 * - Extension code: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md#-extensions
 * - "Temporary registers" and "Labels": https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Adds an option to hide banners, fullscreen ads, ads in the history and the Neo+ sale."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    // Any patch that calls extension code must depend on the patch that adds it to the app.
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_hide_ads", "Hide ads")

        // Return from each method before it does anything, but only if the setting is on.
        listOf(
            LoadBannerFingerprint,
            ShowFullscreenAdFingerprint,
            ShowPromoFingerprint
        ).forEach {
            it.method.addInstructions(
                // The code is added in front of the instruction with this index. 0 is the start of the method.
                0,
                // t0 is a temporary register. The patcher replaces it with a register that the method
                // does not need here. Never use v0, v1 and so on for this, see MoreConverterUnitsPatch.
                //
                // The result is 0 (false) or 1 (true), and if-eqz jumps to the label if it is 0.
                // A label must be in front of an instruction, and nop is an instruction that does nothing.
                // The code of the app continues after it.
                """
                    invoke-static { }, $EXTENSION_CLASS->hideAds()Z
                    move-result t0
                    if-eqz t0, :show
                    return-void
                    :show
                    nop
                """
            )
        }

        // Replace the list that is given to the method with a list without ads.
        //
        // Parameter registers start with 'p'. In a method that is not static p0 is 'this' and p1 is the first
        // parameter. In a static method the first parameter is p0. A long or double uses two registers.
        //
        // Write as little smali as possible: call the extension, and use what it returns.
        // Everything else is easier to write, read and debug in Java.
        SetHistoryRowsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->hideHistoryAds(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """
        )
    }
}
