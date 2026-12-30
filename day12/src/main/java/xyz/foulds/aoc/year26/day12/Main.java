package xyz.foulds.aoc.year26.day12;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Please provide a single file path for the puzzle input.");
        }

        final var lines = Files.readString(Paths.get(args[0]))
                .split("\n\n\n");

        final var cache = new RoomCache();
        for (int i = 8; i >= -1; i--) {
            final int level = i;
            Arrays.stream(lines)
                    .map(line -> new Room(line, level, cache))
                    .forEach(cache::addRoom);
        }

        IO.println(cache.getRoom('T', -1).finalAnswer());
    }
}
