package com.hexagon.ui.driver;

import com.hexagon.common.Config;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import java.util.Locale;

/** Launches the browser chosen in the config ({@code browser}, {@code headless}, {@code slow.mo.ms}). */
public final class BrowserFactory {

    private BrowserFactory() {
    }

    public static Browser launch(Playwright playwright) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(Config.headless())
                .setSlowMo(Config.slowMoMs());
        String name = Config.browser().toLowerCase(Locale.ROOT);
        BrowserType type = switch (name) {
            case "chromium" -> playwright.chromium();
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> throw new IllegalArgumentException(
                    "Unknown browser '" + name + "'. Use chromium, firefox or webkit.");
        };
        return type.launch(options);
    }
}
