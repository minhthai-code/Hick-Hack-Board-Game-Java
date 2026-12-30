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