package app.template.extension.neocalculator;

import app.morphe.extension.shared.Logger;
import app.morphe.neocalculator.calculator.Evaluator;

@SuppressWarnings("unused")
public final class LiveResultPatch {

    /**
     * The class of the app that solves calculations. Using code of the app is better than
     * writing it again, because the live result is then always the same as the final result.
     */
    private static final Evaluator evaluator = new Evaluator();

    /**
     * Injection point.
     *
     * @param expression The calculation that is typed, such as "5 + 3" or "5 +".
     * @return The text to show instead.
     */
    public static String addResult(String expression) {
        try {
            if (!Settings.LIVE_RESULT.get()) {
                return expression;
            }

            // Large numbers are shown with commas, but the result does not have any.
            String number = expression.replace(",", "");
            String result = evaluator.evaluate(expression);

            // It's an error if the calculation ends with an operator, and the
            // result is the same if there is only a single number.
            if (result.equals("Error") || result.equals(number)) {
                return expression;
            }

            return expression + " = " + result;
        } catch (Exception ex) {
            Logger.printException(() -> "addResult failure", ex);
        }

        return expression;
    }
}
