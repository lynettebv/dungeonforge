# Week 14 Evidence — Pipeline and Proxy

**Rule of the sheet:** every number goes next to the command that produced it. A number without
its command earns half marks. Run everything from the project root after `mvn -q compile`.

Two helpers used throughout. Paste them into your shell once:

```bash
ALL()  { find src/main/java -name '*.java' -exec python3 scripts/codeonly.py {} \; ; }
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough14.txt 2>/dev/null; }
```

`ALL` prints every production file with comments stripped. `WALK` plays a fixed 113-command game
on the default seed: it explores every level, picks up armor and potions, tries to wear the
armor, fights its way to the boss room and tries to open the hoard.

---

## 0. The Sprint 10 carry-over (US-10.4) — on the starter, before any code

```bash
ALL | grep -c 'of(EventType.LEVEL_ENTERED'     # publishers
ALL | grep -c 'case LEVEL_ENTERED'             # consumers
ALL | grep -c 'of(EventType.DELVE_SURVIVED'    # publishers
ALL | grep -c 'case DELVE_SURVIVED'            # consumers
python3 scripts/codeonly.py src/main/java/dungeonforge/core/GameWorld.java | grep -c 'populatorFor('
WALK | grep -c 'Deep Delver'
jshell --class-path target/classes scripts/heavytake.jsh 2>/dev/null
```

**0.1** Write the six numbers and the `heavytake` line.

> 0, 2, 0, 2, 1, 0 , floor 1 -> 0   carried false 

**0.2** The walkthrough reaches level 4. Why does it never print "Deep Delver"?

> AchievementSystem unlocks it inside `case LEVEL_ENTERED`, and nothing publishes that event:
> two consumers, zero publishers. The code that awards the Deep Delver has never run.

**0.3** `populatorFor(` appears once in `GameWorld`. Is that one a call or a declaration, and what
does that tell you?

> Declaration. One occurrence that is the declaration means zero callers: dead code, left behind when
> levelGenerator took over the choice in Week 10.

**0.4** `heavytake` puts a 99kg anvil on the floor and types `take anvil`. Your pack holds 60kg.
Where is the anvil afterwards? Open `TakeCommand.doExecute` and name the two lines that are in
the wrong order.

> Nowhere. The floor goes from 1 item to 0 and the player isn't carrying it. `it.remove()` runs
> inside the search loop, and the `canCarry` check that can refuse comes after it. The refusal returns false with
> the item already gone. Sprint 10's test checked that the player did not get the item and never checked the room.

**0.5** After US-10.4, run everything again and write the results. Which number did not move,
and why is that acceptable this sprint?

> 1, 2, 0, 2, 0, 0, floor 1 -> 1 carried false
> The number of DELVE_SURVIVED publishers remained at 0. This is acceptable because US-10.4 focuses on
> publishing LEVEL_ENTERED, fixing the take command, and removing unused code. Publishing DELVE_SURVIVED
> is outside the scope of this sprint. The consumer counts also remained unchanged because the existing consumers 
>did not need to be modified.

---

## 1. BEFORE the pipeline — where is damage decided? (starter or end of US-10.4)

```bash
C=src/main/java/dungeonforge/core/Combat.java
python3 scripts/codeonly.py $C | grep -c 'takeDamage('
python3 scripts/codeonly.py $C | grep -c 'damageFrom'
python3 scripts/codeonly.py $C | grep -c '0\.8'
WALK > /tmp/before-11.1.txt
grep -c 'you for' /tmp/before-11.1.txt                                        # blows landed on you
grep -o 'you for [0-9]*' /tmp/before-11.1.txt | awk '{s+=$3} END{print s}'    # total damage
grep -c 'You die in the dark' /tmp/before-11.1.txt
```

**1.1** Write the six numbers.

> 3, 3, 1, 30, 247, 2 (death is printed once by event & once in epilogue)

> During my BEFORE evidence measurements, I discovered that my LevelGenerator.java used "east" in opposite(),
> while the supplied Week 14 starter used "ease". This difference changed the dungeon layout despite using the same seed. 
> Temporarily matching the starter reproduced the expected 30 blows, 247 total damage, and 2 death messages. 
> It also produced 2 occurrences of Deep Delver after US-10.4.

**1.2** Open `Combat.monsterActs`. A melee blow and a ranged blow are computed in two different
`case` arms. List every rule about damage you can find in `Combat`, and say which arm applies it.

