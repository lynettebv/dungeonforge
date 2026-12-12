# Week 15 Evidence — MVC: Tidy the Debt, Then Put a Window on It

**Rule of the sheet:** every number goes next to the command that produced it. A number without
its command earns half marks. Run everything from the project root after `mvn -q compile`.
Each section says which tree to run it on. If you have already moved past that tree,
`git stash`, check out the commit, measure, and come back.

```bash
J() { jshell --class-path target/classes "scripts/$1" 2>/dev/null; }      # run one .jsh script
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough15.txt 2>/dev/null; }
```

---

## 0. Part 0 — does JavaFX work on your machine? (starter)

```bash
mvn javafx:run
```

**0.1** Copy the second line of the window.

> JavaFX 21.0.5+1 on Java 26.0.2.1

**0.2** JavaFX is not part of the JDK. Which two lines of `pom.xml` bring it in, and why does the
same `pom.xml` work on Windows, macOS and Linux?

> Lines 27 and 32 of pom.xml bring in JavaFX through the javafx-controls and javafx-fxml dependencies. 
> The same pom.xml works on Windows, macOS, and Linux because Maven automatically downloads
> the appropriate JavaFX libraries for the operating system.

---

## 1. BEFORE US-12.1 — the compass (starter)

```bash
J compass.jsh
grep -n '"ease"' src/main/java/dungeonforge/generate/LevelGenerator.java
```

**1.1** Write the four numbers and the line number.

> J compass.jsh: doors 3046, wrong-way-back 380, levels 200, undrawable 149.
> grep -n '"ease"' src/main/java/dungeonforge/generate/LevelGenerator.java: line 91.

**1.2** 380 doors lead back the wrong way. Using the line you found, say which direction they
lead back, and what a player feels.

> The typo "ease" instead of "east" causes east-facing doors to lead back south instead of west because 
> the default case returns "south". A player who travels east and then west cannot reliably return to the room 
> they started in, making navigation confusing.

**1.3** Week 10 has a test called `everyDoorLeadsBothWays`. It passes on this tree. Read it and say
in one sentence why it cannot catch this bug.

> The test uses containsValue(from) to check whether a return door exists, but it does not verify
> that the return door is in the correct opposite direction.

**1.4** 149 of 200 levels are "undrawable": no flat grid puts every room on its own square with
every door one step in its direction. Which shape is undrawable even with the typo fixed, and why?

> The ring is undrawable because every room connects to the next room heading north, 
> including the last room connecting back to the first. 
> On a flat grid, moving north repeatedly cannot bring you back to your starting square.
---

## 2. BEFORE US-12.2 — the small debts (end of US-12.1)

```bash
J compass.jsh
printf 'look\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c '] >'
J dice.jsh
J meter.jsh
```

**2.1** Write the compass line, then the three results.

> J compass.jsh: doors 3010, wrong-way-back 0, levels 200, undrawable 0.
>
> printf 'look\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c '] >': 0
>
> J dice.jsh: crypt_warden attack 9, hoarfrost_elk attack 5.
>
> J meter.jsh: warnings 1.


**2.2** Three commands went in and the console showed `0` prompts. `Main` calls `session.prompt()`
on every pass. Where does the prompt go?

> Main calls session.prompt() but ignores its return value. 
> The prompt string is returned but never printed to the console. 
> System.out.flush() only flushes existing output and does not print the prompt.

**2.3** `crypt_warden` is `2d6+3`. What is the true average, and where did the missing point go?

> The true average is 2 * 3.5 + 3 = 10. 
> The missing point comes from rounding down the average of each die before multiplying, 
> resulting in 2 * 3 + 3 = 9.

**2.4** Week 12's test asserts that the warden's attack is 9. After US-12.2 it asserts 10. Was the
old test wrong, or was it right about a different program?

> The old test correctly described the behavior of the program at the time, 
> but it pinned a bug rather than the intended behavior. 
> The expected value of 10 reflects the corrected calculation.

