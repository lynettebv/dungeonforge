package dungeonforge.commands;

import dungeonforge.factory.BossRoomPopulator;
import dungeonforge.items.Item;
import dungeonforge.items.Key;
import dungeonforge.items.LockedChest;

/**
 * unlock [name] -- tries every key the player carries on the first locked chest in the room
 * whose name matches. This is the one command that is allowed to know LockedChest exists.
 */
public class UnlockCommand extends AbstractCommand {

    public UnlockCommand(GameContext ctx, String args) { super(ctx, args); }

    @Override
    protected boolean doExecute() {
        LockedChest target = null;
        for (Item i : room().getFloorItems()) {
            if (i instanceof LockedChest lc && lc.isLocked() && matches(lc)) { target = lc; break; }
        }
        // US-12.3: Search the pack if no locked chest is found on the floor.
        if (target == null) {
            for (Item i : player().getInventory()) {
                if (i instanceof LockedChest lc && lc.isLocked() && matches(lc)) {
                    target = lc;
                    break;
                }
            }
        }
        if (target == null) {
            bus().message("There is nothing locked here.");
            return false;
        }
        for (Item i : player().getInventory()) {
            if (i instanceof Key k && target.unlock(k)) {
                bus().message("The " + k.getName() + " turns. The " + target.getName() + " opens.");

                // US-12.3: Opening the Tyrant's hoard wins the game.
                if (BossRoomPopulator.HOARD_LOCK.equals(k.opens())) {
                    ctx.claimVictory(target.getValue());
                }

                return true;
            }
        }
        bus().message("You have no key that fits the " + target.getName() + ".");
        return false;
    }

    private boolean matches(Item i) {
        return args.isBlank() || i.getName().toLowerCase().contains(args.toLowerCase());
    }

    @Override public String getDescription() { return ("unlock " + args).trim(); }
}
