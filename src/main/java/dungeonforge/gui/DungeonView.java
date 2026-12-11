package dungeonforge.gui;

import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;

public class DungeonView {

    private final GameViewModel vm;
    private final PlayController controller;

    @FXML private BorderPane root;
    @FXML private Label titleLabel;
    @FXML private Label locationLabel;
    @FXML private Label modeLabel;
    @FXML private Label statsLabel;
    @FXML private Label gearLabel;
    @FXML private Label outcomeLabel;
    @FXML private Label hpLabel;
    @FXML private ProgressBar healthBar;

    @FXML private Pane mapHolder;
    @FXML private Canvas mapCanvas;

    @FXML private ListView<String> logList;
    @FXML private TreeView<String> packTree;
    @FXML private FlowPane actionPane;
    @FXML private TextField commandBox;

    public DungeonView(GameViewModel vm, PlayController controller) {
        this.vm = vm;
        this.controller = controller;
    }

    @FXML
    private void initialize() {

        // Bind the header to the view model.
        titleLabel.textProperty().bind(vm.titleProperty());
        locationLabel.textProperty().bind(vm.locationProperty());
        modeLabel.textProperty().bind(vm.modeProperty());
        statsLabel.textProperty().bind(vm.statsProperty());
        gearLabel.textProperty().bind(vm.gearProperty());
        outcomeLabel.textProperty().bind(vm.outcomeProperty());

        hpLabel.textProperty().bind(
                Bindings.concat(vm.hpProperty(), " / ", vm.maxHpProperty())
        );

        healthBar.progressProperty().bind(vm.hpFractionBinding());

        // Display the combat log.
        logList.setItems(vm.getLog());

        logList.setCellFactory(list -> new ListCell<String>() {

            private final Label message = new Label();

            {
                message.setWrapText(true);
                message.maxWidthProperty().bind(
                        list.widthProperty().subtract(35)
                );
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            }

            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);

                if (empty || text == null) {
                    setGraphic(null);
                } else {
                    message.setText(text);
                    setGraphic(message);
                }
            }
        });

        vm.getLog().addListener((ListChangeListener<String>) change -> {
            if (!vm.getLog().isEmpty()) {
                logList.scrollTo(vm.getLog().size() - 1);
            }
        });

        // Resize and redraw the map.
        mapCanvas.widthProperty().bind(mapHolder.widthProperty());
        mapCanvas.heightProperty().bind(mapHolder.heightProperty());

        mapCanvas.widthProperty().addListener(
                (obs, oldValue, newValue) -> redrawMap());

        mapCanvas.heightProperty().addListener(
                (obs, oldValue, newValue) -> redrawMap());

        vm.mapProperty().addListener(
                (obs, oldValue, newValue) -> redrawMap());

        // Clicking a door submits its direction.
        mapCanvas.setFocusTraversable(true);

        mapCanvas.setOnMouseClicked(event -> {
            mapCanvas.requestFocus();

            MapSnapshot map = vm.mapProperty().get();
            if (map == null) return;

            MapSnapshot.Tile tile = MapPainter.tileAt(
                    map,
                    mapCanvas.getWidth(),
                    mapCanvas.getHeight(),
                    event.getX(),
                    event.getY()
            );

            if (tile != null && tile.door() != null) {
                controller.submit(tile.door());
            }
        });

        // Keyboard shortcuts.
        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {

            if (commandBox.isFocused()) {
                if (event.getCode() == KeyCode.ESCAPE) {
                    mapCanvas.requestFocus();
                    event.consume();
                }
                return;
            }

            if (controller.keyPressed(event.getCode())) {
                event.consume();
            }
        });

        // Update the action buttons.
        vm.getActions().addListener(
                (ListChangeListener<String>) change -> rebuildActions());

        // Update the inventory tree.
        vm.packProperty().addListener(
                (obs, oldValue, newValue) -> rebuildPack());

        rebuildActions();
        rebuildPack();
        redrawMap();

        javafx.application.Platform.runLater(mapCanvas::requestFocus);
    }

    private void redrawMap() {
        MapPainter.paint(mapCanvas, vm.mapProperty().get());
    }

    private void rebuildActions() {
        actionPane.getChildren().clear();

        for (String verb : vm.getActions()) {
            String label = Character.toUpperCase(verb.charAt(0))
                    + verb.substring(1);

            Button button = new Button(label);

            button.setOnAction(event -> {
                controller.submit(verb);
                mapCanvas.requestFocus();
            });

            actionPane.getChildren().add(button);
        }
    }

    private void rebuildPack() {
        PackNode pack = vm.packProperty().get();

        if (pack != null) {
            packTree.setRoot(treeItemFor(pack));
        }
    }

    private TreeItem<String> treeItemFor(PackNode node) {
        TreeItem<String> item = new TreeItem<>(node.label());

        for (PackNode child : node.children()) {
            item.getChildren().add(treeItemFor(child));
        }

        item.setExpanded(true);
        return item;
    }

    @FXML
    private void submitCommand() {
        controller.submit(commandBox.getText());
        commandBox.clear();
        mapCanvas.requestFocus();
    }

    @FXML
    private void quitGame() {
        controller.submit("quit");
    }
}
