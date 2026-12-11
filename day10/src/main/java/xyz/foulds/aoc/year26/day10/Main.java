package xyz.foulds.aoc.year26.day10;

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
        final Group group = new Group(lines);
        IO.println(group.getProduct());
        IO.println(group.getBroadcastProduct());
    }
}
