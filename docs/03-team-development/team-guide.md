# 03 — Team & Development Guide

> Hick Hack — Digital Edition · VGU · WiSe 26/27
> Owner: Minh Thai · Reviewer: Quoc · Sprint 0

## Git workflow

### Branches

| Branch | Purpose |
|---|---|
| `main` | Release branch only — updated by release PR from `develop` |
| `develop` | Integration branch — every task lands here first |
| `type/HHD-XXX-topic` | Feature / docs / fix branch — one per issue; deleted after merge |

Examples: `docs/HHD-001-project-handbook`, `feat/HHD-020-game-engine`,
`fix/HHD-031-save-bug`.

**Rules:**
- Never commit directly to `main` or `develop`.
- Branch off `develop`, PR back into `develop`.
- Delete the branch after merge (GitHub auto-delete enabled).

### Commits

Format: `type(HHD-XXX): short summary`

Types: `docs`, `feat`, `fix`, `refactor`, `test`, `chore`, `ci`.

Examples:
- `docs(HHD-001): add project handbook`
- `feat(HHD-015): implement GameSetup domain model`
- `fix(HHD-031): handle invalid save file`

### Pull requests

- Base branch is `develop` (never `main`, except release PRs).
- Title: same as the main commit.
- Body: what changed, evidence (`mvn clean verify` tail), AC checklist,
  `Closes HHD-XXX`.
- Labels: `type:task`, `area:*`, `owner:*`, `priority:*`, `sprint:*`.
- Milestone: the sprint milestone.
- CI check: `Maven verify (Java 21)` must be green.

### Reviewing (rotating)

- Reviewer is the issue's **Reviewer** (rotating: Minh ↔ Tai ↔ Quoc).
- One approval is expected before merge — *when a second member is
  available*. During Sprint 0 the primary owner may merge after self-review;
  the PR body states "self-reviewed".
- Reviewer checks: AC met? docs updated? no conflict markers? CI green?
- If the reviewer is unavailable, the third member may review and note it
  in the PR.

### Merging

- Feature / docs PR → `develop`: **Squash and merge**.
- Release PR `develop` → `main`: **Create a merge commit** + tag
  `v0.x.y-sN`.
- Never merge with conflicts or red CI.

### Conflicts

- `git fetch origin && git merge origin/develop` on your branch.
- Resolve, `git add`, `git commit`.
- `git push` (normal push); use `--force-with-lease` only after rebase.
- Verify: `grep -rn "<<<<<<<\|=======\|>>>>>>>" docs/` → empty.
- Do not force-push `main` or `develop`.

### Sprint close-out

At the end of each sprint:
1. Tag `develop` with `v0.x.y-sN`.
2. Release PR `develop` → `main` (merge commit).
3. Close the sprint milestone.
4. Update the sprint log.

## Sprint structure

### Cadence

- **Sprint length:** 1 week — adjusted to the course calendar when a
  milestone deadline is close.
- **Sprint planning:** first day, ≤ 30 min → sprint goal + ordered backlog
  with owners. Output: the milestone description on the board.
- **Progress check-in:** mid-sprint, 10–15 min → what's done / blocked /
  next (async in chat is fine; outcome recorded on the board).
- **Review / demo:** last day → show what runs, not slides.
- **Retrospective:** same day, 15 min → what worked / what didn't / one
  change for the next sprint. Recorded in the sprint log.

### Boards and labels

- One GitHub Project (Hick Hack Board Game).
- Columns: `Todo → In Progress → Review → Done`.
- Each issue has `type:*`, `area:*`, `owner:*`, `priority:*`, `sprint:*`
  labels and belongs to its sprint milestone.

### Definitions

**Definition of Ready (DoR)** — a task is ready when:
- It has an ID, epic, sprint, priority, owner and reviewer.
- The goal is one or two sentences.
- Deliverables name the exact files or settings.
- Acceptance criteria are checkable yes/no.
- Dependencies are listed (or "None").
- Estimate is set.

**Definition of Done (DoD)** — a task is done when:
- Merged to `develop` via a reviewed PR.
- `mvn clean verify` is green (or "none required" is justified).
- Manual evidence is attached where relevant.
- Docs/logging are updated; backlog record is current.
- Every acceptance criterion verified — not "code written".
- Branch deleted; issue moved to Done.

## Contributions

### Per-member responsibilities

| Area | Primary | Back-up |
|---|---|---|
| Domain model & engine (rules, scoring, resolution) | Tai | Minh Thai |
| JavaFX UI & game screens | Quoc | Minh Thai |
| Project management, docs, workflow, CI | Minh Thai | Tai |
| Tests & quality (JUnit, JaCoCo, Spotless) | All | — |

**Every member** owns implementation, tests, review and documentation for
their own issues. Rotating review: Minh ↔ Tai ↔ Quoc.

### How contributions are recorded

- **Per task:** the issue's `owner:*` label and the PR author.
- **Per sprint:** a "Contributions" sub-section in `docs/SPRINT_LOG.md`
  listing task → owner → reviewer → PR.
- **Code evidence:** the merged PR body (what changed, evidence tail, AC
  checklist).
- **No separate spreadsheet** — the board + sprint log are the source of
  truth.

### Review rotation

1. The issue's **Reviewer** field is authoritative.
2. If the reviewer is unavailable, the third member reviews and notes it
   in the PR ("reviewed by X — assigned reviewer unavailable").
3. During Sprint 0 a primary owner may merge after self-review with a note
   in the PR ("self-reviewed — reviewer offline"); this ends when a second
   member is online for a full sprint.