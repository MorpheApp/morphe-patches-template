package app.template.patches.neocalculator.converter

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Technique: changing every match of a fingerprint in the same way.
 */
@Suppress("unused")
val removeConversionFeesPatch = patch(
    name = "Remove conversion fees",
    description = "Removes the fee for converting currencies, and the fee for the fee."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        CalculateConversionFeesFingerprint.let {
            it.instructionMatches.forEach { match ->
                val register = it.method.getInstruction<OneRegisterInstruction>(match.index).registerA

                // The number zero is the same for int, long, float and double.
                it.method.replaceInstruction(match.index, "const-wide/16 v$register, 0x0")
            }
        }
    }
}
