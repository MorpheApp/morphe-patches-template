package app.template.extension.neocalculator;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.View;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.template.extension.neocalculator.Calculator.CalculatorInterface;

@SuppressWarnings("unused")
public final class KeyboardSupportPatch {

    /**
     * Keyboard key that has no key on the calculator.
     */
    private static final char NO_KEY = 0;

    /**
     * Injection point.
     *
     * @return If the key was used, and Android should not do anything with it.
     */
    public static boolean onKeyEvent(Activity activity, CalculatorInterface calculator, KeyEvent event) {
        try {
            if (!Settings.KEYBOARD.get()) {
                return false;
            }

            // The history, converter and settings are part of the same activity.
            View screen = activity.findViewById(ResourceUtils.getIdIdentifier("screen_calculator"));
            if (screen.getVisibility() != View.VISIBLE) {
                return false;
            }

            final char key = getCalculatorKey(event);
            if (key == NO_KEY) {
                return false;
            }

            // Called when the key is pressed and again when it's released.
            // Only use the first, but keep the app from seeing half of a key press.
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                calculator.patch_pressKey(key);
            }
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "onKeyEvent failure", ex);
        }

        return false;
    }

    /**
     * @return The key of the calculator, or {@link #NO_KEY}.
     */
    private static char getCalculatorKey(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                return '=';
            case KeyEvent.KEYCODE_DEL:
                return '⌫';
            case KeyEvent.KEYCODE_FORWARD_DEL:
                return 'C';
        }

        // Already includes the shift key, so this works with all keyboard layouts.
        final char character = (char) event.getUnicodeChar();
        switch (character) {
            case '-':
                return '−'; // The app uses a minus sign and not a hyphen.
            case '*':
                return '×';
            case '/':
                return '÷';
            case ',':
                return '.';
            case 'c':
                return 'C';
        }

        return "0123456789.+%=C".indexOf(character) >= 0
                ? character
                : NO_KEY;
    }
}
