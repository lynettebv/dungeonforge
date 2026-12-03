# Week 13 Evidence

Fill this in as you go. Parts 0–3 and Part 5 are graded on the **measurement**, not the prose.

**Every counting command pipes through `scripts/codeonly.py`.** The reference solution's own
javadoc contains the strings `getChest()` and `private Chest chest`. Grep the code, not the
commentary.

---

## 0. The Sprint 9 carry-over (US-9.4)

Open `events/DamageMeter.java` and find where its warning level comes from.

**Paste that line.** ______
```bash
this.threshold = (int)Math.round(threshold * GameConfig.getInstance().getDouble("playerStartingHp"));
```

**`playerStartingHp` is a constant in `config.json`. In one sentence: what is the meter supposed
to be asking, and who is it asking instead?**
> The DamageMetter is supposed to aks the player for its current max HP, but it asks GameConfig instead.


**Now try to write a test that proves it is wrong.**

**What stops you?** ___Entity doesn't provide a setMaxHp method, so I can't change the player's max HP to test if
DamageMeter adjusts its warning threshold.___

**One sentence: why did this defect survive four sprints?**
> This likely survived four sprints because there was no method to change the player's max HP 
> and test if the warning adjusted. 

---

## 1. BEFORE — count the files

```bash
for f in $(find src/main/java -name '*.java'); do
  python3 scripts/codeonly.py "$f" | grep -qE 'getChest\(\)|hasChest\(\)|setChest\(' && echo "$f"
done
```

**List them:** ______
```bash
src/main/java/dungeonforge/commands/CommandParser.java
src/main/java/dungeonforge/commands/TakeCommand.java
src/main/java/dungeonforge/commands/TurnSnapshot.java
src/main/java/dungeonforge/core/GameWorld.java
src/main/java/dungeonforge/core/Room.java
src/main/java/dungeonforge/factory/RoomPopulator.java
```

**How many?** ___6___

