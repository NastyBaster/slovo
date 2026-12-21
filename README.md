# Слово

Українська словесна гра: колесо з літер, кросворд і слова, які треба знайти.

Swipe over the letters of the wheel to spell a word. Words that belong to the level fill squares
of the crossword; other real words count as bonuses. Clear every word on the board to finish the
level.

Kotlin, Jetpack Compose, no server, no accounts, no network. Everything ships inside the APK:
one level file, one word list, one screen.

## Status

Level 1 («Тарілка», the wheel of Т А Р І Л К А) is playable from start to finish. Seven words are
on the board under the anchor ТАРІЛКА (КАРТА, ЛІТАК, ЛІКАР, РІКА, КІТ, РАК, ЛАК) and two more
count as bonuses (КІЛ, АКТ).

Every word on the board is Ukrainian now. Getting there took three rounds and three misses,
described under "The word list": the word list is written by hand, and hand-checking it did not
converge. It needs to be sourced from a Ukrainian dictionary before this game is worth more
levels.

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
app/src/test/java/ua/slovo/
  LevelTest.kt           the level plays, the board is consistent, the words fit the wheel
  WordsTest.kt           no Russian-only form in the word list or on the board
tools/
  generate_level.py      turns a small spec into a laid-out level
  level-001.spec.json    the spec level 1 is generated from
  russian-forms.txt      Russian forms that must never reach the game
```

`game/` and `data/` hold no Android types except the asset reader, so the rules can be tested on
the JVM with plain JUnit. `ui/` holds no rules at all: it asks a `GameSession` what a swiped word
means and draws the answer.

## Theme and contrast

The screen is dark on purpose: `ui/Palette.kt` holds every colour as a plain ARGB value, and
`ContrastTest` measures each pair against WCAG instead of anyone judging it by eye. The numbers
below are printed by that test, so they cannot drift away from what ships.

| pair | ratio | needs |
| --- | --- | --- |
| letter on a wheel key | 5.46 : 1 | 4.5 |
| wheel key against the page | 3.23 : 1 | 3.0 |
| selected key letter | 10.65 : 1 | 4.5 |
| selected key against the page | 11.30 : 1 | 3.0 |
| letter in a filled square | 10.65 : 1 | 4.5 |
| filled square against an empty one | 8.46 : 1 | 3.0 |
| empty square against the page | 1.34 : 1 | 1.2 |
| trail against the page | 11.85 : 1 | 3.0 |
| trail over a wheel key | 3.67 : 1 | 3.0 |
| title and letters | 17.61 : 1 | 4.5 |
| progress line and the word being spelled | 11.85 : 1 | 4.5 |
| message line | 10.66 : 1 | 4.5 |
| rejected word | 11.09 : 1 | 4.5 |

One row is deliberately under 3:1. An empty square is not a control, so it does not need to stand
off the page; it needs to be quiet and still visible, and to be told apart from a filled square,
which it is at 8.46:1. Everything a player reads or presses is at or above the 4.5:1 and 3:1 marks.

The wheel takes whatever is left after the board keeps a floor of 27dp under each of its cells, up
to the full width of the screen, so a taller phone gets a bigger wheel rather than a bigger gap.
While a word is being traced, a line runs through the letters already picked and on to the finger.

`RenderTest` renders the real screen with Paparazzi into
`app/build/reports/paparazzi/debug/images/`, which is how the layout gets looked at without a
device.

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
  "title": "Тарілка",
  "letters": ["Т", "А", "Р", "І", "Л", "К", "А"],
  "rows": 7,
  "columns": 8,
  "words": [
    { "word": "ТАРІЛКА", "row": 3, "column": 0, "direction": "ACROSS" },
    { "word": "КАРТА", "row": 0, "column": 0, "direction": "DOWN" }
  ],
  "bonusWords": ["КІЛ", "АКТ"]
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

Write a spec, run the generator, done. Before it lays anything out the generator checks every
word: it has to be spellable from the wheel, it has to be in the shipped word list, and it must
not be on the Russian blocklist. A spec that fails is refused with the reason, not quietly fixed.

Saved as `tools/level-002.spec.json`:

```json
{
  "id": 2,
  "title": "Колесо",
  "letters": [
    "К",
    "О",
    "Л",
    "Е",
    "С",
    "О"
  ],
  "words": [
    "КОЛЕСО",
    "СЕЛО",
    "КОЛО",
    "ОКО",
    "КОЛОС"
  ],
  "bonusWords": [
    "ЛОСК",
    "КОСО"
  ]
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
  "title": "Колесо",
  "letters": [
    "К",
    "О",
    "Л",
    "Е",
    "С",
    "О"
  ],
  "rows": 5,
  "columns": 6,
  "words": [
    {
      "word": "КОЛЕСО",
      "row": 0,
      "column": 0,
      "direction": "ACROSS"
    },
    {
      "word": "КОЛОС",
      "row": 0,
      "column": 0,
      "direction": "DOWN"
    },
    {
      "word": "СЕЛО",
      "row": 4,
      "column": 0,
      "direction": "ACROSS"
    },
    {
      "word": "ОКО",
      "row": 0,
      "column": 5,
      "direction": "DOWN"
    },
    {
      "word": "КОЛО",
      "row": 2,
      "column": 2,
      "direction": "ACROSS"
    }
  ],
  "bonusWords": [
    "ЛОСК",
    "КОСО"
  ]
}
```

Then open it: `GameAssets.level(context, 2)`. Nothing in the UI is level-specific.

## The word list

`app/src/main/assets/words/uk.txt` holds 379 common Ukrainian words, all upper case, one per line,
`#` for comments. It is a starter list, big enough for one level and honest about it: the game
accepts a word as a bonus only if it is in this file.

