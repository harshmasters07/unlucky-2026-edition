# Unlucky, 2026 edition

A modernised fork of [Unlucky](https://github.com/mingli1/Unlucky), Ming Li's turn-based RPG where almost everything is decided by a roll of the dice.

I forked it in October 2019, during my master's degree, and came back to it in 2026 to do what I do for a living: make software testable, find the bugs and fix them.

## Who did what

| Part | Author |
|---|---|
| The game: design, code, art and music, 2017-2019 | [Ming Li](https://github.com/mingli1) and contributors |
| This edition: build, tests, CI and bug fixes, 2026 | [Harsh Patel](https://github.com/harshmasters07), working with Claude Code |

The untouched original is on the `master` branch, and its README is in [docs/ORIGINAL_README.md](docs/ORIGINAL_README.md).

## What is new

**It builds again.** The repo's Gradle wrapper was missing its files, and the build relied on 2017 plugin versions. It now uses Gradle 9, Java 17 and libGDX 1.14.

**It has tests.** There were none, and now there are 85. They start the real game without opening a window, tap its buttons and drag its items, buy every item in the shop, save and restart, and check that all 38 levels can be finished.

**Fifteen bugs are fixed**, each with a test that failed before the fix. The first six:

- *The last level could not be finished.* Frosty Cave 13 had no exit. There is now one behind the ice golem, and the golem guards it like the other two bosses do.
- *Enchanted items lost their progress.* After a restart, a "+3" item kept its stats but lost its "+3", its count towards the next rarity and any scroll bonus. Items you were wearing could be enchanted for 0 gold. This is [issue #23](https://github.com/mingli1/Unlucky/issues/23) of the original.
- *Enchant scrolls from the shop did nothing.* They cost up to 700,000 gold and gave +0%.
- *Music settings missed two themes.* Frosty Cave played at full volume even when muted, and battle music ignored the volume slider.
- *Healing was too weak.* An integer division dropped part of most heals, 15% at the starting 75 HP.
- *Item drops vanished.* Rarer items only exist from level 4 or 10 upwards, and a roll for one below that gave nothing. Elite enemies at levels 1 to 3 could never drop an item.

The last two of these also shift the balance a little: heals are stronger, for enemies too, and low levels drop more items. Damage already stored in an old save, such as a cost of 0 gold, is not repaired.

Four more were in the bag and on the level-up screen:

- *Worn items could be duplicated.* Dragging one inside a level put a second copy in the bag.
- *Enchant scrolls could disappear.* Answering "No" to using one left it out of the save file.
- *Failed enchants could be undone.* Restarting the game brought back the gold and the destroyed item.
- *The level-up screen showed the wrong MAX EXP.* It added the increase twice.

And five were in battles and the death count:

- *Healing weakened your own attack.* It should only weaken the enemy's next one, and the effect could even carry over to the next battle.
- *A hit that exactly broke your shield hit you again* on the next turn, even if the enemy missed.
- *Distract was lost after a failed Run.*
- *The slime king's description was wrong.* It promised up to 4 revivals, and there are 3.
- *Deaths from "!" tiles were not counted* in the statistics.

## Play it

You need Java 17 or newer.

```bash
./gradlew :desktop:run     # play
./gradlew :desktop:dist    # build a runnable jar in desktop/build/libs
```

## Run the tests

```bash
./gradlew test
```

## Limits

- The Android app has not been migrated. Its code is still in `android/`, but it is not part of the build.
- Battles are tied closely to their screens, so the tests cover single turns and rules, not a whole fight from start to finish.

## License

MIT, as in the original. See [LICENSE](LICENSE).
