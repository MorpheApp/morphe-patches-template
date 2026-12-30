package app.template.extension.neocalculator;

import android.text.format.DateFormat;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.Date;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

@SuppressWarnings("unused")
public final class HistoryTimePatch {

    /**
     * A result of the history, which is an obfuscated class. See {@link Calculator.CalculatorInterface}.
     */
    public interface HistoryEntryInterface {
        /**
         * @return Milliseconds since 1970.
         */
        long patch_getTime();
    }

    /**
     * Injection point.
     *
     * @param adapter Has the rows of the history, which are results, days and ads.
     */
    public static void onHistoryRowShown(BaseAdapter adapter, int position, View view) {
        try {
            // The other rows have a different class and layout.
            if (!(adapter.getItem(position) instanceof HistoryEntryInterface entry)) {
                return;
            }

            // The same view is used again for other rows, so always set everything.
            TextView timeView = view.findViewById(ResourceUtils.getIdIdentifier("neo_history_time"));
            if (!Settings.HISTORY_TIME.get()) {
                timeView.setVisibility(View.GONE);
                return;
            }

            // Uses 12 or 24 hours, the same as the user has set in Android.
            timeView.setText(DateFormat.getTimeFormat(view.getContext()).format(new Date(entry.patch_getTime())));
            timeView.setVisibility(View.VISIBLE);
        } catch (Exception ex) {
            Logger.printException(() -> "onHistoryRowShown failure", ex);
        }
    }
}
