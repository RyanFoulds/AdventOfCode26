package xyz.foulds.aoc.year26.day11;

import java.util.List;
import java.util.Objects;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public class Instruction implements LongUnaryOperator {
    private final LongUnaryOperator delegate;
    private final LongPredicate test;
    private final LongUnaryOperator inverse;
    private final UnaryOperator<Range> invertedTrimmer;
    private final UnaryOperator<Range> passedTrimmer;

    public Instruction(String line) {
        final var parts = line.split(" ");
        if (parts.length == 9) {
            // conditional
            final long d = Long.parseLong(parts[8]);
            final var cond = parts[7].charAt(0);
            this.test = '<' == cond ? l -> l < d : l -> l > d;
            this.invertedTrimmer = '<' == cond ? r -> r.leftOf(d) : r -> r.rightOf(d);
            this.passedTrimmer = '<' == cond ? r -> r.rightOf(d-1) : r -> r.leftOf(d+1);
        } else {
            this.test = null;
            this.invertedTrimmer = null;
            this.passedTrimmer = null;
        }
        if ("acc".equals(parts[2])) {
            final long c = Long.parseLong(parts[4]);
            this.delegate = l -> l + c;
            this.inverse = l -> l - c;
        } else {
            final long c = Long.parseLong(parts[2]);
            this.delegate = l -> c - l;
            this.inverse = delegate;
        }
    }

    @Override
    public long applyAsLong(long operand) {
        if (test == null || test.test(operand)) {
            return delegate.applyAsLong(operand);
        } else {
            return operand;
        }
    }

    public List<Range> invert(Range outputs) {
        if (test == null) {
            return List.of(outputs.apply(inverse));
        }

        final Range inverted = invertedTrimmer.apply(outputs.apply(inverse));
        final Range passed = passedTrimmer.apply(outputs);

        return Stream.of(inverted, passed)
                .filter(Objects::nonNull)
                .toList();
    }
}
