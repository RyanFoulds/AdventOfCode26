package xyz.foulds.aoc.year26.day04;

import java.util.stream.IntStream;

public record Barcode(String barcode) {

    public int minInstructions() {
        return IntStream.range(1, barcode.length())
                .filter(this::candidateExists)
                .min()
                .orElse(barcode.length());
    }

    private boolean candidateExists(int len) {
        final char[] chars = new char[len];
        for (int i = 0; i < barcode.length(); i++) {
            final var next = barcode.charAt(i);
            if (barcode.charAt(i) == '?') {
                continue;
            }
            final var existing = chars[i % len];
            if (existing == '\u0000') {
                chars[i % len] = next;
            } else if (next != existing) {
                return false;
            }
        }
        return true;
    }
}
