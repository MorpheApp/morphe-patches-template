package app.template.patches.neocalculator.misc.signature

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.crashlog.saveCrashLogPatch

/**
 * A patched app cannot be signed with the certificate of the original app, and many apps check for that.
 * Neo calculator shows a popup when it starts. Other apps can crash, or refuse to log in.
 *
 * Technique: a patch without a name is not shown to the user. It is only applied if another patch depends on it.
 * Use this for changes that other patches need to work. A patch is applied once, no matter how many depend on it.
 *
 * This app asks Android for its signature, so one method can be changed. If an app reads the signature from its own
 * APK file, then retainOriginalV1Signature() and retainOriginalV2Signature() can keep the original one in the file.
 *
 * Docs: "retainOriginalV1Signature" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
internal val bypassSignatureCheckPatch = patch {
    // Not needed for this patch. All patches depend on this one, so crashes are always saved,
    // no matter which patches the user selects.
    dependsOn(saveCrashLogPatch)

    execute {
        IsOriginalSignatureFingerprint.method.returnEarly(true)
    }
}
