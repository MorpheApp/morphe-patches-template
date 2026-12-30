package app.template.extension.neocalculator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * Uses the exchange rates of <a href="https://frankfurter.dev">Frankfurter</a>, which combines the rates that central
 * banks publish. It is free, needs no account or key, and is updated during the day.
 * <p>
 * If you use an online service in a patch, check that its terms allow it, and
 * do not send more requests than needed. Never add a private API key, because anybody can read it in the patched app.
 */
@SuppressWarnings("unused")
public final class MoreCurrenciesPatch {

    private static final long UPDATE_INTERVAL_MILLISECONDS = 3 * 60 * 60 * 1000; // 3 hours.

    /**
     * Currencies to add after the ones the app has. All codes are at https://api.frankfurter.dev/v2/currencies
     * <p>
     * A currency without a rate is not shown, so nothing breaks if the service removes one.
     */
    private static final String[] MORE_CURRENCIES = {
            "AED", "ARS", "AUD", "BDT", "BRL", "CAD", "CHF", "CLP", "CNY", "COP", "CZK", "DKK", "EGP", "HKD", "HUF",
            "IDR", "ILS", "ISK", "KES", "KRW", "MAD", "MXN", "MYR", "NGN", "NOK", "NZD", "PEN", "PHP", "PKR", "PLN",
            "QAR", "RON", "RSD", "RUB", "SAR", "SEK", "SGD", "THB", "TRY", "TWD", "UAH", "VND", "ZAR"
    };

    /**
     * Injection point. Called off the main thread.
     *
     * @param json The answer of the service: [{"date":"2026-12-30","base":"USD","quote":"EUR","rate":0.93785}, ...]
     * @return The same rates in the format of the app: {"date":"2026-12-30","rates":{"USD":1,"EUR":0.93785, ...}}
     */
    public static String onRatesDownloaded(String json) {
        try {
            String rates = convertRates(json);

            Settings.EXCHANGE_RATES.save(rates);
            Settings.EXCHANGE_RATES_TIME.save(System.currentTimeMillis());

            return rates;
        } catch (Exception ex) {
            Logger.printException(() -> "onRatesDownloaded failure", ex);
        }

        // The app cannot read this and keeps the rates it has, the same as when there is no connection.
        return json;
    }

    private static String convertRates(String json) throws JSONException {
        JSONArray downloaded = new JSONArray(json);
        JSONObject rates = new JSONObject();
        rates.put("USD", 1);
        String newestDate = "";

        for (int i = 0, length = downloaded.length(); i < length; i++) {
            JSONObject currency = downloaded.getJSONObject(i);
            double rate = currency.getDouble("rate");
            // The app does not accept any of the rates if one of them is not above zero.
            if (!(rate > 0)) continue;

            rates.put(currency.getString("quote"), rate);

            // Not all currencies are updated at the same time. Dates in this format can be compared as text.
            String date = currency.getString("date");
            if (date.compareTo(newestDate) > 0) newestDate = date;
        }

        // Fails if it's not a date. The rates are saved, and wrong data would crash the app each time it is opened.
        LocalDate.parse(newestDate);

        return new JSONObject()
                .put("date", newestDate)
                .put("rates", rates)
                .toString();
    }

    /**
     * Injection point.
     *
     * @param appRates The rates that are part of the app.
     */
    public static String getSavedRates(String appRates) {
        String savedRates = Settings.EXCHANGE_RATES.get();
        return savedRates.isEmpty() ? appRates : savedRates;
    }

    /**
     * Injection point.
     *
     * @param rates      All rates that are available.
     * @param currencies The currencies the app has.
     */
    public static List<String> getCurrencies(JSONObject rates, List<String> currencies) {
        try {
            // Keep the currencies of the app first. When new rates are downloaded the app
            // selects the same positions again, and they must still be the same currencies.
            List<String> available = new ArrayList<>();
            for (String currency : currencies) {
                if (rates.has(currency)) available.add(currency);
            }
            for (String currency : MORE_CURRENCIES) {
                if (rates.has(currency)) available.add(currency);
            }

            return available;
        } catch (Exception ex) {
            Logger.printException(() -> "getCurrencies failure", ex);
        }

        return currencies;
    }

    /**
     * Injection point.
     *
     * @return If the rates do not have to be downloaded again.
     */
    public static boolean areRatesUpToDate() {
        long age = System.currentTimeMillis() - Settings.EXCHANGE_RATES_TIME.get();

        // The age is negative if the clock of the device was changed.
        return age >= 0 && age < UPDATE_INTERVAL_MILLISECONDS;
    }
}