**2.5** After US-12.2, run the three commands again.

> printf 'look\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c '] >': 3
>
> J dice.jsh: crypt_warden attack 10, hoarfrost_elk attack 6.
>
> J meter.jsh: warnings 2.

---

## 3. BEFORE US-12.3 — can the game be won? (end of US-12.2)

```bash
ALL() { find src/main/java -name '*.java' -exec python3 scripts/codeonly.py {} \; ; }
ALL | grep -c 'EventType.DELVE_SURVIVED'
WALK | grep -c 'VICTORY'
WALK | tail -6
```

**3.1** Write the two numbers and paste the tail.

```
0
0

You lay down your pack.
=== YOU leave the dungeon behind === 'quests' for your record, or 'quit'.

Delver  HP 39/80  ATK 15  DEF 9  Gold 894  XP 447  Carry 19.6/60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)  wearing Scorched Plate
Actions this session: 108   |   undo stack depth: 25
```

**3.2** After US-12.3, the same three commands.

```
1
1

[Game Over | HP 39/80] > 
  You lay down your pack.

  Delver  HP 39/80  ATK 15  DEF 9  Gold 1114  XP 447  Carry 19.6/60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)  wearing Scorched Plate
  Actions this session: 108   |   undo stack depth: 25
```

**3.3** `AchievementSystem` and `CombatLog` both handle `DELVE_SURVIVED`, and neither changed in
US-12.3. What does that tell you about the Observer pattern you built in Week 5?

> This demonstrates loose coupling in the Observer pattern. 
> By adding a publisher for DELVE_SURVIVED, both AchievementSystem and CombatLog 
> can respond to the event without needing any changes to their existing code.
---

## 4. Observer — US-12.4 (measure 4.1 on the end of US-12.3, before any code)

```bash
J transcript.jsh
WALK | md5sum
```

**4.1** Write both.

> Transcript lines: 388
> Repeated lines: 51
> MD5: 3d9fb633089ea41a9c42093ab4a45530

**4.2** 51 lines repeat the line before them. Open `GameSession.TranscriptRecorder` and name the
missing line. Which events trigger it?

> The missing line is `formatter.clear();` before `formatter.onEvent(event);`. 
> PLAYER_HEALED, XP_GAINED, and GOLD_GAINED return null, causing the previous message to be added again.

**4.3** After US-12.4, the same two commands.

> transcript lines 338   
> repeated-in-a-row 1 
> 3d9fb633089ea41a9c42093ab4a45530 *-

**4.4** One repeat is left. Find it and say whether it is a bug.

> "Frost Wight is now hunting." is repeated. 
> It appears to be two actual state-change events rather than a transcript bug.

**4.5** The transcript lost 50 lines and the console printed the same bytes. Why did the console
never have the bug?

> The console already cleared its formatter between events, preventing old messages from being printed again.

**4.6** `GameViewModel` refreshes on `TURN_ENDED` and on nothing else, even though a fight
publishes a dozen events. Give the reason in terms of what a refresh in the middle of a turn
would show.

> Refreshing mid-turn could show incomplete changes to HP or game state. 
> Waiting for TURN_ENDED ensures the view shows the completed turn.

---

## 5. Composite — the window (end of US-12.5)

```bash
G=src/main/java/dungeonforge/gui
for f in DungeonView MapPainter; do
  python3 scripts/codeonly.py $G/$f.java | grep -c 'GameSession\|runLine\|getPlayer\|getContext\|dungeonforge.core'; done
find src/main/java -name '*.java' ! -path '*/gui/*' -exec python3 scripts/codeonly.py {} \; | grep -c 'import javafx'
mvn javafx:run
```

**5.1** Write the three numbers.

> 0, 0, 0

**5.2** Play `walkthrough15.txt` in the window: arrows/WASD and Space where you can, a click on a
gold square at least once, typing only where you must. Count each.

