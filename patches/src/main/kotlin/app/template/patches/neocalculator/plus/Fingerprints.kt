package app.template.patches.neocalculator.plus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * What is a fingerprint?
 *
 * Most apps are obfuscated, and the name of almost every class and method changes with each app version.
 * A fingerprint describes what a method looks like instead of what it is called, and Morphe Patcher
 * searches the app for the method that looks like it.
 *
 * How to write one:
 * 1. Disassemble the app to smali with baksmali or apktool, and open the app in a decompiler such as jadx.
 *    The decompiler is easier to read, but always check the smali. Fingerprints and patches use the real
 *    instructions, and a decompiler hides or changes many of them. Never write a fingerprint from the source code
 *    of the app, or from what the code probably looks like.
 * 2. Search for something the feature must have, such as a string, a resource id or an Android API call.
 * 3. Declare what is unlikely to change: strings, Android and Java types, access flags, return type,
 *    parameters and the order of the important instructions.
 * 4. Never declare an obfuscated name such as "a", "b7" or "Lo0;". It only works for one app version.
 * 5. Check that only one method matches. Patch with the --validate argument of Morphe Desktop, which fails if a
 *    fingerprint matches more than one method. Without it the first method found is used, and which one
 *    is first can change with the next app version. Also use --verify-with-sdk to find mistakes in the smali.
 * 6. Install the patched app and try the feature. A patch that is applied without an error can still crash
 *    the app or do nothing. Read the crash and the messages of the extension with: adb logcat
 *
 * All declarations are optional, and everything declared must match. Declare enough to match one method,
 * but no more than that. Each extra declaration is one more thing that can change and break the patch.
 *
 * Declare a fingerprint as an object, the same as here. If it does not match then the error has the name of the object.
 *
 * A fingerprint is matched when a patch first uses it, and all patches that use it get the same match. If a patch adds
 * or removes instructions, then the match has wrong indices for the next patch. If that is a problem then declare a
 * separate fingerprint for each patch, or call clearMatch() to match it again.
 *
 * Docs:
 * - Everything about fingerprints:
 *   https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md
 * - How types are written and compared:
 *   https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-type-declarations
 * - All instruction filters:
 *   https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-filters
 *
 * -----
 *
 * This fingerprint finds the method that returns if the user has Neo+.
 *
 * Technique: exact class name. The easiest and fastest way, but only possible if the class is not obfuscated.
 * The class keeps its name here, but the method is still obfuscated and must not be declared by name.
 */
internal object IsNeoPlusActiveFingerprint : Fingerprint(
    // Starts with "L" and ends with ";", so this must be the exact class.
    // See LoadBannerFingerprint for a class in any package, and LogEventFingerprint for any class of a package.
    definingClass = "Lapp/morphe/neocalculator/plus/NeoPlus;",

    // If declared, then all access flags of the method must match and not only these. Flags such as public and
    // final can change with an app update, so this is often better left out. If it only matters that a method is
    // static or not, then declare isStatic instead. See IsUpdatePopupDueFingerprint.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),

    // Z is boolean. The other types are: V void, B byte, S short, C char, I int, J long, F float, D double,
    // [I int array, Ljava/lang/String; object.
    returnType = "Z",

    // An empty list means no parameters. If not declared (null) then any parameters match.
    parameters = listOf(),

    // Instructions the method must have, in this order. Other instructions can be between them.
    filters = listOf(
        string("neo_plus_active")
    )
)
