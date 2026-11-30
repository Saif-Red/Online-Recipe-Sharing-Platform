package com.recipehub.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Password hashing and verification utilities.
 *
 * New passwords use PBKDF2-HMAC-SHA-256 with a unique random salt.
 * Existing 64-character SHA-256 hashes are supported temporarily so
 * existing demo accounts can be upgraded automatically at login.
 */
public final class PasswordUtil {

    private static final String PBKDF2_PREFIX = "pbkdf2-sha256";
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";

    public static final int CURRENT_ITERATIONS = 600_000;

    private static final int SALT_LENGTH_BYTES = 16;
    private static final int HASH_LENGTH_BYTES = 32;
    private static final int MIN_ACCEPTED_ITERATIONS = 10_000;
    private static final int MAX_ACCEPTED_ITERATIONS = 2_000_000;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private PasswordUtil() {
    }

    /**
     * Creates a salted PBKDF2 password hash.
     * Stored format: algorithm$iterations$base64Salt$base64Hash
     */
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty.");
        }

        byte[] salt = new byte[SALT_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(salt);

        byte[] derivedKey = deriveKey(
                rawPassword,
                salt,
                CURRENT_ITERATIONS,
                HASH_LENGTH_BYTES
        );

        return PBKDF2_PREFIX
                + "$" + CURRENT_ITERATIONS
                + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(derivedKey);
    }

    /**
     * Verifies both new PBKDF2 hashes and legacy SHA-256 hashes.
     */
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || rawPassword.isEmpty() || storedHash == null) {
            return false;
        }

        if (isLegacySha256Hash(storedHash)) {
            byte[] expected = HEX.parseHex(storedHash);
            byte[] actual = HEX.parseHex(sha256(rawPassword));
            return MessageDigest.isEqual(expected, actual);
        }

        String[] parts = storedHash.split("\\$", -1);
        if (parts.length != 4 || !PBKDF2_PREFIX.equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (!isAcceptedParameters(iterations, salt, expectedHash)) {
                return false;
            }

            byte[] actualHash = deriveKey(
                    rawPassword,
                    salt,
                    iterations,
                    expectedHash.length
            );

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (IllegalArgumentException e) {
            // Malformed iteration count or Base64 data must never authenticate.
            return false;
        }
    }

    /**
     * Returns true for a legacy hash or a PBKDF2 hash using weaker parameters.
     */
    public static boolean needsRehash(String storedHash) {
        if (isLegacySha256Hash(storedHash)) {
            return true;
        }
        if (storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split("\\$", -1);
        if (parts.length != 4 || !PBKDF2_PREFIX.equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] hash = Base64.getDecoder().decode(parts[3]);
            return !isAcceptedParameters(iterations, salt, hash)
                    || iterations < CURRENT_ITERATIONS
                    || hash.length != HASH_LENGTH_BYTES;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Legacy SHA-256 helper retained only to verify existing database hashes.
     * Do not use this method to create hashes for new passwords.
     */
    public static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HEX.formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available.", e);
        }
    }

    private static boolean isLegacySha256Hash(String value) {
        return value != null && value.matches("(?i)[0-9a-f]{64}");
    }

    private static boolean isAcceptedParameters(
            int iterations,
            byte[] salt,
            byte[] expectedHash
    ) {
        return iterations >= MIN_ACCEPTED_ITERATIONS
                && iterations <= MAX_ACCEPTED_ITERATIONS
                && salt.length >= SALT_LENGTH_BYTES
                && salt.length <= 64
                && expectedHash.length >= 16
                && expectedHash.length <= 64;
    }

    private static byte[] deriveKey(
            String rawPassword,
            byte[] salt,
            int iterations,
            int keyLengthBytes
    ) {
        char[] passwordChars = rawPassword.toCharArray();
        PBEKeySpec keySpec = new PBEKeySpec(
                passwordChars,
                salt,
                iterations,
                keyLengthBytes * 8
        );

        try {
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            return keyFactory.generateSecret(keySpec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 password hashing is unavailable.", e);
        } finally {
            keySpec.clearPassword();
            java.util.Arrays.fill(passwordChars, '\0');
        }
    }
}
