package com.diamon.curso.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Remembers the chip definition the user picked when flashrom reported several
 * matches, so the picker does not appear again on every operation.
 *
 * The remembered chip is only added to read/write/verify/erase runs. Identify runs
 * carry no operation flag and are left alone, so they can detect a different chip.
 */
public final class ChipSelection {

    private static final List<String> OPERATION_FLAGS =
            Arrays.asList("-r", "-w", "-v", "-E", "--erase", "--read", "--write", "--verify");

    private String chip;

    public void remember(String chipName) {
        this.chip = (chipName == null || chipName.isEmpty()) ? null : chipName;
    }

    public void clear() {
        this.chip = null;
    }

    public String get() {
        return chip;
    }

    /** True if {@link #apply} would add the remembered chip to these arguments. */
    public boolean wouldApplyTo(String[] args) {
        if (chip == null) {
            return false;
        }
        boolean isOperation = false;
        for (String arg : args) {
            if ("-c".equals(arg) || "--chip".equals(arg)) {
                return false;
            }
            if (OPERATION_FLAGS.contains(arg)) {
                isOperation = true;
            }
        }
        return isOperation;
    }

    /** Returns the arguments with {@code -c <chip>} appended when it applies. */
    public String[] apply(String[] args) {
        if (!wouldApplyTo(args)) {
            return args;
        }
        List<String> out = new ArrayList<>(Arrays.asList(args));
        out.add("-c");
        out.add(chip);
        return out.toArray(new String[0]);
    }
}
