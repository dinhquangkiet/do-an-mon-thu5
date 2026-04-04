package com.example.travelling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.travelling.database.entity.User;
import com.example.travelling.utils.BookingPaymentPolicy;

import org.junit.Test;

public class BookingPaymentPolicyTest {

    @Test
    public void regularUser_requiresDepositAtThirtyPercent() {
        User user = new User();
        user.setVip(false);

        assertTrue(BookingPaymentPolicy.requiresDeposit(user));
        assertEquals(300_000d, BookingPaymentPolicy.calculateDeposit(1_000_000d, user), 0.001d);
    }

    @Test
    public void vipUser_doesNotRequireDeposit() {
        User user = new User();
        user.setVip(true);

        assertFalse(BookingPaymentPolicy.requiresDeposit(user));
        assertEquals(0d, BookingPaymentPolicy.calculateDeposit(1_000_000d, user), 0.001d);
    }

    @Test
    public void nullUser_defaultsToDepositRequired() {
        assertTrue(BookingPaymentPolicy.requiresDeposit(null));
        assertEquals(150_000d, BookingPaymentPolicy.calculateDeposit(500_000d, null), 0.001d);
    }
}
