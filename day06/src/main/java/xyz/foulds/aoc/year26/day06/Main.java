package xyz.foulds.aoc.year26.day06;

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
        final var graph = new LightingSystem(lines);
        IO.println(graph.findMiddle());
        IO.println(graph.find2026Coord());
    }
}
