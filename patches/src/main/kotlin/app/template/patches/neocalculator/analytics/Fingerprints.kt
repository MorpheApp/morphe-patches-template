package app.template.patches.neocalculator.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Sends an analytics event.
 *
 * Technique: package name. The class name is obfuscated but its package is not, which happens if the app
 * keeps package names or if a library only obfuscates its internal classes. Declare the package without a class.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-type-declarations
 */
internal object LogEventFingerprint : Fingerprint(
    // Starts with "L" but does not end with ";", so this matches all classes that start with it.
    // End it with "/", otherwise it also matches packages such as "analyticsutils".
    definingClass = "Lapp/morphe/neocalculator/analytics/",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        // Strings are compared exactly by default. A part of a string is useful if the rest can change,
        // such as a string with a version number in it.
        string("shared with", StringComparisonType.CONTAINS),
        string("NeoAnalytics")
    )
)

/**
 * Creates the main screen, and shows the popups for when the app is opened.
 *
 * Technique: finding an instruction inside a large method, instead of only the method.
 *
 * In the source code of the app this is a small method of another class:
 *
 *     fun isAnswered(): Boolean = preferences.contains("tracking_allowed")
 *
 * That method does not exist in the app. The compiler copied its code to the place that calls it, which is
 * called inlining. This is very common for small methods, so if you cannot find a method in the smali
 * then search for its strings and look at what method they are in.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-locations-and-matching-before
 */
internal object ShowPrivacyPopupFingerprint : Fingerprint(
    definingClass = "/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("tracking_allowed"),
        methodCall(
            smali = "Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z",
            // Allows a few other instructions in between. Safer than MatchAfterImmediately if the compiler
            // can put unrelated instructions there, and more exact than no location.
            location = MatchAfterWithin(3)
        ),
        // Has the register with the result of the call. The patch needs its index and register.
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately())
    )
)
