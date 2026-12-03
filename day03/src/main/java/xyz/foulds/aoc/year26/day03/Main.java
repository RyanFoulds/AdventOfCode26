package xyz.foulds.aoc.year26.day03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Please provide a single file path for the puzzle input.");
        }

        final var input = Files.readAllLines(Paths.get(args[0]))
                .stream()
                .map(String::trim)
                .toList();
        final var forest = new Forest(input);

        IO.println(forest.countAlignedSquares());
        IO.println(forest.countAllSquares());
    }
}