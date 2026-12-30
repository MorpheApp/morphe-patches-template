package app.template.patches.neocalculator.misc.calculator

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Creates the calculator screen.
 *
 * Technique: finding obfuscated fields. A field cannot have a fingerprint, but an instruction that
 * uses it can be found. The source code of what is searched for here is:
 *
 *     private val display = activity.findViewById<TextView>(R.id.display)
 *
 * Which is this in smali, where the last instruction has the field:
 *
 *     const v2, 0x7f080052
 *     invoke-virtual { p1, v2 }, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
 *     move-result-object v2
 *     check-cast v2, Landroid/widget/TextView;
 *     iput-object v2, p0, Lo0;->p:Landroid/widget/TextView;
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-filters
 */
internal object CreateCalculatorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        // The source code has android.app.Activity here. The compiler changed it because the app only
        // uses it with MainActivity. Always take the types from the smali, and not from the source code.
        "Lapp/morphe/neocalculator/MainActivity;",
        "[Ljava/lang/String;"
    ),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "display"),
        checkCast("Landroid/widget/TextView;", location = MatchAfterWithin(4)),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = "Landroid/widget/TextView;",
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Called when a key of the calculator is pressed. The parameter is the character of the key.
 */
internal object PressKeyFingerprint : Fingerprint(
    classFingerprint = CreateCalculatorFingerprint,
    returnType = "V",
    parameters = listOf("C"),
    filters = listOf(
        string("key_pressed")
    )
)
