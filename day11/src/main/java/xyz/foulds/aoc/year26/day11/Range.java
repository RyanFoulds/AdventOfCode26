package xyz.foulds.aoc.year26.day11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.LongUnaryOperator;

public record Range(long min, long max) {
    public Range apply(final LongUnaryOperator func) {
        final long min2 = func.applyAsLong(min);
        final long max2 = func.applyAsLong(max);
        return new Range(Math.min(min2, max2), Math.max(min2, max2));
    }
    public Range leftOf(long test) {
        return min < test ? new Range(min, Math.min(test-1, max)) : null;
    }
    public Range rightOf(long test) {
        return max > test ? new Range(Math.max(min, test+1), max) : null;
    }

    public long size() {
        return 1L + max - min;
    }

    public static List<Range> consolidate(List<Range> inputs) {
        var sorted = new ArrayList<>(inputs);
        sorted.sort(Comparator.comparingLong(Range::min));

        final var retVal = new ArrayList<Range>();

        long currentMin = sorted.getFirst().min();
        long currentMax = sorted.getFirst().max();
        for (final Range next : sorted) {
            if (next.min() <= currentMax + 1) {
                currentMax = Math.max(currentMax, next.max());
            }else {
                retVal.add(new Range(currentMin, currentMax));
                currentMin = next.min();
                currentMax = next.max();
            }
        }
        retVal.add(new Range(currentMin, currentMax));

        return retVal;
    }
}
