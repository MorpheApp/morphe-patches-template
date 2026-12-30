package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Neo calculator is an open source app made to be patched, and all example patches are for it:
     * https://github.com/MorpheApp/neo-calculator
     *
     * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md#-additional-tips
     *
     * TODO: Replace this with the app of your patches.
     */
    val COMPATIBILITY_NEO_CALCULATOR = Compatibility(
        name = "Neo calculator", // App name as it appears in the Android launcher.
        packageName = "app.morphe.neocalculator",
        //
        // IMPORTANT: This declaration must match the file type on APKMirror/UpToDown.
        //
        // If this is declared as one type such as APK, but the file type on APKMirror/UpToDown
        // is different such as APKM or XAPK, then Morphe Manager will _not_ send the user
        // to APKMirror/UpToDown.
        //
        // Use APK for a single file. APKM (APKMirror), XAPK and APKS are for split apps.
        apkFileType = ApkFileType.APK,
        // Icon color in Morphe Manager. Should be the background or primary color of the app icon.
        appIconColor = 0x33465F,
        // SHA-256 of the certificate the original app is signed with, to warn about an APK
        // that somebody else modified. Find it with: apksigner verify --print-certs app.apk
        signatures = setOf("27dc5c7e29e4204c27f61c12aeb32ba28a86143cacfb4d8da055bca4add69e0d"),
        targets = listOf(
            // It is highly recommended to always include the exact app version you used to develop
            // your patches so users have a version 100% confirmed as working.
            //
            // It is highly preferred to use app versions that are
            // available on apkmirror.com or uptodown.com, as Morphe web-search will
            // redirect users to these sites. If an app version is not available
            // on ApkMirror or UpToDown, then the user is sent to Google search.
            AppTarget(
                version = "1.1.0"
                // Some apps have a different version code for each architecture, all with the same version name.
                // If only one of them works or has been well tested, then declare it and
                // Manager will warn if the user tries to patch the wrong file:
                //
                // versionCodes = mapOf(
                //     SupportedAbi.ARM64_V8A to 584009457,
                //     SupportedAbi.ARMEABI_V7A to 584119423
                // )
                //
                // If there is only one release for each architecture, or if
                // you are unsure, then do not declare version codes.
                //
                // If the app needs more than Android 8 then also declare it, such as minSdk = 28 for Android 9.
                // Patching with --validate reports an error if it is missing.
            ),
            // "version = null" means the patch works with the latest app target
            // and is expected to work with all future app targets.
            // Experimental means it is allowed, but nobody has confirmed that it works.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
