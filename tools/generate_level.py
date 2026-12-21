#!/usr/bin/env python3
"""Lay a level's words out on a crossword board.

Reads a level spec (id, title, letters, words, bonusWords) and writes the same
level with every word placed on the grid, ready for app/src/main/assets/levels/.

    python3 tools/generate_level.py tools/level-001.spec.json \
        > app/src/main/assets/levels/level-001.json

The layout is a depth-first search: the longest word goes down first, then
every following word is hooked onto a letter it already shares with a word on
the board. A placement is legal when the shared letters match, the word does
not touch another word end to end, and each new letter has no neighbour beside
it. The search collects every arrangement it finds and keeps the most compact
one, so a phone screen is not wasted on a long thin crossword. Small levels
like these solve in well under a second.
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_DICTIONARY = ROOT / "app/src/main/assets/words/uk.txt"
DEFAULT_BLOCKLIST = ROOT / "tools/russian-forms.txt"

ACROSS = "ACROSS"
DOWN = "DOWN"
MAX_SOLUTIONS = 4000


def read_word_file(path):
    """Words from a one-per-line file, upper case, `#` comments skipped."""
    words = set()
    with open(path, encoding="utf-8") as handle:
        for line in handle:
            line = line.strip()
            if line and not line.startswith("#"):
                words.add(line.upper())
    return words


def check_words(words, dictionary, blocked, dictionary_path, blocklist_path):
    """Refuse any word the game would not accept, or that is Russian rather than Ukrainian."""
    problems = []
    for word in words:
        if word in blocked:
            problems.append("%s is a Russian-only form (see %s)" % (word, blocklist_path))
        elif word not in dictionary:
            problems.append("%s is not in the dictionary (%s)" % (word, dictionary_path))
    if problems:
        raise SystemExit("refusing this level:\n  " + "\n  ".join(problems))


def cells(word, row, column, direction):
    """Every (row, column, letter) a word would occupy."""
    for index, letter in enumerate(word):
        yield (
            row + (index if direction == DOWN else 0),
            column + (index if direction == ACROSS else 0),
            letter,
        )


def can_place(grid, word, row, column, direction, must_cross):
    dr, dc = (1, 0) if direction == DOWN else (0, 1)
    squares = list(cells(word, row, column, direction))
    if (squares[0][0] - dr, squares[0][1] - dc) in grid:
        return False
    if (squares[-1][0] + dr, squares[-1][1] + dc) in grid:
        return False
    crossings = 0
    for r, c, letter in squares:
        existing = grid.get((r, c))
        if existing is not None:
            if existing != letter:
                return False
            crossings += 1
            continue
        if (r + dc, c + dr) in grid or (r - dc, c - dr) in grid:
            return False
    return crossings > 0 or not must_cross


def shape(grid):
    """Bounding box of a grid, normalised to the top left corner."""
    rows = [r for r, _ in grid]
    columns = [c for _, c in grid]
    min_row, min_column = min(rows), min(columns)
    return (
        max(rows) - min_row + 1,
        max(columns) - min_column + 1,
        min_row,
        min_column,
    )


def search(words):
    """Every legal arrangement of the words, up to MAX_SOLUTIONS."""
    solutions = []

    def walk(grid, placed, remaining):
        if len(solutions) >= MAX_SOLUTIONS:
            return
        if not remaining:
            solutions.append((dict(grid), list(placed)))
            return
        for index, word in enumerate(remaining):
            rest = remaining[:index] + remaining[index + 1:]
            if not placed:
                for direction in (ACROSS, DOWN):
                    fresh = {(r, c): letter for r, c, letter in cells(word, 0, 0, direction)}
                    placed.append((word, 0, 0, direction))
                    walk(fresh, placed, rest)
                    placed.pop()
                continue
            for (r, c) in list(grid):
                letter = grid[(r, c)]
                for offset, ch in enumerate(word):
                    if ch != letter:
                        continue
                    for direction in (ACROSS, DOWN):
                        row = r - (offset if direction == DOWN else 0)
                        column = c - (offset if direction == ACROSS else 0)
                        if not can_place(grid, word, row, column, direction, True):
                            continue
                        added = {
                            (rr, cc): ll
                            for rr, cc, ll in cells(word, row, column, direction)
                            if (rr, cc) not in grid
                        }
                        grid.update(added)
                        placed.append((word, row, column, direction))
                        walk(grid, placed, rest)
                        placed.pop()
                        for key in added:
                            del grid[key]

    walk({}, [], list(words))
    return solutions


def build(spec, dictionary=None, blocked=None, dictionary_path=DEFAULT_DICTIONARY,
          blocklist_path=DEFAULT_BLOCKLIST):
    letters = [letter.upper() for letter in spec["letters"]]
    words = [word.upper() for word in spec["words"]]
    bonus = [word.upper() for word in spec.get("bonusWords", [])]
    if dictionary is not None:
        check_words(words + bonus, dictionary, blocked or set(), dictionary_path, blocklist_path)
    wheel = {}
    for letter in letters:
        wheel[letter] = wheel.get(letter, 0) + 1
    for word in words:
        for letter in set(word):
            if word.count(letter) > wheel.get(letter, 0):
                raise SystemExit("%s cannot be spelled from %s" % (word, "".join(letters)))
    solutions = search(sorted(words, key=len, reverse=True))
    if not solutions:
        raise SystemExit("no layout found for %s" % ", ".join(words))

    def score(solution):
        grid = solution[0]
        rows, columns, _, _ = shape(grid)
        return (max(rows, columns), rows * columns, abs(rows - columns))

    grid, placed = min(solutions, key=score)
    rows, columns, min_row, min_column = shape(grid)
    placed = [
        {
            "word": word,
            "row": row - min_row,
            "column": column - min_column,
            "direction": direction,
        }
        for word, row, column, direction in placed
    ]
    return {
        "id": spec["id"],
        "title": spec["title"],
        "letters": letters,
        "rows": rows,
        "columns": columns,
        "words": placed,
        "bonusWords": bonus,
    }


def main(argv):
    parser = argparse.ArgumentParser(description="Lay a level's words out on a crossword board.")
    parser.add_argument("spec", help="the level spec to lay out")
    parser.add_argument("--dictionary", default=str(DEFAULT_DICTIONARY),
                        help="word list every word must appear in (default: the shipped uk.txt)")
    parser.add_argument("--blocklist", default=str(DEFAULT_BLOCKLIST),
                        help="words refused outright, such as Russian-only forms")
    args = parser.parse_args(argv[1:])

    with open(args.spec, encoding="utf-8") as handle:
        spec = json.load(handle)
    dictionary = read_word_file(args.dictionary)
    blocked = read_word_file(args.blocklist)
    level = build(spec, dictionary, blocked, args.dictionary, args.blocklist)
    json.dump(level, sys.stdout, ensure_ascii=False, indent=2)
    sys.stdout.write("\n")


if __name__ == "__main__":
    main(sys.argv)
