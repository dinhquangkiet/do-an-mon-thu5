package com.example.travelling.utils;

import com.example.travelling.database.entity.Booking;

public final class TicketQrEmailHelper {
    private TicketQrEmailHelper() {}

    public static void sendTicketEmail(Booking booking, String placeName, EmailHelper.Callback callback) {
        if (booking == null) {
            if (callback != null) {
                callback.onError("Booking khong hop le.");
            }
            return;
        }

        TicketQrUtils.ensureTicketCode(booking);
        String resolvedPlaceName = (placeName == null || placeName.trim().isEmpty())
                ? "Dia diem #" + booking.getPlaceId()
                : placeName;

        String subject = "Ve QR booking #" + booking.getId();
        String body = "Chao " + booking.getCustomerName() + ",\n\n"
                + "Booking cua ban da duoc xac nhan.\n"
                + "Dia diem: " + resolvedPlaceName + "\n"
                + "Ngay tham quan: " + Utils.formatDate(booking.getVisitDate()) + "\n"
                + "So nguoi: " + booking.getNumberOfPeople() + "\n"
                + "Tong tien: " + Utils.formatPrice(booking.getTotalPrice()) + "\n"
                + "Ma ve: " + booking.getTicketCode() + "\n\n"
                + "Anh QR duoc dinh kem trong email nay. Ban co the dua ma QR hoac ma ve cho nhan vien de xac thuc.\n\n"
                + "Travel App";

        EmailHelper.sendEmailWithAttachment(
                booking.getCustomerEmail(),
                subject,
                body,
                "ve-booking-" + booking.getId() + ".png",
                TicketQrUtils.createQrPng(booking, 512),
                "image/png",
                callback
        );
    }
}
