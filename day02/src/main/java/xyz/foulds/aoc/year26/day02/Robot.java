package xyz.foulds.aoc.year26.day02;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Robot {
    private static final Map<Character, Long> POSITIONS = Map.of('r', 0L, 'o', 1L, 'y', 2L, 'g', 3L, 'b', 4L, 'v', 5L);

    public static long move(final String program) {
        long currentPosition = 0L;
        long distanceCovered = 0L;

        for (char c : program.toCharArray()) {
            var next = POSITIONS.get(c);
            distanceCovered += getDistance(currentPosition, next);
            currentPosition = next;
        }

        return distanceCovered;
    }

    public static long maxRearrangable(final String program) {
        long pos = 0L;
        long dist = 0L;
        final var distribution = program.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        for (char c : new char[]{'r', 'v', 'b', 'g', 'y', 'o'}) {
            if (distribution.containsKey(c)) {
                dist += 6 * (distribution.get(c) - 1) + getDistance(pos, POSITIONS.get(c));
                pos = POSITIONS.get(c);
            }
        }
        return dist;
    }

    private static long getDistance(long currentPosition, long next) {
        var dist = next - currentPosition;
        if (dist <= 0) {
            dist += 6;
        }
        return dist;
    }
}
