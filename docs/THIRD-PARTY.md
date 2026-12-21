# Data sources, and the licences that apply

Two different licences apply to two different things in this repository. They are not
interchangeable, and one does not cover the other.

| What | Licence |
| --- | --- |
| The app's code: Kotlin, Gradle files, the scripts in `tools/` | MIT, as stated in the README |
| `app/src/main/assets/words/uk.txt` | **CC BY-SA 4.0** — an adapted work of the FrequencyWords list |
| The LibreOffice `uk_UA.dic` / `uk_UA.aff` files | **MPL 1.1** — not redistributed here; downloaded at build time |

---

## 1. The word list: CC BY-SA 4.0

`app/src/main/assets/words/uk.txt` is an adaptation of the Ukrainian frequency list from
**FrequencyWords** (<https://github.com/hermitdave/FrequencyWords>), which is itself derived from
OpenSubtitles2018. That list is licensed **Creative Commons Attribution-ShareAlike 4.0
International**.

- Licence text: <https://creativecommons.org/licenses/by-sa/4.0/>
- Attribution: FrequencyWords (hermitdave), Ukrainian list `uk_50k`, derived from
  OpenSubtitles2018.

**The list is distributed under CC BY-SA 4.0, and so is anything you build from it.** The code is
not: ShareAlike reaches the adapted list, not the application that reads it, so the app can stay
under MIT while `uk.txt` stays under CC BY-SA 4.0. If you redistribute this game, or a word list
derived from it, keep the credit, keep the link to the licence, say what you changed, and license
the list under CC BY-SA 4.0 or a compatible licence.

### What was changed

The frequency list was adapted as follows, by `tools/build_words.py`:

- **Filtered by length**: only words of 3 to 9 letters were kept.
- **Filtered by character set**: only words made entirely of Ukrainian letters were kept;
  apostrophes, hyphens, digits and Latin characters were dropped.
- **Intersected with a dictionary**: a word was kept only if the LibreOffice Ukrainian dictionary
  recognised it, either as a stem or through its affix rules. This is what removes Russian forms
  and misspellings that a subtitle corpus contains.
- **Russian-only forms removed**: words on `tools/russian-forms.txt` were dropped by hand.
- **Reordered**: the surviving words are sorted by frequency, most common first, and written in
  upper case, one per line.
- **Reduced**: 50,000 words in, 22,670 out.

No words were added that were not already in the FrequencyWords list.

---

## 2. The dictionary: MPL 1.1, and what it means here

The build reads the **LibreOffice Ukrainian spelling dictionary** — `uk_UA.dic` (350,658 stems)
and `uk_UA.aff` (the affix rules) — from
<https://github.com/LibreOffice/dictionaries/tree/master/uk_UA>. It was written by Andriy Rysin
and built on the dict_uk (ВЕСУМ) project. Its README states it is licensed under the **Mozilla
Public License 1.1**.

MPL 1.1 is a file-level copyleft licence, and these are the terms that matter for anyone reusing
this work:

- **The files keep their licence.** Nothing here relicenses `uk_UA.dic` or `uk_UA.aff`. If you
  redistribute those files, or your own modified versions of them, they are still governed by MPL
  1.1 (Section 3.1: Source Code versions may be distributed only under the terms of that licence
  or a later version of it, with a copy of the licence).
- **Modifications have to be described.** Section 3.3 requires a file documenting the changes and
  their dates, and a statement that the modification derives from the Original Code, naming the
  Initial Developer. That applies to changes made to the MPL-covered files, not to a program that
  merely reads them.
- **A larger work is allowed.** Section 3.7 permits combining the covered files with other code
  and distributing the combination as one product, as long as the licence's requirements are met
  for the covered part.
- **Multiple-licensed parts are possible.** Section 13 lets the Initial Developer offer an
  alternative licence for designated files; the `uk_UA` files here are offered under MPL 1.1.

**What this project does with them:** it downloads them at build time and reads them. The
dictionary is used to *check* words, not as a source of them: no text from `uk_UA.dic` or
`uk_UA.aff` is copied into the repository or into the APK, and neither file is redistributed. The
list that ships comes from FrequencyWords (section 1), which is why it carries the CC BY-SA 4.0
obligations rather than the MPL ones. If you change the build to ship the dictionary files
themselves, or a word list generated from them rather than checked against them, the MPL 1.1
requirements above apply to that material and this file needs updating.

---

## 3. What is not used, and why

**VESUM / dict_uk** (<https://github.com/brown-uk/dict_uk>) is the richer Ukrainian dictionary: the
same family of ~350k lemmas, plus tags for slang, rare and bad words, and suggested replacements
for Russianisms. Its data is **CC BY-NC-SA 4.0**, which forbids commercial use. It is the wrong
foundation for an app that might one day be sold, so it is not used.
