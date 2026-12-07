package xyz.foulds.aoc.year26.day06;

import java.util.*;
import java.util.stream.Collectors;

public class LightingSystem {
    private static final Coord V1_2 = new Coord(-18, 29);
    private static final Coord V1 = new Coord(47, 30);
    private final int[][] grid;
    private Coord one = null;
    private Coord two = null;
    private Coord end = null;

    public LightingSystem(final List<String> lines) {
        // Create a mapping with all connections listed for each number.
        final var nodes = new HashMap<Integer, Node>();
        for (String line : lines) {
            final var parts = line.split("-");
            final int id = Integer.parseInt(parts[0]);
            final Set<Integer> links = Arrays.stream(parts[1].split(","))
                    .map(Integer::parseInt)
                    .collect(Collectors.toCollection(HashSet::new));
            nodes.merge(id, new Node(id, links), (v, _) -> v.addAllLinks(links));
            links.forEach(k -> nodes.merge(k, new Node(k, new HashSet<>(Set.of(id))), (v, _) -> v.addLink(id)));
        }
        // Lay them out on a grid, with the base directions chosen arbitrarily.
        final int size = (int) Math.round(Math.sqrt(nodes.size()));
        this.grid = new int[size][size];
        layoutGrid(nodes);
    }

    private void layoutGrid(Map<Integer, Node> nodes) {
        final var tl = nodes.entrySet().stream()
                .filter(e -> e.getValue().connections().size() == 2)
                .findAny()
                .map(Map.Entry::getValue)
                .orElseThrow();

        final List<Node> next = tl.connections().stream().map(nodes::get).toList();
        grid[0][0] = tl.id();
        grid[0][1] = next.get(0).id();
        grid[1][0] = next.get(1).id();

        for (int x = 1; x < grid.length; x++) {
            for (int y = 1; y < grid[x].length; y++) {
                final int notIt = grid[x-1][y-1];
                final Set<Integer> candidates1 = nodes.get(grid[x-1][y]).connections();
                final Set<Integer> candidates2 = nodes.get(grid[x][y-1]).connections();
                final int val = candidates1.stream().filter(candidates2::contains).filter(i -> i != notIt).findAny().orElseThrow();
                grid[x][y] = val;
                if (x == 1 && y < grid[x].length - 1) {
                    grid[0][y+1] = candidates1.stream().filter(i -> i != val && i != notIt).findAny().orElseThrow();
                }
                if (y == 1 && x < grid.length -1) {
                    grid[x+1][0] = candidates2.stream().filter(i -> i != val && i != notIt).findAny().orElseThrow();
                }
                // Save these for later.
                if (val == 1) {
                    one = new Coord(x, y);
                }
                if (val == 2) {
                    two = new Coord(x, y);
                }
                if (val == 2026) {
                    end = new Coord(x, y);
                }
            }
        }
    }

    public int findMiddle() {
        return grid[grid.length / 2][grid[0].length / 2];
    }

    public String find2026Coord() {
        if (end == null) {
            return "2026 is missing, maybe this is your test input?";
        }
        final Coord v1_2026 = end.minus(one);
        final Coord v1_2 = two.minus(one);

        // Identify the matrix that transforms our actual vector for 1->2 into the expected one (V1_2)
        // Only 8 possible transformations to test, so this is prettier than calculating the matrix from scratch.
        final Matrix matrix = EnumSet.allOf(Matrix.class).stream()
                .filter(m -> m.applyTo(v1_2).equals(V1_2))
                .findAny().orElseThrow();

        // Apply the matrix and add the expected offset from V1.
        return matrix.applyTo(v1_2026).add(V1).toString();
    }

    private record Node(int id, Set<Integer> connections) {
        Node addLink(final int link) {
            connections.add(link);
            return this;
        }
        Node addAllLinks(final Set<Integer> links) {
            connections.addAll(links);
            return this;
        }
    }

    private record Coord(int x, int y) {
        private Coord minus(Coord other) {
            return new Coord(x - other.x, y - other.y);
        }
        private Coord add(Coord other) {
            return new Coord(x + other.x, y + other.y);
        }

        @Override
        public String toString() {
            return "%d,%d".formatted(x, y);
        }
    }

    private enum Matrix {
        M1(1, 0, 0, 1),
        M2(-1, 0, 0, 1),
        M3(1, 0, 0, -1),
        M4(-1, 0, 0, -1),
        M5(0, 1, 1, 0),
        M6(0, -1, 1, 0),
        M7(0, 1, -1, 0),
        M8(0, -1, -1, 0);
        private final int a;
        private final int b;
        private final int c;
        private final int d;

        Matrix(int a, int b, int c, int d) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
        }

        private Coord applyTo(final Coord in) {
            return new Coord(a * in.x + c * in.y, b * in.x + d * in.y);
        }
    }
}
