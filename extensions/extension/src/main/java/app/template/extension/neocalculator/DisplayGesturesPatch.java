package app.template.extension.neocalculator;

import android.annotation.SuppressLint;
import android.os.Build;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.template.extension.neocalculator.Calculator.CalculatorInterface;

@SuppressWarnings("unused")
public final class DisplayGesturesPatch {

    /**
     * Injection point.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void onCalculatorCreated(CalculatorInterface calculator) {
        try {
            TextView display = calculator.patch_getDisplay();
            GestureDetector detector = new GestureDetector(
                    display.getContext(),
                    new DisplayGestureListener(calculator, display)
            );

            display.setOnTouchListener((view, event) -> detector.onTouchEvent(event));
        } catch (Exception ex) {
            Logger.printException(() -> "onCalculatorCreated failure", ex);
        }
    }

    private static final class DisplayGestureListener extends GestureDetector.SimpleOnGestureListener {
        private final CalculatorInterface calculator;
        private final TextView display;

        DisplayGestureListener(CalculatorInterface calculator, TextView display) {
            this.calculator = calculator;
            this.display = display;
        }

        @Override
        public boolean onDown(MotionEvent event) {
            // Checked for each touch and not only when the display is created,
            // so changing the setting works without restarting the app.
            return Settings.DISPLAY_GESTURES.get();
        }

        @Override
        public boolean onFling(@Nullable MotionEvent start, MotionEvent end, float velocityX, float velocityY) {
            if (Math.abs(velocityX) <= Math.abs(velocityY)) {
                return false; // Up or down.
            }

            calculator.patch_deleteLastDigit();
            return true;
        }

        @Override
        public void onLongPress(MotionEvent event) {
            CharSequence number = display.getText();
            Utils.setClipboard(number);
            display.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);

            // Newer Android versions show their own message.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Utils.showToastShort("Copied " + number);
            }
        }
    }
}
