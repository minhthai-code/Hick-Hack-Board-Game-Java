# 01 — Project Handbook

> Hick Hack — Digital Edition · VGU · WiSe 26/27
> Owner: Minh Thai · Reviewer: Tai · Sprint 0

## 1. Project definition

**This year (WiSe 26/27):** build a digital version of *Hick Hack in
Gackelwack* (Stefan Dorra, Zoch, 2001) — a turn-based card game for
2–6 players with a desktop JavaFX user interface.

**Team:** 3 members — Minh Thai, Tai, Quoc. Team-size confirmation from
the lecturer is **PENDING** (see §4).

## 2. Current-year scope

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