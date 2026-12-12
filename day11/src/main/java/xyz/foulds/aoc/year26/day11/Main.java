package xyz.foulds.aoc.year26.day11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Please provide a single file path for the puzzle input.");
        }

        final var lines = Files.readAllLines(Paths.get(args[0]))
                .stream()
                .toList();
        final var program = new Program(lines);
        IO.println(program.calculate(2026L));
        IO.println(program.invert(2026L)
                .stream()
                .mapToLong(Range::size)
                .sum());
    }
}
