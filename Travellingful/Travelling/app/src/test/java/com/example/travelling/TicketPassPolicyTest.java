package com.example.travelling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.travelling.database.entity.Booking;
import com.example.travelling.utils.TicketPassPolicy;

import org.junit.Test;

public class TicketPassPolicyTest {

    @Test
    public void confirmedBookingWithinTwoDays_canBePassed() {
        long now = 1_700_000_000_000L;
        Booking booking = createBooking("CONFIRMED", now + (24L * 60L * 60L * 1000L), 1_000_000d, 700_000d);

        assertTrue(TicketPassPolicy.isEligibleForPass(booking, now));
    }

    @Test
    public void confirmedBookingAfterTwoDays_cannotBePassed() {
        long now = 1_700_000_000_000L;
        Booking booking = createBooking("CONFIRMED", now + (3L * 24L * 60L * 60L * 1000L), 1_000_000d, 1_000_000d);

        assertFalse(TicketPassPolicy.isEligibleForPass(booking, now));
    }

    @Test
    public void passPriceUsesOriginalPrice() {
        Booking booking = createBooking("CONFIRMED", System.currentTimeMillis(), 1_000_000d, 700_000d);

        assertEquals(700_000d, TicketPassPolicy.calculatePassPrice(booking), 0.001d);
    }

    private Booking createBooking(String status, long visitDate, double originalPrice, double totalPrice) {
        Booking booking = new Booking();
        booking.setStatus(status);
        booking.setVisitDate(visitDate);
        booking.setOriginalPrice(originalPrice);
        booking.setTotalPrice(totalPrice);
        return booking;
    }
}
