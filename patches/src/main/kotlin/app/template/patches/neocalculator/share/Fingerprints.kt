package app.template.patches.neocalculator.share

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

/**
 * The text that the app adds to everything that is shared. The rest of the string is a tracking link.
 */
internal const val SHARE_ADVERTISEMENT = "\nSent from Neo calculator."

/**
 * Opens the Android share menu. The parameter is the calculation.
 */
internal object ShareFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string(SHARE_ADVERTISEMENT, StringComparisonType.STARTS_WITH),
        string("android.intent.action.SEND")
    )
)

/**
 * Creates the popup that asks for a tip before sharing.
 */
internal object CreateTipPopupFingerprint : Fingerprint(
    superclass = "Landroid/app/Dialog;",
    // Overrides a method of Android, so the name is not obfuscated.
    name = "onCreate",
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "dialog_tip")
    )
)

/**
 * Called when the share button is pressed. Shows the tip popup.
 *
 * Technique: using the match of one fingerprint in another one. The name of the popup class is obfuscated
 * and can only be known while patching, so it's declared inside { } to look it up later.
 *
 * Without the braces it is looked up as soon as this object is created, which can be too early.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-using-the-match-of-another-fingerprint
 */
internal object ShareButtonPressedFingerprint : Fingerprint(
    classFingerprint = ShareFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        newInstance({ CreateTipPopupFingerprint.originalClassDef }),
        methodCall(smali = "Landroid/app/Dialog;->show()V")
    )
)
