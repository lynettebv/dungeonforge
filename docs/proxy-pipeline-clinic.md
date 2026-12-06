# The Pipeline / Proxy Clinic — Week 14, Part D

Four questions, 10 points. 🔨 means you change code, measure, and **put it back**
(`git checkout -- src`). 🔎 means you read code and count. Unmarked means you think.
Do this after US-11.3 is green. Every number needs its command.

```bash
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough14.txt 2>/dev/null; }
```

---

## D1 — Order is a rule · 3 pts 🔨

`DamagePipeline.standard()` lists four steps. Nothing in Java stops you listing them in another
order.

**D1.1** *Before you run anything.* An **enraged** monster (×1.5) with attack **10** hits a
player with **DEF 3** in melee. Write the five numbers `trace()` returns for the standard order.
Then write them for a pipeline where `DefenseStep` is moved to the **front**.

> Standard order: 10, 15, 15, 12, 12.
>
> DefenseStep first: 10, 7, 11, 11, 11.

**D1.2** Now move `.then(new DefenseStep())` to the front of `standard()` and run:

```bash
mvn -q test 2>&1 | grep 'ERROR\]   ' | sed 's/:[0-9].*//'
WALK | grep -c 'you for'
WALK | grep -o 'you for [0-9]*' | awk '{s+=$3} END{print s}'
WALK | grep 'DEF' | tail -1 | cut -c1-24
```

Paste the failing tests and the three results. Put the code back.

> Failing tests:
> - PipelineProxyTest.defenseComesOffAfterTheMultipliersAndBeforeTheFloor
> - PipelineProxyTest.theStandardPipelineListsItsRulesInOrder
>
> - Blows received: 33
> - Total damage: 53
> - Delver HP 52/80 ATK

**D1.3** Which order is correct?

> The standard order is correct because the state multiplier and ranged penalty should be applied
> before subtracting the player's defense. MinimumDamageStep must run last to guarantee that every successful blow 
> deals at least 1 damage.

**D1.4** In Week 13's `Combat`, where was this same decision made, and who made it?

> In Week 13, the programmer determined the order through the calculations in the ATTACK and RANGED_ATTACK
> case arms in Combat.monsterActs() and the damageFrom() helper method. The order was implicit in the calculations,
> whereas the pipeline now makes the order explicit through the then() calls in standard().

---

## D2 — Why the floor is last · 2 pts 🔨

**D2.1** Swap the last two lines of `standard()` so `MinimumDamageStep` runs **before**
`DefenseStep`. Run:

```bash
mvn -q test 2>&1 | grep -c 'ERROR\]   '
WALK | grep -c 'you for -'
WALK | grep 'you for -' | head -1
WALK | grep 'DEF' | tail -1 | cut -c1-24
```

Paste the four results. Put the code back.

> Failing tests: 4
>
> Negative damage occurrences: 27
>
> Ghoul hits you for -5.
>
> Delver  HP 51/80  ATK


**D2.2** The log says a Ghoul hit you for −5. Did you gain 5 HP? Find the line that answers that
and quote it.

> No. The player does not gain or lose HP because takeDamage() uses Math.max(0, amount), which converts negative damage to 0.
>
> The line in Entity.java that prevents this is:
> `public void takeDamage(int amount) { hp = Math.max(0, hp - Math.max(0, amount)); }`

**D2.3** `MinimumDamageStep` is an *invariant* ("a blow that lands costs at least 1"), not a
*modifier*. What in the code guarantees it stays last? Be exact.

> Nothing in the pipeline itself guarantees that MinimumDamageStep stays last. Its position depends on the order
> of the then() calls in standard(). The tests enforce the expected order and behavior, but the code does not
> prevent the programmer from changing it.

---

## D3 — Pipeline or Chain? · 2 pts

Head First's appendix describes **Chain of Responsibility**: each handler either deals with the
request or passes it to the next one. Our damage code is its cousin, a **pipeline**: every step
runs, and each one transforms the amount.

**D3.1** Fill in the table.

