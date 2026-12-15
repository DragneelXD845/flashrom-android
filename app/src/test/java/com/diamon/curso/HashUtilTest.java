package com.diamon.curso;

import static org.junit.Assert.assertEquals;

import com.diamon.curso.utils.HashUtil;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.junit.Test;

public class HashUtilTest {

    @Test
    public void knownVectorAbc() throws Exception {
        long[] size = new long[1];
        String h = HashUtil.sha256(new ByteArrayInputStream("abc".getBytes(StandardCharsets.US_ASCII)), size);
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", h);
        assertEquals(3, size[0]);
    }

    @Test
    public void emptyInput() throws Exception {
        long[] size = {99};
        String h = HashUtil.sha256(new ByteArrayInputStream(new byte[0]), size);
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", h);
        assertEquals(0, size[0]);
    }

    @Test
    public void inputLargerThanTheReadBufferStillMatches() throws Exception {
        byte[] data = new byte[1_000_000];
        Arrays.fill(data, (byte) 'a');
        long[] size = new long[1];
        String h = HashUtil.sha256(new ByteArrayInputStream(data), size);
        assertEquals("cdc76e5c9914fb9281a1c7e284d73e67f1809a48a497200e046d39ccc7112cd0", h);
        assertEquals(1_000_000, size[0]);
    }

    @Test
    public void hexIsLowercaseAndZeroPadded() {
        assertEquals("000fff10", HashUtil.toHex(new byte[] {0x00, 0x0F, (byte) 0xFF, 0x10}));
    }
}
