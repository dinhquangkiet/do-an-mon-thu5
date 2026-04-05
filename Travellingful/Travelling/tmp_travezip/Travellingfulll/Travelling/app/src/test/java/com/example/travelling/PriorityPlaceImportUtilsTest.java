package com.example.travelling;

import static org.junit.Assert.assertEquals;

import com.example.travelling.models.CustomTourDay;
import com.example.travelling.models.PriorityPlaceDraftItem;
import com.example.travelling.utils.PriorityPlaceImportUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PriorityPlaceImportUtilsTest {
    @Test
    public void buildDays_preservesPriorityOrderAndGroupsThreeStopsPerDay() {
        List<PriorityPlaceDraftItem> places = Arrays.asList(
                new PriorityPlaceDraftItem(1, "Vịnh Hạ Long", "Quảng Ninh"),
                new PriorityPlaceDraftItem(2, "Hội An", "Quảng Nam"),
                new PriorityPlaceDraftItem(3, "Đà Lạt", "Lâm Đồng"),
                new PriorityPlaceDraftItem(4, "Phú Quốc", "Kiên Giang")
        );

        List<CustomTourDay> result = PriorityPlaceImportUtils.buildDays(places);

        assertEquals(2, result.size());
        assertEquals("Vịnh Hạ Long", result.get(0).getStops().get(0).getTitle());
        assertEquals("Đà Lạt", result.get(0).getStops().get(2).getTitle());
        assertEquals("Phú Quốc", result.get(1).getStops().get(0).getTitle());
    }

    @Test
    public void buildDestinationLabel_returnsMultiDestinationWhenLocationsDiffer() {
        List<PriorityPlaceDraftItem> places = Arrays.asList(
                new PriorityPlaceDraftItem(1, "Vịnh Hạ Long", "Quảng Ninh"),
                new PriorityPlaceDraftItem(2, "Hội An", "Quảng Nam")
        );

        assertEquals("Nhiều điểm đến", PriorityPlaceImportUtils.buildDestinationLabel(places));
    }
}
