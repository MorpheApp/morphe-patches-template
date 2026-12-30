package app.template.patches.neocalculator.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.registersUsed
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/CopyHistoryPatch;"

private const val HISTORY_ENTRY_INTERFACE =
    $$"Lapp/template/extension/neocalculator/CopyHistoryPatch$HistoryEntryInterface;"

/**
 * A new feature that the app does not have.
 *
 * Technique: finding a field by the code that uses it. RemoveTrialBannerPatch does the same for a method.
 *
 * The class of a history result has these fields after obfuscation:
 *
 *     public final a:Ljava/lang/String;
 *     public final b:Ljava/lang/String;
 *     public final c:J
 *
 * The time is the only long, so [historyTimePatch] finds it by its type. But one String is the calculation and the
 * other is the result, and nothing in the class tells which is which. The names change with each app version, and
 * the order changes with them because a dex file sorts fields by name.
 *
 * The code that shows a row uses both fields, each next to the id of the view that shows it.
 * [GetHistoryRowViewFingerprint] matches the ids and the fields, and getFieldAccessed() returns the field.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-how-to-use-fingerprints
 */
@Suppress("unused")
val copyHistoryPatch = patch(
    name = "Copy from history",
    description = "Adds an option to hold a result in the history to copy it together with the calculation."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_copy_history", "Hold a result in the history to copy it")

        // The matches have the same order as the filters of the fingerprint. The ids are not needed here.
        val (_, calculation, _, result) = GetHistoryRowViewFingerprint.instructionMatches

        // Use 'fieldReference' instead if only the class, name or type is needed. This returns the field of the class,
        // so it also has the access flags. They can be changed, such as if a field is private or final.
        val calculationField = calculation.getFieldAccessed()
        val resultField = result.getFieldAccessed()

        // Let the extension use both fields. See CalculatorHookPatch for how this works.
        // Other patches can add their own interface to the same class.
        mutableClassDefBy(resultField.definingClass).apply {
            addPatchInterface(HISTORY_ENTRY_INTERFACE, "patch_getCalculation", calculationField)
            addPatchInterface(HISTORY_ENTRY_INTERFACE, "patch_getResult", resultField)
        }

        CreateHistoryListFingerprint.let {
            it.method.apply {
                val setListener = it.instructionMatches.last()

                // For a call that is not static, the first register is the object with the method. This is the list.
                val listRegister = setListener.instruction.registersUsed.first()

                addInstructions(
                    setListener.index + 1,
                    "invoke-static { v$listRegister }, $EXTENSION_CLASS->" +
                            "onHistoryListCreated(Landroid/widget/AdapterView;)V"
                )
            }
        }
    }
}
