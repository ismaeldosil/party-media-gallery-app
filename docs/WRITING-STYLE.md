---
type: Style Guide
title: "How we write documentation here"
description: "The easy-to-scan shape and the OKF rules every document in this bundle follows."
tags: [docs, style, okf]
status: stable
---
# How we write documentation here

## TL;DR

- **Every document must be easy to scan.** Short, visual, one idea per line.
- **The first screen says what the document is, what it concludes, and what to do.**
- **No fact is ever dropped, and no emojis:** detail moves to a table or a later section; status is a word.

---

## The shape of every document

```
# Title: what this is, in plain words

## TL;DR
- 3 bullets max. Bold key phrase + one short sentence.

---

## Sections ...           <- one topic per section, numbered if order matters

## What it means for you  <- 2-4 bullets: what the reader should do or remember
```

## Rules

| Rule | Do | Don't |
|---|---|---|
| **One idea per line** | Bullets, short sentences (25 words or fewer) | Paragraphs of 5+ lines |
| **Tables for comparisons** | 6 columns or fewer, short cells | Long sentences inside cells |
| **Status at a glance** | A word in its own column or at the start of the line | Status hidden in prose |
| **No emojis** | Words: `Done`, `Pending`, `Blocker`, `Verified`, `To verify` | Emojis, colour circles, icons |
| **Bold the key words** | One or two per bullet | Whole sentences in bold |
| **Diagrams** | Mermaid | ASCII art |
| **Steps** | Numbered list, each with a **Check:** line | Steps buried in paragraphs |
| **Headings** | Tell the content ("How the app stores parties") | Vague ("Notes", "Misc") |
| **Links** | To the section that has the detail | Repeating the detail in two places |
| **Observation vs conclusion** | Write what the code or source shows, with its path; mark conclusions `To verify` until checked | Turning an observation into a guarantee |
| **Code is the source of truth** | Cite the file (`Color.kt`) when a document states a value | Copying values that already live in code without saying where |

## Status labels

| Kind | Labels |
|---|---|
| Status of a task or item | `Done` · `In progress` · `Pending` · `Not started` · `Blocker` |
| Severity of a finding | `High` · `Medium` · `Low` |
| Verification of a claim | `Verified` (with its source) · `To verify` |
| Decisions | `In force` · `Superseded by <ticket>` |
| Trade-offs | `Pro:` · `Con:` |
| Who does a step | `(owner)` when only the owner can do it |

## OKF: the format of this folder

`docs/` is an **Open Knowledge Format (OKF) v0.2 bundle** ([spec](https://github.com/GoogleCloudPlatform/knowledge-catalog/blob/main/okf/SPEC.md)): markdown files with YAML frontmatter.

**Every document starts with this frontmatter:**

```yaml
---
type: Guide                   # REQUIRED. One of the types below
title: "GitFlow in this repository"
description: "One sentence: what the reader gets."
tags: [git, workflow]
status: draft                 # draft | stable | deprecated
stale_after: 2027-03-01T00:00:00Z   # only for content that ages (versions)
# verified: { by: human:<github-user>, at: 2026-12-01T10:00:00Z }   # added by a person after reviewing
---
```

| Field | Rule |
|---|---|
| `type` | **Required.** One of: `Guide`, `Style Guide`, `Current State`, `Inventory`, `Decision Log`, `Plan`, `Architecture`, `Overview`, `Runbook`, `Ticket Record` |
| `title`, `description` | Always. The description is what `index.md` shows |
| `status` | `draft` until a person reviews it; then `stable`; `deprecated` keeps it for links |
| `stale_after` | On anything with versions. After that date, re-check it |
| `verified` | **Only a person adds it, after reviewing** |

**Ticket records** in `tickets/` also keep `ticket`, `loop`, `authors`, `date` and `summary`.

**Reserved files:**
- `index.md` in every folder is **generated**: run `uv run scripts/okf-bundle.py index`. Never edit it by hand.
- `log.md` at the root: one `## YYYY-MM-DD` section per day, newest first, one line per change.

**Links:** relative paths (`../plans/roadmap.md`). Links starting with `/` break on GitHub.

**Check before every commit:** `uv run scripts/okf-bundle.py check` must say `OK`.

## Security: mask anything that helps an attacker

| Mask | Written as |
|---|---|
| Ports (all of them, local ones too) | `****`, e.g. `localhost:****` |
| IPs and network ranges | `**.**.*.*/**` |
| Cloud project and account IDs | first 2 letters + `*******` |
| Emails of accounts with access | `****@****` |
| Passwords, tokens, keys, service account files | **never written, not even masked** |

- **Not masked:** `127.0.0.1`, `localhost`, `0.0.0.0/0`, file line numbers (`App.kt:38`).
- The real values live in the build files, `.env.example` and the README. Never paste them into a document.
- `uv run scripts/okf-bundle.py check` flags unmasked IPs and ports.

## What it means for you

- Writing a new document? Copy the shape above and add a line to `log.md`.
- Reviewing one? If the first screen does not tell you what to do, it is not done.
- Before committing, run `index` and then `check`.
