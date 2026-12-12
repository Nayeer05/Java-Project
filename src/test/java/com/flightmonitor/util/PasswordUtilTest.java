package com.flightmonitor.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void hashDoesNotContainThePlainTextPassword() {
        String hash = PasswordUtil.hash("mySecretPassword123");
        assertFalse(hash.contains("mySecretPassword123"));
    }

    @Test
    void verifyAcceptsTheCorrectPassword() {
        String hash = PasswordUtil.hash("correctHorseBattery");
        assertTrue(PasswordUtil.verify("correctHorseBattery", hash));
    }

    @Test
    void verifyRejectsAnIncorrectPassword() {
        String hash = PasswordUtil.hash("correctHorseBattery");
        assertFalse(PasswordUtil.verify("wrongPassword", hash));
    }

    @Test
    void sameSamePasswordProducesDifferentHashesBecauseOfRandomSalt() {
        String hash1 = PasswordUtil.hash("samePassword");
        String hash2 = PasswordUtil.hash("samePassword");
        assertNotEquals(hash1, hash2);
    }
}
