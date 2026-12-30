package app.template.extension.neocalculator;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.neoads.NeoNativeAd;

/**
 * Extension code is Java code that patches add to the app. It runs on the device, inside the app.
 *
 * Use it for everything that is more than a few instructions. Methods called by a patch are easiest to
 * use if they are public and static, with only primitive, Java and Android types.
 */
@SuppressWarnings("unused")
public final class HideAdsPatch {

    /**
     * Injection point.
     * <p>
     * "Injection point" marks a method that is called by a patch. The class, name, parameters
     * and return type must be the same as in the smali code of the patch. Nothing checks this while building,
     * and a mistake crashes the app with NoSuchMethodError when the method is called.
     */
    public static boolean hideAds() {
        return Settings.HIDE_ADS.get();
    }

    /**
     * Injection point.
     */
    public static List<Object> hideHistoryAds(List<Object> rows) {
        // Always catch exceptions, so a bug in the patch does not crash the app.
        // Always log them, or nobody will know why the patch does not work.
        //
        // Read the log with adb logcat, and search for "morphe:". Messages of printDebug() are not in it unless the
        // setting BaseSettings.DEBUG_LEVEL is turned on. Use printInfo() to try something quickly.
        try {
            if (!Settings.HIDE_ADS.get()) {
                return rows;
            }

            // Make a copy, because it's not known if the list of the app can be changed.
            List<Object> filtered = new ArrayList<>(rows.size());

            for (Object row : rows) {
                // The class name is not obfuscated, so it can be used directly.
                // It comes from the stub project, and at runtime it is the class of the app.
                if (row instanceof NeoNativeAd) {
                    Logger.printDebug(() -> "Hiding history ad");
                } else {
                    filtered.add(row);
                }
            }

            return filtered;
        } catch (Exception ex) {
            Logger.printException(() -> "hideHistoryAds failure", ex);
        }

        return rows;
    }
}
