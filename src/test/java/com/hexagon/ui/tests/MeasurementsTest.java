package com.hexagon.ui.tests;

import com.hexagon.ui.pages.SharedAssetPage;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.hexagon.data.SharedAssetData.*;
import static org.assertj.core.api.Assertions.assertThat;

/** The shared asset opened in each unit system shows both measurements with values in that unit system. */
@Feature("Measurements")
public class MeasurementsTest extends UiTestBase {

    @DataProvider(name = MEASUREMENTS)
    public static Object[][] measurements() {
        return new Object[][] {
                {sharedAssetMap(), SharedAssetPage.METRIC, List.of(
                        measurement("measurement1", "8.7098 m", "Distance"),
                        measurement("measurement2", "8.2928 m", "Distance"))},
                {sharedAssetMap(), SharedAssetPage.IMPERIAL_FEET, List.of(
                        measurement("measurement1", "28.5756'", "Distance"),
                        measurement("measurement2", "27.2073'", "Distance"))}
        };
    }

    @Test(dataProvider = MEASUREMENTS,
            description = "Measurements panel shows both measurements in the requested unit system")
    public void measurementsAreShownInRequestedUnits(Map<String, String> sharedAsset, String measurementUnit,
                                                     List<Map<String, String>> expectedMeasurements) {
        List<Map<String, String>> measurements = new SharedAssetPage(page)
                .open(sharedAsset.get(ID), sharedAsset.get(SHARING_CODE), measurementUnit)
                .sidebar()
                .openMeasurements()
                .getMeasurements();

        assertThat(measurements)
                .as("Measurements in the sidebar (%s): name, value and type, in display order", measurementUnit)
                .containsExactlyElementsOf(expectedMeasurements);
    }
}
