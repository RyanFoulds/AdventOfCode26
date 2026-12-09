package xyz.foulds.aoc.year26.day09;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MainBoard {
    private static final Set<Character> CONNECTS_FROM_BELOW = Set.of('|', 'F', '7');
    private static final Set<Character> CONNECTS_FROM_ABOVE = Set.of('|', 'L', 'J');
    private static final Set<Character> CONNECTS_FROM_RIGHT = Set.of('-', 'F', 'L');
    private static final Set<Character> CONNECTS_FROM_LEFT = Set.of('-', 'J', '7');
    private static final Set<Character> BLOCKS_BELOW = Set.of('-', 'L', 'J', '#');
    private static final Set<Character> BLOCKS_ABOVE = Set.of('-', 'F', '7', '#');
    private static final Set<Character> BLOCKS_LEFT = Set.of('|', 'F', 'L', '#');
    private static final Set<Character> BLOCKS_RIGHT = Set.of('|', '7', 'J', '#');
    private static final Map<Character, Long> TIMES = Map.of('|', 2L, '-', 3L, 'F', 5L, '7', 7L, 'L', 11L, 'J', 13L);

    private final char[][] board;
    private final Set<?>[][] candidates;
    private final int pathLength;

    public MainBoard(List<String> lines) {
        this.board = new char[lines.size()][lines.getFirst().length()];
        this.candidates = new Set<?>[lines.size()][lines.getFirst().length()];
        int blockCount = 0;
        for (int i = 0; i < lines.size(); i++) {
            for (int j = 0; j < lines.get(i).length(); j++) {
                board[i][j] = lines.get(i).charAt(j);
                if (board[i][j] == '.') {
                    candidates[i][j] = new HashSet<>(Set.of('|', '-', 'F', 'L', '7', 'J'));
                } else {
                    candidates[i][j] = Set.of(board[i][j]);
                }
                if (board[i][j] == '#') {
                    blockCount += 1;
                }
            }
        }
        this.pathLength = (board.length * board[0].length) - blockCount;
        repair();
    }

    public long getPrintTimeMicros() {
        long sum = 0L;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                sum += (1 + i + 1000L*j) * TIMES.getOrDefault(board[i][j], 0L);
            }
        }
        return sum;
    }

    private void repair() {
        boolean progressed = true;
        while (progressed) {
            progressed = false;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[i].length; j++) {
                    if (board[i][j] != '.') continue;
                    progressed |= repairTrace(new Coord(i, j), c-> (Set<Character>) candidates[c.i][c.j], board, true);
                }
            }
        }
    }

    private boolean repairTrace(Coord c, Function<Coord, Set<Character>> optionsGetter, char[][] output, boolean writeOut) {
        final Set<Character> options = optionsGetter.apply(c);
        final int startSize = options.size();
        if (startSize == 1) {
            return false;
        }

        Set<Character> upCandidates = c.i > 0 ? optionsGetter.apply(new Coord(c.i-1, c.j)) : Set.of('#');
        Set<Character> downCandidates = c.i < (output.length - 1) ? optionsGetter.apply(new Coord(c.i+1, c.j)) : Set.of('#');
        Set<Character> leftCandidates = c.j > 0 ? optionsGetter.apply(new Coord(c.i, c.j-1)) : Set.of('#');
        Set<Character> rightCandiates = c.j < (output[c.i].length - 1) ? optionsGetter.apply(new Coord(c.i, c.j+1)) : Set.of('#');

        // Does connect...
        if (CONNECTS_FROM_BELOW.containsAll(upCandidates)) {
            options.removeIf(BLOCKS_ABOVE::contains);
        }
        if (CONNECTS_FROM_ABOVE.containsAll(downCandidates)) {
            options.removeIf(BLOCKS_BELOW::contains);
        }
        if (CONNECTS_FROM_RIGHT.containsAll(leftCandidates)) {
            options.removeIf(BLOCKS_LEFT::contains);
        }
        if (CONNECTS_FROM_LEFT.containsAll(rightCandiates)) {
            options.removeIf(BLOCKS_RIGHT::contains);
        }

        // Cannot connect...
        if (BLOCKS_BELOW.containsAll(upCandidates)) {
            options.removeIf(CONNECTS_FROM_ABOVE::contains);
        }
        if (BLOCKS_ABOVE.containsAll(downCandidates)) {
            options.removeIf(CONNECTS_FROM_BELOW::contains);
        }
        if (BLOCKS_RIGHT.containsAll(leftCandidates)){
            options.removeIf(CONNECTS_FROM_LEFT::contains);
        }
        if (BLOCKS_LEFT.containsAll(rightCandiates)) {
            options.removeIf(CONNECTS_FROM_RIGHT::contains);
        }

        final int endSize = options.size();

        if (endSize == 1) {
            if (writeOut) {
                output[c.i][c.j] = options.iterator().next();
            }
            return true;
        }
        return endSize < startSize;
    }

    public void secondRepair() {
        // Try a dfs to find a path that walks back to
        final var start = getStartingPath();
        final Stack<Path> stack = new Stack<>();
        stack.add(start);

        while (!stack.isEmpty()) {
            final var current = stack.pop();
            final var walked = current.walk();
            if (walked.size() == 1) {
                final var w = walked.getFirst();
                if (w.visited.size() == pathLength) {
                    w.visited.forEach((c, v) -> board[c.i][c.j] = v);
                    return;
                }
            } else {
                stack.addAll(walked);
            }
        }
    }

    private Path getStartingPath() {
        for (int i = 0; i < board[0].length; i++) {
            final Coord first = new Coord(0, i);
            final char val = board[first.i][first.j];
            if (val == '.' || val == '#') continue;
            final Coord second = switch (val) {
                case 'F', '-' -> new Coord(first.i, first.j+1);
                case '7' -> new Coord(first.i + 1, first.j);
                default -> throw new IllegalArgumentException();
            };
            final var nextVal = board[second.i][second.j];
            if (nextVal == '.' || nextVal == '#') continue;
            final var p = new ArrayList<>(List.of(first, second));
            final var v = new HashMap<>(Map.of(first, val, second, nextVal));
            return new Path(p, v, c-> (Set<Character>) candidates[c.i][c.j], candidates.length);
        }
        throw new IllegalArgumentException();
    }

    private record Path(List<Coord> path, Map<Coord, Character> visited, Function<Coord, Set<Character>> optionGetter, int maxSize) {
        private List<Path> walk() {
            while(true) {
                final var currentPos = path.getLast();
                final var currentVal = visited.get(currentPos);
                final var nextPos = currentPos.getJoining(currentVal).stream()
                        .filter(Predicate.not(visited::containsKey))
                        .filter(p -> p.i < maxSize && p.j < maxSize && p.i >= 0 && p.j >= 0)
                        .flatMap(pos -> possibleConnections(pos, currentPos)) // Use the getter to check for potential connectivity.
                        .toList(); // Map it to all possible values of board[pos.i][pos.j] - if unique then mutate else stop and fork.
                if (nextPos.isEmpty()) {
                    return List.of(this);
                } else if (nextPos.size() == 1) {
                    path.add(nextPos.getFirst().c);
                    visited.put(nextPos.getFirst().c, nextPos.getFirst().v);
                } else {
                    return nextPos.stream()
                            .map(n -> {
                                final var p = new ArrayList<>(path);
                                p.add(n.c);
                                final var v = new HashMap<>(visited);
                                v.put(n.c, n.v);
                                return new Path(p, v, optionGetter, maxSize);
                            }).toList();
                }
            }
        }
        private Stream<Pair> possibleConnections(Coord n, Coord c) {
            final var options = optionGetter.apply(n);

            return options.stream().filter(nVal -> {
                        if (n.i - c.i == 1) {
                            return CONNECTS_FROM_ABOVE.contains(nVal); // down
                        } else if (n.j - c.j == 1) {
                            // right
                            return CONNECTS_FROM_LEFT.contains(nVal);
                        } else if(c.i - n.i == 1) {
                            // up
                            return CONNECTS_FROM_BELOW.contains(nVal);
                        } else {
                            // left
                            return CONNECTS_FROM_RIGHT.contains(nVal);
                        }
                    })
                    .map(nVal -> new Pair(n, nVal));
        }
    }
    private record Coord(int i, int j) {
        List<Coord> getJoining(final char val) {
            return switch (val) {
                case 'F' -> List.of(new Coord(i+1, j), new Coord(i, j+1));
                case '7' -> List.of(new Coord(i+1, j), new Coord(i, j-1));
                case 'L' -> List.of(new Coord(i-1, j), new Coord(i, j+1));
                case 'J' -> List.of(new Coord(i-1, j), new Coord(i, j-1));
                case '-' -> List.of(new Coord(i, j-1), new Coord(i, j+1));
                case '|' -> List.of(new Coord(i-1, j), new Coord(i+1, j));
                case '.' -> List.of(new Coord(i-1, j), new Coord(i, j-1), new Coord(i, j+1), new Coord(i+1, j));
                case '#' -> List.of();
                default -> throw new IllegalArgumentException();
            };
        }
    }
    private record Pair(Coord c, char v) {}
}
