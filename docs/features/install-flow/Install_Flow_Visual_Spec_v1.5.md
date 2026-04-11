# CSP APP — Install Flow Visual Spec v1.5

**Date:** April 9, 2026
**Surface:** Install Flow (assignment → scheduling → dispatch → delegation → work module → verification → closure)
**Depends on:**
- Component Registry v1.1 — tokens, card spec (2-line, no CTA), CSP accountability model (§5), accent rules
**Brief:** UX Agent Brief — Install Flow v3 (FINAL)
**Status:** Draft — pending freeze

---

## What changed v1.4 → v1.5

| # | Change | Source |
|---|---|---|
| 1 | Card = 2 lines, no CTA, no "देखें ›" — all actions in drilldown | Amendment v1 §1-2 |
| 2 | Badge (brand circle ●N) on Line 2 right, timestamp on Line 1 right | Amendment v1 §3, refined April 10 |
| 2b | Timeline: conditional position, bg.brandTint highlights, 5-item cap, "और देखें" | April 10 |
| 3 | No passive/active card distinction | Amendment v1 §4 |
| 4 | Delegation states added (§2.6) | Amendment v1 §7 |
| 5 | Unified end transition: VERIFICATION_PENDING → RESOLVED (§2.7) | Amendment v1 §8 |
| 6 | RESOLVED stays until CSP acknowledges — no auto-dismiss | Amendment v1 §5 |
| 7 | CSP accountability model referenced (Component Registry §5) | Amendment v1 §6 |

---

## 0. Objective

```
Primary job: Make the next install action obvious on Home.
Secondary job: Complete scheduling and dispatch with minimal steps.
Key principle: Scheduling IS acceptance. No Accept button.
```

---

## 1. Surface Classification

| Surface | Type | Job |
|---|---|---|
| Install Card (L6 → L4) | Execution (Home card) | Progress install |
| Install Drilldown | Hybrid | Context + act + exit |
| Slot Proposal Sheet | ACTION_SHEET | Date/time input |
| Exit Reason Sheet | ACTION_SHEET | Structured exit reason |
| Executor Assignment Sheet | ACTION_SHEET | Team selection |

---

## 2. Card Field Values

All cards use Component Registry §2.4 container (2-line, no CTA). Type icon 🏠 `home` per Component Registry §2.8. Accent driven by `timer_state` per Component Registry §4. Tap anywhere → drilldown.

### 2.1 Card lines (all states)

```
[🏠] इंस्टॉल · #CN-4021 · सेक्टर 15              9:01 AM    ← Line 1: Identity + timestamp
समय तय करें · 3 दिन बाकी                              ●2    ← Line 2: Context + badge
```

| Element | Spec |
|---|---|
| Icon | `home` (filled), 18dp, `text.secondary` |
| Label + ID + Locality | `type.cardIdentity` (14sp/600), `text.primary` |
| Timestamp | `last_update_time`, right-aligned, `type.bodySmall`, `text.secondary`. Shown only when `update_count > 0`. |
| Badge | Brand circle (per Component Registry §2.12), right-aligned on Line 2. Shown only when `update_count > 0`. |

Locality truncates first if width constrained. Icon and ID never truncate. When `update_count = 0`: no timestamp, no badge — clean card.

### 2.2 Card states — Line 2 (context + urgency)

All states. No CTA on card. Tap → drilldown for all.

| State | Line 2 (reason_display_template) | timerState |
|---|---|---|
| AWAITING_SLOT_PROPOSAL | `समय तय करें · X दिन बाकी` | NORMAL → URGENT → OVERDUE |
| AWAITING_CUSTOMER_SELECTION | `ग्राहक चुन रहा है` | NORMAL |
| SLOT_CONFIRMED | `व्यक्ति चुनें · कल 3-5 PM` | NORMAL |
| SCHEDULED (not slot day) | `लगाना है · शनिवार 3-5 PM` | NORMAL |
| SCHEDULED (slot day) | `आज लगाना है · 3-5 PM` | NORMAL |
| NEEDS_RESCHEDULING | `दोबारा समय तय करें · X दिन बाकी` | URGENT |
| SCHEDULING_FAILED | `शेड्यूल नहीं हो पाया` | NORMAL |

### 2.3 Delegation states — Line 2

Per Component Registry §5.3. When CSP assigns a non-self executor:

