package xyz.foulds.aoc.year26.day11;

import java.util.Collection;
import java.util.List;

public class Program {
    private final List<Instruction> instructions;
    public Program(List<String> lines){
        instructions = lines.stream()
                .map(Instruction::new)
                .toList();
    }

    public long calculate(final long input) {
        long output = input;
        for (Instruction instruction : instructions) {
            output = instruction.applyAsLong(output);
        }
        return output;
    }

    public List<Range> invert(final long output) {
        var ranges = List.of(new Range(output, output));
        for (Instruction instruction : instructions.reversed()) {
            ranges = Range.consolidate(ranges.stream()
                    .map(instruction::invert)
                    .flatMap(Collection::stream)
                    .toList());
        }
        return ranges;
    }
}
