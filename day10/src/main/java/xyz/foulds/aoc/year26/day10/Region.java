package xyz.foulds.aoc.year26.day10;

import java.util.*;
import java.util.function.ToLongFunction;

public class Region {
    private final char[][] grid;
    private final long[][] minDistances;
    private final List<Coord> robotStarts;
    private final Set<Coord> shelters;

    public Region(List<String> lines) {
        this.grid = new char[lines.size()][lines.getFirst().length()];
        this.minDistances = new long[lines.size()][lines.getFirst().length()];
        final var b = new ArrayList<Coord>();
        final var s = new HashSet<Coord>();
        for (int i = 0; i < lines.size(); i++) {
            final var line = lines.get(i);
            for (int j = 0; j < line.length(); j++) {
                final char c = line.charAt(j);
                grid[i][j] = c;
                minDistances[i][j] = Long.MAX_VALUE;
                if (c == '@') {
                    b.add(new Coord(i, j));
                } else if (c == 'S') {
                    s.add(new Coord(i, j));
                }
            }
        }
        this.robotStarts = List.copyOf(b);
        this.shelters = Set.copyOf(s);
        shelters.forEach(this::floodFill);
    }

    public long getSum() {
        return robotStarts.stream()
                .mapToLong(c -> minDistances[c.i][c.j])
                .sum();
    }

    public long getBroadcastSum() {
        final Set<List<Coord>> visited = new HashSet<>(robotStarts.size());
        final PriorityQueue<SharedPath> queue = new PriorityQueue<>();
        visited.add(robotStarts);
        queue.offer(new SharedPath(robotStarts, 0, c -> grid[c.i][c.j], c -> minDistances[c.i][c.j]));

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            if (shelters.containsAll(current.robots)) {
                return current.steps;
            }

            Arrays.stream(Direction.values())
                    .map(current::move)
                    .filter(sp -> visited.add(sp.robots))
                    .forEach(queue::offer);
        }
        return Long.MAX_VALUE;
    }

    private void floodFill(final Coord start) {
        final Set<Coord> visited = new HashSet<>();
        final Queue<Path> queue = new ArrayDeque<>();
        visited.add(start);
        queue.offer(new Path(start, 0L));

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            minDistances[current.c.i][current.c.j] = current.steps;
            Arrays.stream(Direction.values())
                    .map(d -> current.c.move(d, c -> grid[c.i][c.j]))
                    .filter(visited::add)
                    .map(n -> new Path(n, current.steps + 1L))
                    .forEach(queue::offer);
        }
    }

    private record Path(Coord c, long steps) {}

    private record SharedPath(List<Coord> robots, long steps, ToCharFunction<Coord> getter, ToLongFunction<Coord> distGetter) implements Comparable<SharedPath> {
        private SharedPath move(Direction d) {
            return new SharedPath(robots.stream()
                    .map(c -> c.move(d, getter))
                    .toList(),
                    steps + 1,
                    getter, distGetter);
        }

        private long heuristic() {
            return robots.stream().mapToLong(distGetter).max().orElse(Long.MAX_VALUE);
        }

        @Override
        public int compareTo(SharedPath other) {
            final long minRemaining = heuristic();
            final long otherMinRemaining = other.heuristic();
            final long bestPossible = minRemaining + steps;
            final long otherBest = otherMinRemaining + other.steps;

            if (bestPossible < otherBest) {
                return -1;
            } else if (bestPossible > otherBest) {
                return 1;
            } else return Long.compare(steps, other.steps);
        }
    }

    private record Coord(int i, int j) {
        private Coord add(Coord other) {
            return new Coord(i + other.i, j + other.j);
        }
        private Coord move(Direction d, ToCharFunction<Coord> getter) {
            final Coord next = add(d.vector());
            return (getter.applyAsChar(next) == '#') ? this : next;
        }
    }
    private enum Direction {
        N(new Coord(-1, 0)),
        E(new Coord(0, 1)),
        S(new Coord(1, 0)),
        W(new Coord(0, -1));
        private final Coord vector;
        Direction(Coord v) {
            this.vector = v;
        }
        Coord vector() {
            return vector;
        }
    }
}
