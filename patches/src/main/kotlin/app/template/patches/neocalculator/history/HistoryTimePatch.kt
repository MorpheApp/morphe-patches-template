package app.template.patches.neocalculator.history

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.cloneParameters
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.settings.addSetting
import app.template.patches.neocalculator.misc.settings.settingsPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/HistoryTimePatch;"

private const val HISTORY_ENTRY_INTERFACE =
    $$"Lapp/template/extension/neocalculator/HistoryTimePatch$HistoryEntryInterface;"

/**
 * A new feature that the app does not have. The app saves when each result was calculated, but only shows the day.
 *
 * Techniques: adding a new view to a layout, changing a class that has no fingerprint,
 * and adding code at an instruction that other code jumps to.
 *
 * Docs: "resourceXml", "mutableClassDefBy", "cloneParameters" and "Labels" in
 * https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val historyTimePatch = patch(
    name = "History time",
    description = "Adds an option to show the time of each result in the history."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        bypassSignatureCheckPatch
    )

    execute {
        addSetting("neo_history_time", "Show the time in the history")

        // Add an empty text in front of the calculation. The extension sets the time.
        resourceXml("res/layout/item_history_result.xml").use { layout ->
            val calculation = layout.elementByAttribute("android:id", "@id/history_expression")
            calculation.parent!!.insertChild(calculation.index, "TextView") {
                setAttribute("android:id", "@+id/neo_history_time")
                setAttribute("android:layout_width", "wrap_content")
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:layout_marginEnd", "12dp")
                // Use the colors of the app theme. A fixed color is hard to read in some themes.
                setAttribute("android:textColor", "?attr/neoDisplayText")
                setAttribute("android:textSize", "13sp")
                setAttribute("android:alpha", "0.7")
                setAttribute("android:visibility", "gone")
            }
        }

        // The class of a history result has no methods to find it by. But the method that shows the result reads a
        // field of it, and a field reference always has the class it belongs to.
        val historyEntryClass = GetHistoryRowViewFingerprint.instructionMatches.last().fieldReference.definingClass
        mutableClassDefBy(historyEntryClass).apply {
            addPatchInterface(
                HISTORY_ENTRY_INTERFACE,
                "patch_getTime",
                // The only long (J) of the class. Fails if a new app version adds another one.
                // See CopyHistoryPatch for how to find a field if others have the same type.
                fields.single { it.type == "J" }
            )
        }

        // The method uses p0 and p1 for something else. See MoreConverterUnitsPatch.
        GetHistoryRowViewFingerprint.method.cloneParameters().apply {
            findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_OBJECT)).forEach { index ->
                val viewRegister = getInstruction<OneRegisterInstruction>(index).registerA

                // The code before a return often jumps to it from several places, such as from each branch of a 'when'.
                // addInstructions() adds the code before the label and all jumps skip it. This adds the code
                // after the label, so it always runs. It is also safe if there is no label.
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static { p0, p1, v$viewRegister }, $EXTENSION_CLASS->" +
                            "onHistoryRowShown(Landroid/widget/BaseAdapter;ILandroid/view/View;)V"
                )
            }
        }
    }
}
