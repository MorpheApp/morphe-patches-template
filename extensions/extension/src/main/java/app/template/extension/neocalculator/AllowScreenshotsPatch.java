package app.template.extension.neocalculator;

import android.view.Window;
import android.view.WindowManager;

@SuppressWarnings("unused")
public final class AllowScreenshotsPatch {

    /**
     * Injection point. Called instead of {@link Window#addFlags(int)}.
     */
    public static void addFlags(Window window, int flags) {
        flags &= ~WindowManager.LayoutParams.FLAG_SECURE;

        // Do not call addFlags() here. The patch changes every call in the app, and extension code is part of the app.
        // This method would then call itself until the app crashes. setFlags() with the same value twice does the same.
        window.setFlags(flags, flags);
    }
}
