package app.template.patches.neocalculator.display

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.template.patches.neocalculator.misc.calculator.CreateCalculatorFingerprint
import com.android.tools.smali.dexlib2.Opcode

/**
 * Shows the calculation on the display. The start of it in the source code is:
 *
 *     expression.text = finishedExpression ?: format(tokens)
 *
 * And in smali, with the finished calculation in v1:
 *
 *     if-nez v1, :finished
 *     invoke-static { v0 }, Lv;->d(Ljava/util/List;)Ljava/lang/String;
 *     move-result-object v1
 *     :finished
 *     iget-object v2, p0, Lo0;->o:Landroid/widget/TextView;
 *     invoke-virtual { v2, v1 }, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
 */
internal object ShowCalculationFingerprint : Fingerprint(
    classFingerprint = CreateCalculatorFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            // The class and name are obfuscated. What is left is still enough together with the other filters.
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/util/List;"),
            returnType = "Ljava/lang/String;"
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(smali = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V")
    )
)

/**
 * Shows the number on the display, and sets how crooked, small and faded the display is.
 *
 * This is the same method as [ShowCalculationFingerprint]. [liveResultPatch] adds code to it, and that changes the
 * indices. With a fingerprint of its own, each patch can be used with or without the other.
 */
internal object ShowDisplayFatigueFingerprint : Fingerprint(
    classFingerprint = CreateCalculatorFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // The methods belong to View, but the display is a TextView. The smali can have either of the two
        // classes, so only the names are declared.
        methodCall(name = "setRotation"),
        methodCall(name = "setScaleX"),
        methodCall(name = "setAlpha")
    )
)
