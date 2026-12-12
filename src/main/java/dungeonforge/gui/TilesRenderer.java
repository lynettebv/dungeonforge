package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

public class TilesRenderer implements TileRenderer {

    @Override
    public String name() {
        return "tiles";
    }

    @Override
    public void drawTile(GraphicsContext gc, MapSnapshot.Tile tile,
                         double x, double y, double size) {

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