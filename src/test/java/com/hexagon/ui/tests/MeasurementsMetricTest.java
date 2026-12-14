package com.hexagon.ui.tests;

import com.hexagon.common.Groups;
import com.hexagon.data.SharedAssetData;
import com.hexagon.ui.model.Measurement;
import com.hexagon.ui.model.MeasurementUnit;
import com.hexagon.ui.pages.SharedAssetPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.hexagon.data.SharedAssetData.ID;
import static com.hexagon.data.SharedAssetData.SHARED_ASSET;
import static com.hexagon.data.SharedAssetData.SHARING_CODE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/** UI test 1: the shared asset opened in metric units shows two distance measurements in metres. */
@Feature("Measurements")
public class MeasurementsMetricTest extends UiTestBase {

    @Test(groups = Groups.UI, dataProvider = SHARED_ASSET, dataProviderClass = SharedAssetData.class,
            description = "Measurements panel shows both measurements with metric distances")
    public void measurementsAreShownInMetricUnits(Map<String, String> sharedAsset) {
        List<Measurement> measurements = new SharedAssetPage(page)
                .open(sharedAsset.get(ID), sharedAsset.get(SHARING_CODE), MeasurementUnit.METRIC)
                .sidebar()
                .openMeasurements()
                .getMeasurements();

        assertThat(measurements)
                .as("Measurements in the sidebar (metric)")
                .hasSize(2)
                .extracting(Measurement::name, Measurement::value, Measurement::type)
                .containsExactly(
                        tuple("measurement1", "8.7098 m", "Distance"),
                        tuple("measurement2", "8.2928 m", "Distance"));
    }
}
