package app.template.patches.neocalculator.misc.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Finds the method that checks if the app has its original signature.
 *
 * Technique: a string together with a call to a Java class. Neither of them can be obfuscated.
 *
 * The certificate hash in this method is also a unique string, but it is not declared. It changes
 * if the app is ever signed with another certificate, and the call is unique enough without it.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-filters
 */
internal object IsOriginalSignatureFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("SHA-256"),
        // 'smali' takes the method exactly as it is in the smali code. This can be copied from there,
        // but only if no part of it is obfuscated.
        methodCall(smali = "Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;"),
        // Each part can also be declared on its own, and parts that are obfuscated are left out.
        methodCall(
            definingClass = "Ljava/security/MessageDigest;",
            name = "digest"
        )
    )
)