| State | Line 2 | timerState |
|---|---|---|
| DELEGATED_NOT_STARTED | `[name] को दिया · [timer]` | NORMAL → escalates |
| DELEGATED_IN_PROGRESS | `[name] कर रहा है · [timer]` | NORMAL → escalates |
| DELEGATED_OVERDUE | `[name] से नहीं हुआ · [delay]` | OVERDUE |

Timer/urgency identical to self-execution. CSP remains accountable. Change executor available in drilldown at all times.

### 2.4 Work module states — Line 2

Card shell only. Work module (reach home → cable → setup → OTP) is a separate spec. Card doesn't define work steps — it only tracks entry/exit.

| State | Line 2 | timerState |
|---|---|---|
| IN_PROGRESS (self) | `कर रहा है · [timer]` | NORMAL → escalates |
| IN_PROGRESS (delegated) | `[name] कर रहा है · [timer]` | NORMAL → escalates |

Same card container, same 🏠 icon, same identity line. Card evolves — it doesn't restart.

### 2.5 End transition states — Line 2

Per Component Registry §5.4. Unified with Restore.

| State | Line 2 | timerState | Card behavior |
|---|---|---|---|
| VERIFICATION_PENDING | `जाँच हो रही है` | NORMAL | Tappable. Drilldown shows verification status. |
| RESOLVED | `✓ ठीक हो गया` | NORMAL (positive color) | **Stays on feed until CSP opens drilldown. Removed on drilldown exit.** If CSP was inside during completion (self-executed), card is removed when he exits — no extra step. |

For Install, OTP = strong proof, so VERIFICATION_PENDING → RESOLVED is near-instant. But the card still shows both states in sequence.

### 2.6 Card rules

- **Accent driven by timer_state.** Per Component Registry §4.
- **🏠 icon always.** Type-level. Never changes.
- **No CTA on card.** All actions in drilldown.
- **No Exit on card.** Exit is in drilldown only.
- **No "देखें ›".** Card is tappable surface — affordance is visual.
- **Reason line: one line max.** Truncate with ellipsis.
- **Reason understandable without timer.**
- **No auto-dismiss.** RESOLVED stays until acknowledged.

### 2.7 P74 on card

| State | P74 on card? |
|---|---|
| AWAITING_SLOT_PROPOSAL | ✅ In reason line |
| NEEDS_RESCHEDULING | ✅ In reason line |
| All others | ❌ Drilldown only |

### 2.8 Timer behavior

Per Component Registry §2.4. Server sends `timer_state` + `countdown_display`.

| timer_state | Text color | Background |
|---|---|---|
| `normal` | `text.primary` | None |
| `urgent` | `state.warning` | `bg.urgent` strip |
| `overdue` | `state.negative` | `bg.overdue` strip |

### 2.9 Masked call rules

| Rule | Value |
|---|---|
| **Where** | **Drilldown Contact section only. Never on card.** |
| When available | Day of confirmed slot only. Not before. |
| Mechanism | Tap → system connects via cloud telephony. Masked. No number displayed. |
| Purpose | Coordination only ("gate kholo"). Not scheduling. Not renegotiation. |
| Server-driven | `masked_call_available: true/false` in TAS projection |
| Disappears | Task resolved, escalated, or exited |
| Call fails | Error toast. Card unchanged. |
| Never shows | Customer name or phone number. Anywhere. |

---

## 3. Exit Option

### Principle

```
Exception actions must not appear on execution surface (card).
Accessible through drilldown only.
```

### Availability

| State | Exit in drilldown? |
|---|---|
| AWAITING_SLOT_PROPOSAL | Yes |
| AWAITING_CUSTOMER_SELECTION | Yes |
| SLOT_CONFIRMED | Yes |
| SCHEDULED | Yes |
| NEEDS_RESCHEDULING | Yes |
| SCHEDULING_FAILED | No (released) |
| IN_PROGRESS | No (onsite — separate module) |
| INSTALL_SUBMITTED | No (submitted) |

### Discoverability test

- ❌ Eye lands on exit before primary CTA → failed
- ✅ Exit findable within 5 seconds → card tap → drilldown → exit visible

---

## 4. Action Sheets

All use shared ACTION_SHEET container (Component Registry §2).

### 4.1 Slot Proposal Sheet

**Trigger:** "समय भेजें" in drilldown.

