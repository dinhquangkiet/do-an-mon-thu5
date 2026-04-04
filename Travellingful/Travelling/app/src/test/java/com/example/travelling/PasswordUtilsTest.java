package com.example.travelling;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.travelling.utils.PasswordUtils;

import org.junit.Test;

public class PasswordUtilsTest {

    @Test
    public void hashAndVerify_shouldWork() {
        String raw = "abc12345";
        String hashed = PasswordUtils.hashPassword(raw);

        assertTrue(PasswordUtils.isHashed(hashed));
        assertTrue(PasswordUtils.verify(raw, hashed));
        assertFalse(PasswordUtils.verify("wrong-pass", hashed));
    }

    @Test
    public void verify_shouldSupportLegacyPlainText() {
        assertTrue(PasswordUtils.verify("legacy-pass", "legacy-pass"));
        assertFalse(PasswordUtils.verify("legacy-pass", "other"));
    }
}
