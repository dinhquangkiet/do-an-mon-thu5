package com.example.travelling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.travelling.database.entity.Booking;
import com.example.travelling.utils.TicketQrUtils;

import org.junit.Test;

public class TicketQrUtilsTest {

    @Test
    public void buildQrPayload_containsPrefixBookingIdAndTicketCode() {
        Booking booking = new Booking();
        booking.setId(15);
        booking.setTicketCode("TKT-ABC123");

        assertEquals("TRAVELLING_TICKET|15|TKT-ABC123", TicketQrUtils.buildQrPayload(booking));
    }

    @Test
    public void parseFullPayload_returnsBookingIdAndTicketCode() {
        TicketQrUtils.ParsedTicketQr parsed = TicketQrUtils.parsePayload("TRAVELLING_TICKET|22|TKT-HELLO");

        assertNotNull(parsed);
        assertTrue(parsed.isFullPayload());
        assertEquals(22, parsed.getBookingId());
        assertEquals("TKT-HELLO", parsed.getTicketCode());
    }

    @Test
    public void parseTicketCodeOnly_returnsSingleCodeMode() {
        TicketQrUtils.ParsedTicketQr parsed = TicketQrUtils.parsePayload("TKT-ONLYCODE");

        assertNotNull(parsed);
        assertFalse(parsed.isFullPayload());
        assertEquals(-1, parsed.getBookingId());
        assertEquals("TKT-ONLYCODE", parsed.getTicketCode());
    }
}
