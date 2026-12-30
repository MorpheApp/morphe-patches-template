package app.template.extension.neocalculator;

import android.os.Build;
import android.widget.AdapterView;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class CopyHistoryPatch {

    /**
     * A result of the history, which is an obfuscated class. See {@link Calculator.CalculatorInterface}.
     */
    public interface HistoryEntryInterface {
        /**
         * @return The calculation without the result, such as "1,200 + 5".
         */
        String patch_getCalculation();

        /**
         * @return The result, such as "1205".
         */
        String patch_getResult();
    }

    /**
     * Injection point.
     */
    public static void onHistoryListCreated(AdapterView<?> list) {
        try {
            list.setOnItemLongClickListener((parent, view, position, id) -> copyRow(parent, position));
        } catch (Exception ex) {
            Logger.printException(() -> "onHistoryListCreated failure", ex);
        }
    }

    /**
     * @return If the row was copied. If not, then the app does what it normally does.
     */
    private static boolean copyRow(AdapterView<?> list, int position) {
        // Runs later when the user holds a row, so the try/catch of the injection point does not cover this.
        try {
            // Checked here and not when the list is created, so changing the setting works without restarting the app.
            if (!Settings.COPY_HISTORY.get()) {
                return false;
            }

            // The other rows are days and ads.
            if (!(list.getItemAtPosition(position) instanceof HistoryEntryInterface entry)) {
                return false;
            }

            // Only the calculation has commas, and other apps do not always understand them.
            String text = entry.patch_getCalculation().replace(",", "") + " = " + entry.patch_getResult();
            Utils.setClipboard(text);

            // Newer Android versions show their own message.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Utils.showToastShort("Copied " + text);
            }
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "copyRow failure", ex);
            return false;
        }
    }
}
