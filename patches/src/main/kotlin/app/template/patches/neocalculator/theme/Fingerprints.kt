package app.template.patches.neocalculator.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Creates the themes of the app: Slate, Dark, Pink and Backlit.
 *
 * Technique: static initializer. It sets the static fields of a class. The names of enum values are strings in
 * it and are often not obfuscated, which makes an enum easy to find even if everything else is obfuscated.
 *
 * The end of the method in smali. The registers are the themes, in the same order as in the source code:
 *
 *     filled-new-array { v0, v1, v2, v3 }, [La5;
 *     move-result-object v0
 *     sput-object v0, La5;->j:[La5;
 */
internal object CreateThemesFingerprint : Fingerprint(
    superclass = "Ljava/lang/Enum;",
    name = "<clinit>",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    // These can be in any order. Use 'filters' if the order or the index is needed.
    strings = listOf("SLATE", "DARK", "PINK", "BACKLIT"),
    filters = listOf(
        // The field of the first theme, which is Slate. The app uses it if no theme was selected.
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            definingClass = "this",
            // The type is the enum itself, which is obfuscated.
            type = "L"
        ),
        opcode(Opcode.FILLED_NEW_ARRAY)
    )
)

/**
 * Draws the numbers of the display. Segments that are off are drawn with a very low opacity.
 *
 * Technique: float and color literals. The name of this class and method are not obfuscated because the class
 * is used in a layout file, and the method overrides a method of Android.
 */
internal object DrawDisplayFingerprint : Fingerprint(
    definingClass = "/SegmentDisplay;",
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        // The height of a number. The f is important, because 74 and 74.0 are different numbers in smali.
        literal(74f),
        // Opacity of the segments that are off, as an ARGB color without red, green and blue.
        literal(0x12000000)
    )
)