| Element | Spec |
|---|---|
| Title | `[COPY:slots.title]` — "दो समय भेजें" |
| Slot 1 | `[COPY:slots.slot1]` — "पहला समय" + DatePicker + TimeRange |
| Slot 2 | `[COPY:slots.slot2]` — "दूसरा समय" + DatePicker + TimeRange |
| Submit | `[COPY:cta.submit_slots]` — disabled until valid |

Validation: different days, not past, within P74. Inline errors.

**On submit:** Implicit acceptance. Sheet closes → server refresh → drilldown re-renders with AWAITING_CUSTOMER_SELECTION. CSP stays inside drilldown (per Component Registry §2.11).

### 4.2 Exit Reason Sheet

**Trigger:** "नहीं कर पाएँगे" in drilldown.

| Element | Spec |
|---|---|
| Title | `[COPY:exit.title]` |
| Options | 4 radio buttons: LOCATION_UNREACHABLE, CAPACITY_FULL, CUSTOMER_CANCELLED, TECHNICIAN_UNAVAILABLE |
| Confirm | `[COPY:cta.confirm_exit]` — disabled until selected |

No free text. REQUIRES_ONLINE. On confirm → card disappears.

### 4.3 Executor Assignment Sheet

**Trigger:** "व्यक्ति चुनें" in drilldown.

| Element | Spec |
|---|---|
| Title | `[COPY:executor.title]` |
| Self option | `[COPY:executor.self]` + CSP name. Pre-selected. |
| Technicians | From roster. 48dp rows. |
| Assign | `[COPY:cta.assign]` — always enabled |

No technicians → skip sheet → auto-assign self → SCHEDULED.

---

## 5. Drilldown

**Entry:** Card body tap (all states). All cards are tappable — no "देखें ›" needed.

One unified drilldown for the entire install lifecycle. Timeline position is conditional per Component Registry §2.13.

```
┌──────────────────────────────────────────────────┐
│  ‹ वापस                                          │
│                                                   │
│  [🏠] इंस्टॉल · #CN-4021                         │
│                                                   │
│  ── क्या हुआ (3 नए) ─────────────────────────   │  ← Timeline HERE when update_count > 0
│  ┌─ bg.brandTint ────────────────────────────┐   │     (expanded, latest first, new items tinted)
│  │ 2:30 PM  ग्राहक ने समय चुना               │   │
│  ├───────────────────────────────────────────┤   │
│  │ 1:15 PM  राजेश को दिया                    │   │
│  └───────────────────────────────────────────┘   │
│     9:01 AM  नया अनुरोध मिला                     │  ← old items (no tint)
│     और देखें (2 और)                               │  ← if > 5 items
│                                                   │
│  ── स्थान ──────────────────────────────────     │
│  [Full service address]                           │
│  निकटतम कनेक्शन: [locality, ~distance]           │
│  [COPY:assignment_source_label] — text.secondary  │
│                                                   │
│  ── शेड्यूल ──────────────────────────────       │
│  स्थिति: [COPY:status_label]                     │
│  पहला: Day, Time  [badge]                        │
│  दूसरा: Day, Time  [badge]                        │
│                                                   │
│  ── व्यक्ति ──────────────────────────────       │
│  अन्नू (स्वयं) / अभी तय नहीं                     │
│                                                   │
│  ── समय सीमा ──────────────────────────────      │
│  ⏱ X दिन बाकी                                    │
│                                                   │
│  ── संपर्क ─────────────────────────────────     │
│  [कॉल करें]  (slot day only)                   │
│  or [COPY:contact.not_yet] "समय आने पर उपलब्ध"  │
│                                                   │
│  [ [Primary CTA] ]  (active states only)         │
│                                                   │
│  ▸ [COPY:scheduling_timeline] (collapsed)        │
│                                                   │
│  ─────────────────────────────────────────────── │
│  [COPY:exit.link] "नहीं कर पाएँगे"               │  ← brand.primary 12sp, if exit available
│                                                   │
└──────────────────────────────────────────────────┘
```

### Sections

