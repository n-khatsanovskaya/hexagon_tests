package com.hexagon.ui.pages.components;

import com.microsoft.playwright.Locator;
import io.qameta.allure.Step;

import java.util.List;
import java.util.Map;

/**
 * The Measurements block shown in the sidebar drawer. All locators are scoped to the drawer.
 * Each measurement card is read as a map with the keys {@link #NAME}, {@link #VALUE} and {@link #TYPE}.
 */
public class MeasurementsBlock {

    /** Measurement name, e.g. {@code measurement1}. */
    public static final String NAME = "name";
    /** Value exactly as displayed, e.g. {@code 8.7098 m} or {@code 28.5756'}. */
    public static final String VALUE = "value";
    /** Measurement type label, e.g. {@code Distance}. */
    public static final String TYPE = "type";

    private static final String TITLE = "Measurements";

    private final Locator title;
    private final Locator cards;

    MeasurementsBlock(Locator drawer) {
        this.title = drawer.getByText(TITLE, new Locator.GetByTextOptions().setExact(true));
        this.cards = drawer.locator("[role='listitem'][id^='measurement-card:']");
    }

    boolean isDisplayed() {
        return title.isVisible();
    }

    void waitUntilDisplayed() {
        title.waitFor();
    }

    /**
     * Reads all measurement cards in display order.
     * Waits for the first card to render, so it expects the asset to have at least one measurement.
     */
    @Step("Read the measurements")
    public List<Map<String, String>> getMeasurements() {
        cards.first().waitFor();
        return cards.all().stream()
                .map(MeasurementsBlock::toMeasurement)
                .toList();
    }

    private static Map<String, String> toMeasurement(Locator card) {
        // The name is truncated with an ellipsis when long; its title attribute always holds the full name.
        String name = card.locator("p[title]").getAttribute("title");
        String value = card.locator(".MuiTypography-body2").innerText().trim();
        String type = card.locator(".MuiTypography-small").innerText().trim();
        return Map.of(NAME, name, VALUE, value, TYPE, type);
    }
}
