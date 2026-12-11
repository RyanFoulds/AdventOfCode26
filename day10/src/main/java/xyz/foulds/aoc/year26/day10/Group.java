package xyz.foulds.aoc.year26.day10;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Group {
    private final List<Region> regions;

    public Group(List<String> lines) {
        final List<Region> r = new ArrayList<>();
        List<String> buffer = new ArrayList<>();
        for (String line : lines) {
            if (line.isEmpty()) {
                r.add(new Region(buffer));
                buffer = new ArrayList<>();
            } else {
                buffer.add(line);
            }
        }
        if (!buffer.isEmpty()) {
            r.add(new Region(buffer));
        }
        this.regions = Collections.unmodifiableList(r);
    }

    public long getProduct() {
        return regions.stream()
                .mapToLong(Region::getSum)
                .reduce(1L, (l, r) -> l*r);
    }

    public long getBroadcastProduct() {
        return regions.stream()
                .mapToLong(Region::getBroadcastSum)
                .reduce(1L, (l, r) -> l*r);
    }
}