| Section | Content | Visibility |
|---|---|---|
| Location | Full service address + nearest existing connection (D&A) + assignment source | Always. Above fold. |
| Scheduling | Status + slot details + per-slot badges | Always |
| Executor | Assigned or "अभी तय नहीं" | From SLOT_CONFIRMED onward |
| Deadline | P74 countdown (always visible in drilldown) | Always |
| Contact | Masked call CTA (slot day) or "समय आने पर उपलब्ध" (not yet) | Always (content varies) |
| Primary CTA | Drilldown-only. Per state: "समय भेजें", "व्यक्ति चुनें", "शुरू करें" | States with actionable next step |
| Timeline | Event log. Per Component Registry §2.13: above CTA (expanded, highlighted) when `update_count > 0`; below CTA (collapsed) when 0. Latest first. Capped at 5, "और देखें" for overflow. Always present if entries exist. | Conditional position |
| Exit | "नहीं कर पाएँगे" text link. `text.secondary`. Below timeline. | All states except SCHEDULING_FAILED, IN_PROGRESS, INSTALL_SUBMITTED |

### Assignment source guardrail

All values (new/retry/reallocation) render identically: `type.body`, `text.secondary`. No color-coding. No icons. Prevents decline bias.

### Privacy rules in drilldown

| Data | Shown? |
|---|---|
| Full service address | ✅ Yes — location section |
| Nearest existing connection | ✅ Yes — location section |
| Customer name | ❌ Never |
| Customer phone | ❌ Never (masked call only) |
| Assignment source | ✅ Yes — neutral styling |

### Slot status badges

| Status | Style |
|---|---|
| PROPOSED | `text.secondary`, no bg |
| ACTIVE | `state.info`, `bg.info` pill |
| CONFIRMED | `state.positive`, `bg.positive` pill |
| EXPIRED | `text.hint`, strikethrough |
| CANCELLED | `text.hint`, strikethrough |

### Exit link spec

