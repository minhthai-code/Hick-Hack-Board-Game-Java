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