> 1. State damage multiplier: applied to both melee and ranged attacks through damageFrom().
> 2. Minimum damage of 1 using Math.max(): applied to both attacks through damageFrom().
> 3. Ranged damage multiplier of 0.8: applied only to ranged attacks.
> 4. A second minimum damage check of 1: applied only to ranged attacks after the ranged multiplier.
>
> These four rules are spread across two case arms and a helper method, making the order of the damage calculations 
> dependent on how the code is structured.

**1.3** If you had to add "defense reduces damage" today, how many places in `Combat` would you
edit?

> Two places: the melee attack arm and the ranged attack arm. Alternatively, I could modify damageFrom() in one place, 
> but that would cause the ranged multiplier to be applied after defense. The current structure does not make the order of the damage rules explicit.

---

## 2. BEFORE — the number on the status line (starter or end of US-11.1)

```bash
ALL | grep 'getDefense()' | grep -vc 'public int getDefense'    # who reads defense
ALL | grep -c 'instanceof Armor'                                # who knows what armor is
grep -c 'cannot equip' /tmp/before-11.1.txt                     # armor the walkthrough tried to wear
grep 'DEF' /tmp/before-11.1.txt | tail -1
```

**2.1** Write the three numbers and paste the status line.

> 0, 0, 3, Delver  HP 0/80  ATK 15  DEF 3  Gold 688  XP 344  
> Carry 21.9/60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)

**2.2** The status line says `DEF 3`. What has that 3 done for the player in eleven weeks?
Answer with a number from 2.1.

> Nothing. There are 0 readers of getDefense(), meaning the player's defense 
> of 3 has never been used to reduce incoming damage.

**2.3** Every theme kit creates an `Armor`. What can a player do with one?

> The player can pick up armor, carry it in their inventory, and drop it, but cannot equip it. 
> It takes up space in the player's carrying capacity without providing any defensive benefit.

---

## 3. BEFORE — the sword you can put down and keep swinging (starter or end of US-11.1)

```bash
printf 'equip sword\ndrop sword\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c 'wielding'
```

**3.1** Write the number. What should it be?

> 2 (status line and epilogue both say wielding Notched Shortsword) - should be 0, sword on the floor

**3.2** Which command forgot something, and what?

> DropCommand removes item from inventory and never un-equips it. Player.equippedWeapon still points at an item
> the player no longer carries.

---

## 4. AFTER US-11.1 — the receipt for "nothing changed"

```bash
python3 scripts/codeonly.py $C | grep -c 'takeDamage('
python3 scripts/codeonly.py $C | grep -c 'damageFrom'
python3 scripts/codeonly.py $C | grep -c '0\.8'
WALK > /tmp/after-11.1.txt
diff /tmp/before-11.1.txt /tmp/after-11.1.txt | wc -l
ls src/main/java/dungeonforge/damage | wc -l
mvn -q test; grep -h 'Tests run:' target/surefire-reports/*.txt | awk -F'[:,]' '{s+=$2} END{print s}'
```

