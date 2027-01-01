# 01 — Project Handbook

> Hick Hack — Digital Edition · VGU · WiSe 26/27
> Owner: Minh Thai · Reviewer: Tai · Sprint 0

## Project definition

**This year (WiSe 26/27):** build a digital version of *Hick Hack in
Gackelwack* (Stefan Dorra, Zoch, 2001) — a turn-based card game for
2–6 players with a desktop JavaFX user interface.

**Team:** 3 members — Minh Thai, Tai, Quoc. Team-size confirmation from
the lecturer is **PENDING** (see §4).

## Current-year scope

**In scope (Sprint 0 framing — refined in later issues):**

- A single-machine, turn-based desktop game for 2–6 players (human)
- 6 farmyards, 60-card deck (poultry, fox, fleeing-poultry), 78 grain
  cubes, 1 die
- Round flow: simultaneous card commit → reveal → resolve → replenish →
  draw
- Scoring by grain value, fox-eats-poultry, fleeing-poultry −2; end when
  the grain bag is exhausted
- Native JavaFX desktop app, packaged for Linux + Windows (`jpackage`)
- Save/load (JSON), settings, results screen, in-game rules screen

**Out of scope:**

- Online multiplayer
- Browser or mobile client
- Campaign mode, level editor, cosmetic DLC

## Project structure & technology decisions

### Folder layout

```
Hick-Hack-Board-Game-Java/
├── docs/
│   ├── 01-project/
│   │   ├── project-handbook.md
│   │   └── project-handbook.pdf
│   ├── 02-game-rules/
│   │   ├── game-rules.md
│   │   └── game-rules.pdf
│   └── 03-team-development/
│       ├── team-guide.md
│       └── team-guide.pdf
├── src/
│   ├── main/
│   │   ├── java/com/hickhack/
│   │   │   ├── app/        — application services (use cases)
│   │   │   ├── domain/     — rules, entities, value objects (no JavaFX)
│   │   │   ├── engine/     — game loop, phase transitions, resolution
│   │   │   ├── persistence/ — JSON save/load (no JavaFX)
│   │   │   ├── ai/         — player agents
│   │   │   ├── exception/  — project exception hierarchy
│   │   │   ├── logging/    — java.util.logging config
│   │   │   └── ui/         — JavaFX only
│   │   │       ├── MainApp.java
│   │   │       ├── screen/ — views (BoardView, MainMenuView, …)
│   │   │       ├── shell/  — AppShell, ScreenNavigator
│   │   │       └── anim/   — UiAnimator, AnimationSettings
│   │   └── resources/
│   │       ├── css/app.css
│   │       ├── fxml/       — (menus, dialogs, rules — optional FXML)
│   │       ├── images/     — card faces, farm art, background
│   │       ├── fonts/      — Cinzel, Inter (+ OFL licences)
│   │       └── logging.properties
│   └── test/java/com/hickhack/  — JUnit 5 tests (mirror the package layout)
├── pom.xml
├── README.md
├── LICENSE
└── .gitignore
```

**Rule:** `domain`, `engine`, `app`, `persistence`, `ai`, `exception` and
`logging` never import JavaFX. `ui/` is the only package allowed to import
`javafx.*`. Enforced by `PackageBoundaryTest`.

### Technology decisions

| Concern | Choice | Why |
|---|---|---|
| Language | Java 21 (LTS) | Course uses Java; Java 21 is the current LTS |
| Desktop framework | JavaFX 21 | Native desktop window, own window, no browser; covered by the course outline |
| Theme | AtlantaFX 2.0.1 + custom CSS | JavaFX 21-compatible release; CSS-first theme |
| Rendering | JavaFX `Canvas`, `Pane`, custom components | Reusable game UI components without a 3D engine |
| Layout | FXML for menus/settings, Java for the game board | Where declarative helps; where code is clearer |
| Icons | inline CSS / small vector assets | no extra library required for this game |
| Build | Maven | Dependency + build management |
| Tests | JUnit 5 | Standard for Java |
| Coverage | JaCoCo | Report in `target/site/jacoco/` |
| Formatting | Spotless (Google Java Format, AOSP) | Enforced in `verify` |
| Static analysis | SonarQube (optional) | Config only; no server required |
| Logging | `java.util.logging` | Built into the JDK |
| Persistence | JSON via Jackson, `java.nio.file` streams | Streams & files rubric line; human-readable saves |
| Desktop packaging | `jpackage` | JDK tool; Linux + Windows installers (Windows built on Windows) |
| CI | GitHub Actions (`mvn verify` on JDK 21) | Runs on every PR; branch protection requires the check |

