package com.hexagon.ui.pages;

import com.hexagon.common.Config;
import com.hexagon.ui.model.MeasurementUnit;
import com.hexagon.ui.pages.components.Sidebar;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/** The public "shared asset" viewer page. */
public class SharedAssetPage {

    private static final String PREVIEW_TYPES = "POINT_CLOUD";

    private final Page page;
    private final Sidebar sidebar;

    public SharedAssetPage(Page page) {
        this.page = page;
        this.sidebar = new Sidebar(page);
    }

    /** Opens the shared asset in the given unit system and waits until the viewer UI is ready. */
    @Step("Open the shared asset {assetId} in {unit}")
    public SharedAssetPage open(String assetId, String sharingCode, MeasurementUnit unit) {
        page.navigate(url(assetId, sharingCode, unit));
        sidebar.waitUntilVisible();
        return this;
    }

    public Sidebar sidebar() {
        return sidebar;
    }

    static String url(String assetId, String sharingCode, MeasurementUnit unit) {
        return Config.baseUrl()
                + "/shared-asset/" + assetId
                + "?code=" + sharingCode
                + "&measurementUnit=" + unit.urlValue()
                + "&previewTypes=" + PREVIEW_TYPES;
    }
}