> Keyboard shortcuts: 5
> Mouse clicks: 1
> Typed commands: 4

**5.3** Two classes could be called "the controller" this week. Name both, and say which one MVC
means.

> DungeonView is the FXML controller, while PlayController is the MVC controller 
> because it translates player input into game commands.

**5.4** The pack panel is a `TreeView`, and `PackNode` builds it with one recursive method that
never asks what kind of item it is holding. Which Week 13 method makes that possible, and what does
a locked chest show?

> Item.children() allows PackNode to recursively build the inventory tree without checking item types.
> A locked chest appears as a leaf with no visible children.

---

## 6. Strategy — controller and look (end of US-12.6)

```bash
diff <(git show <your-US-12.5-sha>:src/main/java/dungeonforge/gui/MapPainter.java | sed -n '/void drawTile/,/^    }/p') \
     <(sed -n '/void drawTile/,/^    }/p' src/main/java/dungeonforge/gui/TilesRenderer.java)
python3 scripts/codeonly.py src/main/java/dungeonforge/gui/DungeonView.java | grep -c 'PlayController\|ReplayController'
mvn javafx:run -Djavafx.args="--replay=scripts/walkthrough15.txt"
```

**6.1** How many lines does the `diff` print, and what is the one difference?

> The diff prints 62 lines because my original tile drawing code was inside paint(). 
> The drawing logic was moved into TilesRenderer.drawTile() without changing its behavior.

**6.2** Write the grep count.

> 0

**6.3** In the window: press Space sixty times. Which level and which mode are you in? Switch to
`play` and press an arrow. What happens, and which pattern decided it?

> After switching to play, the arrow key moved the player instead of advancing the replay. 
> The Strategy pattern allows the controller to change while keeping the same game session. 
> I finished the game manually and won!!
> 
>
### GUI Victory Screenshot

![DungeonForge Victory](screenshots/DungeonVictory.png)

**6.4** `FogOfWarRenderer` holds another `TileRenderer` and adds a rule in front of it. Which
earlier pattern is that shape, and what is it doing differently from the Week 9 one?

> This is the Decorator pattern. Week 9 added abilities to items,
> while FogOfWarRenderer restricts which rooms the inner renderer displays.

---

## 7. The receipt — what did a whole GUI cost the model? (end of US-12.6)

```bash
git diff --stat <your-US-12.3-sha> -- src/main/java ':!src/main/java/dungeonforge/gui'
ls src/main/java/dungeonforge/gui | wc -l
bash scripts/verify_wk15.sh | tail -1
```

**7.1** Paste the `--stat` output and the two other results.

> src/main/java/dungeonforge/events/EventType.java    | 3 ++-
> src/main/java/dungeonforge/session/GameSession.java | 2 ++
> 2 files changed, 4 insertions(+), 1 deletion(-)

> GUI files: 15
> Verification: 55 / 55

**7.2** Of those 12 lines, how many are comments, and what do the rest do?

> My implementation had 4 insertions and 1 deletion, with no added comments. 
> The changes introduce and publish TURN_ENDED and fix the transcript recorder.

---

## 8. The honest accounting

**8.1** One thing MVC bought, with a number from §7. One thing it cost, with a number from §5
or §4.

> MVC allowed me to add 15 GUI files with only 5 changed lines in the model. 
> It cost additional code and testing, including the 22 new tests for the ViewModel in US-12.4.

**8.2** Hours per story, actual:

| Story | Points | Hours |
|---|---|---|
| US-12.1 | 3 | 1.5 |
| US-12.2 | 2 | 1 |
| US-12.3 | 2 | 1 |
| US-12.4 | 3 | 2 |
| US-12.5 | 3 | 2.5 |
| US-12.6 | 3 | 2 |

**8.3 Retro line.** One sentence: what would you tell yourself on day one of this course?

>️ I would tell myself to not get overwhelmed and just keep chugging along 
> no matter what without letting myself get so behind!
