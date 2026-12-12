package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;

public class FogOfWarRenderer implements TileRenderer {

    private final TileRenderer inner;

    public FogOfWarRenderer(TileRenderer inner) {
        this.inner = inner;
    }

    @Override
    public String name() {
        return "fog(" + inner.name() + ")";
    }

    @Override
    public boolean reveals(MapSnapshot.Tile tile) {
        return tile.here() || tile.seen() || tile.door() != null;
    }

    @Override
    public void drawTile(GraphicsContext gc, MapSnapshot.Tile tile,
                         double x, double y, double size) {

        if (reveals(tile)) {
            inner.drawTile(gc, tile, x, y, size);
        }
    }
}