package com.example.travelling.utils;

import com.example.travelling.models.CustomTourDay;
import com.example.travelling.models.CustomTourStop;

import java.util.List;

public final class CustomTourFormatter {
    private CustomTourFormatter() {
    }

    public static String buildPlanContent(String title, String destination, int travelers, List<CustomTourDay> days) {
        StringBuilder builder = new StringBuilder();
        builder.append("Tour tự thiết kế: ").append(title).append("\n");
        builder.append("Điểm đến: ").append(destination).append("\n");
        builder.append("Số người: ").append(travelers).append("\n\n");

        for (CustomTourDay day : days) {
            builder.append("Ngày ").append(day.getDayNumber()).append(":\n");
            if (day.getStops().isEmpty()) {
                builder.append("- Chưa có hoạt động nào\n");
            } else {
                for (int i = 0; i < day.getStops().size(); i++) {
                    CustomTourStop stop = day.getStops().get(i);
                    builder.append(i + 1).append(". ");
                    if (stop.getTimeLabel() != null && !stop.getTimeLabel().trim().isEmpty()) {
                        builder.append("[").append(stop.getTimeLabel().trim()).append("] ");
                    }
                    builder.append(stop.getTitle()).append("\n");
                    if (stop.getNote() != null && !stop.getNote().trim().isEmpty()) {
                        builder.append("   ").append(stop.getNote().trim()).append("\n");
                    }
                }
            }
            builder.append("\n");
        }

        return builder.toString().trim();
    }

    public static String buildPreviewText(List<CustomTourDay> days) {
        int totalStops = 0;
        for (CustomTourDay day : days) {
            totalStops += day.getStops().size();
        }
        return days.size() + " ngày - " + totalStops + " điểm dừng";
    }
}
