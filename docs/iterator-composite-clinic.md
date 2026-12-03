# The Iterator / Composite Clinic — Week 13, Part D

Ten points. Graded on **measurement and precision**, not prose. The rule from Week 9 still
holds: **a number without the command that produced it earns half marks.**

---

## D1 — The class that was right and then was wrong · 3 pts 🔎

**Step 1.** `git log --oneline` your own branches. Find the commit where you created
`RoomContentsIterator` and the commit where you deleted it. **How many commits apart?** 
>It would be 2 commits apart if I had deleted it during US-10.3 as I was supposed to. 
> I forgot to delete RoomContentsIterator and caught it while working through this evidence document.

**Step 2.** Nothing was wrong with that class. Write down, in one sentence, **what changed about
the data** that made a correct class the wrong class.
> When Chest became an Item, the room's contents changed from two flat collections to a tree structure
> that could contain nested items.

**Step 3.** Run US-10.1's tests against the finished build.

**Command:** ___mvn test -Dtest=IteratorCompositeTest___ 
**Result:** ___Tests run: 24, Failures: 0, Errors: 0, Skipped: 0___

**Step 4 — the one worth the points.** Those tests were written against a class that no longer
exists, and they never changed. **What were they asserting?**

> 3 out of 7 tests remained unchanged because they were asserting the iterator's contract rather
> than its implementation. The other 4 changed because a chest is now considered an item itself,
> which changed the structure of the room's contents.

**Step 5.** Write one sentence a future you could use as a rule, beginning *"A test should assert
…"*.

> A test should assert the expected behavior of the code rather than the underlying structure or implementation,
> so it can remain valid after it has been refactored.
---

## D2 — Transparency versus safety · 3 pts

**Step 1.** Paste the declaration of `children()` from your `Item`.

```java
default java.util.Iterator<Item> children() {
    return java.util.Collections.emptyIterator();
}

default boolean isContainer() { return children().hasNext(); }
```

**Step 2.** Head First p. 364 puts `add()` on the Component. Write the two-line version of what
`Potion.add(x)` would have to do in that design.

```java
public void add(Item item) {
    throw new UnsupportedOperationException("A potion holds nothing");
}
```

**Step 3.** Fill this in:

| | our version | Head First's |
|---|---|---|
| `item.add(thing)` compiles? | no | yes |
| `potion.add(thing)` throws at run time? | n/a, won't compile | yes |
| a caller putting something away needs | to know it holds a Chest (a cast or instanceof) | nothing |

**Step 4.** In Week 12 you met the same trade twice — `Arrays.asList(...).add()` and
`EnumerationIterator.remove()`. **Which column were those in?** 
> Head First's column because they chose transparency so both operations compile but throw an exception at runtime.

**Step 5 — the one worth the points.** You are shipping this as a library. A thousand strangers
will write against `Item`. **Which column do you pick, and does your answer change?** Two
sentences, and the second one has to name what changed.

> Our version would still be safer because it's better to catch mistakes at compile time rather than runtime.
> What changed is the audience, since thousands of unfamiliar developers would now be using the interface
> without knowing its limitations.

---

## D3 — Why `remove()` could not throw · 2 pts 🔨

**Step 1.** Head First's composite iterator throws on `remove()` (p. 368). Paste your
`CompositeIterator.remove()`.

```java
    public void remove() {
        if (lastUsed == null) throw new IllegalStateException("remove() before next()");
        if (descendInto != null && stack.peek() == descendInto) stack.pop();
        lastUsed.remove();
        lastUsed = null;
        descendInto = null;
    }
```

**Step 2 — the experiment.** Replace its body with
`throw new UnsupportedOperationException();` and run `mvn test`.

**How many tests fail?** ___1 fail, 8 errors___ **Name two.**
> 1. removeTakesTheItemOutOfWhicheverCollectionItWasIn
> 2. removingAContainerStopsTheWalkDescendingIntoIt

**Put it back.**

**Step 3.** `TakeCommand` is the caller that forced this. **If `remove()` threw, what would
`TakeCommand` have to do instead?** One sentence.

> TakeCommand would have to know which collection the item came from and then manually remove it from that collection.

**Step 4.** That answer is the exact thing the iterator was introduced to stop. Write the rule in
one sentence, beginning *"Whether an iterator supports removal is a question about …"*.

>Whether an iterator supports removal is a question about what its callers need to do, 
> not simply how it traverses the data.

---

## D4 — The two walks and the leaves · 2 pts

**Step 1.**

| | walks | one example of something it must find |
|---|---|---|
| `take <name>` | the whole tree | a vial inside a chest |
| `loot` | the top level | the chest itself, which brings its contents |

**Step 2.** Change `loot` to walk the tree. Run it in a room with a chest holding two items.

```
loot  

  You take Iron-bound Chest.
  There is nothing like that here.
  There is nothing like that here.
  There is nothing like that here.
  ```

**What happens, and why?** 
>The chest is successfully taken, but the next three take commands fail because the chest and its contents
> are already in the player's inventory. Walking the whole tree causes loot to attempt to take each item individually, 
> even though taking the chest already brings its contents with it.

**Put it back.**

**Step 3.** `git diff --stat` the whole sprint.

**How many Leaf classes did you change?** ___0___ **How many lines of `Potion.java`?** ___0___

**One sentence on what those numbers say.**
> The Composite Pattern was implemented without changing any of the existing Leaf classes or requiring them
> to know about the new tree structure.

**Step 4 — the sentence to take into the final.**

| Pattern | What it is actually for |
|---|---|
| Iterator | Traversing a collection without exposing how its data is stored. |
| Composite | Treating individual objects and groups of objects the same way through a shared interface. |

**And: which of the two did your codebase genuinely need this week, and which was mostly setup
for the other? Defend it with a number from Part 3.**

>I think Iterator was more necessary because it reduced TakeCommand's search methods from 2 to 0
> and fixed the totalLoot() bug, while Composite mainly enabled traversal of nested containers.
---

## Turning it in

Commit `docs/iterator-composite-clinic.md` with D1–D4 complete, the failure list in D3 Step 2
pasted verbatim, and **both experiments put back** — `CompositeIterator.remove()` working and
`loot` walking the top level.
