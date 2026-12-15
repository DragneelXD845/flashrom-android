package com.diamon.curso.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Incrementally parses flashrom's text output to find which flash chip
 * definitions matched.
 *
 * flashrom prints one {@code Found <vendor> flash chip "NAME" (...)} line per
 * candidate BEFORE it prints {@code Multiple flash chip definitions match ...},
 * so every "Found" line is collected unconditionally. The "Multiple" line also
 * lists the candidates in quotes and is parsed as a fallback.
 *
 * Pure Java, no Android dependencies, so it can be unit tested on the JVM.
 */
public final class ChipOutputParser {

    private final StringBuilder lineCollector = new StringBuilder();
    private final List<String> suggestedChips = new ArrayList<>();
    private boolean multipleChipsFound = false;

    /** Feed a chunk of process output. Chunks may split lines anywhere. */
    public void feed(CharSequence chunk) {
        for (int i = 0; i < chunk.length(); i++) {
            char c = chunk.charAt(i);
            if (c == '\n' || c == '\r') {
                flushLine();
            } else {
                lineCollector.append(c);
            }
        }
    }

    /** Process a trailing line that had no line terminator. Call once at EOF. */
    public void finish() {
        flushLine();
    }

    public boolean isMultipleChipsFound() {
        return multipleChipsFound;
    }

    public List<String> getSuggestedChips() {
        return Collections.unmodifiableList(suggestedChips);
    }

    private void flushLine() {
        if (lineCollector.length() == 0) {
            return;
        }
        String line = lineCollector.toString();
        lineCollector.setLength(0);

        if (line.startsWith("Found ") && line.contains("flash chip")) {
            int startQuote = line.indexOf('"');
            int endQuote = startQuote == -1 ? -1 : line.indexOf('"', startQuote + 1);
            if (startQuote != -1 && endQuote != -1) {
                addChip(line.substring(startQuote + 1, endQuote));
            }
        }

        if (line.contains("Multiple flash chip definitions match")) {
            multipleChipsFound = true;
            int from = line.indexOf(':');
            while (from != -1) {
                int s = line.indexOf('"', from + 1);
                if (s == -1) break;
                int e = line.indexOf('"', s + 1);
                if (e == -1) break;
                addChip(line.substring(s + 1, e));
                from = e;
            }
        }
    }

    private void addChip(String name) {
        if (!name.isEmpty() && !suggestedChips.contains(name)) {
            suggestedChips.add(name);
        }
    }
}
