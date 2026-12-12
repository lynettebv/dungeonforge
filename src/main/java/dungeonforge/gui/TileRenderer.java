package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;

public interface TileRenderer {

    void drawTile(GraphicsContext gc, MapSnapshot.Tile tile,
                  double x, double y, double size);

    String name();

    default boolean reveals(MapSnapshot.Tile tile) {
        return true;
    }
}