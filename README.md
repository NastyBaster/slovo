# Слово

Українська словесна гра: колесо з літер, кросворд і слова, які треба знайти.

Swipe over the letters of the wheel to spell a word. Words that belong to the level fill squares
of the crossword; other real words count as bonuses. Clear every word on the board to finish the
level.

Kotlin, Jetpack Compose, no server, no accounts, no network. Everything ships inside the APK:
one level file, one word list, one screen.

## Status

Level 1 («Колесо», the wheel of К О Л Е С О) is playable from start to finish. Eight words are on
the board (КОЛЕСО, СОКОЛ, СЕЛО, ОСЕЛ, КОЛО, ЛОСК, ОКО, СОК) and two more count as bonuses
(КОЛОС, КОСО).

Deliberately missing, in the order they would be worth adding:

- more levels: the format is done, the content is one file
- saving progress between launches
- hints and the coin economy that usually pays for them
- a level picker and a map
- landscape layout
- any animation beyond the shake on a rejected word

## Layout of the repository

```
app/src/main/java/ua/slovo/
  MainActivity.kt        sets the theme and opens level 1
  game/Level.kt          the level data model and its JSON parser
  game/Board.kt          the crossword, derived from the words a level places
  game/GameSession.kt    the rules: which words count, what fills the board, when the level is done
  data/GameAssets.kt     reads the level files and the word list out of assets
  ui/GameScreen.kt       the board, the wheel, the swipe gesture, the feedback line
app/src/main/assets/
  levels/level-001.json  a level, already laid out on its grid
  words/uk.txt           the shipped dictionary, one word per line
app/src/test/java/ua/slovo/LevelTest.kt
tools/
  generate_level.py      turns a small spec into a laid-out level
  level-001.spec.json    the spec level 1 is generated from
```

`game/` and `data/` hold no Android types except the asset reader, so the rules can be tested on
the JVM with plain JUnit. `ui/` holds no rules at all: it asks a `GameSession` what a swiped word
means and draws the answer.

## Building

```bash
./gradlew :app:assembleDebug      # APK in app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest  # the rules, including a full playthrough of level 1
```

Requires JDK 17 and an Android SDK with platform 34 (`ANDROID_HOME` or `local.properties`).

## The level format

A level is JSON, and the board is explicit: every word carries its first letter's position and its
direction. The grid itself is not stored; it is derived by writing the words down, and a level
whose words disagree about a shared square fails the moment it is opened.

Here is level 1 with two of its eight words left in, to show the shape:

```json
{
  "id": 1,
  "title": "Колесо",
  "letters": ["К", "О", "Л", "Е", "С", "О"],
  "rows": 7,
  "columns": 8,
  "words": [
    { "word": "КОЛЕСО", "row": 2, "column": 2, "direction": "ACROSS" },
    { "word": "СОКОЛ", "row": 0, "column": 2, "direction": "DOWN" }
  ],
  "bonusWords": ["КОЛОС", "КОСО"]
}
```

| field | meaning |
| --- | --- |
| `id` | level number, also the file name (`level-%03d.json`) |
| `title` | shown at the top of the screen |
| `letters` | the wheel, in clockwise order from the top; a letter may repeat |
| `rows`, `columns` | the size of the board |
| `words` | the words on the board; each has a `row`, a `column` and a `direction` (`ACROSS` or `DOWN`) |
| `bonusWords` | words the level wants to highlight as extras; optional, the dictionary decides what counts anyway |

### Adding a level

Write a spec, run the generator, done. The generator checks that every word can be spelled from
the wheel, searches for a legal crossword layout and keeps the most compact one it finds.

Saved as `tools/level-002.spec.json`:

```json
{
  "id": 2,
  "title": "Тарілка",
  "letters": ["Т", "А", "Р", "І", "Л", "К", "А"],
  "words": ["ТАРІЛКА", "КАРТА", "ЛІКАР", "РІКА", "КІТ"],
  "bonusWords": ["РАК"]
}
```

```bash
python3 tools/generate_level.py tools/level-002.spec.json \
    > app/src/main/assets/levels/level-002.json
```

Which writes, exactly:

```json
{
  "id": 2,
  "title": "Тарілка",
  "letters": [
    "Т",
    "А",
    "Р",
    "І",
    "Л",
    "К",
    "А"
  ],
  "rows": 5,
  "columns": 7,
  "words": [
    {
      "word": "ТАРІЛКА",
      "row": 3,
      "column": 0,
      "direction": "ACROSS"
    },
    {
      "word": "КАРТА",
      "row": 0,
      "column": 0,
      "direction": "DOWN"
    },
    {
      "word": "РІКА",
      "row": 0,
      "column": 6,
      "direction": "DOWN"
    },
    {
      "word": "ЛІКАР",
      "row": 0,
      "column": 2,
      "direction": "ACROSS"
    },
    {
      "word": "КІТ",
      "row": 2,
      "column": 3,
      "direction": "DOWN"
    }
  ],
  "bonusWords": [
    "РАК"
  ]
}
```

Every word there is already in `words/uk.txt`, and the wheel holds exactly the letters the words
need: two А for КАРТА and ТАРІЛКА, one К, one Т, one І, one Р, one Л. Then open it:
`GameAssets.level(context, 2)`. Nothing in the UI is level-specific.

## The word list

`app/src/main/assets/words/uk.txt` holds 382 common Ukrainian words, all upper case, one per line,
`#` for comments. It is a starter list, big enough for one level and honest about it: the game
accepts a word as a bonus only if it is in this file.

A full Ukrainian dictionary would come from one of these, each with its own licence to check
before it ships in an app:

- **VESUM / dict_uk** — the morphological dictionary from the Brown University Ukrainian team,
  around 300 000 lemmas with tags, published under CC BY-SA 4.0
  (<https://github.com/brown-uk/dict_uk>). The natural choice: it is machine-readable and it
  already knows word forms.
- **«Словники України»** on the Ukrainian Lingua-Information Fund site
  (<https://lcorp.ulif.org.ua/dictua/>), which is where most Ukrainian word games take their
  answers from. Check the terms before redistributing it inside an APK.
- **LanguageTool's Ukrainian speller dictionary**, if a plain spelling word list is enough.

Whatever the source, the file wants filtering: no abbreviations, no proper nouns, no offensive
words, and a decision about the «ґ» and apostrophe forms.

## Next steps

1. Add the remaining words of a real dictionary and a level generator that picks a wheel and a
   word set from it, instead of a human writing each spec.
2. Save progress: level reached, coins, found bonuses.
3. A level map, and levels beyond the first hundred generated rather than written.
4. Hints, and something to spend the bonus words on.
5. Landscape, and a second look at the wheel for small screens.

## Licence

Code: MIT. Word list: see above; replace it before shipping if the source you choose asks for
attribution.
