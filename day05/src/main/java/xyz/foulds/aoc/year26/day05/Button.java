package xyz.foulds.aoc.year26.day05;

import java.util.function.UnaryOperator;

public class Button implements UnaryOperator<String> {
    private final UnaryOperator<String> delegate;

    public Button(final String button) {
        if ("[oct]".equals(button)) {
            delegate = display -> Long.toOctalString(Long.parseLong(display));
        } else if ("[bksp]".equals(button)) {
            delegate = display -> display.length() == 1 ? "0" : display.substring(0, display.length() - 1);
        } else if (button.charAt(1) == '*') {
            final var val = button.substring(2, button.length() - 1);
            delegate = display -> String.valueOf(Long.parseLong(display) * Long.parseLong(val));
        } else if (button.charAt(1) == '/') {
            final var val = button.substring(2, button.length() - 1);
            delegate = display -> String.valueOf(Long.parseLong(display) / Long.parseLong(val));
        } else if (button.charAt(2) == ']') {
            final var val = String.valueOf(button.charAt(1));
            delegate = display -> "0".equals(display) ? val : display + val;
        } else {
            final var val1 = String.valueOf(button.charAt(1));
            final var val2 = String.valueOf(button.charAt(4));
            delegate = display -> "0".equals(display) ? val2 : display.replaceAll(val1, val2);
        }
    }

    @Override
    public String apply(final String display) {
        return delegate.apply(display);
    }
}
