package app.template.patches.neocalculator.misc.extension

import app.morphe.patches.all.misc.extension.activityOnCreateExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch

/**
 * Adds the extension code to the app. Every patch that calls extension code depends on this patch.
 *
 * Adds two extension files:
 * - extensions/shared.mpe is always added. It has Logger, Utils and the settings classes.
 * - extensions/extension.mpe has the code of this project. See extensions/extension.
 *
 * It also gives the app context to the extension code when an activity is created. Extension code can
 * then use it anywhere with Utils.getContext().
 *
 * Without the Morphe patches library an extension is added to the app with extendWith("extensions/extension.mpe"),
 * which can be declared in any patch.
 *
 * Docs:
 * - Extensions: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md#-extensions
 * - The library: https://github.com/MorpheApp/morphe-patches-library
 */
internal val sharedExtensionPatch = sharedExtensionPatch(
    "extension",
    // Hook every activity that Android can open first. Activities must be declared in the manifest and are
    // usually not obfuscated. The first activity has the LAUNCHER category in the manifest.
    activityOnCreateExtensionHook("/SplashActivity;"),
    // Android opens this activity directly if it closed the app in the background and the user returns to it.
    activityOnCreateExtensionHook("/MainActivity;")
)
