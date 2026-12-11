package dungeonforge.gui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

public class MapPainter {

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

    public static void paint(Canvas canvas, MapSnapshot map) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.setFill(Palette.BACKGROUND);
        gc.fillRect(0, 0, width, height);

        if (map == null) return;

        Frame f = frameFor(map, width, height);
        double size = f.size();

        // Draw corridors first.
        gc.setStroke(Palette.CORRIDOR);
        gc.setLineWidth(Math.max(2, size * 0.12));

        for (MapSnapshot.Link link : map.links()) {
            gc.strokeLine(
                    f.left() + (link.x1() + 0.5) * size,
                    f.top() + (link.y1() + 0.5) * size,
                    f.left() + (link.x2() + 0.5) * size,
                    f.top() + (link.y2() + 0.5) * size
            );
        }

        // Draw room tiles.
        for (MapSnapshot.Tile tile : map.tiles()) {

            double x = f.left() + tile.x() * size;
            double y = f.top() + tile.y() * size;
            double inset = size * 0.12;
            double side = size - inset * 2;

            gc.setFill(tile.here() ? Palette.PLAYER
                    : !tile.seen() && tile.door() == null
                    ? Palette.UNKNOWN
                    : switch (tile.kind()) {
                case MONSTER -> Palette.MONSTER;
                case STAIRS -> Palette.STAIRS;
                case LOOT -> Palette.LOOT;
                case EMPTY -> Palette.ROOM;
            });

            gc.fillRoundRect(x + inset, y + inset,
                    side, side, 8, 8);

            // Highlight doors the player can use.
            if (tile.door() != null) {
                gc.setStroke(Palette.DOOR);
                gc.setLineWidth(2);
                gc.strokeRoundRect(x + inset, y + inset,
                        side, side, 8, 8);
            }

            String glyph = tile.here() ? "@"
                    : !tile.seen() && tile.door() == null ? "?"
                    : switch (tile.kind()) {
                case MONSTER -> "!";
                case STAIRS -> ">";
                case LOOT -> "$";
                case EMPTY -> ".";
            };

            gc.setFill(Palette.TEXT);
            gc.setFont(Font.font("Georgia",
                    FontWeight.BOLD, size * 0.42));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);

            gc.fillText(glyph,
                    x + size / 2,
                    y + size / 2);

            // Monster health bar.
            if (tile.kind() == MapSnapshot.Kind.MONSTER
                    && (tile.seen() || tile.here())) {

                double barWidth = side * 0.8;
                double barX = x + (size - barWidth) / 2;
                double barY = y + size * 0.77;

                gc.setFill(Palette.BACKGROUND);
                gc.fillRoundRect(barX, barY,
                        barWidth, 4, 4, 4);

                gc.setFill(Palette.HEALTH);
                gc.fillRoundRect(barX, barY,
                        barWidth * tile.monsterHealth(), 4, 4, 4);
            }
        }
    }
}