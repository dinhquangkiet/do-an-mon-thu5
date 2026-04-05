package com.example.travelling;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.utils.Panorama360Catalog;

import org.junit.Test;

public class Panorama360CatalogTest {

    @Test
    public void samplePanoramaUrls_useTourPages() {
        assertTrue(Panorama360Catalog.getSamplePanoramaUrl(0).contains("360cities.net"));
        assertTrue(Panorama360Catalog.getSamplePanoramaUrl(1).contains("360cities.net"));
        assertTrue(Panorama360Catalog.getSamplePanoramaUrl(2).contains("360cities.net"));
        assertTrue(Panorama360Catalog.getSamplePanoramaUrl(3).contains("360cities.net"));
        assertTrue(Panorama360Catalog.getSamplePanoramaUrl(4).contains("360cities.net"));
    }

    @Test
    public void detectsPanoramaImages_andTourPages() {
        assertTrue(Panorama360Catalog.isPanoramaImageUrl(Panorama360Catalog.LEGACY_PANORAMA_ALMA));
        assertFalse(Panorama360Catalog.isPanoramaImageUrl(Panorama360Catalog.PANORAMA_HA_LONG_BAY));
    }

    @Test
    public void hasPanorama_requiresNonBlankUrl() {
        TouristPlace place = new TouristPlace();
        assertFalse(Panorama360Catalog.hasPanorama(place));

        place.setPanorama360Url(Panorama360Catalog.PANORAMA_DA_LAT);
        assertTrue(Panorama360Catalog.hasPanorama(place));
    }
}
