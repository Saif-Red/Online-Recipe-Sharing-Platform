package com.recipehub.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashPasswordCreatesVerifiablePbkdf2Hash() {
        String password = "RecipeHub-Test#2026";

        String storedHash = PasswordUtil.hashPassword(password);

        String[] parts = storedHash.split("\\$", -1);
        assertEquals(4, parts.length);
        assertEquals("pbkdf2-sha256", parts[0]);
        assertEquals(String.valueOf(PasswordUtil.CURRENT_ITERATIONS), parts[1]);
        assertTrue(PasswordUtil.verifyPassword(password, storedHash));
        assertFalse(PasswordUtil.verifyPassword("wrong-password", storedHash));
        assertFalse(PasswordUtil.needsRehash(storedHash));
    }

    @Test
    void identicalPasswordsReceiveDifferentSalts() {
        String firstHash = PasswordUtil.hashPassword("SamePassword#1");
        String secondHash = PasswordUtil.hashPassword("SamePassword#1");

        String firstSalt = firstHash.split("\\$", -1)[2];
        String secondSalt = secondHash.split("\\$", -1)[2];

        assertNotEquals(firstSalt, secondSalt);
        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void legacySha256HashCanBeVerifiedAndNeedsUpgrade() {
        String password = "legacy-demo-password";
        String legacyHash = PasswordUtil.sha256(password);

        assertTrue(PasswordUtil.verifyPassword(password, legacyHash));
        assertFalse(PasswordUtil.verifyPassword("incorrect", legacyHash));
        assertTrue(PasswordUtil.needsRehash(legacyHash));
    }

    @Test
    void malformedHashesAreRejected() {
        assertFalse(PasswordUtil.verifyPassword("password", "not-a-valid-hash"));
        assertFalse(PasswordUtil.verifyPassword("password", "pbkdf2-sha256$abc$%%%$%%%"));
        assertFalse(PasswordUtil.verifyPassword(null, "a".repeat(64)));
        assertFalse(PasswordUtil.verifyPassword("password", null));
    }

    @Test
    void emptyPasswordCannotBeHashed() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordUtil.hashPassword(""));
        assertThrows(IllegalArgumentException.class,
                () -> PasswordUtil.hashPassword(null));
    }
}
