package xyz.foulds.aoc.year26.day05;

import java.util.*;

public class FancyMicrowave {
    private final List<Button> buttons;

    public FancyMicrowave(final List<Button> buttons) {
        this.buttons = new ArrayList<>(buttons);
    }

    public long sumWithin3() {
        final Set<String> outputs = new HashSet<>();
        outputs.add("0");
        for (Button button3 : buttons) {
            for (Button button2 : buttons) {
                for (Button button1 : buttons) {
                    final var one = button1.apply("0");
                    outputs.add(one);
                    final var two = button2.apply(one);
                    outputs.add(two);
                    outputs.add(button3.apply(two));
                }
            }
        }
        return outputs.stream()
                .mapToLong(Long::parseLong)
                .sum();
    }

    public long sumAllDisplayable() {
        final Set<String> outputs = new HashSet<>();
        final Stack<String> stack = new Stack<>();
        stack.add("0");
        outputs.add("0");

        while (!stack.isEmpty()) {
            var current = stack.pop();
            buttons.stream()
                    .map(b -> b.apply(current))
                    .filter(s -> s.length() < 5)
                    .filter(outputs::add)
                    .forEach(stack::push);
        }
        return outputs.stream()
                .mapToLong(Long::parseLong)
                .sum();
    }
}
