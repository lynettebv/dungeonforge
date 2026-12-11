package dungeonforge.gui;

import dungeonforge.core.DungeonLevel;
import dungeonforge.core.Monster;
import dungeonforge.core.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import java.util.Set;

public record MapSnapshot(
        int width,
        int height,
        List<Tile> tiles,
        List<Link> links) {

    public enum Kind {
        MONSTER, STAIRS, LOOT, EMPTY
    }

    public record Tile(
            String roomId,
            int x,
            int y,
            Kind kind,
            boolean here,
            boolean seen,
            String door,
            double monsterHealth) {
    }

    public record Link(int x1, int y1, int x2, int y2) {
    }

    public MapSnapshot {
        tiles = List.copyOf(tiles);
        links = List.copyOf(links);
    }

    public Tile here() {
        return tiles.stream()
                .filter(Tile::here)
                .findFirst()
                .orElse(null);
    }

    public Tile at(int x, int y) {
        return tiles.stream()
                .filter(t -> t.x() == x && t.y() == y)
                .findFirst()
                .orElse(null);
    }

    public static MapSnapshot of(
            DungeonLevel level,
            Room current,
            Set<Room> seen,
            Collection<String> allowedVerbs) {

        List<Room> rooms = level.getRooms();

        int minX = rooms.stream().mapToInt(Room::getX).min().orElse(0);
        int minY = rooms.stream().mapToInt(Room::getY).min().orElse(0);
        int maxX = rooms.stream().mapToInt(Room::getX).max().orElse(0);
        int maxY = rooms.stream().mapToInt(Room::getY).max().orElse(0);

        List<Tile> tiles = new ArrayList<>();
        List<Link> links = new ArrayList<>();

        for (Room room : rooms) {
            Monster monster = room.firstLivingIn();

            Kind kind = monster != null ? Kind.MONSTER
                    : room.getExit("down") != null ? Kind.STAIRS
                    : !room.getFloorItems().isEmpty() ? Kind.LOOT
                    : Kind.EMPTY;

            String door = null;

            for (var exit : current.getExits().entrySet()) {
                if (!exit.getKey().equals("down")
                        && exit.getValue() == room
                        && allowedVerbs.contains(exit.getKey())) {
                    door = exit.getKey();
                    break;
                }
            }

            tiles.add(new Tile(
                    room.getId(),
                    room.getX() - minX,
                    room.getY() - minY,
                    kind,
                    room == current,
                    seen.contains(room),
                    door,
                    monster == null ? 0.0 : monster.hpFraction()
            ));

            for (var exit : room.getExits().entrySet()) {
                Room target = exit.getValue();

                if (!exit.getKey().equals("down")
                        && rooms.contains(target)
                        && room.getId().compareTo(target.getId()) < 0) {

                    links.add(new Link(
                            room.getX() - minX,
                            room.getY() - minY,
                            target.getX() - minX,
                            target.getY() - minY
                    ));
                }
            }
        }

        return new MapSnapshot(
                maxX - minX + 1,
                maxY - minY + 1,
                tiles,
                links
        );
    }
}