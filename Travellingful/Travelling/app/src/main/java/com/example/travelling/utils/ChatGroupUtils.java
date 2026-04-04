package com.example.travelling.utils;

import java.util.Locale;
import java.util.UUID;

public final class ChatGroupUtils {
    private ChatGroupUtils() {}

    public static String generateInviteCode() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase(Locale.US);
    }

    public static String normalizeInviteCode(String inviteCode) {
        if (inviteCode == null) {
            return "";
        }
        return inviteCode
                .trim()
                .replace("-", "")
                .replaceAll("\\s+", "")
                .toUpperCase(Locale.US);
    }

    public static boolean isValidInviteCode(String inviteCode) {
        return normalizeInviteCode(inviteCode).matches("^[A-Z0-9]{8}$");
    }
}
