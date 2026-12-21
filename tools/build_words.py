#!/usr/bin/env python3
"""Build the shipped word list from a Ukrainian dictionary and a frequency list.

    pip install spylls
    python3 tools/build_words.py

Writes app/src/main/assets/words/uk.txt: every word a player can be given, upper case, one per
line, ordered by frequency so a human can read it.

Two sources, both free to use in an app you might one day sell:

  * the LibreOffice Ukrainian spelling dictionary (uk_UA.dic + uk_UA.aff), MPL 1.1, built from
    dict_uk by Andriy Rysin. It decides what is a Ukrainian word: the affix rules mean an
    inflected form is accepted even though only its stem is in the .dic file.
  * FrequencyWords uk_50k (CC BY-SA 4.0), derived from OpenSubtitles2018. It decides what is a
    word people actually use, and it is the filter that keeps a dictionary's worth of obscure
    vocabulary out of the game.

The dictionary is used as a validator rather than expanded into every form it can generate: the
affix rules are what make "картоплі" valid, and asking the dictionary about the 50,000 words that
people really write gives the same answer as generating millions of forms and then throwing away
all but the ones on the frequency list.

Attribution for both sources is in docs/THIRD-PARTY.md and in the app's about screen.
"""
from __future__ import annotations

import argparse
import sys
import urllib.request
from pathlib import Path

from spylls.hunspell import Dictionary

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "app/src/main/assets/words/uk.txt"
BLOCKLIST = ROOT / "tools/russian-forms.txt"

SOURCES = {
    "uk_UA.dic": "https://raw.githubusercontent.com/LibreOffice/dictionaries/master/uk_UA/uk_UA.dic",
    "uk_UA.aff": "https://raw.githubusercontent.com/LibreOffice/dictionaries/master/uk_UA/uk_UA.aff",
    "uk_50k.txt": "https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/uk/uk_50k.txt",
}

# The Ukrainian alphabet, without the apostrophe: a word that needs an apostrophe or a hyphen
# cannot be spelled on the wheel anyway, so it has no place in the game's list.
LETTERS = set("абвгґдеєжзиіїйклмнопрстуфхцчшщьюя")
MIN_LENGTH = 3
MAX_LENGTH = 9


def fetch(name: str, cache: Path) -> Path:
    cache.mkdir(parents=True, exist_ok=True)
    target = cache / name
    if not target.exists():
        print("downloading %s" % name, file=sys.stderr)
        with urllib.request.urlopen(SOURCES[name]) as response:
            target.write_bytes(response.read())
    return target


def read_blocklist(path: Path) -> set[str]:
    words = set()
    if path.exists():
        for line in path.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if line and not line.startswith("#"):
                words.add(line.upper())
    return words


def read_stems(dic_path: Path) -> tuple[set[str], set[str]]:
    """Every stem exactly as the .dic spells it, and the same set lower-cased."""
    exact = set()
    for index, line in enumerate(dic_path.read_text(encoding="utf-8", errors="replace").splitlines()):
        if index == 0:
            continue  # the count
        stem = line.split("/")[0].strip()
        if stem and not stem.startswith("+"):
            exact.add(stem)
    return exact, {stem.lower() for stem in exact}


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--cache", default="/tmp/slovo-words", help="where the downloads are kept")
    parser.add_argument("--output", default=str(OUTPUT))
    args = parser.parse_args(argv[1:])

    cache = Path(args.cache)
    dic_path = fetch("uk_UA.dic", cache)
    fetch("uk_UA.aff", cache)
    freq_path = fetch("uk_50k.txt", cache)

    dictionary = Dictionary.from_files(str(cache / "uk_UA"))
    stems_exact, stems_lower = read_stems(dic_path)
    blocked = read_blocklist(BLOCKLIST)

    frequency = []
    for line in freq_path.read_text(encoding="utf-8").splitlines():
        parts = line.split()
        if len(parts) == 2:
            frequency.append((parts[0].lower(), int(parts[1])))

    counts = {
        "frequency list": len(frequency),
        "wrong length": 0,
        "not letters only": 0,
        "proper noun": 0,
        "not in the dictionary": 0,
        "on the blocklist": 0,
    }
    accepted: list[tuple[str, int]] = []
    seen: set[str] = set()

    for word, count in frequency:
        if not (MIN_LENGTH <= len(word) <= MAX_LENGTH):
            counts["wrong length"] += 1
            continue
        if not set(word) <= LETTERS:
            counts["not letters only"] += 1
            continue
        if word in seen:
            continue
        if word.upper() in blocked:
            counts["on the blocklist"] += 1
            continue
        if word not in stems_lower and word.capitalize() in stems_exact:
            counts["proper noun"] += 1
            continue
        if not dictionary.lookup(word):
            counts["not in the dictionary"] += 1
            continue
        seen.add(word)
        accepted.append((word, count))

    accepted.sort(key=lambda pair: (-pair[1], pair[0]))
    lines = [
        "# Слово — словник гри.",
        "# Згенеровано tools/build_words.py зі словника LibreOffice uk_UA (MPL 1.1)",
        "# і списку частотності FrequencyWords uk_50k (CC BY-SA 4.0).",
        "# Не редагуйте цей файл вручну: змініть джерела або tools/russian-forms.txt і перезберіть.",
        "# Одне слово на рядок, за спаданням частоти.",
    ] + [word.upper() for word, _ in accepted]
    Path(args.output).write_text("\n".join(lines) + "\n", encoding="utf-8")

    print("words in the frequency list: %d" % counts["frequency list"])
    for reason in ("wrong length", "not letters only", "proper noun", "on the blocklist", "not in the dictionary"):
        print("  dropped, %-24s %d" % (reason, counts[reason]))
    print("written: %d words to %s" % (len(accepted), args.output))
    print("shortest/longest: %d/%d letters" % (
        min(len(w) for w, _ in accepted), max(len(w) for w, _ in accepted)))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
