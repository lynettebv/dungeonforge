package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.scene.input.KeyCode;

import java.util.Locale;
import java.util.Map;

public class PlayController implements GameController {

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

    @Override
    public void submit(String line) {
        if (line == null || line.isBlank() || !session.isRunning()) {
            return;
        }

        session.runLine(line.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public boolean keyPressed(KeyCode key) {
        String command = KEYS.get(key);

        if (command == null) {
            return false;
        }

        submit(command);
        return true;
    }

    @Override
    public String keyHelp() {
        return "Arrows/WASD: Move | Space: Attack | X: Down | "
                + "L: Look | T: Take | U: Undo | Q: Quests";
    }

    @Override
    public String name() {
        return "play";
    }
}