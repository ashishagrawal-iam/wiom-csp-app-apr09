# Spec Amendment v1 — Card Structure, Delegation Lifecycle, Task Closure

**Date:** April 9, 2026
**Status:** DRAFT — pending consultant review
**Amends:**
- Component Registry v1.0 (§2.4, §4)
- Home Visual Spec v3.0 (§7)
- Install Flow Visual Spec v1.4 (§2.2, §2.3, §2.4, §2.5)
- Restore Flow Visual Spec v1.0 (§2, §2.4, §2.5, §4)

**Source:** Founder decisions — April 9, 2026 session

---

## Amendment 1: Card = 2 lines, no CTA

### What changes

The task card on the home feed is reduced from 3 lines to 2 lines. The CTA line (Line 3) is removed entirely. All cards are tappable and open the drilldown. No action buttons on any card, ever.

### New card structure

```
┌─[4dp accent]────────────────────────────────────────┐
│  [icon] Type · #ID · Locality                  (N)  │
│  [context · urgency]                                 │
└─────────────────────────────────────────────────────┘
```

**Line 1 — Identity:**
`[icon] typeLabelHi · #taskId · locality` with optional update badge `(N)` right-aligned.

**Line 2 — Context + Urgency:**
Server-composed string. Formula: `[what's happening / what needs attention] · [time pressure]`

### Reasoning

No task action in this app is deterministic (single-tap, no decision). Every action requires context available only in the drilldown:
- "शुरू करें" → CSP needs address, slot details, customer info before starting
- "समय भेजें" → CSP needs to pick slot dates/times
- "व्यक्ति चुनें" → CSP needs to choose from executor list
- "ठीक करें" → CSP needs proof steps, diagnostics
- "बदलें" (change executor) → CSP needs context + executor list

Since every action requires the drilldown, a CTA on the card adds no value. The card's job is to give CSP **enough to prioritize** which card to open, not to act from outside.

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Component Registry v1.0 | §2.4 | Remove CTA row from card container spec |
| Install Flow v1.4 | §2.2 | Remove "D: Primary CTA (mode)" column from active states table |
| Install Flow v1.4 | §2.3 | Remove passive/active distinction — all cards behave the same |
| Install Flow v1.4 | §2.5 | Remove CTA-related card rules |
| Restore Flow v1.0 | §2 | Remove CTA column from all state tables |
| Restore Flow v1.0 | §2.5 | Remove CTA summary table |
| Home Visual Spec v3.0 | §7 | Remove `execution_mode` from schema contract |

---

## Amendment 2: Remove "देखें ›"

### What changes

The "देखें ›" text hint is removed from all cards. Since every card is tappable and opens the drilldown, the hint is universally true and therefore redundant.

Tappable affordance is communicated visually through:
- Card elevation/shadow (Surface component)
- Ripple effect on tap (clickable modifier)

Removing "देखें ›" frees the trailing space on Line 1 for the update badge `(N)`.

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Component Registry v1.0 | §2.4 | Remove "देखें ›" from card container spec |
| Install Flow v1.4 | §2.1, §2.5, §2.9 | Remove all "देखें ›" references |
| Restore Flow v1.0 | §2.1, §2.4 | Remove all "देखें ›" references, including exception for terminal states |

---

## Amendment 3: Update badge `(N)`

### What changes

Each card shows an update count badge on Line 1, right-aligned, indicating how many state transitions have occurred since CSP last opened the card's drilldown.

```
[icon] Type · #ID · Locality                  (3)
```

### Behavior

| Rule | Detail |
|---|---|
| Source | Server-sent field `update_count` (integer) |
| Display | `(N)` — shown only when N > 0 |
| Reset | Resets to 0 when CSP opens the drilldown for this task |
| Examples | Customer confirms slot → +1. Executor starts work → +1. System verifies → +1. |
| No badge | N = 0 — Line 1 trailing space is empty (clean card, CSP is caught up) |

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Component Registry v1.0 | §2.4 | Add `update_count` badge to card container spec |
| Home Visual Spec v3.0 | §7 | Add `update_count` to schema contract |

---

## Amendment 4: Remove passive/active card distinction

### What changes

The concepts of `isPassive`, `autoDismiss`, `dismissAfterSeconds`, and `execution_mode` are removed from the card level. All cards behave identically: display 2 lines, tap opens drilldown.

There is no visual or behavioral difference between a card where CSP can act (e.g., needs scheduling) and a card where CSP is waiting (e.g., customer selecting). Both show identity + context, both are tappable.

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Component Registry v1.0 | §2.4 | Remove passive state, auto-dismiss, execution mode from card spec |
| Install Flow v1.4 | §2.3 | Remove "Passive states" section — merge into unified state table |
| Restore Flow v1.0 | §2 | Remove passive/non-interactive exceptions for terminal states |
| Home Visual Spec v3.0 | §7 | Remove `auto_dismiss`, `dismiss_after_seconds`, `execution_mode` from schema |

