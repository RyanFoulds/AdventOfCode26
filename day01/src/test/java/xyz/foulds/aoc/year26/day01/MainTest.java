package xyz.foulds.aoc.year26.day01;

import org.junit.jupiter.api.Test;

import java.io.IOException;

public class MainTest {

    @Test
    public void input() throws IOException
    {
        Main.main(new String[]{"src/test/resources/input.txt"});
    }

    @Test
    public void inputTest() throws IOException
    {
        Main.main(new String[]{"src/test/resources/inputTest.txt"});
    }
}