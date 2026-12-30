package app.template.patches.neocalculator.misc.crashlog

import app.morphe.patcher.Fingerprint

/**
 * The first activity when the user opens the app.
 */
internal object SplashActivityOnCreateFingerprint : Fingerprint(
    definingClass = "/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

/**
 * The first activity if Android closed the app in the background and the user returns to it.
 */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)
