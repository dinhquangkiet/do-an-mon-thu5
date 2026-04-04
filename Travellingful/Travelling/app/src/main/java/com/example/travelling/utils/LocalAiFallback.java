package com.example.travelling.utils;

import android.text.TextUtils;

public final class LocalAiFallback {

    private LocalAiFallback() {
    }

    public static String buildOfflinePlan(
            String destination,
            int durationDays,
            String budget,
            String interests,
            int travelers
    ) {
        String normalizedDestination = TextUtils.isEmpty(destination) ? "dia diem ban chon" : destination;
        String normalizedInterests = TextUtils.isEmpty(interests) ? "tham quan, am thuc, trai nghiem van hoa" : interests;
        String normalizedBudget = TextUtils.isEmpty(budget) ? "linh hoat" : budget + " VND";

        StringBuilder builder = new StringBuilder();
        builder.append("Ke hoach nhanh cho ").append(normalizedDestination).append(" (").append(durationDays).append(" ngay)\n");
        builder.append("So nguoi: ").append(Math.max(travelers, 1)).append(" | Ngan sach: ").append(normalizedBudget).append("\n");
        builder.append("So thich uu tien: ").append(normalizedInterests).append("\n\n");

        for (int day = 1; day <= Math.max(durationDays, 1); day++) {
            builder.append("Ngay ").append(day).append(":\n");
            builder.append("- Sang: check-in diem noi bat + chup anh.\n");
            builder.append("- Trua: an mon dac san dia phuong, uu tien quan dong nguoi ban.\n");
            builder.append("- Chieu: tham quan diem thu hai, tranh gio cao diem.\n");
            builder.append("- Toi: di bo khu trung tam, thu am thuc dem.\n");
            builder.append("- Chi phi goi y/ngay: ")
                    .append(estimateDailyBudget(budget, durationDays))
                    .append(" VND\n\n");
        }

        builder.append("Meo toi uu:\n");
        builder.append("1. Dat ve/khach san som de co gia tot.\n");
        builder.append("2. Gom cac diem gan nhau trong cung 1 buoi.\n");
        builder.append("3. De du 10-15% ngan sach cho phat sinh.\n");
        return builder.toString();
    }

    public static String buildOfflineChatReply(String userMessage) {
        String msg = userMessage == null ? "" : userMessage.toLowerCase();
        if (msg.contains("ngan sach") || msg.contains("chi phi")) {
            return "Neu ban toi uu chi phi, hay uu tien di chuyen cong cong, an theo set bua trua, va dat phong truoc 2-3 tuan.";
        }
        if (msg.contains("an") || msg.contains("am thuc")) {
            return "Ban nen thu dac san dia phuong o khung 11h30-13h va 18h-20h, uu tien quan co danh gia >4.3 va dong nguoi ban.";
        }
        if (msg.contains("lich trinh") || msg.contains("ke hoach")) {
            return "Minh goi y cach lap lich trinh: gom diem gan nhau theo buoi, chen 1 diem trong nha de du phong mua, va de 1 buoi linh hoat.";
        }
        return "Minh dang o che do fallback offline. Ban co the hoi ro hon ve diem den, so ngay, ngan sach hoac so thich de minh goi y chi tiet.";
    }

    private static long estimateDailyBudget(String totalBudgetRaw, int durationDays) {
        try {
            long total = Long.parseLong(totalBudgetRaw.replaceAll("[^0-9]", ""));
            int days = Math.max(durationDays, 1);
            if (total <= 0) {
                return 1200000;
            }
            return Math.max(total / days, 400000);
        } catch (Exception ignored) {
            return 1200000;
        }
    }
}
