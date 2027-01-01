# UI theme decision

> Task: HHD-010 · Owner: Quoc · Reviewer: Tai

## Decision

Use plain JavaFX CSS in `src/main/resources/hickhack/resources/styles.css`.
Do not add AtlantaFX or an icon library.

This replaces the AtlantaFX entry in the project handbook.

## Why

- The game needs custom farm, card and die styles that a general theme does
  not provide.
- The application then depends on JavaFX only, so it cannot fail to start
  because an optional theme or icon library is missing.
- Card, farm and die graphics are drawn with JavaFX shapes, so there are no
  image licences to track.

## What was checked

| Check | Result |
|---|---|
| All four screens load `styles.css` from the classpath with JavaFX 21.0.5 on Windows | Passed |
| The screens run without an icon or control library | Passed |
| AtlantaFX 2.0.1 with JavaFX 21 | Not tested, because it is not used |
| Launch through Maven | Pending HHD-006 and HHD-007 |
