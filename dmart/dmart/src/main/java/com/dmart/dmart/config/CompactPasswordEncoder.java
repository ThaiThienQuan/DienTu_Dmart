package com.dmart.dmart.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CompactPasswordEncoder implements PasswordEncoder {
    private static final int SALT_BYTES = 12;
    private static final int KEY_BITS = 192;
    private static final int ITERATIONS = 310_000;
    private final SecureRandom random = new SecureRandom();

    @Override
    public String encode(CharSequence rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        byte[] derived = derive(rawPassword, salt);
        byte[] encoded = new byte[salt.length + derived.length];
        System.arraycopy(salt, 0, encoded, 0, salt.length);
        System.arraycopy(derived, 0, encoded, salt.length, derived.length);
        return Base64.getEncoder().encodeToString(encoded);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String storedPassword) {
        byte[] stored;
        try {
            stored = Base64.getDecoder().decode(storedPassword);
        } catch (IllegalArgumentException ex) {
            return MessageDigest.isEqual(
                    rawPassword.toString().getBytes(StandardCharsets.UTF_8),
                    storedPassword.getBytes(StandardCharsets.UTF_8));
        }

        if (stored.length != SALT_BYTES + KEY_BITS / 8) {
            return MessageDigest.isEqual(
                    rawPassword.toString().getBytes(StandardCharsets.UTF_8),
                    storedPassword.getBytes(StandardCharsets.UTF_8));
        }

        byte[] salt = new byte[SALT_BYTES];
        byte[] expected = new byte[KEY_BITS / 8];
        System.arraycopy(stored, 0, salt, 0, salt.length);
        System.arraycopy(stored, salt.length, expected, 0, expected.length);
        return MessageDigest.isEqual(derive(rawPassword, salt), expected);
    }

    private byte[] derive(CharSequence password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toString().toCharArray(), salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash password", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
