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
        long currentPosition = 0L;
        long distanceCovered = 0L;
        final var distribution = program.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        final int stepCount = program.length();
        for (int i = 0; i < stepCount; i++) {
            final var next = getFurtherestPosition(distribution, currentPosition);
            distanceCovered += getDistance(currentPosition, next);
            currentPosition = next;
        }
        return distanceCovered;
    }

    private static long getFurtherestPosition(Map<Character, Long> dist, long currentPosition) {
        var maxDis = 0L;
        char nextLabel = 'X';
        long nextPos = 0L;
        for (char label : dist.keySet()) {
            final var pos = POSITIONS.get(label);
            final var dis = getDistance(currentPosition, pos);
            if (dis > maxDis) {
                maxDis = dis;
                nextLabel = label;
                nextPos = pos;
            }
        }

        final var count = dist.get(nextLabel);
        if (count == 1) {
            dist.remove(nextLabel);
        } else {
            dist.put(nextLabel, count - 1);
        }

        return nextPos;
    }

    private static long getDistance(long currentPosition, long next) {
        var dist = next - currentPosition;
        if (dist <= 0) {
            dist += 6;
        }
        return dist;
    }
}
