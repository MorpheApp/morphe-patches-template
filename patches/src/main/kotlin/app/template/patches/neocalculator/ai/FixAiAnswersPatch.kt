package app.template.patches.neocalculator.ai

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * The AI rounds the answer to one digit, and adds something if that happens to be correct.
 *
 * Technique: several changes in the middle of the same method, and changing a string of the app.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-how-to-use-fingerprints
 */
@Suppress("unused")
val fixAiAnswersPatch = patch(
    name = "Fix AI answers",
    description = "The AI gives the correct answer instead of a wrong one."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        CreateAiPopupFingerprint.let {
            it.method.apply {
                // Give each match a name. This is easier to read than instructionMatches[4],
                // and _ skips the matches that are not needed.
                val (zeroAnswer, _, precision, _, compareResult) = it.instructionMatches

                // Replacing one instruction with another does not change any index, so the order of these
                // does not matter. If instructions are added or removed then start with the last one,
                // because everything after a change has a different index than when it was matched.

                // Never "correct" the answer: compareTo() == 0 is always false.
                val compareRegister = getInstruction<OneRegisterInstruction>(compareResult.index).registerA
                replaceInstruction(compareResult.index, "const/4 v$compareRegister, 0x1")

                // Precision 0 of MathContext does not round.
                val precisionRegister = getInstruction<OneRegisterInstruction>(precision.index).registerA
                replaceInstruction(precision.index, "const/4 v$precisionRegister, 0x0")

                // The answer is 0 and not 1.
                val zeroRegister = getInstruction<OneRegisterInstruction>(zeroAnswer.index).registerA
                replaceInstruction(zeroAnswer.index, "const-string v$zeroRegister, \"0\"")
            }
        }

        // The answer no longer needs to be "about 8". The %s is replaced by the app with the answer.
        // If the app is translated, then res/values/strings.xml has only the default language and
        // the other languages are in res/values-de/strings.xml and so on.
        resourceXml("res/values/strings.xml").use { strings ->
            strings.resource("ai_about").text = "%s"
        }
    }
}
