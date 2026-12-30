package app.template.patches.neocalculator.misc.crashlog

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.crashlog.crashLogPatch
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch

/**
 * Saves a text file when the app crashes, so users can add it to a bug report without a computer or logcat.
 * It has the stack trace, the app and patches version, and information about the device. Nothing is sent anywhere.
 *
 * Android 10 and newer save it to Documents/Morphe. Older versions need the storage permission for that,
 * and without it the file is saved to Android/data/app.morphe.neocalculator/files/Documents.
 *
 * Technique: using a patch of the Morphe patches library. Some are functions that need a fingerprint
 * or other details of the app, and they return a patch to use with dependsOn().
 * All of them are in https://github.com/MorpheApp/morphe-patches-library
 *
 * To try it, crash the patched app with: adb shell am crash app.morphe.neocalculator
 */
internal val saveCrashLogPatch = patch {
    dependsOn(
        // The code that saves the file is in the shared extension.
        sharedExtensionPatch,
        // Crashes are only saved after this code runs, so add it to every activity that can be opened first.
        // If both are opened, then the second one does nothing.
        crashLogPatch(SplashActivityOnCreateFingerprint),
        crashLogPatch(MainActivityOnCreateFingerprint)
    )
}