---

## Amendment 5: Terminal state — no auto-dismiss, CSP acknowledges

### What changes

RESOLVED and RECLASSIFIED cards **no longer auto-dismiss** after 3-5 seconds. They stay on the feed until CSP opens the drilldown.

### New behavior

| Rule | Detail |
|---|---|
| Card persists | RESOLVED/RECLASSIFIED cards stay on feed indefinitely |
| Card is tappable | Tap → drilldown showing completion details (who, when, OTP timestamp, proof results) |
| Acknowledgement | CSP opening the drilldown = acknowledgement. Card can be removed on next server refresh. |
| Update badge | A completed card with `(5)` tells CSP "a lot happened and it's done — open to see what went down" |

### Reasoning

CSP is the accountable agent. Auto-dismiss means CSP might never see a task completed — especially if not looking at the screen at that moment. CSP does not approve or close the task (system does that), but CSP must **know** it happened.

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Restore Flow v1.0 | §2.4 | Remove "Displays 3-5 seconds then exits. Not tappable." Replace with "Card stays until CSP opens drilldown." |
| Restore Flow v1.0 | §2.4 | RESOLVED and RECLASSIFIED become tappable. Drilldown shows completion summary. |
| Home Visual Spec v3.0 | §7 | Remove `dismiss_after_seconds` from schema |

---

## Amendment 6: CSP accountability model — roles defined

### New section (applies to all task flows)

| Actor | Responsibility |
|---|---|
| **Executor** | Does the physical work (install, restore) |
| **System** | Monitors progress, sends reminders to executor, verifies completion, closes tasks |
| **CSP** | Assigns executor, intervenes on failure (change executor), acknowledges completion |

### Key principles

1. **CSP is the accountable agent.** Delegating work to an executor does not reduce urgency or accountability. Timer pressure stays on CSP regardless of who is executing.

2. **System monitors, not CSP.** Reminding the executor is the system's job (auto-nudges, notifications). CSP does not micromanage.

3. **CSP's only intervention is structural** — change the person doing the work. This exists because silent failures (executor abandoned job, phone off, no-show) are not detectable by the system.

4. **CSP does not close tasks.** Task closure is determined by:
   - **Install:** Customer gives OTP → system confirms → task closed
   - **Restore:** System runs proof checks (device event, system check, customer confirm) → pass → task closed

5. **CSP acknowledges, not approves.** Completed tasks stay on feed until CSP opens them. This is awareness, not a gate.

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Component Registry v1.0 | New §5 | Add CSP accountability model as foundation-level reference |
| Install Flow v1.4 | New section | Reference accountability model |
| Restore Flow v1.0 | New section | Reference accountability model |

---

## Amendment 7: Delegation lifecycle — new card states

### What changes

When CSP assigns an executor (non-self), the card enters delegation states. These are new states that don't exist in current specs.

### New states (apply to both Install and Restore)

| State | Line 2 (context · urgency) | timerState | Drilldown actions |
|---|---|---|---|
| DELEGATED_NOT_STARTED | `राजेश को दिया · 3 घंटे बाकी` | NORMAL → escalates with time | Change executor, view timeline |
| DELEGATED_IN_PROGRESS | `राजेश कर रहा है · 2 घंटे बाकी` | NORMAL → escalates with time | Change executor, view timeline |
| DELEGATED_OVERDUE | `राजेश से नहीं हुआ · 30 मि. देरी` | OVERDUE | Change executor, view timeline |

### Executor sub-state collapse

The executor has internal states (not started, started, working, stuck, completed). CSP does not see these granularly. They collapse into what matters to CSP:

| Executor reality | CSP sees on card |
|---|---|
| Not started yet | `[name] को दिया · timer` |
| Started / working | `[name] कर रहा है · timer` |
| Stuck / overdue | `[name] से नहीं हुआ · देरी` |
| Completed | Transitions to VERIFICATION_PENDING (see Amendment 8) |

### Visual urgency during delegation

Identical to self-execution. Left border color, Line 2 text color, Line 2 background — all driven by `timerState` which escalates on the same schedule whether CSP or executor is doing the work.

### Change executor

Available in drilldown at all times during delegation. Not gated by time or escalation. CSP is the boss — can swap anytime.

On change: card restarts delegation cycle with new executor name in Line 2.

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Install Flow v1.4 | New §2.6 | Add delegation states table |
| Restore Flow v1.0 | New §2.6 | Add delegation states table |
| Home Visual Spec v3.0 | §7 | Add `executor_name` to schema contract |

---

## Amendment 8: Unified end transition (Install aligns with Restore)

### What changes

