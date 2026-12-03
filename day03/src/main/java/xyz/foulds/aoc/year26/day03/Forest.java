package xyz.foulds.aoc.year26.day03;

import java.util.ArrayList;
import java.util.List;

public class Forest {
    // (x, y) to right and down.
    private final char[][] forest;
    private final List<Coord> trees = new ArrayList<>();

    public Forest(final List<String> lines) {
        forest = new char[lines.getFirst().length()][lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            for (int j = 0; j < lines.get(i).length(); j++) {
                forest[j][i] = lines.get(i).charAt(j);
                if (forest[j][i] == '#') {
                    trees.add(new Coord(j, i));
                }
            }
        }
    }

    public long countAlignedSquares() {
        return trees.stream()
                .mapToLong(this::countAlignedSquares)
                .sum();
    }

    public long countAllSquares() {
        return trees.stream()
                .mapToLong(this::countAllSquares)
                .sum();
    }

    private long countAlignedSquares(Coord start) {
        long count = 0L;
        for (int y = start.y + 1; y < forest[0].length; y++) {
            if (forest[start.x][y] == '#') {
                // Now check the other corners
                final int sideLen = y - start.y;
                final int x = start.x + sideLen;
                if (x < forest.length
                    && forest[x][y] == '#'
                    && forest[x][start.y] == '#') {
                    // found one!
                    count += 1;
                }
            }
        }
        return count;
    }

    private long countAllSquares(Coord start) {
        long count = 0L;
        for (int j = 0; j < forest[0].length - start.y; j++) {
            for (int i = 1; i <= start.x; i++) {
                if (start.x + j < forest.length // rightmost point in bounds
                  && start.y + j + i < forest[0].length // bottommost point in bounds
                  && forest[start.x - i][start.y + j] == '#' // left
                  && forest[start.x - i + j][start.y + i + j] == '#' // bottom
                  && forest[start.x + j][start.y + i] == '#') { // right
                    // found one.
                    count += 1L;
                }
            }
        }
        return count;
    }

    private record Coord(int x, int y){};
}
