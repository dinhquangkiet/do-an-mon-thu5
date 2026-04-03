package com.example.travelling.utils;

import com.example.travelling.database.entity.User;

public final class BookingPaymentPolicy {
    public static final double DEPOSIT_RATE = 0.3d;

    private BookingPaymentPolicy() {}

    public static boolean isVip(User user) {
        return user != null && user.isVip();
    }

    public static boolean requiresDeposit(User user) {
        return !isVip(user);
    }

    public static double calculateDeposit(double totalPrice, User user) {
        if (!requiresDeposit(user)) return 0d;
        return totalPrice * DEPOSIT_RATE;
    }
}