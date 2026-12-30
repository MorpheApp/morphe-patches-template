package app.template.patches.neocalculator.permissions

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR

/**
 * Permissions a calculator does not need. The internet permission is kept for the exchange rates.
 */
private val PERMISSIONS_TO_REMOVE = setOf(
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.READ_CONTACTS",
    "android.permission.RECORD_AUDIO",
    // Allows ad networks to follow the user across apps.
    "com.google.android.gms.permission.AD_ID"
)

/**
 * Technique: changing the manifest, without any change to the code of the app.
 *
 * resourceXml() opens any XML file of the app, such as the manifest, a layout or a values file.
 * It must be closed to save the changes, and use { } always does that.
 *
 * Docs: "resourceXml" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val removePermissionsPatch = patch(
    name = "Remove unneeded permissions",
    description = "Removes the location, contacts, microphone and advertising ID permissions."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    // A mount install (root) keeps the original app installed and only replaces its code and resources.
    // Android still uses the manifest of the original app, so a patch that only changes the manifest does nothing.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissions = manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in PERMISSIONS_TO_REMOVE }
                // Make a list first, because elements cannot be removed while going through them.
                .toList()

            // Fail if there is nothing to change. A patch that silently does nothing is worse than a patch
            // that fails, because nobody notices that it stopped working with a new app version.
            if (permissions.isEmpty()) throw PatchException("Could not find any permissions to remove")

            permissions.forEach { it.remove() }
        }
    }
}
