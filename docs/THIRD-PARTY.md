# Third-party data

The word list the game ships is built from two sources. Both are free to use in an application
you can sell; neither carries a NonCommercial restriction.

## LibreOffice Ukrainian spelling dictionary (uk_UA)

- Files: `uk_UA.dic` (8.6 MB, 350,658 stems) and `uk_UA.aff` (207 KB of affix rules).
- Licence: **MPL 1.1** (Mozilla Public License).
- Author: Andriy Rysin, built on the dict_uk (ВЕСУМ) project.
- Source: <https://github.com/LibreOffice/dictionaries/tree/master/uk_UA>

It decides what counts as a Ukrainian word. Its affix rules are what make an inflected form like
"картоплі" valid even though only the stem is listed.

The MPL is file-level copyleft: it covers the dictionary files and anything modified from them, not
the application that reads them. The game ships a derived list of words, not the dictionary files.

## FrequencyWords, Ukrainian list (uk_50k)

- File: `uk_50k.txt`, 50,000 words with the number of times each occurs.
- Licence: **CC BY-SA 4.0** for the content (MIT for the code that generated it).
- Source: <https://github.com/hermitdave/FrequencyWords>, derived from OpenSubtitles2018.

It decides what counts as a word people actually use. Without it, a dictionary the size of the one
above would fill the game with vocabulary nobody would ever guess.

The list the game ships is a derivative of this data, so the attribution above travels with it:
`app/src/main/assets/about.txt` shows it inside the app, from the ⓘ in the corner of the screen.

## What is not used, and why

**VESUM / dict_uk** (<https://github.com/brown-uk/dict_uk>) is the richer dictionary: the same
family of ~350k lemmas, plus tags for slang, rare and bad words, and suggested replacements for
Russianisms. Its data is **CC BY-NC-SA 4.0**, which forbids commercial use. It is the wrong
foundation for an app that might one day be sold, so it is not used here.
