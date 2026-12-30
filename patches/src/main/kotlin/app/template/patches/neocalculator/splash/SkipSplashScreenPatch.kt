package app.template.patches.neocalculator.splash

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Technique: replacing a single instruction.
 */
@Suppress("unused")
val skipSplashScreenPatch = patch(
    name = "Skip splash screen",
    description = "Opens the calculator without waiting on the splash screen."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        WaitOnSplashScreenFingerprint.let {
            it.method.apply {
                // The second filter is the literal.
                val index = it.instructionMatches[1].index
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                // The delay is a long, so the constant must be const-wide. It uses two registers,
                // and only the first of them is written in the instruction.
                replaceInstruction(index, "const-wide/16 v$register, 0x0")
            }
        }
    }
}
