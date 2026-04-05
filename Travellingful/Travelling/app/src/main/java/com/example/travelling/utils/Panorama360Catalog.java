package com.example.travelling.utils;

import com.example.travelling.database.entity.TouristPlace;

import java.util.Locale;

public final class Panorama360Catalog {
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

    public static String getPanoramaUrl(TouristPlace place) {
        if (place == null) {
            return "";
        }

        if (place.getPanorama360Url() != null && !place.getPanorama360Url().trim().isEmpty()) {
            return place.getPanorama360Url().trim();
        }

        String normalizedName = normalize(place.getName());
        if (normalizedName.contains("ha long")) {
            return PANORAMA_HA_LONG_BAY;
        }
        if (normalizedName.contains("hoi an")) {
            return PANORAMA_HOI_AN;
        }
        if (normalizedName.contains("sapa")) {
            return PANORAMA_SAPA;
        }
        if (normalizedName.contains("phu quoc")) {
            return PANORAMA_PHU_QUOC;
        }
        if (normalizedName.contains("da lat")) {
            return PANORAMA_DA_LAT;
        }

        int fallbackIndex = Math.max(place.getId() - 1, 0);
        return SAMPLE_PANORAMAS[fallbackIndex % SAMPLE_PANORAMAS.length];
    }

    public static boolean hasPanorama(TouristPlace place) {
        return place != null && !getPanoramaUrl(place).isEmpty();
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

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }

        String normalized = value.toLowerCase(Locale.ROOT)
                .replace('đ', 'd');

        normalized = normalized
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y");

        return normalized;
    }
}
