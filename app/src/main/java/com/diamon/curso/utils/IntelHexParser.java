package com.diamon.curso.utils;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Converts an Intel HEX file into the flat binary image it describes.
 *
 * Supports data (00), end of file (01), extended segment address (02) and extended
 * linear address (04) records. Gaps between records are filled with zero bytes, and
 * records whose addresses go backwards are rejected. Pure Java so it can be unit tested.
 */
public final class IntelHexParser {

    private IntelHexParser() {
    }

    /** @throws IllegalArgumentException if the file is malformed */
    public static byte[] parse(byte[] source) {
        String content = new String(source, StandardCharsets.US_ASCII);
        String[] lines = content.replace("\r", "").split("\n");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int upperAddress = 0;
        int expectedAddress = -1;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (!line.startsWith(":")) {
                throw new IllegalArgumentException("Invalid Intel HEX line (missing ':'): " + line);
            }
            if (line.length() < 11 || (line.length() % 2) == 0) {
                throw new IllegalArgumentException("Malformed Intel HEX line: " + line);
            }

            int byteCount = hexByte(line, 1);
            int address = hexWord(line, 3);
            int recordType = hexByte(line, 7);
            int expectedLen = 11 + (byteCount * 2);
            if (line.length() != expectedLen) {
                throw new IllegalArgumentException("Inconsistent Intel HEX length: " + line);
            }

            int checksum = 0;
            for (int i = 1; i < line.length(); i += 2) {
                checksum = (checksum + hexByte(line, i)) & 0xFF;
            }
            if (checksum != 0) {
                throw new IllegalArgumentException("Invalid Intel HEX checksum: " + line);
            }

            if (recordType == 0x00) {
                int absolute = upperAddress + address;
                if (expectedAddress < 0) {
                    expectedAddress = absolute;
                }
                if (absolute > expectedAddress) {
                    output.write(new byte[absolute - expectedAddress], 0, absolute - expectedAddress);
                    expectedAddress = absolute;
                }
                if (absolute < expectedAddress) {
                    throw new IllegalArgumentException("Unordered Intel HEX: decreasing address not supported.");
                }
                int dataStart = 9;
                for (int i = 0; i < byteCount; i++) {
                    output.write(hexByte(line, dataStart + (i * 2)));
                }
                expectedAddress += byteCount;
            } else if (recordType == 0x01) {
                break; // EOF
            } else if (recordType == 0x04) {
                if (byteCount != 2) {
                    throw new IllegalArgumentException("Invalid Intel HEX type 04 record: " + line);
                }
                upperAddress = hexWord(line, 9) << 16;
                expectedAddress = -1;
            } else if (recordType == 0x02) {
                if (byteCount != 2) {
                    throw new IllegalArgumentException("Invalid Intel HEX type 02 record: " + line);
                }
                upperAddress = hexWord(line, 9) << 4;
                expectedAddress = -1;
            }
        }
        return output.toByteArray();
    }

    private static int hexByte(String line, int idx) {
        return Integer.parseInt(line.substring(idx, idx + 2), 16);
    }

    private static int hexWord(String line, int idx) {
        return Integer.parseInt(line.substring(idx, idx + 4), 16);
    }
}
