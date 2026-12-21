#!/usr/bin/env python3
"""Pick a level from the shipped word list: an anchor word, the words hiding inside it, a spec.

    python3 tools/pick_level.py --anchor-length 8 --words 9 --id 2 --title Море \
        > tools/level-002.spec.json

The anchor is the longest word of the level, and every other word has to be spellable from the
anchor's own letters, because that is what the wheel is built from. The picker prefers common
words: the list is ordered by how often people write each word, so an anchor near the top is one
a player will recognise, and so are the words hiding in it.

It writes a spec, not a level: tools/generate_level.py lays the spec out on a board.
"""
from __future__ import annotations

import argparse
import json
import sys
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from generate_level import (  # noqa: E402
    DEFAULT_BLOCKLIST,
    DEFAULT_DICTIONARY,
    build,
    read_word_file,
)

ROOT = Path(__file__).resolve().parent.parent
ANCHOR_SEARCH_DEPTH = 600


def load_ranked(path: Path) -> list[str]:
    """The shipped list, in the order it is written: most frequent first."""
    words = []
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#"):
            words.append(line.upper())
    return words


def fits(word: str, letters: Counter) -> bool:
    counts = Counter(word)
    return all(counts[letter] <= letters[letter] for letter in counts)


def pick(ranked: list[str], anchor_length: int, word_count: int) -> dict:
    masks = {word: sum(1 << (ord(c) - 0x0400) for c in set(word)) for word in ranked}
    counts = {word: Counter(word) for word in ranked}
    # Board words are four letters or longer: three-letter Ukrainian words are mostly prepositions
    # and conjunctions (про, але, або), which are legal but dull to hunt for.
    short = [w for w in ranked if 4 <= len(w) <= anchor_length - 2]
    short_any = [w for w in ranked if 3 <= len(w) <= anchor_length - 2]

    best = None
    for anchor in ranked[:ANCHOR_SEARCH_DEPTH]:
        if len(anchor) != anchor_length:
            continue
        if len(set(anchor)) < anchor_length - 1:   # too many repeats make a dull wheel
            continue
        anchor_mask = masks[anchor]
        anchor_counts = counts[anchor]
        hidden = [w for w in short
                  if w != anchor and (masks[w] & ~anchor_mask) == 0 and fits(w, anchor_counts)]
        if len(hidden) < word_count:
            continue
        # Prefer the candidate whose hidden words are the most common, and longer than three.
        score = sum(1.0 / (1 + ranked.index(w)) * len(w) for w in hidden[:word_count])
        if best is None or score > best[0]:
            best = (score, anchor, hidden[:word_count])

    if best is None:
        raise SystemExit("no anchor of %d letters with %d words hiding in it" % (anchor_length, word_count))

    _, anchor, hidden = best
    board = hidden[: word_count - 1]
    anchor_counts = Counter(anchor)
    anchor_mask = masks[anchor]
    extras = [w for w in short_any
              if w != anchor and w not in board
              and (masks[w] & ~anchor_mask) == 0 and fits(w, anchor_counts)]
    bonus = extras[:3]
    return {
        "anchor": anchor,
        "words": [anchor] + board,
        "bonusWords": bonus,
    }


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--anchor-length", type=int, default=8)
    parser.add_argument("--words", type=int, default=9, help="words on the board, anchor included")
    parser.add_argument("--id", type=int, required=True)
    parser.add_argument("--title", required=True)
    parser.add_argument("--dictionary", default=str(DEFAULT_DICTIONARY))
    parser.add_argument("--blocklist", default=str(DEFAULT_BLOCKLIST))
    args = parser.parse_args(argv[1:])

    ranked = load_ranked(Path(args.dictionary))
    picked = pick(ranked, args.anchor_length, args.words)
    spec = {
        "id": args.id,
        "title": args.title,
        "letters": list(picked["anchor"]),
        "words": picked["words"],
        "bonusWords": picked["bonusWords"],
    }
    # Lay it out before printing, so a spec that cannot become a board never leaves this script.
    dictionary = read_word_file(args.dictionary)
    blocked = read_word_file(args.blocklist)
    build(spec, dictionary, blocked, args.dictionary, args.blocklist)
    json.dump(spec, sys.stdout, ensure_ascii=False, indent=2)
    sys.stdout.write("\n")
    print("anchor %s, words %s" % (picked["anchor"], " ".join(picked["words"])), file=sys.stderr)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
