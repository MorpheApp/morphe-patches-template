package app.template.extension.neocalculator;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.neocalculator.calculator.Evaluator;

/**
 * Opened by Android and not by a patch, so there is no injection point.
 * It calculates the selected text of another app, and closes before anything is shown.
 */
public final class CalculateSelectedTextActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            // SharedExtensionPatch only does this for the activities of the app, and none of them
            // was opened if the app was not running. Toasts and settings do not work without it.
            Utils.setContext(getApplicationContext());

            calculate(getIntent());
        } catch (Exception ex) {
            Logger.printException(() -> "onCreate failure", ex);
        } finally {
            // An activity without a display must always close itself, or Android crashes the app.
            finish();
        }
    }

    private void calculate(Intent intent) {
        CharSequence selected = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        String result = selected == null
                ? "Error"
                : new Evaluator().evaluate(toExpression(selected.toString()));

        if (result.equals("Error")) {
            Utils.showToastShort("Not a calculation");
            return;
        }

        if (intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false)) {
            Utils.showToastLong(selected + " = " + result);
            return;
        }

        // The other app replaces the selected text with this.
        setResult(RESULT_OK, new Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, result));
    }

    /**
     * Changes what people type to the characters that the calculator uses.
     */
    private static String toExpression(String text) {
        return text.trim()
                .replace('*', '×')
                .replace('x', '×')
                .replace('/', '÷')
                .replace("=", "");
    }
}
