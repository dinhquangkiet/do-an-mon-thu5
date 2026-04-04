package com.example.travelling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.travelling.utils.ChatGroupUtils;

import org.junit.Test;

public class ChatGroupUtilsTest {

    @Test
    public void generateInviteCode_returnsEightUppercaseCharacters() {
        String inviteCode = ChatGroupUtils.generateInviteCode();

        assertEquals(8, inviteCode.length());
        assertTrue(inviteCode.matches("^[A-Z0-9]{8}$"));
    }

    @Test
    public void normalizeInviteCode_removesSeparatorsAndUppercases() {
        String normalized = ChatGroupUtils.normalizeInviteCode(" ab-cd 12 34 ");

        assertEquals("ABCD1234", normalized);
        assertTrue(ChatGroupUtils.isValidInviteCode(normalized));
    }
}
