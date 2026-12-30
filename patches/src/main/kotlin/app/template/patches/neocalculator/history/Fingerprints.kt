package app.template.patches.neocalculator.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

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
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-manually-matching-fingerprints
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

/**
 * Finishes a calculation: shows the result, saves it to the history, and checks if it's available in this region.
 *
 * In the source code, saving is a single call. The compiler copied that entire method into this one:
 *
 *     if (answer != "Error") history.add(question, answer)
 *     if (!regionLock.isLocked(answer)) return true
 *
 * Declare the first and the last instruction of the inlined code, to know which part of the method it is.
 */
internal object FinishCalculationFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("calculation_finished"),
        string("Error"),
        // Skips the code below if the result is an error.
        opcode(Opcode.IF_NEZ, location = MatchAfterWithin(3)),
        // The last instruction that belongs to saving.
        methodCall(smali = $$"Landroid/content/SharedPreferences$Editor;->apply()V")
    )
)

/**
 * Creates the history screen, and sets what happens when a row is tapped.
 */
internal object CreateHistoryListFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "history_list"),
        // The method belongs to AdapterView, but the list is a ListView. The smali can have either of the two classes,
        // so only the name is declared. Names of Android methods are never obfuscated.
        methodCall(name = "setOnItemClickListener")
    )
)

/**
 * Creates the view for a row of the history. It overrides a method of Android, so the name is not obfuscated.
 *
 * In the source code it is:
 *
 *     view.findViewById<TextView>(R.id.history_expression).text = row.expression
 *     view.findViewById<TextView>(R.id.history_result).text = NumberFormatter.group(row.result)
 *
 * Both fields have the same type, and only the id before each field tells which one it is.
 *
 * More than one patch uses this fingerprint, and one of them adds code to the method. The match is not updated after
 * that, so its indices can be wrong for the other patches. They only use the fields of the match, and those are
 * always correct. A patch that needs an index must call clearMatch() before it uses the fingerprint.
 */
internal object GetHistoryRowViewFingerprint : Fingerprint(
    superclass = "Landroid/widget/BaseAdapter;",
    name = "getView",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "history_expression"),
        // Reads the text of the calculation. The class of the field is the obfuscated class of a history result.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Ljava/lang/String;"
        ),
        resourceLiteral(ResourceType.ID, "history_result"),
        // Reads the text of the result.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Ljava/lang/String;"
        )
    )
)
