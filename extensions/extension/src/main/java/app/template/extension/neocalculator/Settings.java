package app.template.extension.neocalculator;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.LongSetting;
import app.morphe.extension.shared.settings.Setting.ImportExport;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Settings the user can change in the patched app. They are saved in the preferences of the app.
 * <p>
 * There are also settings for other types, such as StringSetting, IntegerSetting and EnumSetting.
 */
public final class Settings {
    // The key is used to save the setting. Changing it loses what the user has set.
    // The last parameter is for settings that are only used while the screen is created.
    // SettingsPatch then creates the screen again if the setting is changed.
    public static final BooleanSetting HIDE_ADS = new BooleanSetting("neo_hide_ads", TRUE, true);
    public static final BooleanSetting LIVE_RESULT = new BooleanSetting("neo_live_result", TRUE);
    public static final BooleanSetting DISPLAY_GESTURES = new BooleanSetting("neo_display_gestures", TRUE);
    public static final BooleanSetting KEYBOARD = new BooleanSetting("neo_keyboard", TRUE);
    public static final BooleanSetting HISTORY_TIME = new BooleanSetting("neo_history_time", TRUE);
    public static final BooleanSetting COPY_HISTORY = new BooleanSetting("neo_copy_history", TRUE);
    // Off until the user turns it on, because it stops something that the app normally does.
    public static final BooleanSetting PAUSE_HISTORY = new BooleanSetting("neo_pause_history", FALSE);

    // Settings can also save something that is not shown to the user.
    // The last two parameters are if the app must restart, and if it is exported together with the other settings.
    static final StringSetting EXCHANGE_RATES = new StringSetting("neo_exchange_rates", "", false, ImportExport.EXCLUDE);
    static final LongSetting EXCHANGE_RATES_TIME = new LongSetting("neo_exchange_rates_time", 0L, false, ImportExport.EXCLUDE);

    static final BooleanSetting[] ALL = {
            HIDE_ADS,
            LIVE_RESULT,
            DISPLAY_GESTURES,
            KEYBOARD,
            HISTORY_TIME,
            COPY_HISTORY,
            PAUSE_HISTORY
    };

    private Settings() {
    }
}
