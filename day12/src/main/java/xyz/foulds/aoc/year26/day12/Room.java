package xyz.foulds.aoc.year26.day12;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Room {
    private final int recursionLevel;
    private final int size;
    private final char id;
    private final List<Connection> connections;
    private final Map<Direction, Coord> terminals;
    private final Map<Coord, Direction> exits;
    private final RoomCache roomCache;

    public Room(final String lines, final int recursionLevel, final RoomCache cache) {
        this.roomCache = cache;
        this.recursionLevel = recursionLevel;
        final var parts = lines.split("\n\n");
        boolean mundane = recursionLevel == 8;
        final var grid = (mundane ? parts[2] : parts[1]).split("\n");
        this.size = grid[0].length();
        this.terminals = Map.of(Direction.N, new Coord(0, size / 2),
                Direction.E, new Coord(size / 2, size-1),
                Direction.S, new Coord(size - 1, size / 2),
                Direction.W, new Coord(size / 2, 0));
        this.exits = terminals.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
        this.id = parts[0].split("\"")[1].charAt(0);
        this.connections = new ArrayList<>();

        if (mundane) {
            Arrays.stream(Direction.values())
                    .forEach(d -> dfsFrom(grid, d));
        } else {
            Arrays.stream(Direction.values())
                    .forEach(d -> dijkstraFrom(grid, d));
        }
    }

    private void dijkstraFrom(final String[] grid, final Direction start) {
        final Set<DirectionalCoord> visited = new HashSet<>();
        final PriorityQueue<DirectionalNode> queue = new PriorityQueue<>(Comparator.comparingLong(DirectionalNode::cost));
        final var first = terminals.get(start);
        queue.offer(new DirectionalNode(new DirectionalCoord(first, start) ,0L));

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            if (!visited.add(current.dl())) {
                continue;
            }

            final var subRoom = roomCache.getRoom(grid[current.dl().l().i()].charAt(current.dl().l().j()), this.recursionLevel+1);
            final var candidateConnections = subRoom.connections.stream()
                    .filter(c -> c.in() == current.dl().entry()).toList();
            if (exits.containsKey(current.dl().l()) && !first.equals(current.dl().l())) {
                final var possibleOut = candidateConnections.stream().filter(con -> con.out() == exits.get(current.dl().l()))
                        .findAny();
                possibleOut.ifPresent(con -> connections.add(new Connection(start, exits.get(current.dl().l()), current.cost() + con.cost())));
            }

            for (Connection connection : candidateConnections) {
                final var candidateDL = current.dl().moveTo(connection.out());
                if (!candidateDL.l().inBoundsOf(size)) continue;
                final var nextSubRoomConnections = roomCache.getRoom(grid[candidateDL.l().i()].charAt(candidateDL.l().j()), recursionLevel + 1).connections;
                if (nextSubRoomConnections.stream().anyMatch(conn -> conn.in() == connection.out().opposite())) {
                    queue.offer(new DirectionalNode(candidateDL, connection.cost() + current.cost()));
                }
            }
        }
    }

    private void dfsFrom(final String[] grid, Direction start) {
        final Set<Coord> visited = new HashSet<>();
        final Queue<Node> queue = new ArrayDeque<>();
        final var first = terminals.get(start);
        queue.offer(new Node(first, 0L));
        visited.add(first);

        while (!queue.isEmpty()) {
            final var current = queue.poll();
            if (exits.containsKey(current.l()) && !first.equals(current.l())) {
                connections.add(new Connection(start, exits.get(current.l()), current.cost() + 1L));
            }
            current.l().next()
                    .filter(visited::add)
                    .filter(c -> c.inBoundsOf(size))
                    .filter(c -> grid[c.i()].charAt(c.j()) == '.')
                    .map(c -> new Node(c, current.cost() + 1L))
                    .forEach(queue::offer);
        }
    }

    public char getId() {
        return id;
    }

    public int getRecursionLevel() {
        return recursionLevel;
    }

    public long finalAnswer() {
        return connections.stream()
                .filter(c -> c.in() == Direction.W && c.out() == Direction.E)
                .mapToLong(Connection::cost)
                .map(l -> l-1)
                .min()
                .orElse(-1L);
    }

    private record DirectionalNode(DirectionalCoord dl, long cost) {}
    private record DirectionalCoord(Coord l, Direction entry) {
        private DirectionalCoord moveTo(final Direction d) {
            final Coord c = switch (d) {
                case N -> new Coord(l.i - 1, l.j);
                case E -> new Coord(l.i, l.j + 1);
                case S -> new Coord(l.i + 1, l.j);
                case W -> new Coord(l.i, l.j - 1);
            };
            return new DirectionalCoord(c, d.opposite());
        }
    }

    private record Node(Coord l, long cost) {}

    private record Coord(int i, int j) {
        private boolean inBoundsOf(int size) {
            return i >= 0 && j >= 0 && i < size && j < size;
        }
        private Stream<Coord> next() {
            return Stream.of(new Coord(i - 1, j), new Coord(i + 1, j), new Coord(i, j - 1), new Coord(i, j + 1));
        }
    }
}
