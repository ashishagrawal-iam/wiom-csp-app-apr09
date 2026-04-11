# CSP APP — Service Resolution (Restore) Flow Visual Spec v1.1

**Date:** April 9, 2026
**Surface:** Restore Flow (task arrival → resolution → delegation → verification → closure)
**Depends on:**
- Component Registry v1.1 — tokens, card spec (2-line, no CTA), CSP accountability model (§5), accent rules
**Brief:** UX Agent Brief — Service Resolution (Restore) v1 (FINAL)
**Status:** Draft — pending freeze

### What changed v1.0 → v1.1

| # | Change | Source |
|---|---|---|
| 1 | Card = 2 lines, no CTA, no "देखें ›" — all actions in drilldown | Amendment v1 §1-2 |
| 2 | Badge (brand circle ●N) on Line 2 right, timestamp on Line 1 right | Amendment v1 §3, refined April 10 |
| 2b | Timeline: conditional position, bg.brandTint highlights, 5-item cap, "और देखें" | April 10 |
| 3 | No passive/active card distinction | Amendment v1 §4 |
| 4 | RESOLVED/RECLASSIFIED: no auto-dismiss, stays until CSP acknowledges | Amendment v1 §5 |
| 5 | Delegation states added (§2.6) | Amendment v1 §7 |
| 6 | CSP accountability model referenced (Component Registry §5) | Amendment v1 §6 |

---

## 0. Objective

```
Primary job: Make restore task urgency obvious. CSP acts NOW.
Secondary job: Guide CSP through resolution with proof.
Key principle: Restore ≠ Install. No scheduling. No choosing.
Every minute counts. Card = context + urgency. Drilldown = action. System guides proof.
```

---

## 1. Surface Classification

| Surface | Type | Job |
|---|---|---|
| Restore Card (L0/L2) | Execution (Home card) | Single action per state |
| Restore Drilldown | Hybrid | Context + guided proof + resolve + supporting actions |
| Executor Assignment Sheet | ACTION_SHEET | Team selection |
| Diagnose Router Fault Sheet | ACTION_SHEET | Structured diagnosis |

---

## 2. Card Field Values

All cards use Component Registry §2.4 container (2-line, no CTA). Type icon 🔧 `build` per Component Registry §2.8. Accent driven by `timer_state` per Component Registry §4. Tap anywhere → drilldown. No exceptions.

### 2.1 Identity line (Line 1 — all states, never changes)

```
[🔧] Restore · #CN-8842 · सेक्टर 22               2:10 PM    ← Line 1: Identity + timestamp
ग्राहक का नेट बंद · 12 मि. देरी                       ●1    ← Line 2: Context + badge
```

| Element | Spec |
|---|---|
| Icon | `build` (filled wrench), 18dp, `text.secondary` |
| Label + ID + Locality | `type.cardIdentity` (14sp/600), `text.primary` |
| Timestamp | `last_update_time`, right-aligned, `type.bodySmall`, `text.secondary`. Shown only when `update_count > 0`. |
| Badge | Brand circle (per Component Registry §2.12), right-aligned on Line 2. Shown only when `update_count > 0`. |
| Accent | Per Component Registry §4 — driven by `timer_state` (overdue=red, urgent=amber, normal=grey). |

### 2.2 Card states — Line 2 (context + urgency)

All states. No CTA on card. Tap → drilldown for all.

**State 1: RESPOND_NOW** (task arrived — highest urgency)

```
┌─[4dp RED]───────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (1)  │
│  ग्राहक का नेट बंद · 18 मिनट बाकी               │
└──────────────────────────────────────────────────┘
```

- Timer: P_SR_RESPONSE_WINDOW (20-30 min). Server-sent.
- Drilldown CTA: "शुरू करें". Call not available until after Start Work.

**State 2: WORKING** (responded — resolving within SLA)

```
┌─[4dp RED]───────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (2)  │
│  नेट बंद · 3 घंटे 20 मिनट बाकी                  │
└──────────────────────────────────────────────────┘
```

- Timer: P91 (4h) or P92 (24h) based on issue type. Server-sent.
- Drilldown: guided proof + resolve CTA + call + diagnose.

**State 3: ESCALATED_CSP_ACTIVE** (Tier 0/1 — still can resolve)

