package xyz.foulds.aoc.year26.day05;

import org.junit.jupiter.api.Test;

class ButtonTest {

    @Test
    void testAppend() {
        final var input = "0";
        final var div = new Button("[3]");
        final var first = div.apply(input);
        final var second = div.apply(first);

        assert "3".equals(first);
        assert "33".equals(second);
    }

    @Test
    void testMultiply() {
        final var div = new Button("[*11]");
        final var first = div.apply("0");
        final var second = div.apply("123");

        assert "0".equals(first);
        assert "1353".equals(second);
    }

    @Test
    void testDivide() {
        final var input = "118";
        final var div = new Button("[/7]");
        final var first = div.apply(input);
        final var second = div.apply(first);

        assert "16".equals(first);
        assert "2".equals(second);
    }

    @Test
    void testReplace() {
        final var div = new Button("[1->8]");
        final var first = div.apply("101");
        final var second = div.apply("0");

        assert "808".equals(first);
        assert "8".equals(second);
    }

    @Test
    void testOctal() {
        final var div = new Button("[oct]");
        final var first = div.apply("123");
        final var second = div.apply(first);

        assert "173".equals(first);
        assert "255".equals(second);
    }

    @Test
    void testBksp() {
        final var div = new Button("[bksp]");
        final var first = div.apply("26");
        final var second = div.apply(first);
        final var third = div.apply(second);

        assert "2".equals(first);
        assert "0".equals(second);
        assert "0".equals(third);
    }

}