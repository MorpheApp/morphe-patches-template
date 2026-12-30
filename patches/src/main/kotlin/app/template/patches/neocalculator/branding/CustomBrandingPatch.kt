package app.template.patches.neocalculator.branding

import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import java.io.File

/**
 * The icon has its own name instead of replacing the file of the app. Two resources
 * with the same name cannot be added if one is an image and the other is XML.
 */
private const val ICON_NAME = "patches_launcher_foreground"

/**
 * Techniques: adding files to the app, options without a default value, and a patch that is not selected by default.
 *
 * Files of a patch are in patches/src/main/resources, and become part of the mpp file.
 *
 * Docs:
 * - "Patch options" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md
 * - "resourceFile" and "resourceXml" in https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md
 */
@Suppress("unused")
val customBrandingPatch = patch(
    name = "Custom branding",
    description = "Changes the name and the icon of the app.",
    // Not selected unless the user turns it on. Use this for
    // patches that not everybody wants, and explain in the description what it changes.
    default = false
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(bypassSignatureCheckPatch)

    val appName by stringOption(
        key = "appName",
        default = "Calculator",
        title = "App name",
        description = "The name that is shown below the icon.",
        required = true,
        // The value is null if the user removed it.
        validator = { !it.isNullOrBlank() }
    )

    // Without a default the value is null until the user selects a file.
    val customIcon by imageOption(
        key = "customIcon",
        title = "Custom icon",
        description = "The icon to use instead of the one of this patch. Android cuts off the outer part of " +
                "the image, so keep everything important in the middle and the background transparent.",
        allowedExtensions = listOf("png"),
        recommendedSize = ImageSize(432, 432),
        validator = { it == null || File(it).isFile }
    )

    execute {
        resourceXml("res/values/strings.xml").use { strings ->
            strings.resource("app_name").text = appName!!
        }

        val icon = customIcon
        if (icon == null) {
            // Copies patches/src/main/resources/neocalculator/branding/drawable/patches_launcher_foreground.xml
            copyResources(
                "neocalculator/branding",
                ResourceGroup("drawable", "$ICON_NAME.xml")
            )
        } else {
            // The folder is for the screen density the image is made for. Android scales it for all other devices.
            // copy = false because the app does not have this file.
            val target = resourceFile("res/drawable-xxxhdpi/$ICON_NAME.png", copy = false)
            target.parentFile.mkdirs()
            File(icon).copyTo(target, overwrite = true)
        }

        // Most icons are an XML file with a background and a foreground, so the launcher can choose the shape.
        // The manifest has the name of the icon: android:icon="@mipmap/ic_launcher"
        resourceXml("res/mipmap-anydpi/ic_launcher.xml").use { launcherIcon ->
            launcherIcon.elements("foreground").first()
                .setAttribute("android:drawable", "@drawable/$ICON_NAME")

            // The icon for users that turned on icons with the color of the wallpaper. It still looks like the
            // original icon. Without it the launcher uses the new icon, or creates one from it.
            launcherIcon.elements("monochrome").first().remove()
        }
    }
}
