package com.diamon.curso;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.diamon.curso.utils.IntelHexParser;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.junit.Test;

public class IntelHexParserTest {

    /** Builds one Intel HEX record with a correct checksum. */
    private static String record(int address, int type, int... data) {
        int sum = data.length + ((address >> 8) & 0xFF) + (address & 0xFF) + type;
        StringBuilder sb = new StringBuilder(String.format(Locale.US, ":%02X%04X%02X", data.length, address, type));
        for (int b : data) {
            sb.append(String.format(Locale.US, "%02X", b & 0xFF));
            sum += b & 0xFF;
        }
        sb.append(String.format(Locale.US, "%02X", (-sum) & 0xFF));
        return sb.toString();
    }

    private static byte[] parse(String... lines) {
        return IntelHexParser.parse(String.join("\n", lines).getBytes(StandardCharsets.US_ASCII));
    }

    private static final String EOF = record(0, 1);

    @Test
    public void singleDataRecord() {
        assertArrayEquals(new byte[] {1, 2, 3}, parse(record(0, 0, 1, 2, 3), EOF));
    }

    @Test
    public void knownRecordFromTheSpec() {
        // Classic example line from the Intel HEX documentation.
        byte[] out = parse(":10010000214601360121470136007EFE09D2190140", EOF);
        assertEquals(16, out.length);
        assertEquals(0x21, out[0] & 0xFF);
        assertEquals(0x01, out[15] & 0xFF);
    }

    @Test
    public void gapBetweenRecordsIsZeroFilled() {
        byte[] out = parse(record(0, 0, 0xAA), record(4, 0, 0xBB), EOF);
        assertArrayEquals(new byte[] {(byte) 0xAA, 0, 0, 0, (byte) 0xBB}, out);
    }

    @Test
    public void extendedLinearAddressStartsANewRegion() {
        byte[] out = parse(record(0, 4, 0x00, 0x01), record(0, 0, 7, 8), EOF);
        // First data record after type 04 sets the base, so nothing is padded before it.
        assertArrayEquals(new byte[] {7, 8}, out);
    }

    @Test
    public void crlfAndBlankLinesAreAccepted() {
        String text = record(0, 0, 9) + "\r\n\r\n" + EOF + "\r\n";
        assertArrayEquals(new byte[] {9}, IntelHexParser.parse(text.getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    public void dataAfterEofRecordIsIgnored() {
        assertArrayEquals(new byte[] {1}, parse(record(0, 0, 1), EOF, record(1, 0, 2)));
    }

    @Test
    public void emptyFileGivesNoData() {
        assertEquals(0, IntelHexParser.parse(new byte[0]).length);
    }

    private static void assertRejected(String... lines) {
        try {
            parse(lines);
            fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    @Test
    public void badChecksumIsRejected() {
        String good = record(0, 0, 1, 2, 3);
        String bad = good.substring(0, good.length() - 2) + "00";
        assertRejected(bad, EOF);
    }

    @Test
    public void missingColonIsRejected() {
        assertRejected(record(0, 0, 1).substring(1), EOF);
    }

    @Test
    public void lengthMismatchIsRejected() {
        assertRejected(record(0, 0, 1, 2) + "00", EOF);
    }

    @Test
    public void decreasingAddressIsRejected() {
        assertRejected(record(8, 0, 1), record(0, 0, 2), EOF);
    }
}
