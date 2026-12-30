package xyz.foulds.aoc.year26.day12;

import java.util.HashMap;
import java.util.Map;

public class RoomCache {

    private final Map<Key, Room> map = new HashMap<>();

    public Room getRoom(char id, int recursionLevel) {
        return map.get(new Key(id, recursionLevel));
    }

    public void addRoom(final Room room) {
        map.put(new Key(room.getId(), room.getRecursionLevel()), room);
    }

    private record Key(char id, int recursionLeve) {}
}
