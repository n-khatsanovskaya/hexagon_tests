package com.hexagon.ui.pages;

import com.hexagon.common.Config;
import com.hexagon.ui.pages.components.Sidebar;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/** The public "shared asset" viewer page. */
public class SharedAssetPage {

    /** Values of the {@code measurementUnit} URL parameter. */
    public static final String METRIC = "METRIC";
    public static final String IMPERIAL_FEET = "IMPERIAL_INTERNATIONAL_FEET";

    private static final String PREVIEW_TYPES = "POINT_CLOUD";

    private final Page page;
    private final Sidebar sidebar;

    public SharedAssetPage(Page page) {
        this.page = page;
        this.sidebar = new Sidebar(page);
    }

    /**
     * Opens the shared asset in the given unit system ({@link #METRIC} or {@link #IMPERIAL_FEET})
     * and waits until the viewer UI is ready.
     */
    @Step("Open the shared asset {assetId} in {measurementUnit}")
    public SharedAssetPage open(String assetId, String sharingCode, String measurementUnit) {
        page.navigate(url(assetId, sharingCode, measurementUnit));
        sidebar.waitUntilVisible();
        return this;
    }

    public Sidebar sidebar() {
        return sidebar;
    }

    static String url(String assetId, String sharingCode, String measurementUnit) {
        return Config.baseUrl()
                + "/shared-asset/" + assetId
                + "?code=" + sharingCode
                + "&measurementUnit=" + measurementUnit
                + "&previewTypes=" + PREVIEW_TYPES;
    }
}
