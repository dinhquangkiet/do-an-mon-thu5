package com.example.travelling.utils;

import android.graphics.Bitmap;

import com.example.travelling.database.entity.Booking;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.io.ByteArrayOutputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class TicketQrUtils {
    public static final String QR_PREFIX = "TRAVELLING_TICKET";

    private TicketQrUtils() {}

    public static String generateTicketCode() {
        return "TKT-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase(Locale.US);
    }

    public static void ensureTicketCode(Booking booking) {
        if (booking == null) {
            return;
        }
        if (booking.getTicketCode() == null || booking.getTicketCode().trim().isEmpty()) {
            booking.setTicketCode(generateTicketCode());
        }
    }

    public static String buildQrPayload(Booking booking) {
        ensureTicketCode(booking);
        return QR_PREFIX + "|" + booking.getId() + "|" + booking.getTicketCode();
    }

    public static Bitmap createQrBitmap(Booking booking, int size) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    buildQrPayload(booking),
                    BarcodeFormat.QR_CODE,
                    size,
                    size,
                    hints
            );

            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            throw new IllegalStateException("Khong tao duoc ma QR: " + e.getMessage(), e);
        }
    }

    public static byte[] createQrPng(Booking booking, int size) {
        Bitmap bitmap = createQrBitmap(booking, size);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
        return outputStream.toByteArray();
    }

    public static ParsedTicketQr parsePayload(String rawInput) {
        if (rawInput == null) {
            return null;
        }

        String normalized = rawInput.trim();
        if (normalized.isEmpty()) {
            return null;
        }

        String[] parts = normalized.split("\\|");
        if (parts.length == 3 && QR_PREFIX.equals(parts[0])) {
            try {
                int bookingId = Integer.parseInt(parts[1]);
                return new ParsedTicketQr(bookingId, parts[2], normalized, true);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return new ParsedTicketQr(-1, normalized, normalized, false);
    }

    public static final class ParsedTicketQr {
        private final int bookingId;
        private final String ticketCode;
        private final String rawValue;
        private final boolean fullPayload;

        public ParsedTicketQr(int bookingId, String ticketCode, String rawValue, boolean fullPayload) {
            this.bookingId = bookingId;
            this.ticketCode = ticketCode;
            this.rawValue = rawValue;
            this.fullPayload = fullPayload;
        }

        public int getBookingId() {
            return bookingId;
        }

        public String getTicketCode() {
            return ticketCode;
        }

        public String getRawValue() {
            return rawValue;
        }

        public boolean isFullPayload() {
            return fullPayload;
        }
    }
}
