package app.template.patches.neocalculator.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Reads the history from the preferences.
 *
 * The patch does not change this method. It is only declared to find its class for [TrimHistoryFingerprint].
 */
internal object ReadHistoryFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(
        string("results"),
        string("[]"),
        string("expression"),
        string("result"),
        string("time")
    )
)

/**
 * Removes the oldest results if there are more than 20.
 *
 * Technique: finding a method by another method of the same class. This method has nothing unique, and
 * many methods remove something from a list. But the class has another method that is easy to find.
 */
internal object TrimHistoryFingerprint : Fingerprint(
    // Finds the class first, and then only searches the methods of that class.
    // Cannot be used together with 'definingClass'.
    classFingerprint = ReadHistoryFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(
        literal(20),
        methodCall(smali = "Ljava/util/List;->remove(I)Ljava/lang/Object;")
    )
)