(If your `/tmp/before-11.1.txt` was taken on the *starter*, re-take it at your US-10.4 commit:
US-10.4 adds three `== Level` lines, and those are not this story's doing.)

**4.1** Write the seven numbers.

> 2, 0, 0, (file written), 0, 6, 196

**4.2** `diff` printed 0 lines over a 419-line transcript with 30 blows in it. What does that
prove, and what does it not prove?

> It proves that the pipeline calculates the same damage as the original implementation
> for all 30 blows in this walkthrough. However, it does not prove that every possible attack
> would produce the same result. The 240-case comparison test provides additional coverage by testing 3 states, 
> 40 attack values, and 2 attack types.

**4.3** Six new files and `Combat` got one line shorter. Was that a good trade *so far*?
Be honest; §5 will change your answer.

> Not really. We added six new files to accomplish what two case arms and a helper method were already doing,
> without changing the game's behavior. However, separating the damage rules should
> make it easier to add new rules without modifying Combat.java.

---

## 5. AFTER US-11.2 — one class and one line

Do this in order. After T3 (the step is registered) and **before** you edit any test:

```bash
mvn -q test 2>&1 | grep -c 'ERROR\]   '      # failing tests
```

Then finish the story and run:

```bash
git diff --stat <your-US-11.1-sha> -- src/main/java/dungeonforge/core/Combat.java | wc -l
python3 scripts/codeonly.py src/main/java/dungeonforge/damage/DamagePipeline.java | grep -c 'new DefenseStep()'
WALK > /tmp/after-11.2.txt
grep -c 'you for' /tmp/after-11.2.txt
grep -o 'you for [0-9]*' /tmp/after-11.2.txt | awk '{s+=$3} END{print s}'
grep -c 'You die in the dark' /tmp/after-11.2.txt
grep -c 'cannot equip' /tmp/after-11.2.txt
grep 'DEF' /tmp/after-11.2.txt | tail -1
printf 'equip sword\ndrop sword\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c 'wielding'
```

**5.1** How many tests failed the moment defense started working? Name them.

> 1 test failed: theStandardPipelineListsItsRulesInOrder. 
> This test still expected the original three damage steps instead of the four steps that now include DefenseStep.

**5.2** Every monster blow in the game just got 3 points weaker and 195 of 196 tests did not
notice. Is that good news or bad news?

> Both. It is good because the existing pipeline tests create their own pipelines, so adding a new damage rule
> does not break them. However, it is also bad because the previous tests did not verify 
> how much damage the player actually receives during a real fight.

**5.3** Write the eight numbers from the second block and paste the status line.

> 0, 1, 33, 59, 0, 0
> Delver  HP 46/80  ATK 15  DEF 12  Gold 860  XP 430  Carry 33.4/60.0kg  
> wielding Notched Shortsword [dmg 5] (2.5kg, 25g) wearing Direwolf pup
> 0

**5.4** Same 113 commands. Before: 30 blows, 247 damage, dead in the boss room. After: 33 blows,
59 damage, alive. Why are there *more* blows?

> Before defense was implemented, the player died before finishing the boss fight. 
> Now that defense and armor reduce incoming damage, the player survives long enough to finish the fight
> and receive three additional blows.

**5.5** `git diff --stat` on `Combat.java` printed nothing. Finish this sentence with numbers:
"Adding the defense rule cost ___ new class(es) and ___ changed line(s) in the pipeline, and ___
line(s) in `Combat`."

> Adding the defense rule cost 1 new class (DefenseStep), 1 additional line in DamagePipeline.standard(), 
> and 0 changed lines in Combat.java.

**5.6** 33 blows cost 59 points, under 2 a blow, with `DEF 12`. Which step is doing most of the
work now, and is that a pattern problem or a numbers problem?

> MinimumDamageStep is doing most of the work because defense reduces most attacks to less than 1 damage. 
> This is a game balance problem rather than a design pattern problem because armor values of 5–9
> are relatively high compared to attack values of 5–15. The pipeline makes it easier to adjust individual damage rules
> without modifying Combat.java.

---

## 6. BEFORE the proxy — who looks inside a chest? (end of US-11.2)

```bash
find src/main/java -name '*.java' ! -name Chest.java ! -name Item.java \
  -exec python3 scripts/codeonly.py {} \; | grep -c '\.children()\|\.getContents()'
ALL | grep -c 'instanceof Chest'
jshell --class-path target/classes scripts/worldcount.jsh 2>/dev/null
```

**6.1** Write the two counts and the `worldcount` line.

> 5, 3, loot 35  monsters 26  boss-room getChests 1

**6.2** Five call sites read a chest's contents. Name the files they are in.

> - CompositeIterator.java: 1 call site.
> - TurnSnapshot.java: 3 call sites (one during capture and two during restore).
> - CommandParser.java: 1 call site in the look command.

**6.3** Prediction, before you code: three places ask `instanceof Chest`. A `LockedChest` will
*not* be a `Chest`. What will each of those three places do when it meets one?

> All three places will skip LockedChest because it implements Item rather than extending Chest.
>
> - Room.getChests() will not return the locked chest.
> - The look command will not recognize it as a chest or display its contents through the existing chest-specific code.
> - TurnSnapshot will not capture its contents, meaning undo will not restore them.

---

## 7. AFTER US-11.3 — the receipt, and the blind spots

```bash
for f in core/CompositeIterator commands/TakeCommand core/Room; do
  git diff --stat <your-US-11.2-sha> -- src/main/java/dungeonforge/$f.java | wc -l; done
for f in $(find src/main/java -name '*.java' ! -name LockedChest.java); do
  python3 scripts/codeonly.py $f | grep -q LockedChest && basename $f; done | sort
jshell --class-path target/classes scripts/worldcount.jsh 2>/dev/null
WALK | grep -n "Tyrant's"
find src/main/java -name '*.java' | wc -l
bash scripts/verify_wk14.sh | tail -1
```

**7.1** Write the three diff counts and the list of files.

> 0, 0, 0
>BossRoomPopulator.java 
>TurnSnapshot.java
>UnlockCommand.java

**7.2** `take` cannot reach inside a locked hoard and `TakeCommand.java` did not change. Explain
how, naming the one method that makes it true.

> TakeCommand uses room.contents(), which uses CompositeIterator to traverse items through children(). 
> LockedChest.children() returns an empty iterator while the chest is locked, so CompositeIterator 
> cannot access the items inside it. TakeCommand does not need to know whether the chest is locked.

**7.3** Paste the `worldcount` line. Loot went from 35 to ___ and monsters from 26 to ___.
Account for the loot change item by item, and say what the monster number proves.

> loot 34  monsters 26  boss-room getChests 0

> Loot went from 35 to 34 because two items are hidden inside the locked hoard (-2), and one key was added (+1). 
> The monster count remained at 26 because placing the key did not require a random roll, 
> so the existing random sequence was not disturbed.

**7.4** `boss-room getChests` went from 1 to 0, and the hoard is still on the floor. Was your
6.3 prediction right? Is this a bug today?

> Yes, my prediction was correct. getChests() checks instanceof Chest, 
> and LockedChest implements Item rather than extending Chest. 
> This is not currently a bug because look now handles other containers separately. 
> However, it could become a problem if a future developer assumes getChests() returns every container in the room.

**7.5** Paste the `WALK | grep` output. Which line shows protection and which shows the proxy
getting out of the way?

```
264:  You take Tyrant's Key.
396:  On the floor: Tyrant's Hoard (locked, 11.5kg)
399:  The Tyrant's Key turns. The Tyrant's Hoard opens.
403:  On the floor: Tyrant's Hoard (11.5kg, 400g, 2 items)
408:  You take Tyrant's Hoard.
```
> Line 396 demonstrates protection because the locked chest hides its contents, value, and item count.
> ine 403 shows the proxy getting out of the way because the unlocked chest now displays
> the information provided by the real Chest object.


**7.6** The "locked" line says `11.5kg`. An empty chest weighs 5.0kg. What did the proxy just tell a
player who has not found the key, and is that a defect?

> > Since an empty chest weighs 5.0kg and the locked chest weighs 11.5kg, 
> the player knows that there are 6.5kg of contents inside without opening it. 
> This is an information leak, but it is not a defect according to our acceptance criteria
> because the proxy is required to report the actual weight of the chest even while locked.

**7.7** File count and harness line.

> 104 production Java files (94 on the starter, 6 added for the damage pipeline,
> 1 for DefenseStep, and 3 for Key, LockedChest, and UnlockCommand).
>
> 49 / 49 acceptance checks passed.

---

## 8. The honest accounting

**8.1 Pipeline.** One thing it bought, with a number from §5. One thing it cost, with a number
from §4.

> Bought: Adding a new damage rule required only 1 new class, 1 additional line in DamagePipeline.standard(), 
> and 0 changes to Combat.java.
>
> Cost: We added 6 new files without changing the game's behavior, as demonstrated by the 0 lines of difference
> between the BEFORE and AFTER transcripts. Understanding the damage calculation now requires 
> reading multiple classes instead of one method.

**8.2 Proxy.** One thing it bought, with a number from §7. One thing it cost, with a number
from §7.

> Bought: We were able to introduce a locked chest with 0 changed lines in 
> CompositeIterator.java, TakeCommand.java, and Room.java.
>
> Cost: There were 3 existing instanceof Chest checks that could not recognize LockedChest.
> TurnSnapshot needed a new memento() mechanism to restore
> the lock state and contents without exposing the underlying Chest.

**8.3** Hours per story, actual:

| Story | Points | Hours |
|---|---|---|
| US-10.4 | 1 | 1 |
| US-11.1 | 3 | 2 |
| US-11.2 | 3 | 2 |
| US-11.3 | 3 | 3 |

**8.4 Retro line.** One sentence: what will you do differently in Sprint 12?

> In Sprint 12, I will verify that my walkthrough results match the expected starter behavior
> before beginning implementation so I can catch discrepancies earlier.