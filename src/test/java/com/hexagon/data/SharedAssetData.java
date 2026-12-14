package com.hexagon.data;

import org.testng.annotations.DataProvider;

import java.util.Map;
import java.util.TreeMap;

import static com.hexagon.ui.pages.components.MeasurementsBlock.NAME;
import static com.hexagon.ui.pages.components.MeasurementsBlock.TYPE;
import static com.hexagon.ui.pages.components.MeasurementsBlock.VALUE;

/**
 * Test data: the shared asset the UI and API tests run against.
 * The shared asset is a map with the keys {@link #ID} and {@link #SHARING_CODE}.
 * Use with {@code @Test(dataProvider = SharedAssetData.<name>, dataProviderClass = SharedAssetData.class)}.
 * Maps are {@link TreeMap}s: the same key order on every run, so the parameter text in Allure stays stable.
 */
public final class SharedAssetData {

    /** Data provider: the shared asset. */
    public static final String SHARED_ASSET = "sharedAsset";
    /** Data provider: the shared asset, a unit system and the measurements expected in it. */
    public static final String MEASUREMENTS = "measurements";

    /** Key: grouped asset id, used in {@code /shared-asset/<id>} and in the {@code asset} query. */
    public static final String ID = "id";
    /** Key: sharing code, used as {@code ?code=...} in the link and to get a signature. */
    public static final String SHARING_CODE = "sharingCode";

    private static final String ASSET_ID = "8cfba4a4-ab33-4d24-860e-a00ae42c8154";
    private static final String ASSET_SHARING_CODE = "28ec6378-8f43-4013-9cd7-c7c0ef6cf9f3";

    private SharedAssetData() {
    }

    @DataProvider(name = SHARED_ASSET)
    public static Object[][] sharedAsset() {
        return new Object[][] {
                {sharedAssetMap()}
        };
    }

    public static Map<String, String> sharedAssetMap() {
        return new TreeMap<>(Map.of(ID, ASSET_ID, SHARING_CODE, ASSET_SHARING_CODE));
    }

    public static Map<String, String> measurement(String name, String value, String type) {
        return new TreeMap<>(Map.of(NAME, name, VALUE, value, TYPE, type));
    }
}
