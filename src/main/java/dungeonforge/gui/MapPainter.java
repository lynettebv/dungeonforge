package dungeonforge.gui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class MapPainter {

    private TileRenderer renderer = new TilesRenderer();

    public void setRenderer(TileRenderer renderer) {
        this.renderer = renderer;
    }

    public record Frame(double left, double top, double size) {
    }

    public static Frame frameFor(MapSnapshot map,
                                 double width, double height) {

        double padding = 24;

        double size = Math.max(1, Math.min(
                (width - padding * 2) / map.width(),
                (height - padding * 2) / map.height()
        ));

        double left = (width - map.width() * size) / 2;
        double top = (height - map.height() * size) / 2;

        return new Frame(left, top, size);
    }

    public static MapSnapshot.Tile tileAt(
            MapSnapshot map, double width, double height,
            double mouseX, double mouseY) {

        Frame f = frameFor(map, width, height);

        int x = (int) Math.floor((mouseX - f.left()) / f.size());
        int y = (int) Math.floor((mouseY - f.top()) / f.size());

        return map.at(x, y);
    }

    public void paint(Canvas canvas, MapSnapshot map) {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.setFill(Palette.BACKGROUND);
        gc.fillRect(0, 0, width, height);

        if (map == null) return;

        Frame f = frameFor(map, width, height);
        double size = f.size();

        // Draw visible corridors.
        gc.setStroke(Palette.CORRIDOR);
        gc.setLineWidth(Math.max(2, size * 0.12));

        for (MapSnapshot.Link link : map.links()) {

            MapSnapshot.Tile from = map.at(link.x1(), link.y1());
            MapSnapshot.Tile to = map.at(link.x2(), link.y2());

            if (from == null || to == null
                    || !renderer.reveals(from)
                    || !renderer.reveals(to)) {
                continue;
            }

            gc.strokeLine(
                    f.left() + (link.x1() + 0.5) * size,
                    f.top() + (link.y1() + 0.5) * size,
                    f.left() + (link.x2() + 0.5) * size,
                    f.top() + (link.y2() + 0.5) * size
            );
        }

        // Delegate visible tiles to the renderer.
        for (MapSnapshot.Tile tile : map.tiles()) {

            if (!renderer.reveals(tile)) continue;

            double x = f.left() + tile.x() * size;
            double y = f.top() + tile.y() * size;

            renderer.drawTile(gc, tile, x, y, size);
        }
    }
}