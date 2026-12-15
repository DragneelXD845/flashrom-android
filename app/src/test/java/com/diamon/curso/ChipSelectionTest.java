package com.diamon.curso;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.diamon.curso.core.ChipSelection;

import org.junit.Test;

public class ChipSelectionTest {

    @Test
    public void nothingRememberedLeavesArgsAlone() {
        ChipSelection s = new ChipSelection();
        String[] args = {"-p", "ch341a_spi", "-r", "read_dump.bin"};
        assertArrayEquals(args, s.apply(args));
    }

    @Test
    public void rememberedChipIsAppendedToOperations() {
        ChipSelection s = new ChipSelection();
        s.remember("W25Q64JV-.Q");
        for (String op : new String[] {"-r", "-w", "-v", "--erase", "-E"}) {
            String[] out = s.apply(new String[] {"-p", "ch341a_spi", op, "x.bin"});
            assertEquals("-c", out[out.length - 2]);
            assertEquals("W25Q64JV-.Q", out[out.length - 1]);
        }
    }

    @Test
    public void identifyIsNeverGivenARememberedChip() {
        ChipSelection s = new ChipSelection();
        s.remember("W25Q64JV-.Q");
        String[] probe = {"-p", "ch341a_spi"};
        assertFalse(s.wouldApplyTo(probe));
        assertArrayEquals(probe, s.apply(probe));
    }

    @Test
    public void explicitChipWins() {
        ChipSelection s = new ChipSelection();
        s.remember("A");
        String[] args = {"-p", "ch341a_spi", "-r", "f.bin", "-c", "B"};
        assertFalse(s.wouldApplyTo(args));
        assertArrayEquals(args, s.apply(args));
    }

    @Test
    public void clearAndEmptyForget() {
        ChipSelection s = new ChipSelection();
        s.remember("A");
        assertEquals("A", s.get());
        s.clear();
        assertNull(s.get());
        s.remember("");
        assertNull(s.get());
        assertFalse(s.wouldApplyTo(new String[] {"-r", "f"}));
    }

    @Test
    public void inputArrayIsNotModified() {
        ChipSelection s = new ChipSelection();
        s.remember("A");
        String[] args = {"-w", "f"};
        s.apply(args);
        assertEquals(2, args.length);
        assertTrue(s.wouldApplyTo(args));
    }
}