| Property | Value |
|---|---|
| Text | `[COPY:exit.link]` — "नहीं कर पाएँगे" |
| Style | `type.bodySmall` (12sp/400), `brand.primary` (#D9008D) — pink = tappable, small = secondary. Per Component Registry §2 exception link pattern. |
| Position | Bottom of drilldown, below timeline, above safe area |
| Separator | 1dp `stroke.primary` rule above |
| Tap target | Full row, 48dp min height |
| Tap | Opens Exit Reason Sheet (§4.2) |
| NOT a CTA | No background. No border. Pink text link only. |

### Drilldown stacking rule (guardrail)

```
Primary CTA must always be visually ABOVE exit link.
Exit must always be the LAST interactive element in the drilldown.
No interactive element below exit. Timeline (collapsed) sits above exit.
```

This prevents future drift. If new sections are added to drilldown, they go ABOVE the exit separator — never below.

---

## 6. Post-Action Behavior

| Action | Before | After | Mechanism |
|---|---|---|---|
| Submit slots (first) | L6 AWAITING_SLOT | L4 AWAITING_CUSTOMER | Server refresh (implicit accept) |
| Submit slots (reschedule) | NEEDS_RESCHEDULING | AWAITING_CUSTOMER | Server refresh |
| Assign executor | SLOT_CONFIRMED | SCHEDULED | Server refresh |
| Dispatch | SCHEDULED | IN_PROGRESS | DIRECT optimistic. Rollback: revert + toast. |
| Call Customer | Any (slot day, from drilldown) | No state change | DIRECT. Call fails → error toast. |
| Exit | Any eligible | Card disappears | Server refresh |

No optimistic morph for ACTION_SHEET flows. Optimistic only for DIRECT (Dispatch, Call).

### P41 expiry during slot sheet

Submit → server returns error → toast `[COPY:assignment_expired]` → card disappears.

---

## 7. Edge States

| State | Treatment |
|---|---|
| No install tasks | No card |
| P41 expires | Card disappears. Toast. |
| P41 expires during sheet | Submit fails. Toast. Card disappears. |
| Customer selects slot live | Card updates in-place |
| SCHEDULING_FAILED live | CTAs disappear. Passive. |
| P74 nearing expiry | Timer: normal → urgent → overdue |
| Offline | CTAs disabled. Toast. |
| Dispatch reject | Revert to SCHEDULED. Toast. |
| Call fails | Error toast. Card unchanged. |

---

## 8. Notifications

| Event | Push? | Key |
|---|---|---|
| New assignment | ✅ | `notif.new_assignment` |
| P41 urgent | ✅ | `notif.act_soon` |
| Customer confirmed | ✅ | `notif.slot_confirmed` |
| Reschedule needed | ✅ | `notif.reschedule_needed` |
| P74 urgent | ✅ | `notif.install_deadline` |
| Others | ❌ | — |

---

## 9. Behavioral Invariants (22)

| # | Invariant |
|---|---|
| 1 | **No Accept button.** Scheduling IS acceptance. |
| 2 | **Exit in drilldown only.** Never on card. |
| 3 | **Card = 2 lines, no CTA.** Identity + context/urgency. Tap → drilldown. |
| 4 | **🏠 icon = install type.** Fixed. Never changes. |
| 5 | **No "देखें ›".** Tappable affordance is visual (elevation, ripple), not textual. |
| 6 | **No CTA on any install card. Zero exceptions.** All actions live in drilldown. |
| 7 | **Call Customer = drilldown only, day of confirmed slot only.** Never on card. |
| 8 | **No customer name or phone.** Masked call only. |
| 9 | **Service address in drilldown only.** Never on card. |
| 10 | **Accent driven by timer_state.** Per Component Registry §4. |
| 11 | **All cards behave identically.** No passive/active distinction. |
| 12 | **P74 on card for bottleneck states only.** |
| 13 | **Assignment source in drilldown.** Visually neutral. |
| 14 | **Primary CTA in drilldown only.** Per state. |
| 15 | **Auto-assign if no team.** |
| 16 | **No exit consequences shown.** |
| 17 | **Reason line = one line max.** Truncate. |
| 18 | **Reason understandable without timer.** |
| 19 | **No optimistic morph for ACTION_SHEET.** |
| 20 | **Journey continuity.** Card evolves through all states. Same identity line. |
| 21 | **Full refresh after every action.** |
| 22 | **No auto-dismiss.** RESOLVED stays until CSP acknowledges by opening drilldown. |

---

## 10. Hindi Label Keys (49 keys)

### Flow keys (8)

| Key | Hindi | English |
|---|---|---|
| `reason.propose_slots` | समय भेजें — ग्राहक को बताना है | Propose visit times |
| `reason.awaiting_customer` | ग्राहक चुन रहा है | Customer selecting |
| `reason.slot_confirmed` | समय पक्का हो गया | Time confirmed |
| `reason.scheduled` | तैयार — भेजने से पहले | Scheduled — pre slot day |
| `reason.scheduled_today` | आज का काम — तैयार | Today's work — ready |
| `reason.reschedule` | फिर से समय भेजें | Repropose times |
| `reason.scheduling_failed` | ग्राहक से पुष्टि हो रही है | Confirming with customer |
| `reason.in_progress` | इंस्टॉल चल रहा है | Install in progress |

### CTA keys (8)

| Key | Hindi | English |
|---|---|---|
| `cta.propose_slots` | समय भेजें | Propose times |
| `cta.submit_slots` | समय भेजें | Submit times |
| `cta.assign_executor` | व्यक्ति चुनें | Assign person |
| `cta.assign` | चुनें | Assign |
| `cta.dispatch` | शुरू करें | Start / Dispatch |
| `cta.call_customer` | कॉल करें | Call customer |
| `cta.confirm_exit` | पुष्टि करें | Confirm exit |
| `reason.submitted` | सिस्टम जाँच रहा है | System verifying |

### Exit keys (6)

| Key | Hindi | English |
|---|---|---|
| `exit.title` | ये काम क्यों नहीं हो सकता? | Why can't you do this? |
| `exit.link` | नहीं कर पाएँगे | Can't do this |
| `exit.LOCATION_UNREACHABLE` | जगह तक पहुँच नहीं | Location unreachable |
| `exit.CAPACITY_FULL` | अभी क्षमता नहीं | At capacity |
| `exit.CUSTOMER_CANCELLED` | ग्राहक ने रद्द किया | Customer cancelled |
| `exit.TECHNICIAN_UNAVAILABLE` | टेक्नीशियन उपलब्ध नहीं | Technician unavailable |

### Context keys (9)

| Key | Hindi | English |
|---|---|---|
| `slots.title` | दो समय भेजें | Propose two slots |
| `slots.slot1` | पहला समय | First slot |
| `slots.slot2` | दूसरा समय | Second slot |
| `executor.title` | कौन करेगा इंस्टॉल? | Who will install? |
| `executor.self` | मैं खुद करूँगा | I'll do it myself |
| `executor.not_assigned` | अभी तय नहीं | Not assigned yet |
| `contact.not_yet` | समय आने पर उपलब्ध | Available on slot day |
| `contact.call_label` | कॉल करें | Call |
| `scheduling_failed_system_handling` | ग्राहक से पुष्टि हो रही है | Confirming with customer |

### Source + section keys (6)

| Key | Hindi | English |
|---|---|---|
| `assignment_source.new` | नया अनुरोध | New request |
| `assignment_source.retry` | पुनः प्रयास | Retry |
| `assignment_source.reallocation` | पुनः आवंटन | Reassigned |
| `assignment_expired` | समय निकल गया | Expired |
| `requires_online` | इंटरनेट ज़रूरी है | Requires internet |
| `scheduling_timeline` | शेड्यूल इतिहास | Scheduling history |

### Badge keys (4)

| Key | Hindi | English |
|---|---|---|
| `slot.proposed` | भेजा गया | Proposed |
| `slot.active` | जवाब बाकी | Awaiting |
| `slot.confirmed` | पक्का | Confirmed |
| `slot.expired` | समाप्त | Expired |

### Notification keys (5)

| Key | Hindi | English |
|---|---|---|
| `notif.new_assignment` | नया इंस्टॉल — समय भेजें | New install — propose |
| `notif.act_soon` | जल्दी समय भेजें — काम जा सकता है | Respond soon |
| `notif.slot_confirmed` | ग्राहक ने समय चुना — व्यक्ति चुनें | Customer picked — assign |
| `notif.reschedule_needed` | फिर से समय भेजें | Repropose |
| `notif.install_deadline` | समय सीमा करीब | Deadline approaching |

### Section label keys (3)

| Key | Hindi | English |
|---|---|---|
| `drilldown.location_section` | स्थान | Location |
| `drilldown.schedule_section` | शेड्यूल | Schedule |
| `drilldown.executor_section` | व्यक्ति | Person |

**Total: 49 keys.**

---

## 11. Component Map

| Need | Source | New? |
|---|---|---|
| Card container (2-line, no CTA), timer, accent | Component Registry §2.4 v1.1 | No |
| Type icon (🏠) | Component Registry §2.8 | No |
| Update badge (brand circle ●N) | Component Registry §2.12 | No |
| Timeline highlight (bg.brandTint) | Component Registry §2.13 | No |
| ACTION_SHEET container | Component Registry §2.7 | No |
| Toast | Component Registry §2.6 | No |
| **DatePickerTrigger** | — | **Yes** |
| **TimeRangePicker** | — | **Yes** |
| **SlotStatusBadge** | — | **Yes** |
| **MaskedCallCTA** | — | **Yes** (wraps DIRECT call action) |

4 new components.

---

## 12. What NOT to Build

- No Accept button
- No Exit on card
- No customer name or phone anywhere
- No address on card (drilldown only)
- No Call CTA on any card — drilldown only, slot day only
- No actual phone number display
- No copy/paste of contact info
- No negotiation UI
- No install dashboard/counter
- No animations beyond fade
- No exit consequences
- No color-coded assignment source

---

## 13. Validation Checklist

| # | Check |
|---|---|
| 1 | First action = Propose Slots (not Accept) — in drilldown |
| 2 | 🏠 icon on identity line |
| 3 | No CTA on any card — all actions in drilldown |
| 4 | No "देखें ›" — cards are tappable surfaces |
| 5 | Update badge `(N)` visible when > 0, resets on drilldown open |
| 6 | Exit in drilldown only, discoverable <5s |
| 7 | Service address in drilldown, not card |
| 8 | Customer name/phone never visible |
| 9 | Call CTA appears ONLY on slot day, in drilldown |
| 10 | Masked call — no number shown |
| 11 | All cards behave identically — no passive/active |
| 12 | RESOLVED stays until CSP acknowledges — no auto-dismiss |
| 13 | Delegation states show executor name in Line 2 |
| 14 | Card feels like one journey through all states |
| 15 | Timer treatment per Component Registry §2.4 v1.1 |

---

*Install Flow Visual Spec v1.5 | April 9, 2026*
*1 flow. 12+ card states (incl. delegation + end transition). 3 sheets. 1 drilldown. 49+ keys. 22 invariants.*
*Depends on: Component Registry v1.1.*
