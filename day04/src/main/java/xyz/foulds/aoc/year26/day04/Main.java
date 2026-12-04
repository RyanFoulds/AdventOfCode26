package xyz.foulds.aoc.year26.day04;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Please provide a single file path for the puzzle input.");
        }

        final var lines = Files.readAllLines(Paths.get(args[0]))
                .stream()
                .map(String::trim)
                .toList();

        IO.println(lines.stream()
                .map(Barcode::new)
                .mapToLong(Barcode::minInstructions)
                .sum());

        IO.println(new Barcode(String.join("", lines)).minInstructions());
    }
}
