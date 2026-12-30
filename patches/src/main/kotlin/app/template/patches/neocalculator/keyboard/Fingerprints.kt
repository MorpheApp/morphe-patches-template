package app.template.patches.neocalculator.keyboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.template.patches.neocalculator.misc.calculator.CreateCalculatorFingerprint
import com.android.tools.smali.dexlib2.Opcode

/**
 * Creates the main screen, and stores the calculator screen in a field.
 *
 * The same method is also matched by a fingerprint of the analytics patch. That is not a problem, and better than
 * sharing one fingerprint. Each patch declares only what it needs, and each fingerprint is matched when its patch
 * uses it, so the indices are correct even if another patch already changed the method.
 */
internal object SetCalculatorFieldFingerprint : Fingerprint(
    definingClass = "/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            // An obfuscated class that another fingerprint finds. It's inside { } because it can
            // only be known while patching.
            type = { CreateCalculatorFingerprint.originalClassDef }
        )
    )
)
