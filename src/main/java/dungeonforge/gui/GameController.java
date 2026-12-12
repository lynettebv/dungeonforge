package dungeonforge.gui;

import javafx.scene.input.KeyCode;

public interface GameController {

    void submit(String line);

    boolean keyPressed(KeyCode key);

    String keyHelp();

    String name();
}