package app.template.patches.neocalculator.history

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.intSliderOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Technique: patch options. The user chooses the value before patching, and it cannot be changed after that.
 * For something the user can change in the patched app, see SettingsPatch.
 *
 * Docs: "Patch options" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md
 */
@Suppress("unused")
val extendHistoryPatch = patch(
    name = "Extend history",
    description = "Changes how many results the history keeps. The app keeps 20."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    // There are also stringOption, booleanOption, intOption and others. See ThemePatch for more of them,
    // and CustomBrandingPatch for a file that the user selects.
    val historyLimit by intSliderOption(
        // Used on the command line (-OhistoryLimit=100) and to save what the user selected. Do not change it later.
        key = "historyLimit",
        min = 20,
        max = 1000,
        step = 20,
        default = 500,
        title = "History limit",
        description = "The number of results to keep.",
        required = true
    )

    execute {
        // Options have a value only while patching. Do not read them outside of execute or finalize.
        val limit = historyLimit!!

        TrimHistoryFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.first().index
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                // The size of the number decides the instruction. const/4 is for -8 to 7,
                // const/16 is for -32768 to 32767 and const is for all numbers.
                replaceInstruction(index, "const/16 v$register, $limit")
            }
        }

        // Keep the text of the app correct.
        resourceXml("res/values/strings.xml").use { strings ->
            strings.resource("history_note").text = "History keeps $limit results, for the same price."
        }
    }
}
