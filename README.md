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

**It builds again.** The repo had no Gradle wrapper and relied on 2017 plugin versions. It now uses Gradle 9, Java 17 and libGDX 1.14.

**It has tests.** There were none. The suite loads the real game data through the game's own loaders, without opening a window, and rolls hundreds of seeded move sets.

**Two gameplay bugs are fixed**, both found while writing those tests:

- *Healing was too weak.* An integer division dropped part of every heal, 15% at the starting 75 HP.
- *Item drops vanished.* Rarer items only exist from level 4 or 10 upwards, and a roll for one below that gave nothing. Elite enemies at levels 1 to 3 could never drop an item.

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
- Battles and menus are tied closely to the user interface, so the tests cover the rules underneath them, not the screens.

## License

MIT, as in the original. See [LICENSE](LICENSE).
