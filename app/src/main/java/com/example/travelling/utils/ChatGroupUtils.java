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
}
