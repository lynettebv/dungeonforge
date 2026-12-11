package dungeonforge.generate;

import dungeonforge.items.Key;
import dungeonforge.config.RandomSource;
import dungeonforge.core.DungeonLevel;
import dungeonforge.core.Room;
import dungeonforge.factory.*;

import java.util.*;

public abstract class LevelGenerator {

    // WEEK 15 (US-12.1): Grid management
    private final Map<String, Room> cells = new HashMap<>();

    public final DungeonLevel generate(int depth, ThemeKit theme, int roomCount, boolean isFinalLevel) {
        DungeonLevel level = new DungeonLevel(depth, theme.themeName());

        createRooms(level, depth, roomCount);
        startGrid(level);
        connectRooms(level);
        markEntrance(level, theme);
        populateRooms(level, theme, depth, isFinalLevel);
        addShortcuts(level);
        decorate(level, theme);
        enforceReachability(level);

        return level;
    }

    protected abstract void connectRooms(DungeonLevel level);

    public abstract String shapeName();

    protected void addShortcuts(DungeonLevel level) { }
    protected void decorate(DungeonLevel level, ThemeKit theme) { }

    // Fixed Steps / Operations
    private void createRooms(DungeonLevel level, int depth, int roomCount) {
        for (int r = 0; r < roomCount; r++) level.addRoom(new Room("L" + depth + "R" + r));
    }
    // WEEK 15 (US-12.1): Grid placement
    private void startGrid(DungeonLevel level) {
        cells.clear();
        if (level.getRooms().isEmpty()) return;

        Room entrance = level.getRooms().get(0);
        entrance.placeAt(0, 0);
        cells.put("0,0", entrance);
    }

    protected Room roomAt(int x, int y) {
        return cells.get(x + "," + y);
    }

    protected static int dx(String direction) {
        return switch (direction) {
            case "east" -> 1;
            case "west" -> -1;
            case "north", "south" -> 0;
            default -> throw new IllegalArgumentException("Invalid direction: " + direction);
        };
    }

    protected static int dy(String direction) {
        return switch (direction) {
            case "south" -> 1;
            case "north" -> -1;
            case "east", "west" -> 0;
            default -> throw new IllegalArgumentException("Invalid direction: " + direction);
        };
    }

    private void markEntrance(DungeonLevel level, ThemeKit theme) {
        if (level.getRooms().isEmpty()) return;
        level.getRooms().get(0).setFlavor(theme.createRoomFlavor());
    }
    private void populateRooms(DungeonLevel level, ThemeKit theme, int depth, boolean isFinalLevel) {
        List<Room> rooms = level.getRooms();
        for (int r = 1; r < rooms.size(); r++) {
            boolean isBossRoom = isFinalLevel && ( r == rooms.size() - 1 );
            populatorFor(theme, isBossRoom).populate(rooms.get(r), depth);
        }
        // US-11.3. The hoard is locked, so the level that holds it also holds its key: on the
        // floor of the entrance, placed without a dice roll so no seed moves.
        if (isFinalLevel && rooms.size() > 1) {
            rooms.get(0).addItem(new Key("Tyrant's Key", BossRoomPopulator.HOARD_LOCK));
        }
    }
    private void enforceReachability(DungeonLevel level) {
        List<Room> rooms = level.getRooms();
        if (rooms.isEmpty()) return;

        Set<Room> seen = new HashSet<>();
        Deque<Room> queue = new ArrayDeque<>();
        queue.add(rooms.get(0));
        seen.add(rooms.get(0));
        while (!queue.isEmpty()) {
            for ( Room next : queue.poll().getExits().values()) {
                if (seen.add(next)) queue.add(next);
            }
        }
        rooms.removeIf(r -> !seen.contains(r));
    }

    protected void connect(Room a, String direction, Room b) {
        if (!tryConnect(a, direction, b)) {
            throw new IllegalStateException(
                    "Cannot connect " + a.getId() + " " + direction + " to " + b.getId());
        }
    }

    protected boolean tryConnect(Room a, String direction, Room b) {
        if (a == b) return false;
        if (!a.isPlaced()) return false;
        if (a.getExits().containsKey(direction)) return false;
        if (b.getExits().containsKey(opposite(direction))) return false;

        int x = a.getX() + dx(direction);
        int y = a.getY() + dy(direction);

        if (b.isPlaced()) {
            if (b.getX() != x || b.getY() != y) return false;
        } else {
            if (roomAt(x, y) != null) return false;

            b.placeAt(x, y);
            cells.put(x + "," + y, b);
        }

        a.link(direction, b);
        b.link(opposite(direction), a);
        return true;
    }

    protected static final String[] DIRECTIONS = {"north", "south", "east", "west"};

    protected static String opposite(String direction) {
        return switch(direction) {
            case "north" -> "south";
            case "south" -> "north";
            case "east" -> "west";
            case "west" -> "east";
            default -> throw new IllegalArgumentException("Invalid direction: " + direction);
        };
    }

    protected static RandomSource rng() {
        return RandomSource.getInstance();
    }

    /**
     * The only place that chooses BETWEEN populators. Note that it returns the abstract type,
     * so everything downstream is written against RoomPopulator and never against a subclass.
     */
    private RoomPopulator populatorFor(ThemeKit theme, boolean isFinalRoom) {
        if (isFinalRoom) return new BossRoomPopulator(theme);
        if (rng().nextDouble() < 0.30) return new TreasureRoomPopulator(theme);
        return new StandardRoomPopulator(theme);
    }
}
