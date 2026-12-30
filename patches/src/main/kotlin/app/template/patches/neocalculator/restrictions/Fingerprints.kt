package app.template.patches.neocalculator.restrictions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Returns if the answer is not available in this region, which is only the answer 7.
 *
 * Technique: anyInstruction, for code that can be compiled in more than one way.
 *
 * The same source code does not always become the same instructions. A different compiler version can use
 * String.equals, Object.equals or Kotlin's own method to compare two strings. [anyInstruction]
 * matches if one of the filters matches, so the patch works with more app versions.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-filters
 */
internal object IsRegionLockedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("7"),
        anyInstruction(
            methodCall(smali = "Ljava/lang/Object;->equals(Ljava/lang/Object;)Z"),
            methodCall(smali = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"),
            // Kotlin's Intrinsics.areEqual(). Its class and name are obfuscated and are not declared.
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                returnType = "Z"
            ),
            // A single location for all filters.
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Returns how long to wait before a key does something. Only the 8 key has a delay.
 *
 * Technique: number literals. Useful if a method has no strings and no calls.
 *
 * The type and size of the number in the smali does not matter. A literal matches const/4, const/16, const,
 * const-wide and all other instructions with a number in them, such as rem-int/lit8.
 *
 * Common numbers such as 0 and 1 are in almost every method, and are not useful on their own.
 */
internal object GetKeyDelayFingerprint : Fingerprint(
    returnType = "J",
    parameters = listOf("C"),
    filters = listOf(
        // A char is a number in smali. MatchFirst means this must be the first instruction of the method.
        literal('8'.code, location = MatchFirst()),
        // Milliseconds.
        literal(700L)
    )
)

/**
 * Returns if there is a connection. Also returns false for every 9th calculation.
 */
internal object IsOnlineFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Ljava/lang/Boolean;->booleanValue()Z"),
        fieldAccess(
            opcode = Opcode.IGET,
            definingClass = "this",
            type = "I"
        ),
        literal(9)
    )
)
