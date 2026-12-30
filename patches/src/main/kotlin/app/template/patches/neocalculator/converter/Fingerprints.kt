package app.template.patches.neocalculator.converter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Calculates the fee of a conversion, and the fee for calculating the fee.
 *
 * Technique: decimal numbers. In smali these look like a large number, such as 0x3f9eb851eb851eb8L for 0.03.
 * Declare the number as it is in the source code. It must be a double (0.03) or a float (0.03f), the same
 * as in the app, because they are not the same number in smali.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-instruction-filters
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

/**
 * Reads exchange rates from JSON, for both the rates that are part of the app and the downloaded rates.
 */
internal object ParseRatesFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("rates"),
        methodCall(smali = "Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        // The list of currencies. It is a static field, so sget is used instead of iget.
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Ljava/util/List;"),
        string("Rates must be above zero")
    )
)

/**
 * Downloads the exchange rates.
 *
 * Technique: finding a call of an obfuscated method, by using the method of another fingerprint.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md#-using-the-match-of-another-fingerprint
 */
internal object DownloadRatesFingerprint : Fingerprint(
    classFingerprint = ParseRatesFingerprint,
    parameters = listOf(),
    filters = listOf(
        string("https://raw.githubusercontent.com/", StringComparisonType.STARTS_WITH),
        methodCall({ ParseRatesFingerprint.originalMethod })
    )
)

/**
 * Creates the converter screen, with the rates that are part of the app.
 *
 * In the source code these rates are read by a small method of the class that also downloads them. That method does
 * not exist in the app, because it was inlined here. Always look at the smali and not only at the source code.
 */
internal object CreateConverterFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("rates.json"),
        methodCall({ ParseRatesFingerprint.originalMethod })
    )
)

/**
 * Opens a screen of the app. If it is the converter and the rates were not downloaded yet, this starts the download:
 *
 *     if (downloadStarted) return
 *     downloadStarted = true
 *     thread { ... }
 */
internal object OpenScreenFingerprint : Fingerprint(
    definingClass = "/MainActivity;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, type = "Z", location = MatchAfterImmediately()),
        methodCall(smali = "Ljava/lang/Thread;->start()V")
    )
)
