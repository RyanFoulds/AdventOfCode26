package xyz.foulds.aoc.year26.day12;

public enum Direction {
    N,
    E,
    S,
    W;

    public Direction opposite() {
        return switch (this) {
            case N -> S;
            case S -> N;
            case E -> W;
            case W -> E;
        };
    }
}
