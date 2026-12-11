package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.scene.input.KeyCode;

import java.util.Locale;
import java.util.Map;

public class PlayController {

    private final GameSession session;

    private static final Map<KeyCode, String> KEYS = Map.ofEntries(
            Map.entry(KeyCode.UP, "north"),
            Map.entry(KeyCode.W, "north"),
            Map.entry(KeyCode.DOWN, "south"),
            Map.entry(KeyCode.S, "south"),
            Map.entry(KeyCode.LEFT, "west"),
            Map.entry(KeyCode.A, "west"),
            Map.entry(KeyCode.RIGHT, "east"),
            Map.entry(KeyCode.D, "east"),
            Map.entry(KeyCode.PAGE_DOWN, "down"),
            Map.entry(KeyCode.X, "down"),
            Map.entry(KeyCode.SPACE, "attack"),
            Map.entry(KeyCode.L, "look"),
            Map.entry(KeyCode.T, "take"),
            Map.entry(KeyCode.U, "undo"),
            Map.entry(KeyCode.Q, "quests")
    );

    public PlayController(GameSession session) {
        this.session = session;
    }

    public void submit(String line) {
        if (line == null || line.isBlank() || !session.isRunning()) {
            return;
        }

        session.runLine(line.trim().toLowerCase(Locale.ROOT));
    }

    public boolean keyPressed(KeyCode key) {
        String command = KEYS.get(key);

        if (command == null) {
            return false;
        }

        submit(command);
        return true;
    }
}