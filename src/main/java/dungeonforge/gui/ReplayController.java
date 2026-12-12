package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.scene.input.KeyCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ReplayController implements GameController {

    private final GameSession session;
    private final List<String> script;
    private int played;

    public ReplayController(GameSession session, List<String> script) {
        this.session = session;
        this.script = List.copyOf(script);
    }

    public boolean step() {
        if (!session.isRunning() || played >= script.size()) {
            return false;
        }

        session.runLine(script.get(played));
        played++;
        return true;
    }

    public int played() {
        return played;
    }

    @Override
    public void submit(String line) {
        step();
    }

    @Override
    public boolean keyPressed(KeyCode key) {
        return switch (key) {
            case SPACE, RIGHT, ENTER, N -> step();
            default -> false;
        };
    }

    @Override
    public String keyHelp() {
        return "Replay | Space, Right, Enter or N: Next turn";
    }

    @Override
    public String name() {
        return "replay";
    }

    public static List<String> readScript(Path path) throws IOException {
        return Files.readAllLines(path).stream()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .filter(line -> !line.startsWith("#"))
                .toList();
    }
}