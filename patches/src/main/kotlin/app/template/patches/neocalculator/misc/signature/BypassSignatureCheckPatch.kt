package app.template.patches.neocalculator.misc.signature

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * A patched app cannot be signed with the certificate of the original app, and many apps check for that.
 * Neo calculator shows a popup when it starts. Other apps can crash, or refuse to log in.
 *
 * Technique: a patch without a name is not shown to the user. It is only applied if another patch depends on it.
 * Use this for changes that other patches need to work. A patch is applied once, no matter how many depend on it.
 */
internal val bypassSignatureCheckPatch = patch {
    execute {
        IsOriginalSignatureFingerprint.method.returnEarly(true)
    }
}
