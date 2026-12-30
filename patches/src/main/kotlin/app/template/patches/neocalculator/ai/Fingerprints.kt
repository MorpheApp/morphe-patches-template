package app.template.patches.neocalculator.ai

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Creates the AI popup and its wrong answer. The source code of the answer is:
 *
 *     val value = BigDecimal(result)
 *     if (value.signum() == 0) return "1"
 *     val guess = value.round(MathContext(1, RoundingMode.HALF_UP))
 *     val wrong = if (guess.compareTo(value) == 0) guess + guess.ulp() else guess
 *
 * Techniques: constructors, and searching backwards.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-locations-and-matching-before
 */
internal object CreateAiPopupFingerprint : Fingerprint(
    superclass = "Landroid/app/Dialog;",
    // Constructors are always named <init> and return void. A static initializer is named <clinit>.
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        // An obfuscated class. "L" matches any class, and its real name must not be declared.
        "L"
    ),
    filters = listOf(
        string("1"),
        newInstance("Ljava/math/MathContext;"),
        literal(1, location = MatchAfterImmediately()),
        // The only call of this method, and it's next to the comparison.
        methodCall(smali = "Ljava/math/BigDecimal;->ulp()Ljava/math/BigDecimal;"),
        // Search backwards from the last match. Use this if there is something unique after the instruction,
        // but nothing unique before it.
        opcode(Opcode.MOVE_RESULT, MatchBeforeWithin(2))
    )
)
