# DungeonForge

CIS-18 semester project — a turn-based dungeon crawler built one design pattern at a time.

Textbook: Freeman & Robson, *Head First Design Patterns*, 2nd ed.

## Status

**Week 15 — Complete (v0.15.0).** A fully playable dungeon crawler with a
JavaFX GUI, combat, inventory, quests, achievements, replay mode,
and interchangeable map styles.

All 282 tests and 55 verification checks pass.

## Run it

Requires **JDK 21**.

`mvn test`
`mvn exec:java`
`mvn javafx:run`
`mvn javafx:run -Djavafx.args="--replay=scripts/walkthrough15.txt"`

## Project process

| Thing | Where |
|---|---|
| Definition of Done | `docs/definition-of-done.md` *(supplied)* |
| Product backlog | `docs/backlog.md` *(supplied)* and GitHub Issues |
| This week's sprint | `docs/sprint-00-plan.md` *(supplied)* |
| Next week's sprint | `docs/sprint-01-plan.md` *(supplied)* |
| Board | GitHub Projects |
| Retrospectives | `docs/retro/` |
| Backlog seeding | `bash scripts/seed-backlog.sh` |

### Branch naming

```
week-NN-pattern     pattern work        e.g. week-03-singleton
feature/<name>      a capability
fix/<name>          a defect
chore/<name>        build, CI, tooling
docs/<name>         documentation
```

### Commit messages

[Conventional Commits](https://www.conventionalcommits.org/): `feat:` `fix:` `docs:`
`test:` `refactor:` `chore:`

### The weekly loop

1. Pull the top story off the Sprint Backlog
2. `git switch -c week-NN-pattern`
3. Build it in small commits
4. Open a PR — the template *is* the Definition of Done
5. Wait for CI to go green
6. Self-review, merge, tag
7. Retro

## Pattern map

## Pattern map

| Week | Pattern | Where it lives | Why it fits |
|---|---|---|---|
| 3 | Singleton | GameConfig, RandomSource | Provides one shared configuration and random source. |
| 4 | Factory Method / Abstract Factory | RoomPopulator, MonsterFactory, ThemeKit | Separates object creation from game logic. |
| 5 | Strategy / Observer | CombatStrategy, EventBus | Allows interchangeable monster behaviors and event notifications. |
| 7 | Command | Command, CommandHistory | Encapsulates actions and supports undo and replay. |
| 8 | State | GameState, MonsterState | Changes behavior based on the current state. |
| 9 | Decorator | WeaponDecorator | Adds enchantments without creating extra weapon subclasses. |
| 10 | Template Method | LevelGenerator | Shares generation steps while allowing different dungeon layouts. |
| 12 | Adapter / Facade | LegacyBestiaryAdapter, GameSession | Supports legacy data and simplifies game access. |
| 13 | Composite / Iterator | Item, Chest, CompositeIterator | Handles nested containers and traverses their contents. |
| 14 | Pipeline / Proxy | DamagePipeline, LockedChest | Processes damage in steps and controls chest access. |
| 15 | MVC (compound) | GameSession, GameViewModel, DungeonView, GameController, TileRenderer | Separates game logic, display, and input while supporting interchangeable controllers and renderers. |

## Final Gameplay

### DungeonForge — Into the Rose-Tinted Abyss

![DungeonForge Victory](docs/screenshots/DungeonVictory.png)
