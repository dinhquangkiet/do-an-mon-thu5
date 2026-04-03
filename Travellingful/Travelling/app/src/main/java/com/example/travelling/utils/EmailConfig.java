package com.example.travelling.utils;

/**
 * Simple SMTP configuration holder.
 * Update these values with real credentials before shipping.
 */
public final class EmailConfig {
    public static final String SMTP_HOST = "smtp.gmail.com";
    public static final String SMTP_PORT = "587";
    public static final String SENDER_EMAIL = "leejunnn1@gmail.com";
    public static final String SENDER_PASSWORD = "czsisrfpbkyrbsdw";
    public static final String SENDER_NAME = "Travel App";

    private EmailConfig() {}

    public static boolean isConfigured() {
        return !SENDER_EMAIL.startsWith("your_")
                && !SENDER_PASSWORD.startsWith("your_")
                && !SENDER_EMAIL.isEmpty()
                && !SENDER_PASSWORD.isEmpty();
    }
}
