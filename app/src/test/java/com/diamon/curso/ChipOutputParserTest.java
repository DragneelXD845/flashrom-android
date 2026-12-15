package com.diamon.curso;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.diamon.curso.core.ChipOutputParser;

import java.util.Arrays;

import org.junit.Test;

public class ChipOutputParserTest {

    private static final String MULTIPLE_OUTPUT =
            "flashrom 1.8.0 on Linux 5.10 (aarch64)\n"
            + "Found Winbond flash chip \"W25Q64BV/W25Q64CV/W25Q64FV\" (8192 kB, SPI) on ch341a_spi.\n"
            + "Found Winbond flash chip \"W25Q64JV-.Q\" (8192 kB, SPI) on ch341a_spi.\n"
            + "Multiple flash chip definitions match the detected chip(s): "
            + "\"W25Q64BV/W25Q64CV/W25Q64FV\", \"W25Q64JV-.Q\"\n"
            + "Please specify which chip definition to use with the -c <chipname> option.\n";

    @Test
    public void collectsFoundLinesBeforeMultipleLine() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed(MULTIPLE_OUTPUT);
        p.finish();

        assertTrue(p.isMultipleChipsFound());
        assertEquals(
                Arrays.asList("W25Q64BV/W25Q64CV/W25Q64FV", "W25Q64JV-.Q"),
                p.getSuggestedChips());
    }

    @Test
    public void handlesOutputSplitAcrossArbitraryChunks() {
        ChipOutputParser p = new ChipOutputParser();
        for (int i = 0; i < MULTIPLE_OUTPUT.length(); i += 7) {
            p.feed(MULTIPLE_OUTPUT.substring(i, Math.min(i + 7, MULTIPLE_OUTPUT.length())));
        }
        p.finish();

        assertTrue(p.isMultipleChipsFound());
        assertEquals(2, p.getSuggestedChips().size());
    }

    @Test
    public void singleChipIsNotAmbiguous() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed("Found Macronix flash chip \"MX25L6406E/MX25L6408E\" (8192 kB, SPI) on ch341a_spi.\n");
        p.finish();

        assertFalse(p.isMultipleChipsFound());
        assertEquals(1, p.getSuggestedChips().size());
    }

    @Test
    public void duplicateNamesAreListedOnce() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed("Found Winbond flash chip \"W25Q32\" (4096 kB, SPI) on dummy.\n");
        p.feed("Multiple flash chip definitions match the detected chip(s): \"W25Q32\", \"W25Q32.W\"\n");
        p.finish();

        assertEquals(Arrays.asList("W25Q32", "W25Q32.W"), p.getSuggestedChips());
    }

    @Test
    public void carriageReturnTerminatesLines() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed("Found Winbond flash chip \"A\" (1 kB, SPI) on dummy.\r"
                + "Found Winbond flash chip \"B\" (1 kB, SPI) on dummy.\r");
        p.finish();

        assertEquals(Arrays.asList("A", "B"), p.getSuggestedChips());
    }

    @Test
    public void trailingLineWithoutNewlineIsFlushedByFinish() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed("Found Winbond flash chip \"LAST\" (1 kB, SPI) on dummy.");
        assertTrue(p.getSuggestedChips().isEmpty());
        p.finish();

        assertEquals(Arrays.asList("LAST"), p.getSuggestedChips());
    }

    @Test
    public void malformedQuotesAreIgnored() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed("Found Winbond flash chip \"unterminated (1 kB, SPI)\n");
        p.feed("Found Winbond flash chip \"\" (1 kB, SPI)\n");
        p.feed("Unrelated \"quoted\" line\n");
        p.finish();

        assertTrue(p.getSuggestedChips().isEmpty());
        assertFalse(p.isMultipleChipsFound());
    }

    @Test
    public void noChipFoundYieldsNothing() {
        ChipOutputParser p = new ChipOutputParser();
        p.feed("No EEPROM/flash device found.\n");
        p.finish();

        assertTrue(p.getSuggestedChips().isEmpty());
        assertFalse(p.isMultipleChipsFound());
    }
}
