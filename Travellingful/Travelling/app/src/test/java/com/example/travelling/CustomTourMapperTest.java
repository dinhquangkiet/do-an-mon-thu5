package com.example.travelling;

import static org.junit.Assert.assertEquals;

import com.example.travelling.database.entity.CustomTour;
import com.example.travelling.database.entity.CustomTourDayEntity;
import com.example.travelling.database.entity.CustomTourStopEntity;
import com.example.travelling.database.model.CustomTourDayWithStops;
import com.example.travelling.database.model.CustomTourWithDays;
import com.example.travelling.models.CustomTourDay;
import com.example.travelling.utils.CustomTourMapper;

import org.junit.Test;

import java.util.Arrays;

public class CustomTourMapperTest {
    @Test
    public void toUiDays_sortsDaysAndStopsByStoredOrder() {
        CustomTourWithDays source = new CustomTourWithDays();
        source.customTour = new CustomTour();

        CustomTourDayWithStops secondDay = new CustomTourDayWithStops();
        secondDay.day = new CustomTourDayEntity();
        secondDay.day.setDayNumber(2);
        CustomTourStopEntity secondDayStop = new CustomTourStopEntity();
        secondDayStop.setStopOrder(2);
        secondDayStop.setTitle("An toi");
        CustomTourStopEntity firstDayStopLate = new CustomTourStopEntity();
        firstDayStopLate.setStopOrder(2);
        firstDayStopLate.setTitle("Check in khach san");
        CustomTourStopEntity firstDayStopEarly = new CustomTourStopEntity();
        firstDayStopEarly.setStopOrder(1);
        firstDayStopEarly.setTitle("Den san bay");
        secondDay.stops = Arrays.asList(secondDayStop);

        CustomTourDayWithStops firstDay = new CustomTourDayWithStops();
        firstDay.day = new CustomTourDayEntity();
        firstDay.day.setDayNumber(1);
        firstDay.stops = Arrays.asList(firstDayStopLate, firstDayStopEarly);

        source.days = Arrays.asList(secondDay, firstDay);

        java.util.List<CustomTourDay> result = CustomTourMapper.toUiDays(source);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getDayNumber());
        assertEquals("Den san bay", result.get(0).getStops().get(0).getTitle());
        assertEquals("Check in khach san", result.get(0).getStops().get(1).getTitle());
        assertEquals(2, result.get(1).getDayNumber());
        assertEquals("An toi", result.get(1).getStops().get(0).getTitle());
    }
}
