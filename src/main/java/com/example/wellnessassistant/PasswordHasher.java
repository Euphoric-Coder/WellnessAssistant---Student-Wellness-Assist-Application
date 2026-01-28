package com.example.wellnessassistant;


import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 PasswordHasher is responsible for secure handling of user credentials
 */
public class PasswordHasher {


    // Cryptographically generates random salt
    private static final SecureRandom random = new SecureRandom();

    // No. of iterations
    private static final int ITER = 120_000;

    // Length of key
    private static final int KEY_LEN = 256;

    // Record to save hash and salt together
    public record HashResult(String saltBase64, String hashBase64) {}

    // Function to hash a plain text password with random salt
    public static HashResult hashPassword(String password) {
        try {
            // Randomly Generates a salt
            byte[] salt = new byte[16];
            random.nextBytes(salt);

            // Generates a secure hash with the help of PBKDF2
            byte[] hash = pbkdf2(password.toCharArray(), salt);
            return new HashResult(
                    Base64.getEncoder().encodeToString(salt),
                    Base64.getEncoder().encodeToString(hash)
            );
        } catch (Exception e) {
            // even after failing system never stores plaintext
            return new HashResult("", "");
        }
    }

    // Function to verify a password by hashing it and comparing it with stored hash password
    public static boolean verifyPassword(String password, String saltBase64, String expectedHashBase64) {
        try {
            // Decodes stored salt
            byte[] salt = Base64.getDecoder().decode(saltBase64);

            // Decodes stored password hash
            byte[] expected = Base64.getDecoder().decode(expectedHashBase64);

            // Again calculate hash using provided password and stored salt
            byte[] actual = pbkdf2(password.toCharArray(), salt);
            return constantTimeEquals(actual, expected);
        } catch (Exception e) {
            return false;
        }
    }

    // Function to apply PBKDF2 hashing
    private static byte[] pbkdf2(char[] pass, byte[] salt) throws Exception {
        // Creates PBKDF2 with requirements
        PBEKeySpec spec = new PBEKeySpec(pass, salt, ITER, KEY_LEN);

        // Fetch PBKDF2 using SHA-256
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return skf.generateSecret(spec).getEncoded();
    }

    // Function to compare 2 byte array in constant time to
    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        int r = 0;
        for (int i = 0; i < a.length; i++) r |= (a[i] ^ b[i]);
        return r == 0;
    }

    // Function to Hash a string using SHA-256
    public static String sha256Base64(String input) {
        try {
            // Creates SHA-256 message digest
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // Calculates hash of given input
            byte[] out = md.digest(input.getBytes(StandardCharsets.UTF_8));

            // Encodes hash as Base64
            return Base64.getEncoder().encodeToString(out);

        } catch (Exception e) {
            return "";
        }
    }
}
