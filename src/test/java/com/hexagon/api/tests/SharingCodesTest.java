package com.hexagon.api.tests;

import com.hexagon.api.model.GroupedAsset;
import com.hexagon.api.model.GroupedAsset.SharingCode;
import com.hexagon.common.Groups;
import com.hexagon.common.JsonResources;
import com.hexagon.data.SharedAssetData;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import tools.jackson.core.type.TypeReference;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static com.hexagon.api.client.ApiResults.requireSuccess;
import static com.hexagon.data.SharedAssetData.ID;
import static com.hexagon.data.SharedAssetData.SHARED_ASSET;
import static com.hexagon.data.SharedAssetData.SHARING_CODE;
import static org.assertj.core.api.Assertions.assertThat;

/** API test 2: the sharing code of the shared asset and its expiry time. */
@Feature("Sharing codes")
public class SharingCodesTest extends ApiTestBase {

    /** Expected sharing codes, in API order. */
    private static final List<SharingCode> EXPECTED =
            JsonResources.read("expected/sharing-codes.json", new TypeReference<>() {
            });

    @Test(groups = Groups.API, dataProvider = SHARED_ASSET, dataProviderClass = SharedAssetData.class,
            description = "The asset has the expected sharing code and expireAt")
    public void sharingCodeHasExpectedIdAndExpiry(Map<String, String> sharedAsset) {
        GroupedAsset asset = requireSuccess(
                signedApi(sharedAsset.get(SHARING_CODE)).getAssetSharingCodes(sharedAsset.get(ID)),
                GroupedAsset.class);

        assertThat(asset.id()).as("Grouped asset id").isEqualTo(sharedAsset.get(ID));

        List<SharingCode> sharingCodes = asset.sharingCodes();
        assertThat(sharingCodes)
                .as("Sharing codes of the asset (id and exact expireAt)")
                .usingRecursiveComparison()
                .isEqualTo(EXPECTED);

        assertThat(sharingCodes)
                .as("The sharing code is the one the tests use to open the shared asset")
                .extracting(SharingCode::sharingCodeId)
                .containsExactly(sharedAsset.get(SHARING_CODE));

        assertThat(sharingCodes.getFirst().expireAt())
                .as("expireAt: the sharing code has expired; extend it or use a new code")
                .isAfter(Instant.now());
    }
}
