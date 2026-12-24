package app.template.patches.neocalculator.converter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/**
 * Calculates the fee of a conversion, and the fee for calculating the fee.
 *
 * Technique: decimal numbers. In smali these look like a large number, such as 0x3f9eb851eb851eb8L for 0.03.
 * Declare the number as it is in the source code. It must be a double (0.03) or a float (0.03f), the same
 * as in the app, because they are not the same number in smali.
 */
internal object CalculateConversionFeesFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("J"),
    filters = listOf(
        literal(0.03),
        literal(0.0025)
    )
)

/**
 * Returns the units that can be converted, as a list of an obfuscated class.
 */
internal object GetUnitsFingerprint : Fingerprint(
    // The class is an enum with currency, length and weight.
    superclass = "Ljava/lang/Enum;",
    returnType = "Ljava/util/List;",
    parameters = listOf("Landroid/content/Context;", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "unit_kilograms"),
        // Creates one unit. The patch does not change this call. It is declared to find out what the
        // obfuscated class and its constructor are, see MoreConverterUnitsPatch.
        methodCall(
            name = "<init>",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "D")
        )
    )
)

/**
 * A method of the extension and not of the app. Its code is replaced while patching.
 *
 * Extension code has names that never change, so the class and method name are always enough.
 */
internal object CreateUnitExtensionFingerprint : Fingerprint(
    definingClass = "Lapp/template/extension/neocalculator/MoreConverterUnitsPatch;",
    name = "createUnit"
)
