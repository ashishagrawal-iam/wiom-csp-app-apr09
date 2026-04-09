# CSP App — Phase-Wise Build Packages (Lean)

**Date:** March 31, 2026

---

## How It Works

```
Skills folder    → already in agent's project config (never uploaded)
Phase 0 files    → added to project once, stay permanently
Phase 1-5 files  → added incrementally, one phase per conversation
```

Each phase: upload the phase folder → paste the PHASE_X_INSTRUCTION.md → agent builds → verify → next phase.

---

## What's Always Available (Never Uploaded)

| Source | What | Why always available |
|---|---|---|
| **Skills folder** (12 skills) | Architecture, rendering, UI generation, testing, debugging | Project-level config. Agent reads automatically. |
| **Phase 0 files** (after Phase 0) | Constitution, Brand Guardrails, Component Registry v1.0 | In codebase after first phase. Referenced by all later phases. |

---

## Per-Phase Uploads

| Phase | Files to upload | Count | What agent builds |
|---|---|---|---|
| **0 — Foundation** | Constitution, Brand Guardrails, Component Registry v1.0 + instruction | **4** | Project scaffold + tokens + theme |
| **1 — Home Shell** | Home v3.0 Refactored + home_labels.json + instruction | **3** | Home shell + ALL generic renderers |
| **2 — Assurance Strip** | Strip spec + build instructions + labels + instruction | **4** | 4 chips + 4 drilldowns |
| **3 — Install + Restore** | Install spec + build + labels + Restore spec + build + labels + instruction | **7** | Drilldown content + action sheets |
| **4 — NetBox** | NetBox spec + labels + instruction | **3** | 10 NetBox surfaces |
| **5 — Wallet** | Wallet spec + labels + instruction | **3** | 6 Wallet screens |

**Max 7 files in any phase. No duplication. No confusion.**

---

## Phase Dependencies (REVISED — screen-complete phases)

**Principle:** A phase = a screen that works end-to-end. Never split a single screen across phases. Each sub-phase is small enough for one agent context, self-contained in its module, and produces a testable increment.

```
Phase 0  — Foundation (tokens, theme, scaffold)
   ↓
Phase 1  — Home shell (header, drawer, strip container, feed container, empty states)
   ↓
Phase 1a — Assurance Strip complete (4 chips + 4 drilldowns, sub-packages in feature/home/)
Phase 1b — Individual TaskCard renderer (generic, state-driven)
Phase 1c — Batch Block Card
Phase 1d — Incident Block Card
   ↓
Phase 2a — Install drilldown + 3 action sheets (feature/home/ui/drilldowns/install/)
Phase 2b — Restore drilldown + 2 action sheets (feature/home/ui/drilldowns/restore/)
Phase 2c — Card → drilldown wiring + state machine (EXPLICIT — wiring is its own unit)
   ↓ Home complete — all cards, all drilldowns, all CTAs working
Phase 3  — Wallet (feature/wallet/ — independent module, repository pattern)
Phase 4  — NetBox (feature/netbox/ — independent module, repository pattern)
```

**Key rules:**
- Phases 1a-1d are sub-phases within feature/home — not separate modules
- Phases 2a-2b write to sub-packages of feature/home — not separate modules
- Phase 2c is EXPLICIT wiring — never assumed done by previous phases
- Phases 3 and 4 are independent modules — can run in parallel after Phase 2c
- Every feature module (Phase 3, 4, future) follows the Feature Module Template (architecture skill)
- Every feature module has a debug panel for state testing

---

## Estimated Timeline

| Phase | Sequential | Notes |
|---|---|---|
| 0 | 1 day | Blocking — everything depends on this |
| 1 + 1a-1d | 2-3 days | Home screen complete |
| 2a-2c | 2-3 days | All drilldowns + wiring complete |
| 3 + 4 | 3-5 days (parallel) | Independent modules with repository pattern |
| **Total** | **~12-14 days parallel, ~22 days sequential** | |

---

*Phase-Wise Build Packages (Lean) v1.0 | March 31, 2026*
