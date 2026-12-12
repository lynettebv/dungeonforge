package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

public class AsciiRenderer implements TileRenderer {

    @Override
    public String name() {
        return "ascii";
    }

    @Override
    public void drawTile(GraphicsContext gc, MapSnapshot.Tile tile,
                         double x, double y, double size) {

        boolean unknown = !tile.seen() && tile.door() == null;

        String glyph = tile.here() ? "@"
                : unknown ? "?"
                : switch (tile.kind()) {
            case MONSTER -> "!";
            case STAIRS -> ">";
            case LOOT -> "$";
            case EMPTY -> ".";
        };

        gc.setFill(tile.here() ? Palette.PLAYER
                : unknown ? Palette.DOOR
                : switch (tile.kind()) {
            case MONSTER -> Palette.MONSTER;
            case STAIRS -> Palette.STAIRS;
            case LOOT -> Palette.LOOT;
            case EMPTY -> Palette.TEXT;
        });

        gc.setFont(Font.font("Consolas",
                FontWeight.BOLD, size * 0.55));

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        gc.fillText(glyph, x + size / 2, y + size / 2);
    }
}