package app.template.patches.neocalculator.screenshots

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/AllowScreenshotsPatch;"

/**
 * The app does not allow screenshots of the screen with the Neo+ prices.
 *
 * Technique: replacing every call of an Android method with a call of the extension.
 *
 * Android blocks screenshots of a window that has FLAG_SECURE. The same method also sets other flags, and a library
 * of this app uses it for the status bar. Removing the calls, as the closable popups patch does, would break that.
 * The extension can look at the flags and only change the one that matters.
 *
 * Other apps can also use Window.setFlags(), which needs the same change.
 *
 * Docs:
 * - https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-matchallmethodindicesforeach
 * - https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-registersused
 */
@Suppress("unused")
val allowScreenshotsPatch = patch(
    name = "Allow screenshots",
    description = "Allows screenshots and screen recordings of the Neo+ prices."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        bypassSignatureCheckPatch
    )

    execute {
        methodCall(
            smali = "Landroid/view/Window;->addFlags(I)V"
        ).matchAllMethodIndicesForEach { index ->
            // The method is not static, so the first register is the object it is called on.
            // For a static method of the extension the object becomes the first parameter:
            //
            //     invoke-virtual { v1, v0 }, Landroid/view/Window;->addFlags(I)V
            //     invoke-static  { v1, v0 }, $EXTENSION_CLASS->addFlags(Landroid/view/Window;I)V
            val (windowRegister, flagsRegister) = getInstruction(index).registersUsed

            replaceInstruction(
                index,
                "invoke-static { v$windowRegister, v$flagsRegister }, " +
                        "$EXTENSION_CLASS->addFlags(Landroid/view/Window;I)V"
            )
        }
    }
}
