package app.template.patches.neocalculator.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/SettingsPatch;"

/**
 * Settings of the patches that are applied, with the text to show for each.
 */
private val includedSettings = linkedMapOf<String, String>()

/**
 * Adds a setting to the Morphe settings. Call this from the execute block of a patch that
 * depends on [settingsPatch].
 *
 * @param key The same key as in Settings.java of the extension.
 * @param title Shown to the user.
 */
internal fun addSetting(key: String, title: String) {
    includedSettings[key] = title
}

/**
 * Adds a row to the settings of the app that opens the settings of the patches.
 *
 * Use a setting if the user may want to change something often, or wants to try it first. Use a patch option for
 * something that can only be changed while patching, such as resources. Use neither if everybody wants the change.
 *
 * Techniques: adding views to a layout, adding strings, and finalize.
 *
 * Docs:
 * - "Finalization" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md
 * - "resourceXml" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
internal val settingsPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        // Add the row after the last row of the same card.
        // The easiest way to add a view that looks like the rest of the app is to copy one that it already has.
        resourceXml("res/layout/screen_settings.xml").use { layout ->
            // Always find a view by its id. The position of a view in the layout can change.
            val menuRow = layout.elementByAttribute("android:id", "@id/settings_menu")

            menuRow.parent!!.insertCopy(menuRow.index + 1, menuRow).apply {
                // "@+id/" with a plus creates the id if it does not exist.
                setAttribute("android:id", "@+id/morphe_settings")

                val (title, text) = elements("TextView").toList()
                title.setAttribute("android:text", "@string/morphe_settings_title")
                text.setAttribute("android:text", "@string/morphe_settings_text")
            }
        }

        // The row does nothing until the extension sets a click listener.
        CreateSettingsScreenFingerprint.method.addInstructions(
            // The first instruction of a constructor calls the constructor of the superclass, and p0 cannot be used
            // before that. This only uses p1, so it can be added before it. Parameters are always
            // available at the start of a method, and can be overwritten anywhere after it.
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->onSettingsCreated(Landroid/app/Activity;)V"
        )
    }

    // Runs after the execute block of all patches, in the reverse order. This patch is applied before the patches
    // that depend on it, so only here it is known which settings were added.
    finalize {
        // Texts are added as resources and not written in the extension, so they can be translated.
        resourceXml("res/values/strings.xml").use { strings ->
            fun addString(name: String, value: String) {
                strings.root.appendChild("string") {
                    setAttribute("name", name)
                    text = value
                }
            }

            addString("morphe_settings_title", "Template settings")
            addString("morphe_settings_text", "Settings of the patches")
            includedSettings.forEach { (key, title) -> addString("${key}_title", title) }
        }

        // The extension has the settings of all patches, but must only show those of patches that are applied.
        // Patches can only call the extension, and the extension cannot ask which patches are applied. Instead, change
        // the extension: the method returns an empty string in the source code, and this value in the patched app.
        GetIncludedSettingsExtensionFingerprint.method.returnEarly(
            includedSettings.keys.joinToString(",")
        )

        // Morphe Manager can patch several apps without restarting, and variables outside of a patch
        // keep their value. Always clear them.
        includedSettings.clear()
    }
}
