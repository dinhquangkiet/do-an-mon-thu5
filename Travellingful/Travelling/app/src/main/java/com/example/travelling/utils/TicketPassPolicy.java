package com.example.travelling.utils;

import com.example.travelling.database.entity.Booking;

public final class TicketPassPolicy {
    public static final int PASS_WINDOW_DAYS = 2;
    public static final double PASS_RATE = 0.7d;
    private static final long PASS_WINDOW_MILLIS = PASS_WINDOW_DAYS * 24L * 60L * 60L * 1000L;

    private TicketPassPolicy() {}

    public static boolean isEligibleForPass(Booking booking) {
        return isEligibleForPass(booking, System.currentTimeMillis());
    }

    public static boolean isEligibleForPass(Booking booking, long now) {
        if (booking == null || !"CONFIRMED".equals(booking.getStatus())) {
            return false;
        }

        long timeUntilVisit = booking.getVisitDate() - now;
        return timeUntilVisit > 0 && timeUntilVisit <= PASS_WINDOW_MILLIS;
    }

    public static double getOriginalPrice(Booking booking) {
        if (booking == null) {
            return 0d;
        }
        return booking.getOriginalPrice() > 0 ? booking.getOriginalPrice() : booking.getTotalPrice();
    }

    public static double calculatePassPrice(Booking booking) {
        return getOriginalPrice(booking) * PASS_RATE;
    }
}
