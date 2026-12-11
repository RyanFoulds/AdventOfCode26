package xyz.foulds.aoc.year26.day10;

@FunctionalInterface
public interface ToCharFunction<T> {
    char applyAsChar(T value);
}
