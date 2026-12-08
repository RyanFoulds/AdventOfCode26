package xyz.foulds.aoc.year26.day08;

import java.util.List;

public class Password {
    private final String seed;
    private final int start;
    private final long bigStart;
    private final int len;

    public Password(List<String> lines) {
        if (lines.size() != 3) throw new IllegalArgumentException();
        this.seed = lines.get(0).split(": ")[1];
        this.start = Integer.parseInt(lines.get(1).split(": ")[1]) - 1;
        this.len = Integer.parseInt(lines.get(2).split(": ")[1]);
        this.bigStart = 100_000_000_000_000L + start;
    }

    public String calculate(boolean big) {
        final var sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(calculateChar((big ? bigStart : start) + i));
        }
        return sb.toString();
    }

    private char calculateChar(long n) {
        final long overrun = n - seed.length();
        if (overrun < 0) {
            return seed.charAt((int) n);
        }

        final long t = triangleRoot(overrun);
        final long copiedFrom = 2*t + triangle(t) - overrun;
        return calculateChar(copiedFrom);
    }

    // Rounding down.
    private long triangleRoot(long l) {
        return (long) (-1 + Math.sqrt(1+8*l))/2;
    }

    private long triangle(long l) {
        return (l*(l+1))/2;
    }
}
