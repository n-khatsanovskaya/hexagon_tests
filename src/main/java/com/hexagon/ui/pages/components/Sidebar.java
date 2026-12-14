package com.hexagon.ui.pages.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.qameta.allure.Step;

/**
 * The left sidebar: a vertical bar of tool buttons plus one drawer (panel) next to it.
 * Each button shows a different block in the drawer (Artifacts, Measurements, ...).
 */
public class Sidebar {

    private final Locator measurementsButton;
    private final Locator drawer;

    public Sidebar(Page page) {
        this.measurementsButton = page.locator("[data-testid='measurement-test-tag']");
        this.drawer = page.locator(".MuiDrawer-paper");
    }

    /** Waits until the tool buttons are rendered (the viewer has finished its initial loading). */
    public void waitUntilVisible() {
        measurementsButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }

    /** Shows the Measurements block in the drawer; does nothing if it is already shown. */
    @Step("Open Measurements in the sidebar")
    public MeasurementsBlock openMeasurements() {
        MeasurementsBlock block = new MeasurementsBlock(drawer);
        if (!block.isDisplayed()) {
            measurementsButton.click();
            block.waitUntilDisplayed();
        }
        return block;
    }

    /** Closes the drawer, whichever block it shows. */
    @Step("Close the sidebar panel")
    public void closePanel() {
        drawer.getByLabel("Close panel").click();
        drawer.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }
}
