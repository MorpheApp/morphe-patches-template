package app.template.extension.neocalculator;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.settings.BooleanSetting;

@SuppressWarnings("unused")
public final class SettingsPatch {

    /**
     * @return Keys of the settings that belong to the applied patches, separated by a comma.
     */
    private static String getIncludedSettings() {
        return ""; // Modified during patching.
    }

    /**
     * Injection point.
     */
    public static void onSettingsCreated(Activity activity) {
        try {
            // Resources that a patch adds have no R class. Find them by name.
            View row = activity.findViewById(ResourceUtils.getIdIdentifier("morphe_settings"));
            row.setOnClickListener(view -> showSettings(activity));
        } catch (Exception ex) {
            Logger.printException(() -> "onSettingsCreated failure", ex);
        }
    }

    private static void showSettings(Activity activity) {
        try {
            List<String> includedKeys = Arrays.asList(getIncludedSettings().split(","));
            List<BooleanSetting> settings = new ArrayList<>();
            for (BooleanSetting setting : Settings.ALL) {
                if (includedKeys.contains(setting.key)) settings.add(setting);
            }

            final int size = settings.size();
            String[] titles = new String[size];
            boolean[] values = new boolean[size];
            boolean[] oldValues = new boolean[size]; // The dialog changes the other array.
            for (int i = 0; i < size; i++) {
                BooleanSetting setting = settings.get(i);
                titles[i] = ResourceUtils.getString(setting.key + "_title");
                values[i] = setting.get();
                oldValues[i] = values[i];
            }

            new AlertDialog.Builder(activity)
                    .setTitle(ResourceUtils.getString("morphe_settings_title"))
                    .setMultiChoiceItems(titles, values, (dialog, index, value) -> settings.get(index).save(value))
                    .setPositiveButton(android.R.string.ok, null)
                    // Called for the button, and also if the dialog is closed in any other way.
                    .setOnDismissListener(dialog -> applyChanges(activity, settings, oldValues))
                    .show();
        } catch (Exception ex) {
            Logger.printException(() -> "showSettings failure", ex);
        }
    }

    private static void applyChanges(Activity activity, List<BooleanSetting> settings, boolean[] oldValues) {
        try {
            for (int i = 0; i < oldValues.length; i++) {
                BooleanSetting setting = settings.get(i);

                if (setting.rebootApp && setting.get() != oldValues[i]) {
                    // Faster than a restart, and the calculation stays on the display. Use
                    // Utils.restartApp() if the app also uses the setting outside of its activity.
                    activity.recreate();
                    return;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "applyChanges failure", ex);
        }
    }
}
