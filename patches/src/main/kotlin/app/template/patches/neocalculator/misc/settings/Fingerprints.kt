package app.template.patches.neocalculator.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/**
 * Creates the settings screen of the app.
 */
internal object CreateSettingsScreenFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lapp/morphe/neocalculator/MainActivity;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "settings_version")
    )
)

/**
 * A method of the extension. The patch changes what it returns.
 */
internal object GetIncludedSettingsExtensionFingerprint : Fingerprint(
    definingClass = "Lapp/template/extension/neocalculator/SettingsPatch;",
    name = "getIncludedSettings"
)
