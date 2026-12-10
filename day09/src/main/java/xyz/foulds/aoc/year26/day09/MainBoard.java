package xyz.foulds.aoc.year26.day09;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class MainBoard {
    private final char[][] board;

    public MainBoard(List<String> lines) {
        this.board = new char[lines.size()][lines.getFirst().length()];
        for (int i = 0; i < lines.size(); i++) {
            for (int j = 0; j < lines.get(i).length(); j++) {
                board[i][j] = lines.get(i).charAt(j);
            }
        }
        repair(false);
    }

    public long getPrintTimeMicros() {
        long sum = 0L;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                sum += Connection.fromSymbol(board[i][j]).value * new Coord(i, j).factor();
            }
        }
        return sum;
    }

    public void secondRepair() {
        repair(true);
    }

    //
    // Private impl below
    //

    private void repair(boolean partTwo) {
        boolean progressed = true;
        while (progressed) {
            progressed = false;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[i].length; j++) {
                    if (board[i][j] != '.') continue;
                    progressed |= repairTrace(new Coord(i, j), partTwo);
                }
            }
        }
    }

    private boolean repairTrace(Coord coord, final boolean partTwo) {
        final var neighbours = new EnumMap<Direction, Status>(Direction.class);
        for (Direction d : Direction.values()) {
            final var n = coord.move(d);
            if (n.i < 0 || n.i >= board.length || n.j < 0 || n.j >= board[n.i].length
                    || Connection.fromSymbol(board[n.i][n.j]).blocksApproachFrom(d)) {
                neighbours.put(d, Status.DEAD);
            } else if (board[n.i][n.j] == '.') {
                neighbours.put(d, Status.FREE);
            } else {
                neighbours.put(d, Status.LIVE);
            }
        }
        final var statuses = neighbours.entrySet().stream()
                .collect(Collectors.groupingBy(Map.Entry::getValue,
                        Collectors.mapping(Map.Entry::getKey, Collectors.toList())));

        // Rule 1
        if (statuses.getOrDefault(Status.LIVE, List.of()).size() == 2) {
            connect(coord, statuses.get(Status.LIVE));
            return true;
        }
        // Rule 2
        if (statuses.getOrDefault(Status.DEAD, List.of()).size() == 2) {
            final var n = Arrays.stream(Direction.values()).filter(Predicate.not(statuses.get(Status.DEAD)::contains))
                    .toList();
            connect(coord, n);
            return true;
        }
        // Rule 3
        if (partTwo && statuses.getOrDefault(Status.FREE, List.of()).size() == 2 && statuses.getOrDefault(Status.LIVE, List.of()).size() == 1) {
            final var freeNeighbours = statuses.get(Status.FREE).stream().map(coord::move).collect(Collectors.toSet());
            final var dir = statuses.get(Status.LIVE).getFirst();
            final var loc = coord.move(dir);
            final var start = new Step(loc, Connection.fromSymbol(board[loc.i][loc.j]), dir);
            final var nextFreeTrace = nextFreeTrace(start);


            if (nextFreeTrace != null && freeNeighbours.contains(nextFreeTrace)) {
                // Place trace pointing to the other free one and the live one.
                final var n1 = statuses.get(Status.LIVE).stream().findAny().orElseThrow();
                final var n2 = freeNeighbours.stream().filter(Predicate.not(nextFreeTrace::equals)).findAny()
                        .map(n -> n.minus(coord)).map(Direction::fromVector).orElseThrow();
                connect(coord, List.of(n1, n2));
                return true;
            }
        }

        return false;

    }

    private void connect(final Coord c, final List<Direction> d) {
        final var trace = Arrays.stream(Connection.values())
                .filter(con -> con.directions.size() == 2 && con.directions.containsAll(d))
                .findAny()
                .orElseThrow();
        board[c.i][c.j] = trace.symbol;
    }

    private Coord nextFreeTrace(final Step start) {
        final Queue<Step> queue = new ArrayDeque<>();
        queue.offer(start);

        while (!queue.isEmpty()) {
            var step = queue.poll();
            var val = step.val;
            final var nextDir = val.directions.stream()
                    .filter(Predicate.not(step.dir.opposite()::equals))
                    .findAny().orElseThrow();
            final var nextPos = step.pos.move(nextDir);
            final var nextVal = board[nextPos.i][nextPos.j];
            final var nextCon = Connection.fromSymbol(nextVal);
            if (nextCon == Connection.BROKE) {
                return nextPos;
            }
            queue.offer(new Step(nextPos, nextCon, nextDir));
        }
        return null;
    }

    //
    // Handy components below
    //

    private record Step(Coord pos, Connection val, Direction dir) {}

    private record Coord(int i, int j) {
        private Coord add(Coord other) {
            return new Coord(i + other.i, j + other.j);
        }
        private Coord minus(Coord other) {
            return new Coord(this.i - other.i, this.j - other.j);
        }
        private Coord move(Direction direction) {
            return add(direction.vector());
        }
        private long factor() {
            return 1 + i + 1000L * j;
        }
    }

    private enum Connection {
        NE('L', Set.of(Direction.N, Direction.E), 11),
        NS('|', Set.of(Direction.N, Direction.S), 2),
        NW('J', Set.of(Direction.N, Direction.W), 13),
        SE('F', Set.of(Direction.S, Direction.E), 5),
        SW('7', Set.of(Direction.S, Direction.W), 7),
        EW('-', Set.of(Direction.E, Direction.W), 3),
        BROKE('.', Set.of(Direction.N, Direction.E, Direction.S, Direction.W), 0),
        BLOCKED('#', Set.of(), 0);

        private final char symbol;
        private final Set<Direction> directions;
        private final int value;
        Connection(final char symbol, final Set<Direction> directions, final int value){
            this.symbol = symbol;
            this.directions = directions;
            this.value = value;
        }

        public boolean blocksApproachFrom(final Direction direction) {
            return !directions.contains(direction.opposite());
        }

        static Connection fromSymbol(final char symbol) {
            for (Connection c : Connection.values()) {
                if (symbol == c.symbol) {
                    return c;
                }
            }
            throw new IllegalArgumentException();
        }

    }
    private enum Direction {
        N(new Coord(-1, 0)),
        E(new Coord(0, 1)),
        S(new Coord(1, 0)),
        W(new Coord(0, -1));
        private final Coord vector;
        Direction(final Coord vector) {
            this.vector = vector;
        }
        private Coord vector() {
            return vector;
        }
        private static Direction fromVector(Coord c) {
            for (Direction d : Direction.values()) {
                if (Objects.equals(c, d.vector)) {
                    return d;
                }
            }
            throw new IllegalArgumentException();
        }
        private Direction opposite() {
            return switch (this) {
                case N -> S;
                case E -> W;
                case S -> N;
                case W -> E;
            };
        }
//        private boolean isOpposite(Direction other) {
//            return switch (other) {
//                case N -> this == S;
//                case E -> this == W;
//                case S -> this == N;
//                case W -> this == E;
//            };
//        }
    }
    private enum Status {
        FREE,
        DEAD,
        LIVE;
    }
}