### Three rounds, three misses

This list is written by hand, and that is exactly why it had Russian words in it.

1. The first level shipped СОКОЛ and ОСЕЛ. Ukrainian is сокіл and віслюк. Anton found them.
2. A pass over the whole list found four more: СТАКАН, ТЕСТО, ЧЕСНОК, ОГОРОД.
3. That same pass looked straight at СОК and called it correct Ukrainian, alongside КОЛЕСО, СЕЛО
   and ЛОСК. It is not: Ukrainian is сік. Anton found that one too.

Three rounds, and the last miss was a word a careful reader had already checked and defended. A
hand audit of a word list does not converge, because the person checking is the person who wrote
it. So the answer is not another careful pass. The answer is to take the list from a dictionary,
which is the next section.

Two things do stand in the way of a repeat in the meantime:

- `tools/russian-forms.txt` lists the Russian forms that must never reach the game, СОКОЛ, ОСЕЛ
  and СОК among them, and records the lookalikes deliberately left out because Ukrainian uses them
  too: КОЛЕСО, СЕЛО, ЛОСК, and ГОРОД, which in Ukrainian is a vegetable garden.
- `WordsTest` fails if any word in the list, or on a level, is on that blocklist. The generator
  refuses a spec containing one, and refuses a spec containing a word that is not in the list at
  all, so a level cannot be built out of words the game would reject.

Both are nets, and a net is only as good as what somebody already noticed. Treat them as a
backstop until the list comes from a dictionary, not as the check itself.

### What the real fix is

Source the list from a Ukrainian dictionary instead of writing it, and filter it by how common
each word actually is. Candidates, each with its own licence to check before it ships in an app:

- **VESUM / dict_uk** — the morphological dictionary from the Brown University Ukrainian team,
  around 300 000 lemmas with tags, published under CC BY-SA 4.0
  (<https://github.com/brown-uk/dict_uk>). The natural choice: it is machine-readable and it
  already knows word forms.
- **«Словники України»** on the Ukrainian Lingua-Information Fund site
  (<https://lcorp.ulif.org.ua/dictua/>), which is where most Ukrainian word games take their
  answers from. Check the terms before redistributing it inside an APK.
- **LanguageTool's Ukrainian speller dictionary**, if a plain spelling word list is enough.

Size is the easy part and the least useful. A dictionary is not a game list: without a frequency
filter the game accepts words nobody would ever guess, and the level stops being fun before it
stops being hard. Filter by length, drop abbreviations and proper nouns, drop anything obscene,
decide what to do about «ґ» and apostrophes, and rank what is left by how often people actually
write it.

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