**Now the sentence. Name the count and say what it is a count OF.** *(Two points. "Six files use
getChest" is not it — six files know *something*, and naming that thing is the answer.)*

> ________Six files know that a room stores items in two separate places: the floor and the chest.________

**And one more count:**

```bash
grep -rln "carriedWeight\|totalWeight" src/main/java/
```

**Result:** ___60___

**Every `Item` has declared `getWeight()` since Week 1. In one sentence, what does that result
mean about the number on your status line?**

> The number on the status line represents the player's configured carry capacity of 60
> instead of the actual weight of the items being carried.
---

## 2. BEFORE — the two halves

Open `commands/TakeCommand.java`. Put `takeFromFloor()` and `takeFromChest()` side by side.

**Paste both:**

```java
    private Item takeFromFloor() {
        for (Item i : room().getFloorItems()) {
            if (matches(i)) { room().getFloorItems().remove(i); return i; }
        }
        return null;
    }

    private Item takeFromChest() {
        if (!room().hasChest()) return null;
        for (Item i : room().getChest().getContents()) {
            if (matches(i)) { room().getChest().getContents().remove(i); return i; }
        }
        return null;
    }
```

**Ignoring the collection each one walks, how many lines actually differ?** ___2 lines___

**Now play the game.** `mvn -q exec:java`, then: go north, kill whatever is there, `look`,
`take <the chest's name>`.

**Paste those four lines of output:**

```
  You hit Barrow Wight for 10.
  ACHIEVEMENT: First Blood -- Defeat your first monster
  Barrow Wight dies. +14 XP.
  The room falls quiet.
look

  [L1R1] Level 1: Crypt
  "Damp stone. Something drips in the dark, patiently."
  Iron-bound Chest:
    - Vial of Still Water [heals 21] (0.4kg, 25g)
    - Vampiric Bone Shortsword [dmg 6] [drain 1] (2.0kg, 140g
    - Grave Shroud [def 3] (3.0kg, 43g)
  Exits: south, north
take iron-bound chest

  There is nothing like that here.
```

**The game listed a chest, let you take something out of it, and then said it does not exist.
Which of those three statements is false?**

> That the chest doesn't exist is false. It clearly exists, this is evidenced by the look command.


**Open `items/Chest.java` and read the comment at the top. When was it written?** ___Week 4___

---

## 3. BEFORE — the counting

```bash
C="python3 scripts/codeonly.py"
$C src/main/java/dungeonforge/core/Room.java | grep -cE 'List<Item> floorItems|private Chest chest'
$C src/main/java/dungeonforge/commands/TakeCommand.java | grep -cE 'private Item takeFrom'
$C src/main/java/dungeonforge/items/Chest.java | grep -c 'implements Item'
```

| | Before | After |
|---|---|---|
| files that know a room has two containers | 6 | |
| collections a `Room` keeps items in | 2 | |
| search methods in `TakeCommand` | 2 | |
| `Chest` is an `Item` (yes/no) | no | |
| files that sum item weight | 0 | |
| `take <chest>` works (yes/no) | no | |
| `totalLoot()` after dropping two items | unchanged | |

*(After column at the end of the sprint. **Nothing in it may be a guess.**)*

---

## 4. The gap US-10.2 leaves on purpose

Finish US-10.2, then play the game again and try `take <the chest's name>`.

**What happened?** ______
```bash
take iron-bound

  There is nothing like that here.

```

**Complete this sentence:**

> A chest is an `Item` now and I still cannot pick one up, because ______the room's iterator visits the contents of the 
> chest but still not the chest itself.______


**Which story owns that, and which of its acceptance criteria?** ___US-10.3 AC7___
___Given a chest on the floor, when I take the chest by name, then it goes into my inventory with its contents inside it,
and when I take an item inside the chest, that works too.___
---

## 5. AFTER — the receipt

### The deletion

```bash
ls src/main/java/dungeonforge/core/RoomContentsIterator.java
grep -rl 'RoomContentsIterator' src/
mvn test
```

**Paste all three.**

```

```

**US-10.1's tests were written against a class that no longer exists, and they still pass. In one
sentence: what were they actually asserting?**


### The bug nobody reported

**Read the version of `totalLoot()` you started the week with. What did it count?** ______

**What did it NOT count?** ______

**Why was that invisible?** ______

**Paste your before-and-after measurement** — `totalLoot()` with nothing on the floor, then after
dropping two items.

```

```

**One sentence, and be careful with it: did Iterator FIND this bug?** *(There is a wrong answer
that sounds good.)*


---

## 6. AFTER — what an iterator cannot do

**After US-10.1, how many files still knew a room had two containers?** ______

**Name them, and for each one say why `Room.contents()` could not serve it:**

| File | Why not |
|---|---|
| | |
| | |
| | |

**One of those three still reads the room's collections directly in your finished code. Which,
and is that a failure to finish the refactor? Answer yes or no and defend it.**


**For the other two: what fixed them — a better iterator, or something else?**


---

## 7. AFTER — the honest accounting

### Composite's trade

**Head First puts `add()` on the Component and lets leaves throw (p. 364). You did not.**

**Name one thing a caller cannot write because of that choice.** ______

**Name one thing that cannot go wrong at run time because of it.** ______

**Which would you choose for a library used by strangers? Is that the same answer you gave for
this codebase?**


### The two walks

| | walks | means |
|---|---|---|
| `take <name>` | | |
| `loot` | | |

**One sentence: what goes wrong if `loot` walks the tree?**


### Leaves

**How many Leaf classes did you change this week?** ______

**One sentence on what that number says about the pattern.**


### Retro line

| Pattern | Gave | Took |
|---|---|---|
| Iterator | | |
| Composite | | |

**And: the composite walk yields a container before its contents. Name the player-facing bug
that comes back if you reverse it.**


