package app.template.patches.neocalculator.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.registersUsed
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * The themes of the app in the same order as the app declares them, with the name of their style.
 */
private val THEMES = mapOf(
    "slate" to "Theme.Neo.Slate",
    "dark" to "Theme.Neo.Dark",
    "pink" to "Theme.Neo.Pink",
    "backlit" to "Theme.Neo.Backlit"
)

/**
 * Changes a color of the app.
 *
 * @param color A color such as #FF0000, or a color of Android such as @android:color/system_accent1_300.
 */
private fun setColor(name: String, color: String) {
    // The colors that change with the wallpaper (Material You) exist only on Android 12 and newer (API 31).
    // Older versions crash if a color does not exist. Android always uses the values folder with the highest
    // version that is not newer than the device, so older versions keep the original color.
    if (color.startsWith("@android:color/system_")) {
        // The app does not have this file. copy = false opens an empty file if it does not exist.
        resourceXml("res/values-v31/colors.xml", copy = false).use { colors ->
            colors.root.appendChild("color") {
                setAttribute("name", name)
                text = color
            }
        }
    } else {
        resourceXml("res/values/colors.xml").use { colors ->
            colors.resource(name).text = color
        }
    }
}

/**
 * Techniques: color options, changing resources for only some Android versions, and changing the manifest,
 * resources and code of the app in the same patch.
 *
 * An app usually has all of its colors in res/values/colors.xml, and changing them there is all that is needed.
 * If a color does not change then the app sets it in code or in a drawable. Search for its hex value.
 *
 * Docs:
 * - "Patch options" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md
 * - "resourceXml" and "registersUsed" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val themePatch = patch(
    name = "Theme",
    description = "Changes the default theme, the background of the dark theme and the accent color."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    val defaultTheme by stringOption(
        key = "defaultTheme",
        default = "dark",
        // Shown as a list to choose from. The key is the text for the user.
        values = mapOf(
            "Slate" to "slate",
            "Dark" to "dark",
            "Pink" to "pink",
            "Backlit" to "backlit"
        ),
        title = "Default theme",
        description = "The theme that is used until another one is selected in the settings.",
        required = true,
        // Users can also enter their own value, so always check it.
        validator = { it in THEMES }
    )

    val darkBackground by colorOption(
        key = "darkBackground",
        default = "#000000",
        values = mapOf(
            "Black" to "#000000",
            "Original" to "#1F2125",
            "Material You" to "@android:color/system_neutral1_900"
        ),
        title = "Dark theme background",
        description = "Can be a hex color (#RRGGBB) or a color resource reference.",
        required = true
    )

    val accentColor by colorOption(
        key = "accentColor",
        default = "#EE8138",
        values = mapOf(
            "Original" to "#EE8138",
            "Blue" to "#8AB4F8",
            "Green" to "#81C995",
            "Material You" to "@android:color/system_accent1_300"
        ),
        title = "Accent color",
        description = "The color of the delete and clear keys and of buttons, in the slate and dark themes. " +
                "Can be a hex color (#RRGGBB) or a color resource reference.",
        required = true
    )

    val hideUnlitSegments by booleanOption(
        key = "hideUnlitSegments",
        default = false,
        title = "Hide unlit segments",
        description = "Hides the segments of the display that are off.",
        required = true
    )

    execute {
        setColor("dark_background", darkBackground!!)
        setColor("slate_accent", accentColor!!)
        setColor("dark_accent", accentColor!!)

        // Android shows the theme of the manifest before the app has started, and the app sets
        // its own theme after that. Change both, or the wrong color is visible for a moment.
        val theme = defaultTheme!!
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:theme", "@style/${THEMES[theme]}")
        }

        CreateThemesFingerprint.let {
            it.method.apply {
                val (slateField, themesArray) = it.instructionMatches

                // All registers of an instruction, in the order they are written.
                // Works for all instructions, no matter how many registers they have.
                val themeRegisters = getInstruction(themesArray.index).registersUsed
                val themeRegister = themeRegisters[THEMES.keys.indexOf(theme)]

                // Put the selected theme in the field that the app uses for the default.
                // The field name is obfuscated, so use the reference of the matched instruction.
                addInstructions(
                    themesArray.index,
                    "sput-object v$themeRegister, ${slateField.fieldReference}"
                )
            }
        }

        // An option can decide if a change is done at all. The fingerprint is not even
        // searched for if it is not used.
        if (hideUnlitSegments!!) {
            DrawDisplayFingerprint.let {
                it.method.apply {
                    val index = it.instructionMatches.last().index
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    // Completely transparent.
                    replaceInstruction(index, "const/4 v$register, 0x0")
                }
            }
        }
    }
}
