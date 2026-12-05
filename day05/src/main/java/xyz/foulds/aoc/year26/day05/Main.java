package xyz.foulds.aoc.year26.day05;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Please provide a single file path for the puzzle input.");
        }

        final var buttons = Arrays.stream(Files.readAllLines(Paths.get(args[0]))
                .getFirst().trim().split(" "))
                .map(Button::new)
                .toList();
        final var microwave = new FancyMicrowave(buttons);

        IO.println(microwave.sumWithin3());
        IO.println(microwave.sumAllDisplayable());
    }
}
