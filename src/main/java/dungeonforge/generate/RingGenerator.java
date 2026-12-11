package dungeonforge.generate;

import dungeonforge.core.DungeonLevel;
import dungeonforge.core.Room;

import java.util.List;

public class RingGenerator extends LevelGenerator{
    @Override
    protected void connectRooms(DungeonLevel level) {
        List<Room> rooms = level.getRooms();
        int n = rooms.size();
        if (n < 2) return;

        // A rectangular loop requires at least four rooms.
        if (n < 4) {
            for (int r = 0; r < n - 1; r++) {
                connect(rooms.get(r), "north", rooms.get(r + 1));
            }
            return;
        }

        int loop = n % 2 == 0 ? n : n - 1;
        int tall = (loop / 2 + 3) / 2;
        int wide = loop / 2 + 2 - tall;

        String[] directions = {"north", "east", "south", "west"};
        int[] steps = {tall - 1, wide - 1, tall - 1, wide - 1};

        int r = 0;

        for (int d = 0; d < directions.length; d++) {
            for (int s = 0; s < steps[d]; s++) {
                connect(rooms.get(r), directions[d],
                        rooms.get((r + 1) % loop));
                r = (r + 1) % loop;
            }
        }

        // Odd room counts leave one room outside the loop.
        if (n % 2 != 0) {
            connect(rooms.get(0), "west", rooms.get(n - 1));
        }
    }

    @Override
    public String shapeName() {
        return "ring";
    }
}
