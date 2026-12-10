package xyz.foulds.aoc.year26.day10;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        return 0L;
    }

    private record Coord(int i, int j) {

    }
}
