package com.diamon.curso.utils;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Streaming SHA-256, so the size of a ROM dump does not matter. */
public final class HashUtil {

    private HashUtil() {
    }

    /**
     * Reads the stream to the end and returns the lowercase hex SHA-256, the same text
     * {@code sha256sum} prints. The number of bytes read is stored in {@code sizeOut[0]}.
     */
    public static String sha256(InputStream in, long[] sizeOut) throws IOException, NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        long total = 0;
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) != -1) {
            md.update(buf, 0, n);
            total += n;
        }
        if (sizeOut != null && sizeOut.length > 0) {
            sizeOut[0] = total;
        }
        return toHex(md.digest());
    }

    public static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
