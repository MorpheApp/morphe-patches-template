package app.template.patches.neocalculator.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Stops all analytics events, and the popup that asks to share data with 1,482 partners.
 *
 * The popup is skipped by making the app think it was already answered. The code that decides this is in the
 * middle of a large method, so the method cannot simply return early.
 *
 * Technique: using the index and register of a matched instruction.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-how-to-use-fingerprints
 */
@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Disables analytics events and the privacy popup that is shown when the app is opened."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        LogEventFingerprint.method.returnEarly()

        ShowPrivacyPopupFingerprint.let {
            it.method.apply {
                // instructionMatches has one match for each declared filter, in the same order.
                val moveResultIndex = it.instructionMatches.last().index

                // Always read the register from the instruction. Never write a fixed register such as v7,
                // because the compiler can use another one in the next app version.
                val register = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

                // Replace the result with true. The original code is:
                //
                //     invoke-interface { v7, v8 }, SharedPreferences;->contains(Ljava/lang/String;)Z
                //     move-result v7
                //     <--- The patch adds instructions here.
                //     if-nez v7, :already_answered
                //
                // Nothing can be added between invoke and move-result. They must stay next to each other.
                addInstructions(
                    moveResultIndex + 1,
                    "const/4 v$register, 0x1"
                )
            }
        }
    }
}
