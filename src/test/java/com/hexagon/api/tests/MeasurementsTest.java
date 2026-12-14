package com.hexagon.api.tests;

import com.hexagon.api.model.ApiError;
import com.hexagon.api.model.GroupedAsset;
import com.hexagon.common.Groups;
import com.hexagon.common.JsonResources;
import com.hexagon.data.SharedAssetData;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import tools.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;

import static com.hexagon.api.client.ApiResults.requireFailure;
import static com.hexagon.api.client.ApiResults.requireSuccess;
import static com.hexagon.data.SharedAssetData.ID;
import static com.hexagon.data.SharedAssetData.SHARED_ASSET;
import static com.hexagon.data.SharedAssetData.SHARING_CODE;
import static org.assertj.core.api.Assertions.assertThat;

/** API test 1: the measurement annotations of the shared asset (the same ones the UI tests check). */
@Feature("Measurements")
public class MeasurementsTest extends ApiTestBase {

    /** Expected names and points, in API order. */
    private static final List<ExpectedMeasurement> EXPECTED =
            JsonResources.read("expected/measurements.json", new TypeReference<>() {
            });

    /** One entry of {@code expected/measurements.json}. */
    record ExpectedMeasurement(String title, List<Map<String, Double>> points) {
    }

    @Test(groups = Groups.API, dataProvider = SHARED_ASSET, dataProviderClass = SharedAssetData.class,
            description = "Measurements have the expected names and point coordinates")
    public void measurementsHaveExpectedNamesAndPoints(Map<String, String> sharedAsset) {
        GroupedAsset asset = requireSuccess(
                signedApi(sharedAsset.get(SHARING_CODE)).getAnnotationMeasurements(sharedAsset.get(ID)),
                GroupedAsset.class);

        assertThat(asset.id()).as("Grouped asset id").isEqualTo(sharedAsset.get(ID));

        List<ExpectedMeasurement> actual = asset.measurementAnnotations().stream()
                .map(a -> new ExpectedMeasurement(a.title(), a.data().points()))
                .toList();

        assertThat(actual)
                .as("Measurement names")
                .extracting(ExpectedMeasurement::title)
                .containsExactlyElementsOf(EXPECTED.stream().map(ExpectedMeasurement::title).toList());

        // Exact comparison: both sides are parsed from the same decimal text, so the doubles are identical.
        // The recursive comparison names the field that differs, e.g. "[0].points[1].x".
        assertThat(actual)
                .as("X, Y, Z of the measurement points")
                .usingRecursiveComparison()
                .isEqualTo(EXPECTED);
    }

    @Test(groups = Groups.API, dataProvider = SHARED_ASSET, dataProviderClass = SharedAssetData.class,
            description = "Measurements request without a signature is rejected")
    public void measurementsWithoutSignatureAreRejected(Map<String, String> sharedAsset) {
        ApiError error = requireFailure(api.getAnnotationMeasurements(sharedAsset.get(ID)));

        assertThat(error.typename()).as("Error type").isEqualTo("AssetErrorOperationNotAllowedOutput");
        assertThat(error.message()).as("Error message").startsWith("[Error:403]");
    }
}
