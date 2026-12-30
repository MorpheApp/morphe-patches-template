package app.template.patches.neocalculator.splash

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

/**
 * Waits before it opens the calculator.
 *
 * Technique: interfaces. A lambda of the app becomes an obfuscated class that implements an interface.
 * If the interface is an Android or Java interface, then the interface and its method keep their name.
 * The code of the lambda is not in the method that uses it, so search the lambda classes too.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-superclass-and-interfaces
 */
internal object WaitOnSplashScreenFingerprint : Fingerprint(
    interfaces = listOf("Ljava/lang/Runnable;"),
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            // The name of the field is obfuscated, but its class and type are not.
            definingClass = "/SplashActivity;",
            type = "Landroid/os/Handler;"
        ),
        // Milliseconds.
        literal(2500L),
        methodCall(
            smali = "Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z",
            location = MatchAfterImmediately()
        )
    )
)
