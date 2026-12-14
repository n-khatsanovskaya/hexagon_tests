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

/** UI test 2: the shared asset opened in imperial units shows the measurement values in feet. */
@Feature("Measurements")
public class MeasurementsImperialTest extends UiTestBase {

    /** A number followed by the foot sign, e.g. {@code 28.5756'}. */
    private static final String FEET_FORMAT = "^\\d+(\\.\\d+)?'$";

    @Test(groups = Groups.UI, dataProvider = SHARED_ASSET, dataProviderClass = SharedAssetData.class,
            description = "Measurements panel shows measurement values in feet")
    public void measurementsAreShownInFeet(Map<String, String> sharedAsset) {
        List<Measurement> measurements = new SharedAssetPage(page)
                .open(sharedAsset.get(ID), sharedAsset.get(SHARING_CODE), MeasurementUnit.IMPERIAL_INTERNATIONAL_FEET)
                .sidebar()
                .openMeasurements()
                .getMeasurements();

        assertThat(measurements)
                .as("Measurements in the sidebar (imperial)")
                .extracting(Measurement::name)
                .containsExactly("measurement1", "measurement2");

        assertThat(measurements)
                .as("Every measurement value is shown in feet")
                .extracting(Measurement::value)
                .allSatisfy(value -> assertThat(value).matches(FEET_FORMAT))
                .containsExactly("28.5756'", "27.2073'");
    }
}
