package com.example.travelling.utils;

import com.example.travelling.BuildConfig;

/**
 * Simple SMTP configuration holder.
 * Update these values with real credentials before shipping.
 */
public final class EmailConfig {
    public static final String SMTP_HOST = nonEmpty(BuildConfig.SMTP_HOST, "smtp.gmail.com");
    public static final String SMTP_PORT = nonEmpty(BuildConfig.SMTP_PORT, "587");
    public static final String SENDER_EMAIL = BuildConfig.SENDER_EMAIL;
    public static final String SENDER_PASSWORD = BuildConfig.SENDER_PASSWORD;
    public static final String SENDER_NAME = nonEmpty(BuildConfig.SENDER_NAME, "Travel App");

    private EmailConfig() {}

    public static boolean isConfigured() {
        return !isBlank(SENDER_EMAIL) && !isBlank(SENDER_PASSWORD);
    }

    private static String nonEmpty(String value, String fallback) {
        return isBlank(value) ? fallback : value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
