package com.codehck.BooksWave.Utils;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.InvalidKeyException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

public class PasswordHasher {

    // Hashes a password using PBKDF2 with a given nonce (salt)
    public static String hashPassword(String password, String nonce) {
        int iterations = 1000; // Low iteration count for light computation
        int keyLength = 160;   // For SHA-1

        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), nonce.getBytes(), iterations, keyLength);
            byte[] keyBytes = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(keyBytes);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    // Generates a secure random nonce (salt)
    public static String generateNonce(int byteLength) {
        byte[] nonce = new byte[byteLength];
        new SecureRandom().nextBytes(nonce);
        return Base64.getEncoder().encodeToString(nonce);
    }

    // Overloaded convenience method
    public static String generateNonce() {
        return generateNonce(16); // Default to 16 bytes
    }
}
