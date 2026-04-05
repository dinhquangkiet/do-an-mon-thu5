package com.example.travelling.utils;

import com.example.travelling.database.entity.TouristPlace;

import java.util.Locale;

public final class Panorama360Catalog {
    public static final String LEGACY_PANORAMA_ALMA = "https://pannellum.org/images/alma.jpg";
    public static final String LEGACY_PANORAMA_BMA = "https://pannellum.org/images/bma-1.jpg";
    public static final String LEGACY_PANORAMA_BRYCE = "https://pannellum.org/images/bryce.jpg";
    public static final String LEGACY_PANORAMA_CERRO_TOCO_0 = "https://pannellum.org/images/cerro-toco-0.jpg";
    public static final String LEGACY_PANORAMA_CERRO_TOCO_1 = "https://pannellum.org/images/cerro-toco-1.jpg";

    public static final String PANORAMA_HA_LONG_BAY = "https://www.360cities.net/image/ha-long-bay-1";
    public static final String PANORAMA_HOI_AN = "https://www.360cities.net/image/hoi-an-1";
    public static final String PANORAMA_SAPA = "https://www.360cities.net/image/muong-hoa-valley-sapa-vietnam";
    public static final String PANORAMA_PHU_QUOC = "https://www.360cities.net/image/sao-beach-phu-quoc";
    public static final String PANORAMA_DA_LAT = "https://www.360cities.net/image/lang-biang-mountain-da-lat";

    private static final String[] SAMPLE_PANORAMAS = {
            PANORAMA_HA_LONG_BAY,
            PANORAMA_HOI_AN,
            PANORAMA_SAPA,
            PANORAMA_PHU_QUOC,
            PANORAMA_DA_LAT
    };

    private Panorama360Catalog() {}

    public static String getSamplePanoramaUrl(int index) {
        if (index < 0) {
            index = 0;
        }
        return SAMPLE_PANORAMAS[index % SAMPLE_PANORAMAS.length];
    }

    public static String getDefaultPanoramaUrl() {
        return SAMPLE_PANORAMAS[0];
    }

    public static boolean hasPanorama(TouristPlace place) {
        return place != null
                && place.getPanorama360Url() != null
                && !place.getPanorama360Url().trim().isEmpty();
    }

    public static boolean isPanoramaImageUrl(String panoramaUrl) {
        if (panoramaUrl == null || panoramaUrl.trim().isEmpty()) {
            return false;
        }

        String normalizedUrl = panoramaUrl.trim().toLowerCase(Locale.ROOT);
        return normalizedUrl.endsWith(".jpg")
                || normalizedUrl.endsWith(".jpeg")
                || normalizedUrl.endsWith(".png")
                || normalizedUrl.contains("upload.wikimedia.org")
                || normalizedUrl.contains("pannellum.org/images/");
    }
}
