package app.template.patches.neocalculator.converter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.template.patches.neocalculator.misc.extension.sharedExtensionPatch
import app.template.patches.neocalculator.misc.signature.bypassSignatureCheckPatch
import app.template.patches.shared.Constants.COMPATIBILITY_NEO_CALCULATOR
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/neocalculator/MoreCurrenciesPatch;"

/**
 * The app has five currencies, and downloads rates from a file that somebody has to update by hand.
 * This uses a free service instead, that has more currencies and new rates every day.
 *
 * Technique: replacing the online service of an app. The app still downloads, reads and shows the rates with its own
 * code. The extension only changes the address, and converts the answer to the format that the app expects. This needs
 * far fewer changes than adding a new download, and errors are already handled by the app.
 *
 * Docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md#-registersused
 */
@Suppress("unused")
val moreCurrenciesPatch = patch(
    name = "More currencies",
    description = "Adds more currencies to the converter, and keeps the exchange rates up to date " +
            "with rates from frankfurter.dev."
) {
    compatibleWith(COMPATIBILITY_NEO_CALCULATOR)

    dependsOn(
        sharedExtensionPatch,
        bypassSignatureCheckPatch
    )

    execute {
        DownloadRatesFingerprint.let {
            it.method.apply {
                val (url, parseRates) = it.instructionMatches

                // The text is the only parameter of the call, so it is the last register. The first register is the
                // object if the method is not static, and that can change with an app update. Here the method is not
                // static in the source code, but the compiler made it static.
                //
                // registersUsed works for all calls. The compiler writes them as invoke-static { v3 } or
                // as invoke-static/range { v16 .. v16 }, which are different types of instructions.
                val jsonRegister = parseRates.instruction.registersUsed.last()

                // Change the last match first, so the index of the other match stays correct.
                addInstructions(
                    parseRates.index,
                    """
                        invoke-static { v$jsonRegister }, $EXTENSION_CLASS->onRatesDownloaded(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$jsonRegister
                    """
                )

                val urlRegister = getInstruction<OneRegisterInstruction>(url.index).registerA
                replaceInstruction(
                    url.index,
                    "const-string v$urlRegister, \"https://api.frankfurter.dev/v2/rates?base=USD\""
                )
            }
        }

        // The app starts with the rates that were part of it when it was released.
        // Use the last downloaded rates instead, so all currencies are also available without a connection.
        CreateConverterFingerprint.let {
            it.method.apply {
                val parseRates = it.instructionMatches.last()
                val jsonRegister = parseRates.instruction.registersUsed.last()

                addInstructions(
                    parseRates.index,
                    """
                        invoke-static { v$jsonRegister }, $EXTENSION_CLASS->getSavedRates(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$jsonRegister
                    """
                )
            }
        }

        // The app only reads the currencies of its own list.
        ParseRatesFingerprint.let {
            it.method.apply {
                val ratesRegister = getInstruction<OneRegisterInstruction>(it.instructionMatches[2].index).registerA
                val currenciesIndex = it.instructionMatches[3].index
                val currenciesRegister = getInstruction<OneRegisterInstruction>(currenciesIndex).registerA

                addInstructions(
                    currenciesIndex + 1,
                    """
                        invoke-static { v$ratesRegister, v$currenciesRegister }, $EXTENSION_CLASS->getCurrencies(Lorg/json/JSONObject;Ljava/util/List;)Ljava/util/List;
                        move-result-object v$currenciesRegister
                    """
                )
            }
        }

        // The app downloads the rates once and then never again until it is restarted, which can be days later.
        // Each time the converter is opened, let the age of the rates decide instead.
        OpenScreenFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.first().index
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1,
                    """
                        invoke-static { }, $EXTENSION_CLASS->areRatesUpToDate()Z
                        move-result v$register
                    """
                )
            }
        }
    }
}
