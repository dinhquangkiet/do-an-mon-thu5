package com.example.travelling;

import static org.junit.Assert.assertEquals;

import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.utils.PlacePriorityManager;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PlacePriorityManagerTest {
    @Test
    public void sortPlacesByOrder_movesSavedIdsToTheFrontInSavedSequence() {
        TouristPlace first = buildPlace(1, "Ha Long");
        TouristPlace second = buildPlace(2, "Hoi An");
        TouristPlace third = buildPlace(3, "Da Lat");

        List<TouristPlace> result = PlacePriorityManager.sortPlacesByOrder(
                Arrays.asList(first, second, third),
                Arrays.asList(3, 1)
        );

        assertEquals(3, result.get(0).getId());
        assertEquals(1, result.get(1).getId());
        assertEquals(2, result.get(2).getId());
    }

    private TouristPlace buildPlace(int id, String name) {
        TouristPlace place = new TouristPlace();
        place.setId(id);
        place.setName(name);
        place.setCategory("Thiên nhiên");
        place.setDescription("Mô tả");
        place.setLocation("Việt Nam");
        place.setImageUrl("");
        return place;
    }
}
