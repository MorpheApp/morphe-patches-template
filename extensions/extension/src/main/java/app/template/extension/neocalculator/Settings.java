package app.template.extension.neocalculator;

import static java.lang.Boolean.TRUE;

import app.morphe.extension.shared.settings.BooleanSetting;

/**
 * Settings the user can change in the patched app. They are saved in the preferences of the app.
 * <p>
 * There are also settings for other types, such as StringSetting, IntegerSetting and EnumSetting.
 */
public final class Settings {
    // The key is used to save the setting. Changing it loses what the user has set.
    public static final BooleanSetting LIVE_RESULT = new BooleanSetting("neo_live_result", TRUE);
    public static final BooleanSetting DISPLAY_GESTURES = new BooleanSetting("neo_display_gestures", TRUE);
    public static final BooleanSetting KEYBOARD = new BooleanSetting("neo_keyboard", TRUE);

    static final BooleanSetting[] ALL = {
            LIVE_RESULT,
            DISPLAY_GESTURES,
            KEYBOARD
    };

    private Settings() {
    }
}
