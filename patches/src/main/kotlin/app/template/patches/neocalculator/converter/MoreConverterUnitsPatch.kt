package app.template.patches.neocalculator.converter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.cloneParameters
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/MoreConverterUnitsPatch;"

/**
 * Adds units to the converter that the app does not have.
 *
 * Techniques: changing what a method returns, and creating objects of an obfuscated class in extension code.
 *
 * Docs: "Temporary registers", "cloneParameters" and "Labels" in
 * https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val moreConverterUnitsPatch = patch(
    name = "More converter units",
    description = "Adds centimeters, millimeters, yards, nautical miles, metric tons and stones to the converter."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        bypassSignatureCheckPatch
    )

    execute {
        // The extension needs to create units, but it cannot use the class because its name is obfuscated.
        // Write the code for it here, using the constructor that the app itself uses.
        // The reference is written out as: Lj4;-><init>(Ljava/lang/String;Ljava/lang/String;D)V
        val unitConstructor = GetUnitsFingerprint.instructionMatches.last().methodReference

        CreateUnitExtensionFingerprint.method.addInstructions(
            0,
            // t0 is a temporary register. The patcher replaces it with a register that is not used, and adds a
            // register to the method if all are used. Always use t0, t1 and so on if a new register is needed,
            // because overwriting a register the method still uses can break it in ways that are hard to find.
            //
            // If the app already has a value in a register and the added code uses it, then take the register from an
            // instruction instead. See DisableAnalyticsPatch.
            //
            // This method is static, so p0 is the first parameter. The double is p2 and p3.
            """
                new-instance t0, ${unitConstructor.definingClass}
                invoke-direct { t0, p0, p1, p2, p3 }, $unitConstructor
                return-object t0
            """
        )

        GetUnitsFingerprint.method
            // The method uses p0 for something else after it's no longer needed, which compilers often do.
            // This keeps the parameters in p0, p1 and so on for the entire method, by giving the method
            // more registers and copying the parameters to where the original code expects them.
            //
            // It returns a new method that replaces the old one. The matches of the fingerprint
            // are for the old method, and must not be used after this.
            .cloneParameters().apply {
                // There is one return for each category. Always check if a method has more than one return.
                // Indices are last to first, so adding instructions does not change the ones still to come.
                findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_OBJECT)).forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    // Other code can jump to a return. This also runs the added
                    // code after a jump, see HistoryTimePatch.
                    addInstructionsAtControlFlowLabel(
                        index,
                        """
                            invoke-static { p0, v$register }, $EXTENSION_CLASS->addUnits(Ljava/lang/Enum;Ljava/util/List;)Ljava/util/List;
                            move-result-object v$register
                        """
                    )
                }
            }
    }
}