## Grading criteria & evidence map

> Owner: Quoc · Reviewer: Minh Thai · Issue: [issue 11](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/11)

This section lists the course grading categories and the concrete evidence
that demonstrates each one. Update it whenever a PR that adds evidence is
merged.

**Points:** the official point values are not recorded in this repository
yet. Every `TBC` below must be replaced with the value from the course
handout before HHD-003 is closed.

**Status values**

- **DONE** — the evidence is merged to `develop`.
- **PARTIAL** — some evidence is merged; the listed follow-up tasks add the
  rest.
- **PENDING** — nothing is merged yet; the listed follow-up tasks add it. An
  open PR still counts as PENDING.

| Criterion | Points | Status | Evidence so far | Follow-up tasks |
|---|---:|---|---|---|
| Runnable Program | TBC | PENDING | None merged | [issue 14](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/14) (Maven project), [issue 15](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/15) (entry point), [issue 16](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/16) (screens), [issue 38](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/38) (full GUI match), [issue 46](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/46) (installers), [issue 47](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/47) (release smoke test) |
| Milestones | TBC | PARTIAL | [Sprint structure and contributions](../03-team-development/team-guide.md), [PR 57](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/57), [PR 58](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/58), [PR 59](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/59), [PR 63](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/63) | [issue 38](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/38) (playtest), [issue 43](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/43) (milestone records), [issue 48](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/48) (`docs/COURSE_MILESTONES.md`) |
| Object Orientation | TBC | PENDING | In review: `Card`, `Player`, `Farm`, `Die`, `CornCube` ([PR 62](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/62)), `RoundResolver` ([PR 65](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/65), [PR 66](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/66)), `GameState` ([PR 68](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/68)) | [issue 19](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/19) (`Game`), [issue 27](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/27) (fox resolution), [issue 32](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/32) (`ScoreCalculator`) |
| Collections | TBC | PENDING | In review: `Deck` ([PR 67](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/67), [PR 69](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/69)), `CornSupply` with `EnumMap` ([PR 64](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/64)), farm grouping with `Map` and `List` ([PR 65](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/65)), discard pile ([PR 68](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/68)) | [issue 20](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/20), [issue 21](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/21), [issue 24](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/24), [issue 29](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/29), [issue 30](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/30) |
| Exception handling | TBC | PENDING | In review: input validation in the models ([PR 62](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/62)) and `CornSupply` ([PR 64](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/64)) | [issue 39](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/39) (`InvalidGameActionException`), [issue 40](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/40) (invalid save files) |
| Streams & Files | TBC | PENDING | None merged | [issue 40](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/40) (`GameSaveService`), [issue 41](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/41) (`BackgroundSaveService`) |
| Threads | TBC | PENDING | None merged | [issue 41](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/41) (background save/load), [issue 36](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/36) (non-blocking dice animation) |
| Clean Code | TBC | PENDING | Conventions only: [folder layout and technology decisions](#project-structure--technology-decisions). In review: unit tests in [PR 62](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/62), [PR 64](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/64), [PR 65](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/65), [PR 66](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/66), [PR 67](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/67), [PR 68](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/68), [PR 69](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/pull/69) | [issue 42](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/42) (test suite), [issue 44](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/44) (SonarQube), [issue 45](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/45) (Spotless, JaCoCo) |
| Documentation | TBC | PARTIAL | [Project handbook](project-handbook.md), [game rules](../02-game-rules/game-rules.md), [team guide](../03-team-development/team-guide.md) | [issue 43](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/43) (JavaDoc, UML, user and technical docs), [issue 48](https://github.com/minhthai-code/Hick-Hack-Board-Game-Java/issues/48) (submission documents) |

### Keeping the map current

1. When a PR is merged, its author moves the evidence out of "In review" and
   adds the class, test file or document path.
2. Set the status to DONE only when the evidence covers the whole criterion.
3. The reviewer checks that every path and link in the changed row opens.
