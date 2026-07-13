# Matane backend

## Context

Matane is a Japanese dictionary app. Users can look up words, browse different
lists of kanji and also explore radicals, the components kanji are made up of.
Data is connected everywhere possible: The details of a word link to the kanji
that occur in the word, a kanji lists up the radicals contained within, etc.
This repository contains a new from-scratch implementation of the backend for
this dictionary app.

## Tech stack

- **Kotlin**
- **Ktor**
- **SQLDelight**
- **kotlinx.serialization**
- **Konsist**
- **GitLab actions**

## Core concepts

- A **word** is a Japanese word, e.g. 海外. Words have different **meanings** and
  **readings**. Readings may be restricted to a certain meaning.
- A single word might have different **variants**.
- Words are often referred to as **vocabulary**.
- Words may contain **kanji**.
- A **kanji** is a Japanese character adapted from Chinese. Like words, they
  have **meanings** and **readings**.
- A single unicode character might be both a word and a kanji, e.g. 海.
- Kanji are composed of **radicals**.

## Dictionary data

The project makes use of the following public-domain projects as data sources:

- the [RADKFILE / KRADFILE project](https://www.edrdg.org/krad/kradinf.html)
  for data on radicals and kanji
- the [KANJIDIC project](http://www.edrdg.org/wiki/index.php/KANJIDIC_Project)
  for data on kanji
- the [JMDICT project](https://www.edrdg.org/jmdict/j_jmdict.html) for data on
  words.

## Project structure and architecture

The architecture of the project and how its different layers are represented in
the directory structure is represented in Konsist tests, see:

`server/src/test/kotlin/christianzoeller/dev/matane/backend/conventions`

These tests also define a set of implementation guidelines.

## Further implementation guidelines

- Konsist tests are only written by humans.
- Acceptance tests
  (found in `server/src/test/kotlin/christianzoeller/dev/matane/backend/acceptance`)
  are only written by humans.
- Integration tests
  (found in `server/src/test/kotlin/christianzoeller/dev/matane/backend/integration`)
  are only written by humans.
- Committing must be explicitly approved by a human.
- Use comments and doc comments only when explaining **why** some code is
  needed. Comments should not rephrase what the code expresses.

## Commands to build, test and run

| Task              | Description       |
|-------------------|-------------------|
| `./gradlew test`  | Run the tests     |
| `./gradlew build` | Build the project |
| `./gradlew run`   | Run the server    |
