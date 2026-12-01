---
type: Guide
title: "Reading guide"
description: "Where to start in this bundle: four reading paths by goal, with times."
tags: [docs, onboarding]
status: draft
---
# Reading guide

## TL;DR

- **New here?** Read the [product overview](product/overview.md), then the [server integration plan](plans/PGAPP-0005-server-integration-plan.md).
- **Building the UI?** The [design system](design/design-system.md) says which values live in code.
- **Writing a document?** Read [How we write documentation here](WRITING-STYLE.md) first.

---

## Reading paths

| Goal | Read, in order | Time |
|---|---|---|
| Understand the app | [Product overview](product/overview.md), [data layer](architecture/data-layer.md) | 15 min |
| Know what comes next | [Server integration plan](plans/PGAPP-0005-server-integration-plan.md), [roadmap](plans/roadmap.md) | 20 min |
| Build or review UI | [Brand identity](design/brand-identity.md), [design system](design/design-system.md) | 20 min |
| Contribute a change | [GitFlow](guides/gitflow.md), [testing strategy](guides/testing-strategy.md), [manual testing](runbooks/manual-testing.md) | 20 min |

## Where the truth lives

- **Code first:** when a document and the code disagree, the code wins and the document gets fixed.
- **Ticket records:** why something changed is in [tickets](tickets/), one record per ticket.
- **Changes to this bundle:** newest first in [log.md](log.md).

## What it means for you

- Start with the path that matches your goal; skip the rest.
- Found a document that contradicts the code? Fix it in the same PR, or open a ticket.
- Run `uv run scripts/okf-bundle.py index` and then `check` before committing.
