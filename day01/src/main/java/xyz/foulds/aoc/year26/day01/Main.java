package xyz.foulds.aoc.year26.day01;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Please provide a single file path for the puzzle input.");
        }

        final var frequencies = Files.readAllLines(Paths.get(args[0]))
                .stream()
                .map(String::trim)
                .map(Long::valueOf)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        final var ordered = frequencies.entrySet().stream()
                .sorted(Collections.reverseOrder(Comparator.comparingLong(Map.Entry::getValue)))
                .mapToLong(Map.Entry::getKey)
                .toArray();

        long mostCommonProduct = 1L;
        for (int i = 0; i < 3; i++) {
            mostCommonProduct *= ordered[i];
        }
        IO.println(mostCommonProduct);

        long leastCommonProduct = 1L;
        for (int i = 1; i < 4; i++) {
            leastCommonProduct *= ordered[ordered.length - i];
        }
        IO.println(leastCommonProduct);
    }
}