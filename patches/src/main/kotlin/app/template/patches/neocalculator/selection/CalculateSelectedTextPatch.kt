package app.template.patches.neocalculator.selection

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * The class name as it is written in Java and in the manifest, and not as it is written in smali.
 */
private const val EXTENSION_ACTIVITY = "app.template.extension.neocalculator.CalculateSelectedTextActivity"

/**
 * A new feature that the app does not have. Select a calculation in any other app, and choose
 * "Calculate" in the menu that has copy and paste.
 *
 * Technique: adding an activity to the app. The activity is a class of the extension, and Android can open it after it
 * is declared in the manifest. No code of the app is changed, so there is no fingerprint.
 * Services, receivers and content providers are added in the same way.
 *
 * Docs: "resourceXml" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val calculateSelectedTextPatch = patch(
    name = "Calculate selected text",
    description = "Adds \"Calculate\" to the menu that other apps show for selected text."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        bypassSignatureCheckPatch
    )

    // Needs the changed manifest. See RemovePermissionsPatch.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        resourceXml("res/values/strings.xml").use { strings ->
            strings.root.appendChild("string") {
                setAttribute("name", "neo_calculate_selected_text")
                text = "Calculate"
            }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", EXTENSION_ACTIVITY)
                // Shown in the menu of the other app.
                setAttribute("android:label", "@string/neo_calculate_selected_text")
                // Allows other apps to open it. Only use this for
                // an activity that is safe to open with any data.
                setAttribute("android:exported", "true")
                // The activity has nothing to show.
                setAttribute("android:theme", "@android:style/Theme.NoDisplay")

                appendChild("intent-filter") {
                    appendChild("action") {
                        setAttribute("android:name", "android.intent.action.PROCESS_TEXT")
                    }
                    appendChild("category") {
                        setAttribute("android:name", "android.intent.category.DEFAULT")
                    }
                    appendChild("data") {
                        setAttribute("android:mimeType", "text/plain")
                    }
                }
            }
        }
    }
}
