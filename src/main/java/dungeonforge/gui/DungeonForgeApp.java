package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DungeonForgeApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        GameViewModel vm = new GameViewModel();
        GameSession session = GameSession.start("Delver", vm);
        vm.watch(session);

        PlayController controller = new PlayController(session);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("dungeon.fxml")
        );

        loader.setControllerFactory(
                type -> new DungeonView(vm, controller)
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

    public static void main(String[] args) {
        launch(args);
    }
}