```
┌─[4dp RED]───────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (3)  │
│  ⚠ ग्राहक का नेट बंद · 45 मि. बाकी              │
└──────────────────────────────────────────────────┘
```

- ⚠ prefix on reason line. `state.warning` text color.
- Timer: P93 (escalation intervention). Server-sent.
- Urgency communicated by ⚠ + timer, not by CTA change.

**State 6: CUSTOMER_DENIED** (verification failed — back to work)

```
┌─[4dp RED]───────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (5)  │
│  ⚠ ग्राहक ने मना किया · दोबारा ठीक करें          │
└──────────────────────────────────────────────────┘
```

- Same rendering as ESCALATED_CSP_ACTIVE. Tier incremented. Card re-activates.

### 2.3 Delegation states — Line 2

Per Component Registry §5.3. When CSP assigns a non-self executor:

| State | Line 2 | timerState |
|---|---|---|
| DELEGATED_NOT_STARTED | `[name] को दिया · [timer]` | NORMAL → escalates |
| DELEGATED_IN_PROGRESS | `[name] कर रहा है · [timer]` | NORMAL → escalates |
| DELEGATED_OVERDUE | `[name] से नहीं हुआ · [delay]` | OVERDUE |

Timer/urgency identical to self-execution. CSP remains accountable. Change executor available in drilldown at all times.

### 2.4 System/terminal states — Line 2

**State 4: ESCALATED_PLATFORM_TAKEOVER** (Tier 2 — CSP losing task)

```
┌─[4dp accent]────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22            │
│  सिस्टम देख रहा है                               │
└──────────────────────────────────────────────────┘
```

Task is leaving CSP. Card tappable — drilldown shows what happened.

**State 5: VERIFICATION_PENDING** (CSP/executor submitted — system checking)

```
┌─[4dp accent]────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (4)  │
│  जाँच हो रही है                                  │
└──────────────────────────────────────────────────┘
```

System verifying. Card tappable — drilldown shows proof status.

**State 7: RESOLVED**

```
┌─[4dp accent]────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (5)  │
│  ✓ ठीक हो गया                                   │
└──────────────────────────────────────────────────┘
```