Install and Restore have different **work processes** but the **same end transition** on the home feed card. The card doesn't care what kind of work was done — only that work is done and needs verification.

### End transition flow (both Install and Restore)

```
Work completed (by self or executor)
    │
    ▼
VERIFICATION_PENDING    Line 2: "जाँच हो रही है"
    │                   timerState: NORMAL
    │                   Card: tappable, drilldown shows verification status
    │
    ├──→ Verified       Line 2: "✓ ठीक हो गया"  — stays until CSP acknowledges
    │
    └──→ Failed         Card gets new context, bounces back to CSP
                        (Install: rare — OTP is strong proof)
                        (Restore: CUSTOMER_DENIED → back to work)
```

### Install-specific: work module is a black box

The install work process (reach customer home → cable → setup → customer OTP) is a separate module. The home feed card only knows:
- CSP/executor entered the work module → card shows IN_PROGRESS
- Work module returned completion → card transitions to VERIFICATION_PENDING
- For Install, OTP = strong proof, so VERIFICATION_PENDING → RESOLVED is near-instant

The work module's internal screens, steps, and interactions are out of scope for this amendment. A stub/placeholder exists in the Install spec (§2.4: IN_PROGRESS, INSTALL_SUBMITTED).

### Restore-specific: existing proof flow applies

Restore's proof flow (device event, system check, customer confirm) is already specced. No change to the proof mechanism. The only change is that RESOLVED no longer auto-dismisses (per Amendment 5).

### Specs amended

| Spec | Section | Change |
|---|---|---|
| Install Flow v1.4 | §2.4 | Clarify IN_PROGRESS → VERIFICATION_PENDING → RESOLVED as standard end path |
| Install Flow v1.4 | §2.4 | Add note: work module is a separate spec, card is a shell |
| Restore Flow v1.0 | §4 | Update RESOLVED transition to remove auto-dismiss, add acknowledgement |

---

## Amendment 9: Line 2 context examples (complete reference)

### Install card — Line 2 by state

| State | Line 2 example | timerState |
|---|---|---|
| AWAITING_SLOT_PROPOSAL | `समय तय करें · 3 दिन बाकी` | NORMAL → URGENT → OVERDUE |
| AWAITING_CUSTOMER_SELECTION | `ग्राहक चुन रहा है` | NORMAL |
| SLOT_CONFIRMED | `कल 3-5 PM · व्यक्ति चुनें` | NORMAL |
| SCHEDULED (not today) | `शनिवार 3-5 PM` | NORMAL |
| SCHEDULED (today) | `आज 3-5 PM` | NORMAL |
| NEEDS_RESCHEDULING | `दोबारा समय तय करें · 2 दिन बाकी` | URGENT |
| SCHEDULING_FAILED | `शेड्यूल नहीं हो पाया` | NORMAL |
| DELEGATED_NOT_STARTED | `राजेश को दिया · 3 घंटे बाकी` | NORMAL → escalates |
| DELEGATED_IN_PROGRESS | `राजेश कर रहा है · 2 घंटे बाकी` | NORMAL → escalates |
| DELEGATED_OVERDUE | `राजेश से नहीं हुआ · 30 मि. देरी` | OVERDUE |
| IN_PROGRESS (self) | `कर रहा है · 2 घंटे बाकी` | NORMAL → escalates |
| VERIFICATION_PENDING | `जाँच हो रही है` | NORMAL |
| RESOLVED | `✓ ठीक हो गया` | NORMAL (positive color) |

### Restore card — Line 2 by state

| State | Line 2 example | timerState |
|---|---|---|
| RESPOND_NOW | `ग्राहक का नेट बंद · 12 मि. देरी` | OVERDUE |
| WORKING (self) | `नेट बंद · 2 घंटे बाकी` | NORMAL → escalates |
| DELEGATED_NOT_STARTED | `राजेश को दिया · 4 घंटे बाकी` | NORMAL → escalates |
| DELEGATED_IN_PROGRESS | `राजेश कर रहा है · 2 घंटे बाकी` | NORMAL → escalates |
| DELEGATED_OVERDUE | `राजेश से नहीं हुआ · 30 मि. देरी` | OVERDUE |
| ESCALATED_CSP_ACTIVE | `⚠ ग्राहक का नेट बंद · 45 मि. बाकी` | URGENT |
| CUSTOMER_DENIED | `ग्राहक ने मना किया · दोबारा ठीक करें` | OVERDUE |
| ESCALATED_PLATFORM_TAKEOVER | `सिस्टम देख रहा है` | NORMAL |
| VERIFICATION_PENDING | `जाँच हो रही है` | NORMAL |
| RESOLVED | `✓ ठीक हो गया` | NORMAL (positive color) |
| RECLASSIFIED | `राउटर समस्या · सिस्टम को दिया` | NORMAL |

