package app.template.patches.neocalculator.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

/**
 * Loads and shows a banner ad. The banner stays hidden if this is not called.
 *
 * Technique: exact class and method names. The app is obfuscated, but its ad SDK keeps the names of its
 * public classes and methods. This is common, so always check the ad SDK before the obfuscated app code.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-type-declarations
 */
internal object LoadBannerFingerprint : Fingerprint(
    // Starts with "/" and ends with ";", so this matches the class name in any package.
    // Convenient if the class name is unique, and still works if the class moves to another package.
    definingClass = "/NeoBannerView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf()
)

/**
 * Shows a fullscreen ad.
 */
internal object ShowFullscreenAdFingerprint : Fingerprint(
    definingClass = "/NeoInterstitialAd;",
    name = "show",
    returnType = "V",
    parameters = listOf()
)

/**
 * Sets the rows of the history. The list has results, days and ads.
 *
 * Technique: the superclass. The class is obfuscated, but it extends an Android class.
 * Android classes are never obfuscated, and neither are methods that override a method of one.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-superclass-and-interfaces
 */
internal object SetHistoryRowsFingerprint : Fingerprint(
    superclass = "Landroid/widget/BaseAdapter;",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            // "this" is the class of the method that is searched. It does not include superclasses.
            // Used here because the class name is obfuscated and cannot be declared.
            definingClass = "this",
            type = "Ljava/util/List;"
        ),
        methodCall(
            // The class is not declared, because it can be either the obfuscated class or BaseAdapter.
            // The compiler decides which one of them is in the instruction.
            name = "notifyDataSetChanged",
            // Must be the instruction directly after the last filter.
            // Without a location the filter can match anywhere after the last one.
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Shows the Neo+ sale below the display, with a timer that never runs out.
 *
 * Technique: resource ids. Code uses a layout, view or string by its id, which is a number that changes with
 * each app version. [resourceLiteral] looks up the id from the resource name while patching.
 *
 * To find the name, search the layout files of the app for the view you want to change.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-resource-ids-as-literals
 */
internal object ShowPromoFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "neo_plus_promo"),
        resourceLiteral(ResourceType.ID, "promo_timer")
    )
)
