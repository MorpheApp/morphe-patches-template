package app.template.extension.neocalculator;

@SuppressWarnings("unused")
public final class PauseHistoryPatch {

    /**
     * Injection point.
     */
    public static boolean pauseHistory() {
        return Settings.PAUSE_HISTORY.get();
    }
}
