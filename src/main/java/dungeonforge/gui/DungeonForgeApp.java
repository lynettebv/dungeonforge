package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class DungeonForgeApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        GameViewModel vm = new GameViewModel();
        GameSession session = GameSession.start("Delver", vm);
        vm.watch(session);

        List<GameController> controllers =
                controllersFor(getParameters().getNamed(), session);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("dungeon.fxml")
        );

        loader.setControllerFactory(
                type -> new DungeonView(vm, controllers)
        );

        Parent root = loader.load();
        Scene scene = new Scene(root, 1100, 750);

        scene.getStylesheets().add(
                getClass().getResource("dungeon.css").toExternalForm()
        );

        stage.setTitle("DungeonForge - Into the Rose-Tinted Abyss");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.setScene(scene);

        vm.runningProperty().addListener((obs, was, running) -> {
            if (!running) {
                stage.close();
            }
        });

        stage.show();
    }

    private static List<GameController> controllersFor(
            Map<String, String> named, GameSession session)
            throws IOException {

        PlayController play = new PlayController(session);

        if (named.containsKey("replay")) {
            ReplayController replay = new ReplayController(
                    session,
                    ReplayController.readScript(
                            Path.of(named.get("replay"))
                    )
            );

            return List.of(replay, play);
        }

        return List.of(play);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
