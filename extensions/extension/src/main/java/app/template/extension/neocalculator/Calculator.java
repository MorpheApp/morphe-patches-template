package app.template.extension.neocalculator;

import android.widget.TextView;

/**
 * Code of the calculator screen that more than one patch uses.
 */
public final class Calculator {

    /**
     * The calculator screen of the app, which is an obfuscated class.
     * <p>
     * This interface is added to the class of the app by CalculatorHookPatch.kt, which also implements all of
     * the methods. Adding a method here without implementing it there crashes with AbstractMethodError.
     */
    @SuppressWarnings("unused")
    public interface CalculatorInterface {
        // Methods are added to a class that already has methods of its own.
        // The prefix makes sure that the names are never the same.

        /**
         * Does the same as pressing a key on the screen.
         *
         * @param key The character that is on the key. See KeyboardSupportPatch for all of them.
         */
        void patch_pressKey(char key);

        void patch_deleteLastDigit();

        /**
         * @return The view with the large number.
         */
        TextView patch_getDisplay();
    }

    private Calculator() {
    }
}