| | Classic chain | `DamagePipeline` |
|---|---|---|
| Who decides whether the next handler runs? | The current handler | The pipeline's loop |
| How many handlers act on one request? | Typically one handles the request | Every step |
| What does a handler return? | A response or the result of passing the request to the next handler | The modified damage amount as an int |


**D3.2** Read `CommandParser.parse()` (Week 7). It checks: blank input → unknown verb → verb not
allowed in this state → build the command. Which family is *that*, and what is your evidence?

> CommandParser.parse() is closer to Chain of Responsibility because each check can stop the process
> before it reaches the next check. If the input is blank, the verb is unknown, or the verb is not allowed
> in the current state, the method returns early. Unlike the damage pipeline, not every step is guaranteed to run.


**D3.3** Suppose `DefenseStep` were allowed to stop the pipeline when it reduced a blow to zero
or less. Name the rule that would silently stop holding.

> The rule that every successful blow must deal at least 1 damage. 
> If DefenseStep stopped the pipeline when the damage reached zero or less, 
> MinimumDamageStep would never get a chance to enforce that rule.

---

## D4 — Three wrappers and one hole · 3 pts 🔎🔨

You have now written three classes that hold another object and stand in front of it.

**D4.1** 🔎 Fill in the table from the code, not from memory.

| | `WeaponDecorator` (Wk 9) | `LegacyBestiaryAdapter` (Wk 12) | `LockedChest` (Wk 14) |
|---|---|---|---|
| Same interface as what it wraps? | Yes, Weapon | No, implements MonsterSource and wraps LegacyBestiary | Yes, Item |
| What does it do to a call? | Delegates to the wrapped weapon and adds behavior | Translates legacy data into monster definitions | Controls access to the chest based on its lock state |
| Who creates it? | Theme kits and EnchantmentRegistry | GameSession | BossRoomPopulator |
| Can you stack several? | Yes | No | No |


**D4.2** A `boolean locked` field inside `Chest`, checked in `Chest.children()`, would also have
been exactly one `if`. Run this and then say what the proxy bought that the boolean would not,
and what the boolean would have spared you.

```bash
git diff --stat <starter-sha> -- src/main/java/dungeonforge/items/Chest.java | wc -l
find src/main/java -name '*.java' -exec python3 scripts/codeonly.py {} \; | grep -c 'instanceof Chest'
```

> Results: 0, 3.
>
> The proxy allowed us to add locking behavior without changing Chest.java, as shown by the 0 lines of difference. 
> It keeps the locking responsibility separate from the original Chest class. 
> Using a boolean inside Chest would have spared us the three instanceof Chest blind spots 
> because a locked chest would still be recognized as a Chest.

**D4.3** 🔨 Add this to `LockedChest` and run the tests:

```java
public Chest getSubject() { return subject; }
```
```bash
mvn -q test 2>&1 | grep 'ERROR\]   ' | sed 's/:[0-9].*//'
```

Paste what fails. Then write the two lines of code a `TakeCommand` could now use to empty a locked
hoard. Put the code back.

> [ERROR] PipelineProxyTest.theProxyNeverHandsOutTheRealChest

> TakeCommand could now bypass the lock and empty the hoard using these two lines:

> ```java
> Chest chest = lockedChest.getSubject();
> chest.getContents().clear();
> ```

> Exposing the subject allows the caller to access and modify the chest's contents without unlocking it, 
> defeating the purpose of the protection proxy.

**D4.4** `TurnSnapshot` needed the contents to make undo work, and it was not given them. What
was it given instead, and why is that safer?

> TurnSnapshot was given a Runnable through the memento() method instead of direct access to the chest's contents. 
> The Runnable restores the previous lock state and contents without exposing the underlying Chest. 
> This is safer because TurnSnapshot can perform undo without having unrestricted access to the chest.

---

## Turning it in

Commit `docs/proxy-pipeline-clinic.md` with your answers. Before you do, run
`git status --short src` and confirm it prints nothing: every 🔨 experiment is reverted.
