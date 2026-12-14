package com.hexagon.ui.pages.components;

import com.hexagon.ui.model.Measurement;
import com.microsoft.playwright.Locator;
import io.qameta.allure.Step;

import java.util.List;

/** The Measurements block shown in the sidebar drawer. All locators are scoped to the drawer. */
public class MeasurementsBlock {

    private static final String TITLE = "Measurements";

    private final Locator title;
    private final Locator cards;

    MeasurementsBlock(Locator drawer) {
        this.title = drawer.getByText(TITLE, new Locator.GetByTextOptions().setExact(true));
        this.cards = drawer.locator("[role='listitem'][id^='measurement-card:']");
    }

    public boolean isDisplayed() {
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
    public List<Measurement> getMeasurements() {
        cards.first().waitFor();
        return cards.all().stream()
                .map(MeasurementsBlock::toMeasurement)
                .toList();
    }

    private static Measurement toMeasurement(Locator card) {
        // The name is truncated with an ellipsis when long; its title attribute always holds the full name.
        String name = card.locator("p[title]").getAttribute("title");
        String value = card.locator(".MuiTypography-body2").innerText().trim();
        String type = card.locator(".MuiTypography-small").innerText().trim();
        return new Measurement(name, value, type);
    }
}