- `state.positive` (#2E7D32) text + ✓ prefix on reason line.
- **Stays on feed until CSP opens drilldown. Removed on drilldown exit.** No auto-dismiss.
- Card tappable. Drilldown shows completion details (who, when, proof results).
- If CSP was inside during completion (self-executed), card removed when he exits — no extra step.

**State 8: RECLASSIFIED** (router fault confirmed)

```
┌─[4dp accent]────────────────────────────────────┐
│  [🔧] Restore · #CN-8842 · सेक्टर 22       (4)  │
│  राउटर समस्या · सिस्टम को दिया                   │
└──────────────────────────────────────────────────┘
```

- **Stays on feed until CSP opens drilldown. Removed on drilldown exit.** Same as RESOLVED.

### 2.5 Drilldown actions summary (no CTAs on card)

| State | Drilldown CTA | Call? | Diagnose? |
|---|---|---|---|
| RESPOND_NOW | शुरू करें | ❌ | ❌ |
| WORKING | ठीक करें (disabled until proof) | ✅ | ✅ |
| ESCALATED_CSP_ACTIVE | ठीक करें (disabled until proof) | ✅ | ✅ |
| ESCALATED_PLATFORM_TAKEOVER | — | ❌ | ❌ |
| VERIFICATION_PENDING | — | ❌ | ❌ |
| CUSTOMER_DENIED | ठीक करें (disabled until proof) | ✅ | ✅ |
| DELEGATED_* | Change executor | ✅ | ❌ |
| RESOLVED | — (completion summary) | ❌ | ❌ |
| RECLASSIFIED | — (reclassification summary) | ❌ | ❌ |

**All actions live in drilldown. Card = 2 lines only.**

### 2.6 Card rules

- **Accent driven by timer_state.** Per Component Registry §4.
- **🔧 icon always.** Type-level. Fixed for card lifetime.
- **No CTA on card.** All actions (resolve, call, diagnose, assign) in drilldown only.
- **No "देखें ›".** Card is tappable surface — affordance is visual.
- **No exit/decline.** Escalation handles non-response.
- **Reason line: one line max.** Truncate with ellipsis.
- **Timer on every bottleneck state.** Server-sent. App renders.
- **No auto-dismiss.** RESOLVED/RECLASSIFIED stay until CSP acknowledges.

### 2.7 Escalation ⚠ + timer stacking rule

The reason line can have both ⚠ escalation prefix AND timer background strip. Precedence:

| Timer state | ⚠ text color | Background |
|---|---|---|
| `normal` | `state.warning` (#BF360C) | None |
| `urgent` | `state.warning` (#BF360C) | `bg.urgent` (#FFF3E0) — sufficient contrast |
| `overdue` | `state.negative` (#C62828) | `bg.overdue` (#FFEBEE) — ⚠ switches to `state.negative` to maintain contrast |

**Rule:** When timer bg is `bg.overdue` (red-tinted), ⚠ text uses `state.negative` (not `state.warning`) to avoid orange-on-red low contrast.

### 2.8 Deadline on card

| State | Timer on card? | Which deadline? |
|---|---|---|
| RESPOND_NOW | ✅ | P_SR_RESPONSE_WINDOW (20-30 min) |
| WORKING | ✅ | P91 (4h) or P92 (24h) by issue type |
| ESCALATED_CSP_ACTIVE | ✅ | P93 (escalation intervention) |
| CUSTOMER_DENIED | ✅ | P93 (re-escalation timer) |
| ESCALATED_PLATFORM_TAKEOVER | ❌ | — |
| VERIFICATION_PENDING | ❌ | — |
| RESOLVED / RECLASSIFIED | ❌ | — |

### 2.9 Masked calling rules

| Rule | Value |
|---|---|
| When available | From WORKING state onward. NOT in RESPOND_NOW. |
| Where | **Drilldown only.** Not on card. |
| Mechanism | DIRECT — tap → masked call. No number displayed. |
| Server-driven | `masked_call_available: true/false` |
| Disappears | VERIFICATION_PENDING, RESOLVED, PLATFORM_TAKEOVER |

**Why not on card:** No actions on card (per Component Registry §2.4 v1.1). Call is a supporting action during resolution. Drilldown provides it alongside proof and diagnosis.

---

## 3. Restore Drilldown (DRILLDOWN_REQUIRED)

**Entry:** Card body tap (all states). All cards are tappable — no "देखें ›" needed, no CTA on card.

This is the primary working surface for Restore. CSP enters here to resolve with proof.

**Timeline positioning:** Per Component Registry §2.13 — when `update_count > 0`, timeline section appears **expanded at top** of drilldown (before state-specific content), with first N items highlighted in `bg.brandTint`. When `update_count = 0`, timeline is **collapsed at bottom**. Latest first. Capped at 5 items, "और देखें (N और)" for overflow. Timeline always present if entries exist.

### 3.1 Layout — RESPOND_NOW (minimal)

```
┌──────────────────────────────────────────────────┐
│  ‹ वापस                                          │
│                                                   │
│  [🔧] Restore · #CN-8842                         │
│                                                   │
│  ── स्थिति ─────────────────────────────────     │
│  [COPY:status_label]                             │
│  ⏱ जवाब का समय: 18 मिनट बाकी                    │
│                                                   │
│  ── स्थान ──────────────────────────────────     │
│  [Full service address]                           │
│  Issue: [SERVICE_ISSUE / INSTALLATION_DEFECT]    │
│                                                   │
│  [ [COPY:cta.start_work] — शुरू करें ]           │
│                                                   │
└──────────────────────────────────────────────────┘
```

No proof. No executor. No call. No diagnose. No timeline. CSP sees where → taps Start Work → done.

### 3.1b Layout — WORKING / ESCALATED / CUSTOMER_DENIED (resolve-focused)

```
┌──────────────────────────────────────────────────┐
│  ‹ वापस                                          │
│                                                   │
│  [🔧] Restore · #CN-8842                         │
│                                                   │
│  ── स्थिति ─────────────────────────────────     │
│  [COPY:status_label]                             │
│  ⏱ SLA: X hours remaining                       │
│  [Escalation tier badge if applicable]            │
│                                                   │
│  ── Proof ──────────────────────────────────     │
│  Device check: ⏳ checking...                     │  ← auto, always running
│                                                   │
│  ▶ [COPY:proof.run_check]                        │  ← ONE active step
│    (or ✅ Passed / ❌ Failed)                     │
│                                                   │
│  [ [COPY:cta.resolve] — ठीक करें ]              │  ← disabled until ≥1 proof passes
│                                                   │
│  ▸ स्थान ──────────────────────── (collapsed)    │
│  ▸ व्यक्ति ─────────────────────── (collapsed)   │
│  ▸ संपर्क ──────────────────────── (collapsed)   │
│  ▸ Diagnose ────────────────────── (collapsed)   │
│  ▸ [COPY:event_timeline] ────────── (collapsed)  │
│                                                   │
└──────────────────────────────────────────────────┘
```

Above fold = Status + Proof + Resolve. Everything else collapsed. CSP expands if needed.

### 3.2 Drilldown varies by state

**RESPOND_NOW drilldown (minimal — CSP needs "where?" then "शुरू करें"):**

| Section | Content | Default |
|---|---|---|
| Status | Current state + response window timer | Expanded |
| Location | Service address + issue type | Expanded |
| Start Work CTA | "शुरू करें" — drilldown only | Expanded |

That's it. No proof, no executor, no call, no diagnose, no timeline. CSP sees where to go, taps Start Work. Fast.

**WORKING / ESCALATED / CUSTOMER_DENIED drilldown (resolve-focused):**

| Section | Content | Default |
|---|---|---|
| Status | Current state + escalation tier + SLA timer | **Expanded** (above fold) |
| **Proof (guided)** | **System-guided. ONE active step. See §3.3.** | **Expanded** (above fold — core of drilldown) |
| Resolve CTA | "ठीक करें" — disabled until ≥1 proof passes | **Expanded** (above fold) |
| Location | Service address + issue type | **Collapsed** (CSP already knows from RESPOND_NOW) |
| Executor | Assigned name. Reassign if allowed. | **Collapsed** |
| Contact | Masked call CTA | **Collapsed** |
| Diagnose | Link to diagnosis sheet. Within reclass window only. | **Collapsed** |
| Timeline | Event log | **Collapsed** |

**Above fold = Status + Proof + Resolve.** Everything else is one tap to expand. Restore CSP wants to fix, not read.

### 3.3 Guided Proof Flow (NOT a checklist)

**Principle:** CSP should not choose proof strategy. System guides it.

The proof section shows **one active step at a time,** not a checklist of options.

**How it works:**

1. **Device Event** runs automatically in background at all times. If device reconnects → auto-passes → Resolve enables immediately. CSP may never see other proof steps.

2. If Device Event hasn't resolved it → system shows **one active proof step:** "Run System Check" as the primary action.

3. CSP taps → system queries telemetry → result returns (✅ Pass / ❌ Fail / ⏳ Pending).

4. If passes → Resolve enables.

5. If fails → system shows next step: "Request Customer Confirmation."

6. CSP taps → customer prompted → result returns async.

**What CSP sees at each stage:**

```
Stage 1 (auto):
  Device check: ⏳ checking...
  ▶ System check करें                    ← active step

Stage 2 (after system check passes):
  Device check: ⏳ checking...
  System check: ✅ passed
  [ ठीक करें ]                           ← ENABLED

Stage 3 (after system check fails):
  Device check: ⏳ checking...
  System check: ❌ failed
  ▶ Customer से पुष्टि लें               ← next step appears

Stage 4 (customer confirmation pending):
  Device check: ⏳ checking...
  System check: ❌ failed
  Customer confirmation: ⏳ waiting...
```

**At ANY stage:** If Device Event passes (device reconnects), Resolve enables immediately regardless of which guided step the CSP is on.

### 3.4 Proof item spec

| Proof item | CSP action | System behavior | Result states |
|---|---|---|---|
| Device Event | None — auto | System monitors device reconnect | ✅ Reconnected / ⏳ Checking |
| System Check | Tap "System check करें" | System queries telemetry | ✅ Pass / ❌ Fail / ⏳ Pending |
| Customer Confirm | Tap "Customer से पुष्टि लें" | System sends prompt to customer | ✅ Confirmed / ❌ Denied / ⏳ Waiting |

**Resolve enabled when:** ≥1 proof shows ✅. Server validates independently — CSP self-declaration alone is not proof.

### 3.5 Proof result rendering

| Result | Icon | Color | Style |
|---|---|---|---|
| ✅ Pass/Confirmed/Reconnected | Checkmark | `state.positive` | `type.body` |
| ❌ Fail/Denied | Cross | `state.negative` | `type.body` |
| ⏳ Pending/Checking/Waiting | Spinner or dots | `text.hint` | `type.bodySmall` |

**Live updates:** Proof results update in real-time without CSP re-opening drilldown. Drilldown must support push-based or polling updates for proof status.

### 3.6 Diagnose Router Fault (exception path)

Available in drilldown when:
- State is WORKING or ESCALATED_CSP_ACTIVE or CUSTOMER_DENIED
- Within P_SR_RECLASS_WINDOW (24-48h from assignment)

Rendered as text link in drilldown: `text.secondary`, below Contact section, above Timeline. Same subordinate treatment as Exit in Install.

**Stacking constraint (non-negotiable):**
- Diagnose must ALWAYS be below Resolve CTA
- Diagnose must ALWAYS be below Contact section
- Diagnose must NEVER appear above any primary action
- Visual treatment: `brand.primary` (#D9008D), `type.bodySmall` (12sp/400) — pink = tappable, small = secondary. Per Component Registry §2 exception link pattern.

Tap → opens Diagnose Router Fault ACTION_SHEET (§4.2).

**Not on card.** Exception path = drilldown only.

---

## 4. Action Sheets

All use shared ACTION_SHEET container (Component Registry §2).

### 4.1 Executor Assignment Sheet

Same as Install. CSP self pre-selected. No technicians → skip.

**Available from WORKING state onward only.** Not during RESPOND_NOW. Start Work is the ONLY valid first response — it cannot be bypassed by assigning an executor.

### 4.2 Diagnose Router Fault Sheet

**Trigger:** Text link in drilldown.

```
┌──────────────────────────────────────────────────┐
│          ─── (handle)                             │
│                                                   │
│  [COPY:diagnose.title]                            │  ← "Device issue diagnose करें"
│                                                   │
│  Device: [Device ID picker / scanner]             │
│                                                   │
│  ○  [COPY:fault.DEVICE_MALFUNCTION]              │
│  ○  [COPY:fault.POWER_FAILURE]                   │
│  ○  [COPY:fault.PHYSICAL_DAMAGE]                 │
│  ○  [COPY:fault.FIRMWARE_ISSUE]                  │
│                                                   │
│  [COPY:diagnose.system_will_verify]              │  ← "System verify करेगा"
│                                                   │
│  [ [COPY:cta.submit_diagnosis] ]                 │  ← disabled until both filled
│                                                   │
└──────────────────────────────────────────────────┘
```

| Property | Value |
|---|---|
| Input | Device ID (required) + fault code (radio, required) |
| Submit | Primary atom. Disabled until both filled. |
| Note below submit | `[COPY:diagnose.system_will_verify]` — `type.bodySmall`, `text.secondary` |
| Time constraint | Available only within P_SR_RECLASS_WINDOW |
| No free text | Structured codes only |

**On submit:** Sheet closes. If system confirms → card → RECLASSIFIED → exits. If system denies → card returns to previous state. Toast either way.

---

## 5. Post-Action Behavior

| Action | Before | After | Mechanism |
|---|---|---|---|
| Start Work | RESPOND_NOW | WORKING | DIRECT optimistic. Timer switches to P91/P92. |
| Resolve (proof submitted) | WORKING / ESCALATED / CUSTOMER_DENIED | VERIFICATION_PENDING | Server confirms from drilldown. No optimistic. |
| Diagnose Router Fault | WORKING / ESCALATED | RECLASSIFIED (if confirmed) or back to previous | ACTION_SHEET → server confirms. |
| Call Customer | WORKING / ESCALATED | No state change | DIRECT. Fail → error toast. |
| Assign Executor | WORKING / ESCALATED | Same state (executor changed) | ACTION_SHEET → server refresh. |

**First response rule:** Start Work is the ONLY valid first response. No other action (Assign, Call, Diagnose) can satisfy P_SR_RESPONSE_WINDOW. CSP must tap "शुरू करें" first.

### Verification outcomes

| Result | Card behavior |
|---|---|
| Telemetry confirms (SYSTEM_VERIFIED) | → RESOLVED → stays on feed until CSP opens drilldown → removed on exit |
| Customer confirms (CUSTOMER_CONFIRMED) | → RESOLVED → stays on feed until CSP opens drilldown → removed on exit |
| Customer denies | → CUSTOMER_DENIED (ESCALATED, tier incremented). Drilldown CTA returns. |
| Timeout + telemetry inconclusive (AUTO_RESOLVED) | → RESOLVED → stays on feed until CSP opens drilldown → removed on exit |

### Start Work rollback

| Scenario | Behavior |
|---|---|
| Server confirms | Full refresh. Card → WORKING. |
| Server rejects | Revert to RESPOND_NOW. Error toast. |

**Resolve = DRILLDOWN_REQUIRED.** Server confirms before UI updates. No optimistic behavior for Resolve.

---

## 6. No Exit (Unlike Install)

Install has exit because it's growth-opportunity (L6). Restore is customer harm (L0/L2).

**CSP cannot decline, exit, or opt out.**

System handles non-response:
- Tier 0: First response missed → warning
- Tier 1: SLA breached → supervisor notified
- Tier 2: Platform takes over → CSP's task closed

The ONE CSP-initiated alternative: **Diagnose Router Fault** — "this is hardware, not me." This is a diagnosis, not a decline. Available in drilldown only, within time window, system verifies independently.

---

## 7. Edge States

| State | Treatment |
|---|---|
| No restore tasks | No card |
| P_SR_RESPONSE_WINDOW expires | Auto-escalation. Card → ESCALATED_CSP_ACTIVE. |
| P91/P92 expires | Auto-escalation. Card → ESCALATED_CSP_ACTIVE. |
| P93 expires | Platform takeover. Card → ESCALATED_PLATFORM_TAKEOVER → disappears. |
| Customer denied | Card re-activates at ESCALATED. Tier incremented. |
| Offline | All CTAs disabled. Toast. |
| Start Work server reject | Revert to RESPOND_NOW. Toast. |
| Call fails | Error toast. Card unchanged. |
| Diagnose rejected by system | Card returns to previous state. Toast: "Diagnosis not confirmed." |

---

## 8. Notifications

| Event | Push? | Key |
|---|---|---|
| New restore task | ✅ | `notif.new_restore` |
| Response window urgent | ✅ | `notif.respond_now` |
| Tier 0 missed | ✅ | `notif.escalated_tier0` |
| Tier 1 SLA breached | ✅ | `notif.escalated_tier1` |
| Customer denied | ✅ | `notif.customer_denied` |
| Platform takeover | ❌ (inbox) | — |
| Resolved | ❌ | Card shows it |

---

## 9. Behavioral Invariants (22)

| # | Invariant |
|---|---|
| 1 | **Accent driven by timer_state.** Per Component Registry §4. |
| 2 | **🔧 icon always.** Type-level. Fixed for card lifetime. |
| 3 | **Card = 2 lines, no CTA.** Identity + context/urgency. Tap → drilldown. |
| 4 | **No exit/decline.** Escalation handles non-response. |
| 5 | **No Call in RESPOND_NOW.** Phone access after Start Work. |
| 6 | **Resolve in drilldown only.** Must enter drilldown, complete proof, submit. |
| 7 | **Guided proof, not checklist.** System shows one step at a time. Device Event runs in background. |
| 8 | **Resolve disabled until ≥1 proof passes.** Server validates independently. |
| 9 | **Diagnose Router Fault = drilldown only.** Exception path. Within reclass window. |
| 10 | **Escalation ⚠ = state.warning text, not new primitive.** Uses existing token. |
| 11 | **Timer stacking: overdue bg → ⚠ uses state.negative.** Contrast preservation. |
| 12 | **No auto-dismiss.** RESOLVED/RECLASSIFIED stay until CSP acknowledges by opening drilldown. |
| 13 | **CUSTOMER_DENIED = card re-activates.** Backward transition. Tier incremented. |
| 14 | **No customer name or phone.** Masked call only. From drilldown. |
| 15 | **Timer on every bottleneck state.** Server-sent. |
| 16 | **All cards behave identically.** No passive/active distinction. All tappable. |
| 17 | **Proof updates live.** Drilldown supports real-time proof result updates. |
| 18 | **Full refresh after every action.** |
| 19 | **Start Work = ONLY valid first response.** No other action (Assign, Call, Diagnose) satisfies P_SR_RESPONSE_WINDOW. |
| 20 | **No "देखें ›".** Tappable affordance is visual (elevation, ripple), not textual. |
| 21 | **RESPOND_NOW drilldown = minimal.** Status + location + Start Work only. No proof, no assign, no call, no diagnose. |
| 22 | **Diagnose always below Resolve.** Exception actions never above primary action in drilldown. |

---

## 10. Hindi Label Keys (42 keys)

### Reason line keys (8)

| Key | Hindi | English |
|---|---|---|
| `reason.respond_now` | कनेक्शन खराब — अभी जाएं | Connection down — go now |
| `reason.working` | ठीक कर रहे हैं | Working on it |
| `reason.escalated` | ⚠ समय बढ़ रहा — अभी ठीक करें | Escalated — resolve now |
| `reason.platform_takeover` | प्लेटफ़ॉर्म संभाल रहा है | Platform taking over |
| `reason.verifying` | जाँच हो रही है | System verifying |
| `reason.customer_denied` | ⚠ ग्राहक ने कहा ठीक नहीं हुआ | Customer says not resolved |
| `reason.resolved` | ✓ ठीक हो गया | Resolved |
| `reason.reclassified` | Device issue — प्लेटफ़ॉर्म देखेगा | Router fault — platform handling |

### CTA keys (4)

| Key | Hindi | English |
|---|---|---|
| `cta.start_work` | शुरू करें | Start work |
| `cta.resolve` | ठीक करें | Resolve |
| `cta.call_customer` | कॉल करें | Call customer |
| `cta.submit_diagnosis` | भेजें | Submit diagnosis |

### Executor keys (3)

| Key | Hindi | English |
|---|---|---|
| `executor.title` | कौन ठीक करेगा? | Who will fix? |
| `executor.self` | मैं खुद करूँगा | I'll fix it |
| `cta.assign` | चुनें | Assign |

### Diagnosis keys (6)

| Key | Hindi | English |
|---|---|---|
| `diagnose.title` | Device issue diagnose करें | Diagnose device issue |
| `fault.DEVICE_MALFUNCTION` | Device खराब | Device malfunction |
| `fault.POWER_FAILURE` | बिजली की समस्या | Power failure |
| `fault.PHYSICAL_DAMAGE` | शारीरिक नुकसान | Physical damage |
| `fault.FIRMWARE_ISSUE` | Firmware समस्या | Firmware issue |
| `diagnose.system_will_verify` | System verify करेगा | System will verify |

### Proof keys (8)

| Key | Hindi | English |
|---|---|---|
| `proof.device_event` | Device reconnect | Device reconnect |
| `proof.system_check` | System check | System connectivity check |
| `proof.customer_confirm` | Customer confirmation | Customer confirmation |
| `proof.run_check` | System check करें | Run system check |
| `proof.request_confirm` | Customer से पुष्टि लें | Request confirmation |
| `proof.pass` | ✅ पास | Passed |
| `proof.fail` | ❌ फ़ेल | Failed |
| `proof.pending` | ⏳ जाँच हो रही | Checking |

### Notification keys (5)

| Key | Hindi | English |
|---|---|---|
| `notif.new_restore` | कनेक्शन खराब — अभी जाएं | Connection down — go now |
| `notif.respond_now` | जवाब का समय खत्म हो रहा | Response window closing |
| `notif.escalated_tier0` | जवाब नहीं दिया — अभी ठीक करें | First response missed |
| `notif.escalated_tier1` | SLA टूट गया — supervisor को पता चला | SLA breached |
| `notif.customer_denied` | ग्राहक ने कहा ठीक नहीं हुआ — फिर करें | Customer denied — try again |

### Context keys (5)

| Key | Hindi | English |
|---|---|---|
| `event_timeline` | इतिहास | Event history |
| `contact.call_label` | कॉल करें | Call |
| `drilldown.status_section` | स्थिति | Status |
| `drilldown.location_section` | स्थान | Location |
| `drilldown.proof_section` | Proof | Proof |

### Status labels (3)

| Key | Hindi | English |
|---|---|---|
| `status.responding` | जवाब बाकी | Responding |
| `status.working` | काम चल रहा है | Working |
| `status.escalated` | Escalated | Escalated |

**Total: 42 keys.**

---

## 11. Component Map

| Need | Source | New? |
|---|---|---|
| Card container (2-line, no CTA), timer, accent | Component Registry §2.4 v1.1 | No |
| Type icon (🔧) | Component Registry §2.8 | No |
| Update badge (brand circle ●N) | Component Registry §2.12 | No |
| Timeline highlight (bg.brandTint) | Component Registry §2.13 | No |
| ACTION_SHEET container | Component Registry §2.7 | No |
| Toast | Component Registry §2.6 | No |
| MaskedCallCTA | Install v1.5 | No (reuse) |
| Executor sheet | Install v1.5 | No (reuse) |
| **GuidedProofFlow** | — | **Yes** — one-step-at-a-time proof with async result updates |
| **ProofStepResult** | — | **Yes** — ✅/❌/⏳ rendering per proof item |
| **DiagnoseFaultSheet** | — | **Yes** — device ID + fault code sheet |
| **EscalationBadge** | — | **Yes** — ⚠ prefix rendering with contrast stacking |

4 new components.

---

## 12. Differences from Install

| Dimension | Install | Restore |
|---|---|---|
| Urgency | Days (scheduled) | Minutes/hours (immediate) |
| Accent | Grey | **Red always** |
| First action | Propose Slots (ACTION_SHEET) | Start Work (DIRECT) |
| Exit | Yes (drilldown) | **No — escalation handles** |
| Scheduling | 2-slot, 2-round | **None** |
| Proof | Onsite module (separate) | **In this module (guided flow)** |
| Escalation | Scheduling failure | **Tier 0 → 1 → 2 → platform** |
| Phone | Day of slot, on card | **WORKING onward, drilldown only** |
| Card CTA count | Always 1, no exceptions | **Always 1, no exceptions** |
| Verification | Invisible to CSP | **Visible: VERIFICATION_PENDING** |

---

## 13. What NOT to Build

- No decline/exit button
- No resolve without proof
- No customer name or phone
- No phone before WORKING state
- No phone on card (drilldown only)
- No Quality OS scores
- No escalation blame language ("you failed")
- No manual escalation button
- No Tier 2 platform surfaces
- No incident/outage blocks (separate module)
- No accent color change by escalation tier
- No animations beyond fade
- No summary counters
- No multiple CTAs on card

---

## 14. Validation Checklist

| # | Check |
|---|---|
| 1 | Accent driven by timer_state on every restore card |
| 2 | 🔧 icon on identity line |
| 3 | No CTA on any card — all actions in drilldown |
| 4 | No "देखें ›" — cards are tappable surfaces |
| 5 | Update badge `(N)` visible when > 0, resets on drilldown open |
| 6 | Start Work in drilldown (RESPOND_NOW) |
| 7 | Resolve in drilldown with guided proof |
| 8 | Guided proof: one step at a time, not checklist |
| 9 | Device Event runs in background always |
| 10 | Resolve disabled until ≥1 proof passes |
| 11 | Call only in drilldown, only WORKING+ |
| 12 | Diagnose only in drilldown, within reclass window |
| 13 | ⚠ escalation visible on card reason line |
| 14 | Timer stacking: overdue bg → ⚠ uses state.negative |
| 15 | RESOLVED stays until CSP acknowledges — no auto-dismiss |
| 16 | CUSTOMER_DENIED: card re-activates at ESCALATED |
| 17 | No exit/decline anywhere |
| 18 | All cards behave identically — no passive/active |
| 19 | Delegation states show executor name in Line 2 |
| 20 | Proof results update live in drilldown |

---

*Service Resolution (Restore) Flow Visual Spec v1.1 | April 9, 2026*
*1 flow. 11+ card states (incl. delegation). 2 action sheets. 1 drilldown (2 variants). 42+ keys. 22 invariants.*
*Depends on: Component Registry v1.1.*
*Amended: April 9, 2026.*
