package com.hexagon.data;

import org.testng.annotations.DataProvider;

import java.util.Map;
import java.util.TreeMap;

/**
 * Test data: shared assets the UI and API tests run against. Add a row to run the tests for another asset.
 * Each row is a map with the keys {@link #ID} and {@link #SHARING_CODE}.
 * Use with {@code @Test(dataProvider = SharedAssetData.SHARED_ASSET, dataProviderClass = SharedAssetData.class)}.
 */
public final class SharedAssetData {

    public static final String SHARED_ASSET = "sharedAsset";

    /** Grouped asset id, used in {@code /shared-asset/<id>} and in the {@code asset} query. */
    public static final String ID = "id";
    /** Sharing code, used as {@code ?code=...} in the link and to get a signature. */
    public static final String SHARING_CODE = "sharingCode";

    private SharedAssetData() {
    }

    @DataProvider(name = SHARED_ASSET)
    public static Object[][] sharedAsset() {
        return new Object[][] {
                // TreeMap: same key order on every run, so the parameter text in Allure stays stable
                {new TreeMap<>(Map.of(
                        ID, "8cfba4a4-ab33-4d24-860e-a00ae42c8154",
                        SHARING_CODE, "28ec6378-8f43-4013-9cd7-c7c0ef6cf9f3"))}
        };
    }
}
