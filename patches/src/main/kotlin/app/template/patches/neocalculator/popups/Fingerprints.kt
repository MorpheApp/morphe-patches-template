package app.template.patches.neocalculator.popups

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Returns if the popup that asks for a rating is shown. The parameter is how often the app was opened.
 *
 * Technique: unordered strings. [strings] matches if the method has all of the strings, in any order.
 * Use this if the order can change, or if only the method is needed and not the index of the strings.
 */
internal object IsRatingPopupDueFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    strings = listOf(
        "next_rating_reminder",
        "rated"
    )
)

/**
 * Returns if the popup that asks for the location, contacts and microphone permissions is shown.
 */
internal object IsPermissionPopupDueFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        string("asked")
    )
)

/**
 * Returns if the daily streak popup is shown.
 */
internal object IsStreakPopupDueFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        // More than one method uses this string. The call after it is only in this one.
        string("last_streak_reminder"),
        methodCall(smali = "Ljava/time/LocalDate;->now()Ljava/time/LocalDate;")
    )
)

/**
 * Returns if the popup that blocks the app until it's updated is shown.
 *
 * Technique: only the method declaration and simple instructions, for a method without any strings or calls.
 * This needs more declarations to be unique, and can match an unrelated method after an app update.
 * Use it only if there is nothing better.
 */
internal object IsUpdatePopupDueFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("I", "Ljava/lang/String;"),
    filters = listOf(
        opcode(Opcode.IF_NEZ, MatchFirst()),
        literal(4)
    )
)

/**
 * Downloads the version number of the latest release.
 */
internal object GetLatestVersionFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        // The rest of the link is not declared, because the app can move to another repository.
        string("https://api.github.com/", StringComparisonType.STARTS_WITH)
    )
)

/**
 * Counts how often it is called, and returns true every few times.
 * There are three of these, and each of them is for a different popup.
 *
 * Technique: opcode pattern with more than one match.
 *
 * This describes only the kind of instructions and nothing about what they use. It is the weakest way to find a
 * method and most patterns match many unrelated methods, so prefer anything else.
 * It fits here because the goal is to find every method that looks like this. See the use of matchAll().
 */
internal object IsCounterPopupDueFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    // Every opcode after the first must be directly after the previous one.
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.IGET,
        Opcode.CONST_4,
        Opcode.ADD_INT_2ADDR,
        Opcode.IPUT,
        Opcode.REM_INT_LIT8,
        Opcode.IF_NEZ,
        Opcode.RETURN
    ),
    // For everything that cannot be declared in another way. It's called with the method and its class.
    // Here the class must have nothing except the counter.
    custom = { _, classDef ->
        classDef.fields.count() == 1 && classDef.fields.single().type == "I"
    }
)

/**
 * Turns a notification setting back to what the app wants, one second after the user changed it.
 */
internal object ChangeNotificationBackFingerprint : Fingerprint(
    definingClass = "/NotificationsActivity;",
    returnType = "V",
    parameters = listOf("Landroid/widget/Switch;", "Z")
)