---

## Amendment 10: Delegation lifecycle (full flow)

### CSP's view on the home feed

```
CSP assigns executor
    │
    ▼
[राजेश को दिया · timer]           NORMAL border
    │
    ▼ (executor starts)
[राजेश कर रहा है · timer]         NORMAL border
    │
    ▼ (time passes, system escalates)
[राजेश कर रहा है · timer]         URGENT border (amber)
    │
    ▼ (overdue)
[राजेश से नहीं हुआ · देरी]        OVERDUE border (red)
    │
    ├──→ CSP opens drilldown → changes executor → new cycle
    │
    ├──→ Executor completes → system verifies (OTP / proof checks)
    │         │
    │         ├──→ Verified:  [✓ ठीक हो गया]   ← stays until CSP acknowledges
    │         │
    │         └──→ Failed:    card bounces back to CSP with new context
    │
    └──→ Self-assignment: CSP takes over → card transitions to self-execution states
```

### Self-execution lifecycle (for comparison)

```
CSP does it himself (or takes back from executor)
    │
    ▼
[आज 3-5 PM]  or  [नेट बंद · timer]     NORMAL
    │
    ▼ (enters work module)
[कर रहा है · timer]                      NORMAL → URGENT → OVERDUE
    │
    ▼ (work module returns done)
[जाँच हो रही है]                          NORMAL
    │
    ├──→ Verified:  [✓ ठीक हो गया]        stays until CSP acknowledges
    │
    └──→ Failed:    bounces back with new context
```

---

## Schema fields: removed vs added

### Removed from card schema

| Field | Reason |
|---|---|
| `ctaLabelKey` | No CTAs on card |
| `execution_mode` (DIRECT / ACTION_SHEET / DRILLDOWN_REQUIRED) | Everything is drilldown |
| `isPassive` | No active/passive distinction |
| `autoDismiss` | Nothing auto-dismisses |
| `dismissAfterSeconds` | Nothing auto-dismisses |
| `view_hint` ("देखें ›") | Redundant — all cards are tappable |

### Added to card schema

| Field | Type | Source | Purpose |
|---|---|---|---|
| `update_count` | int | Server-sent | Badge showing state transitions since CSP last opened drilldown |
| `executor_name` | string (nullable) | Server-sent | Executor name for Line 2 delegation context |
| `is_acknowledged` | boolean | Client-sent on drilldown open | Tells server CSP has seen this card's current state |

### Unchanged

| Field | Purpose |
|---|---|
| `id` | Task identifier |
| `taskType` | INSTALL, RESTORE, NETBOX |
| `currentState` | Server-sent state code |
| `typeIconName` | Icon mapping (home, build, router) |
| `typeLabelHi` | Hindi type label |
| `locality` | Location |
| `reasonTimerDisplay` | Server-composed Line 2 string |
| `timerState` | NORMAL / URGENT / OVERDUE — drives all visual urgency |
| All drilldown-level fields | Unchanged — drilldown specs not affected by card changes |

---

## Verification checklist

All decisions from the April 9 session are captured:

- [x] Card = 2 lines, no CTA (Amendment 1)
- [x] No "देखें ›" — tappable affordance is visual (Amendment 2)
- [x] Update badge `(N)` — server-sent, resets on drilldown open (Amendment 3)
- [x] No passive/active distinction — all cards behave the same (Amendment 4)
- [x] No auto-dismiss — RESOLVED stays until CSP acknowledges (Amendment 5)
- [x] CSP accountability model — executor works, system monitors, CSP intervenes on failure (Amendment 6)
- [x] Delegation states — DELEGATED_NOT_STARTED, DELEGATED_IN_PROGRESS, DELEGATED_OVERDUE (Amendment 7)
- [x] Change executor available in drilldown at all times, not gated by time (Amendment 7)
- [x] System reminds executor, not CSP (Amendment 6)
- [x] CSP does not close tasks — OTP (install) or proof checks (restore) close tasks (Amendment 6)
- [x] CSP acknowledges completion by opening drilldown, not by approving (Amendment 5)
- [x] Unified end transition — Install and Restore share VERIFICATION_PENDING → RESOLVED path (Amendment 8)
- [x] Install work module is a black box to the feed card (Amendment 8)
- [x] Line 2 = [context] · [urgency] — content varies by state and executor (Amendment 9)
- [x] Timer/urgency stays on CSP regardless of who's executing (Amendment 7)
- [x] Everything is server-driven — app is a dumb renderer (Amendment 3, all)
- [x] Full delegation lifecycle documented (Amendment 10)
- [x] Full self-execution lifecycle documented (Amendment 10)

---

*Spec Amendment v1 — Card Structure, Delegation Lifecycle, Task Closure*
*Pending consultant review*
