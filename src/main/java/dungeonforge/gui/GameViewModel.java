package dungeonforge.gui;

import dungeonforge.core.Player;
import dungeonforge.core.Room;
import dungeonforge.core.DungeonLevel;
import dungeonforge.commands.GameContext;
import dungeonforge.events.*;
import dungeonforge.session.GameSession;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class GameViewModel implements GameEventListener {

    private GameSession session;
    private int refreshCount;

    private final CombatLog formatter = new CombatLog(1);

    private final Set<Room> seen =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper location = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper mode = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper stats = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper gear = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper outcome = new ReadOnlyStringWrapper("");

    private final ReadOnlyIntegerWrapper hp = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper maxHp = new ReadOnlyIntegerWrapper();

    private final ReadOnlyBooleanWrapper over = new ReadOnlyBooleanWrapper();
    private final ReadOnlyBooleanWrapper running = new ReadOnlyBooleanWrapper();

    private final ReadOnlyObjectWrapper<MapSnapshot> map =
            new ReadOnlyObjectWrapper<>();

    private final ReadOnlyObjectWrapper<PackNode> pack =
            new ReadOnlyObjectWrapper<>();

    private final ObservableList<String> log =
            FXCollections.observableArrayList();

    private final ObservableList<String> actions =
            FXCollections.observableArrayList();

    private final ObservableList<String> readOnlyLog =
            FXCollections.unmodifiableObservableList(log);

    private final ObservableList<String> readOnlyActions =
            FXCollections.unmodifiableObservableList(actions);

    private final DoubleBinding hpFraction =
            Bindings.createDoubleBinding(
                    () -> maxHp.get() == 0
                            ? 0.0
                            : (double) hp.get() / maxHp.get(),
                    hp, maxHp
            );

    public void watch(GameSession session) {
        if (this.session != null) {
            this.session.getBus().unsubscribe(this);
        }

        this.session = session;
        seen.clear();
        log.setAll(session.transcript());

        session.getBus().subscribe(this);
        refresh();
    }

    @Override
    public void onEvent(GameEvent event) {
        formatter.onEvent(event);

        log.addAll(formatter.getLines());
        formatter.clear();

        if (session != null && event.getType() == EventType.TURN_ENDED) {
            refresh();
        }
    }

    private void refresh() {
        refreshCount++;

        GameContext ctx = session.getContext();
        Player player = session.getPlayer();
        Room current = ctx.getCurrentRoom();
        DungeonLevel level = session.getWorld().levelContaining(current);

        seen.add(current);

        title.set("DungeonForge");
        location.set("Level " + level.getDepth()
                + " - " + level.getThemeName()
                + " - " + current.getId());

        mode.set(ctx.getState().name());
        hp.set(player.getHp());
        maxHp.set(player.getMaxHp());

        stats.set("ATK " + player.getAttackPower()
                + " | DEF " + player.getDefense()
                + " | Gold " + player.getGold()
                + " | XP " + player.getXp());

        gear.set(
                (player.getEquippedWeapon() == null
                        ? "Unarmed"
                        : player.getEquippedWeapon().getName())
                        + " | "
                        + (player.getWornArmor() == null
                        ? "No armor"
                        : player.getWornArmor().getName())
        );

        running.set(ctx.isRunning());
        over.set(ctx.getState().isTerminal() || !ctx.isRunning());

        outcome.set(ctx.isWon() ? "won"
                : !player.isAlive() ? "died"
                : over.get() ? "left"
                : "");

        List<String> verbs = ctx.allowedVerbs();

        List<String> available = verbs.stream()
                .filter(v -> !List.of(
                        "north", "south", "east", "west", "down"
                ).contains(v))
                .toList();

        if (!actions.equals(available)) {
            actions.setAll(available);
        }

        MapSnapshot snapshot =
                MapSnapshot.of(level, current, seen, verbs);

        if (!snapshot.equals(map.get())) {
            map.set(snapshot);
        }

        PackNode inventory = PackNode.of(player);

        if (!inventory.equals(pack.get())) {
            pack.set(inventory);
        }
    }

    public int refreshCount() {
        return refreshCount;
    }

    public ObservableList<String> getLog() {
        return readOnlyLog;
    }

    public ObservableList<String> getActions() {
        return readOnlyActions;
    }

    public DoubleBinding hpFractionBinding() {
        return hpFraction;
    }

    public ReadOnlyStringProperty titleProperty() {
        return title.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty locationProperty() {
        return location.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty modeProperty() {
        return mode.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty statsProperty() {
        return stats.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty gearProperty() {
        return gear.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty outcomeProperty() {
        return outcome.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty hpProperty() {
        return hp.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty maxHpProperty() {
        return maxHp.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty overProperty() {
        return over.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty runningProperty() {
        return running.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<MapSnapshot> mapProperty() {
        return map.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<PackNode> packProperty() {
        return pack.getReadOnlyProperty();
    }
}
