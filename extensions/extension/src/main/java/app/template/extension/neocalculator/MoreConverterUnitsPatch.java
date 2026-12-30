package app.template.extension.neocalculator;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class MoreConverterUnitsPatch {

    /**
     * Creates a unit of the app, which is an obfuscated class.
     * <p>
     * The return type is Object because the extension does not know the class. That is fine here, as the
     * unit is only given back to the app.
     *
     * @param size In meters or kilograms.
     */
    private static Object createUnit(String name, String symbol, double size) {
        // The patch replaces this. If it does not, then fail with a clear message.
        throw new IllegalStateException("Modified during patching");
    }

    /**
     * Injection point.
     *
     * @param category Enum of the app. The names of the enum values are not obfuscated.
     * @param units    The units of the category.
     */
    public static List<Object> addUnits(Enum<?> category, List<Object> units) {
        try {
            List<Object> allUnits = new ArrayList<>(units);

            switch (category.name()) {
                case "LENGTH":
                    allUnits.add(createUnit("Centimeters", "cm", 0.01));
                    allUnits.add(createUnit("Millimeters", "mm", 0.001));
                    allUnits.add(createUnit("Yards", "yd", 0.9144));
                    allUnits.add(createUnit("Nautical miles", "nmi", 1852));
                    break;
                case "WEIGHT":
                    allUnits.add(createUnit("Metric tons", "t", 1000));
                    allUnits.add(createUnit("Stones", "st", 6.35029318));
                    break;
                default:
                    return units;
            }

            return allUnits;
        } catch (Exception ex) {
            Logger.printException(() -> "addUnits failure", ex);
        }

        return units;
    }
}
