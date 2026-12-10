package xyz.foulds.aoc.year26.day10;

import java.util.*;
import java.util.function.Predicate;

public class Region {
    private final char[][] grid;
    private final List<Coord> robotStarts;
    private final Set<Coord> shelters;

    public Region(List<String> lines) {
        this.grid = new char[lines.size()][lines.getFirst().length()];
        final var b = new ArrayList<Coord>();
        final var s = new HashSet<Coord>();
        for (int i = 0; i < lines.size(); i++) {
            final var line = lines.get(i);
            for (int j = 0; j < line.length(); j++) {
                final char c = line.charAt(j);
                grid[i][j] = c;
                if (c == '@') {
                    b.add(new Coord(i, j));
                } else if (c == 'S') {
                    s.add(new Coord(i, j));
                }
            }
        }
        this.robotStarts = List.copyOf(b);
        this.shelters = Set.copyOf(s);
    }

    public long getSum() {
        return robotStarts.stream()
                .mapToLong(this::findShelter)
                .sum();
    }

    private long findShelter(final Coord start) {
        final Set<Coord> visited = new HashSet<>();
        final Queue<Path> queue = new ArrayDeque<>();
        visited.add(start);
        queue.offer(new Path(start, 0L));

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            if (shelters.contains(current.c)) {
                return current.steps;
            }
            current.c.next().stream()
                    .filter(n -> grid[n.i][n.j] != '#')
                    .filter(visited::add)
                    .map(n -> new Path(n, current.steps + 1L))
                    .forEach(queue::offer);
        }

        return 0L;
    }

    private record Path(Coord c, long steps) { }

    private record Coord(int i, int j) {
        private List<Coord> next() {
            return List.of(new Coord(i-1, j), new Coord(i+1, j), new Coord(i, j-1), new Coord(i, j+1));
        }
    }
}
