package dungeonforge.gui;

import dungeonforge.core.Player;
import dungeonforge.items.Item;

import java.util.ArrayList;
import java.util.List;

public record PackNode(String label, List<PackNode> children) {

    public PackNode {
        children = List.copyOf(children);
    }

    public boolean isLeaf() {
        return children.isEmpty();
    }

    public static PackNode of(Player player) {
        List<PackNode> nodes = new ArrayList<>();

        for (Item item : player.getInventory()) {
            String mark = "";

            if (item == player.getEquippedWeapon()) {
                mark = " (wielded)";
            } else if (item == player.getWornArmor()) {
                mark = " (worn)";
            }

            nodes.add(nodeFor(item, mark));
        }

        return new PackNode("Pack", nodes);
    }

    private static PackNode nodeFor(Item item, String mark) {
        List<PackNode> children = new ArrayList<>();

        item.children().forEachRemaining(
                child -> children.add(nodeFor(child, ""))
        );

        return new PackNode(item.describe() + mark, children);
    }
}
