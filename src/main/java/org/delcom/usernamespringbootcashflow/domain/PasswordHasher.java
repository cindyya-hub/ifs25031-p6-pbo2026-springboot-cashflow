package org.delcom.usernamespringbootcashflow.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Hash password SHA-256 (hex). */
public final class PasswordHasher {

    private PasswordHasher() {
    }

    public static String hash(String raw) {
        return digest(raw, "SHA-256");
    }

    public static boolean verify(String raw, String expectedHash) {
        return raw != null && hash(raw).equals(expectedHash);
    }

    static String digest(String raw, String algorithm) {
        try {
            byte[] bytes = MessageDigest.getInstance(algorithm).digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia: " + algorithm, e);
        }
    }
}
