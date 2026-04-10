# CSP App — Home Screen Visual Spec v3.1
## (Refactored — screen-specific content only)

**Date:** April 9, 2026
**Surface:** Home Screen
**Status:** Draft — amended from v3.0
**References:**
- Component Registry v1.1 (tokens, components, accessibility, CSP accountability model)
- UX Rules v1.0 (foundation skill — acceptance gates, card rules)
- Constitution v2.1 (Layer 1 — system logic)

### What changed v3.0 → v3.1

| # | Change | Source |
|---|---|---|
| 1 | Task card = 2 lines (no CTA, no "देखें ›") | Amendment v1 §1-2 |
| 2 | Badge (brand circle ●N) on Line 2 right, timestamp on Line 1 right | Amendment v1 §3, refined April 10 |
| 3 | No passive/active/time-limited card variants | Amendment v1 §4-5 |
| 4 | Schema: removed execution_mode, auto_dismiss, dismiss_after_seconds. Added update_count, executor_name, last_update_time. | Amendment v1 + April 10 |

---

## §0 — Home Screen Purpose

Home answers two questions in 2 seconds (per UX Rules §1 acceptance gate):
- **"मैं कैसा कर रहा हूँ?"** → Assurance Strip (4 chips)
- **"क्या करना है?"** → Task Feed (first visible card)

Home owns no state. It composes from all domains. It is a read + act surface.

---

## §1 — Screen Composition

```
┌──────────────────────────────────────────┐
│  Header (per Component Registry §2.1)    │  48dp
├──────────────────────────────────────────┤
│  Assurance Strip (§2 below)              │  ~160dp
├──────────────────────────────────────────┤
│  Banner (max 1, per Component Registry   │  44dp max
│  §2.5 — server resolves conflicts)       │
├──────────────────────────────────────────┤
│  Task Feed (§3 below)                    │  scrollable
│    Task Card 1                           │
│    Task Card 2                           │
│    Batch Block (§4 below)                │
│    ...                                   │
│  Empty State (per Component Registry     │
│  §2.10 if no tasks)                      │
└──────────────────────────────────────────┘
```

**First-card-visible check:** Header (48dp) + Strip (~160dp) + Banner (max 44dp) + first card (min ~124dp) = ~376dp. On 640dp viewport → 264dp remaining for second card peek. ✅ Passes.

**Attention rule:** Strip is peripheral context (glance). First card is primary action (do). If CSP's eye lands on strip before first card → violation.

**Layout exception rule:** Every component in this spec has an ASCII layout diagram. If a field table lists properties without a diagram, default to **inline (same row)** unless the table explicitly says "below", "next line", or "stacked." Vertical stacking is the exception, not the default — it must be called out. ASCII diagrams are precise layout specifications, not rough illustrations.

---

## §2 — Assurance Strip

**Layout:** 2×2 equal grid. All 4 chips identical size. No horizontal scroll. All visible.

```
┌─────────────────┬─────────────────┐
│  🔗 कनेक्शन      │  🛡 क्वालिटी      │
│     45           │     ✓            │
│  (active/total)  │  (state icon)    │
├─────────────────┼─────────────────┤
│  ₹ कमाई          │  📍 काम की स्थिति  │
│  ₹9,000          │     ✓            │
│  (earned)        │  (state icon)    │
└─────────────────┴─────────────────┘
```

**Container:** ~160dp total, `bg.surface`, bottom border 1dp `stroke.primary`. Fixed — never scrolls.

**Chip sizing:** All ~170dp × ~72dp. 8dp inter-chip gap. 12dp padding.

**Chip template:** Per Component Registry §1.2 for typography. Tap → drilldown per UX Rules §6.

### Chip Layout (all 4 chips follow this template)

```
┌───────────────────────────┐
│  [icon] label             │  ← Row 1: 16dp icon + chip label
│  value  (secondary)       │  ← Row 2: primary value + secondary inline
└───────────────────────────┘
```

2 rows only. Secondary value (if present) is inline on Row 2 after the primary value, not a separate Row 3. All chips in a row must be equal height (tallest chip determines row height).

### §2.1 — Connections Chip

| Property | Value |
|---|---|
| Icon | `link` (filled), 16dp, `text.secondary` |
| Label | `[chip.connections.label]` — "कनेक्शन" |
| Primary value | Active connection count, `type.chipValue` |
| Secondary | "(X total)" if total ≠ active, `type.bodySmall`, `text.secondary`, **inline after primary value** |
| Source | CL OS via D&A — `active_count`, `total_count` |

### §2.2 — Earnings Chip

| Property | Value |
|---|---|
| Icon | `₹` symbol, 16dp, `text.secondary` |
| Label | `[chip.earnings.label]` — "कमाई" |
| Primary value | Earned amount (final only), `type.chipValue` |
| Source | Compensation OS — `earned_amount` (guaranteed money only) |

No provisional badge. Chip shows certainty. "Updating" pill contradicts certainty doctrine.

### §2.3 — Quality Chip

| Property | Value |
|---|---|
| Icon | `shield` (filled), 16dp, `text.secondary` |
| Label | `[chip.quality.label]` — "क्वालिटी" |
| Primary value | StateIcon (per Component Registry §2.9) |
| Source | Quality OS — composite state |

4 states: COMPLIANT (✓ green), AT_RISK (⚠ orange), NON_COMPLIANT (✗ red), RECOVERY (↑ blue).

### §2.4 — Exposure Chip

| Property | Value |
|---|---|
| Icon | `location_on` (filled), 16dp, `text.secondary` |
| Label | `[chip.kaam_sthiti.label]` — "काम की स्थिति" |
| Primary value | StateIcon or zone count |
| Source | D&A OS — exposure state |

---

## §3 — Task Feed

Server-ordered. Client renders in received order. No client-side sorting, grouping, or collapsing. Per UX Rules §3 (server composes, client renders).

### §3.1 — Task Card (Home)

Uses Card Container from Component Registry §2.4. Left accent per Component Registry §4.

```
┌─[4dp accent]────────────────────────────────────────┐
│  [icon] TYPE · #ID · Locality              2:30 PM  │  ← Line 1: Identity + timestamp
│  राजेश कर रहा है · 2 घंटे बाकी                 ●3  │  ← Line 2: Context + badge
└─────────────────────────────────────────────────────┘
```

**Line 1 (Identity + timestamp):** Type icon (per Component Registry §2.8) + Hindi type label + ` · ` + ID + locality in `type.cardIdentity`. Timestamp right-aligned: `last_update_time`, `type.bodySmall`, `text.secondary`. Shown only when `update_count > 0`.

**Line 2 (Context + urgency + badge):** Single line from server-sent `reason_display_template`. Update badge right-aligned: brand-colored circle per Component Registry §2.12. Shown only when `update_count > 0`. When `update_count = 0`: no timestamp, no badge — clean card. Badge resets when CSP opens drilldown. 3 visual treatments by `timer_state`:

| State | Style | Background |
|---|---|---|
| `normal` | `type.reasonTimer`, `text.primary` | None |
| `urgent` | `type.reasonTimer`, `state.warning` | `bg.urgent` full-width strip |
| `overdue` | `type.reasonTimerOverdue`, `state.negative` | `bg.overdue` full-width strip |

Fallback per UX Rules §3: if template missing → stacked `{reason}` + `{timer}`.

**No CTA on card.** Every action requires context from the drilldown. Tap anywhere → drilldown.

**No "देखें ›".** All cards are tappable — affordance is visual (elevation, ripple), not textual.

**No passive/active distinction.** All cards render identically: 2 lines, tappable.

**No auto-dismiss.** Terminal states (RESOLVED, RECLASSIFIED) stay on feed until CSP opens drilldown. Card removed on drilldown exit. If CSP was inside during completion, exit = removal — no extra step. Per Component Registry §2.4.

**Card lifecycle:** per UX Rules §5.2 (morph, don't restart)
**Backward transition:** per UX Rules §5.5
**Timer stacking:** per UX Rules §5.6

### §3.2 — Overload Behavior

No grouping. No collapsing. Trust server queue ordering. V3 focus mode parked (TB-01).

---

## §4 — Batch Block Card

Grey accent border. Treated as task group, not special card.

### Collapsed layout:

```
┌─[4dp grey accent]─────────────────────────────────────┐
│  4 रिचार्ज बाकी                                       │  ← Row 1: title (batchCount)
│  पहला: 2:30 PM तक                                    │  ← Row 2: earliest deadline
│                                          देखें →      │  ← Row 3: text-only CTA link, bottom-right
└───────────────────────────────────────────────────────┘
```

### Expanded layout (after tap "देखें"):

```
┌─[4dp grey accent]─────────────────────────────────────┐
│  4 रिचार्ज बाकी                                       │  ← Row 1: title
│  पहला: 2:30 PM तक                                    │  ← Row 2: earliest deadline
│ ─────────────────────────────────────────────────────  │
│  #RCH-101 · Sector 5    2:30 PM         [वसूल करें]   │  ← 44dp row: ID + locality + deadline + mini CTA
│ ─────────────────────────────────────────────────────  │
│  #RCH-102 · Sector 8    3:00 PM         [वसूल करें]   │
│ ─────────────────────────────────────────────────────  │
│  ...                                                   │
│                                       बंद करें →      │  ← text-only CTA link, bottom-right
└───────────────────────────────────────────────────────┘
```

Max 6 visible rows then scroll. 1dp dividers. No bulk actions. Each row 44dp. Mini CTA = 32dp button.

**CTA placement rule for non-task cards:** Batch and Incident cards use text-only CTA links at bottom-right. Individual task cards have no text affordance — they are tappable surfaces (tap anywhere → drilldown). Non-task cards keep their text CTA links because they have expand/collapse behavior distinct from navigation.

---

## §5 — Incident Block Card

Distinct from task cards: 3dp amber top border, `#FFFDE7` tinted bg, no left accent, text-only CTA link (not filled button).

"Know this" — not "do this." CTA = `[incident.viewStatus]` →, not "resolve."

```
┌═══════════════════════════════════════════════════════┐  ← 3dp amber top border
│  इलाके में नेटवर्क समस्या                              │  ← Row 1: title
│  12 कनेक्शन प्रभावित · चालू                            │  ← Row 2: affected count + status inline
│                                   स्थिति देखें →       │  ← Row 3: text-only CTA link, right-aligned
└───────────────────────────────────────────────────────┘
```

No left accent border. Background = `#FFFDE7` (tinted). CTA is a text link, not a filled button.

---

## §6 — Home Label Keys

All strings are `[COPY_AGENT]` placeholders. Copy agent fills values.

### Assurance Chips

| Key | Semantic Intent |
|---|---|
| `chip.connections.label` | Active connection count |
| `chip.earnings.label` | Earnings this cycle |
| `chip.quality.label` | Service quality standing |
| `chip.quality.compliant` | Quality is good |
| `chip.quality.atRisk` | Quality needs attention |
| `chip.quality.nonCompliant` | Quality has problems |
| `chip.quality.recovery` | Quality recovering |
| `chip.kaam_sthiti.label` | Work eligibility |
| `chip.kaam_sthiti.suppressed` | Work temporarily paused |
| `chip.kaam_sthiti.suppressedReason` | Paused because urgent work first |

### Reason Labels (13 keys)

| Key | Semantic Intent |
|---|---|
| `reason.CUSTOMER_OUTAGE_HIGH` | Customer's internet is down |
| `reason.OUTAGE_INCIDENT_ACTIVE` | Area-wide network problem |
| `reason.RESTORE_RETRY_CHAIN` | Previous fix failed, retry |
| `reason.INSTALL_CLAIM_EXPIRING` | Claim time running out |
| `reason.INSTALL_DUE_SOON` | Install coming up |
| `reason.INSTALL_OVERDUE` | Install is late |
| `reason.RENEWAL_DUE` | Recharge due today |
| `reason.RENEWAL_OVERDUE` | Recharge is late |
| `reason.NETBOX_PICKUP_OVERDUE` | Device pickup late |
| `reason.NETBOX_RETURN_OVERDUE` | Device return late |
| `reason.TASK_BLOCKED_STALE` | Task stuck, needs unblocking |
| `reason.OUTAGE_NEEDS_VERIFICATION` | Fix needs verification |
| `reason.TASK_PENDING` | Task waiting |

### CTA Labels (drilldown-only — no CTAs on cards)

| Key | Semantic Intent | Used in |
|---|---|---|
| `cta.schedule` | Set a time | Install drilldown |
| `cta.start_work` | Start now | Install/Restore drilldown |
| `cta.resolve` | Fix this | Restore drilldown |
| `cta.reassign` | Give to someone else | Install/Restore drilldown |
| `cta.change_executor` | Change assigned person | Install/Restore drilldown (delegation) |
| `cta.collect` | Collect recharge | Batch row |
| `cta.confirm_return` | Confirm device returned | Batch row |

### Timer / Banner / Batch / Incident / Empty / Accessibility

| Key | Semantic Intent |
|---|---|
| `timer.late` | Time past due |
| `timer.remaining` | Time left to act |
| `banner.capabilityReset` | Service quality under review |
| `banner.offline` | Offline, showing last data |
| `banner.moreCount` | {n} more notifications |
| `batch.recharge.title` | {n} recharges due today |
| `batch.netbox.pickup.title` | {n} device pickups pending |
| `batch.netbox.return.title` | {n} device returns pending |
| `batch.earliest` | Earliest deadline |
| `batch.expand` | View list |
| `batch.collapse` | Close list |
| `batch.moreRows` | {n} more remaining |
| `incident.networkIssue` | Network problem in area |
| `incident.affected` | {n} connections affected |
| `incident.status.open` | Issue active |
| `incident.status.monitoring` | Being monitored |
| `incident.viewStatus` | View current status |
| `empty.noTasks.title` | No tasks right now |
| `empty.noTasks.subtitle` | Tasks appear when assigned |
| `empty.firstTime.title` | Welcome |
| `empty.firstTime.subtitle` | Tasks will appear here |
| `empty.error.title` | Could not update |
| `empty.error.subtitle` | Showing last data |
| `empty.error.retry` | Try again |
| `a11y.menuOpen` | Open menu |
| `a11y.notifications` | Notifications, {n} new |
| `a11y.chipTapHint` | Tap for details |
| `a11y.proofNeeded` | Proof required for this task |

---

## §7 — Schema Contract (Home-specific)

| Field | Type | v1.1 | Notes |
|---|---|---|---|
| `view_mode` | `normal \| focus` | Always `normal` | V3 (TB-01) |
| `focus_task_id` | string, nullable | Always null | V3 |
| `timer_state` | `normal \| urgent \| overdue` | 3 visual treatments | Drives accent border + Line 2 styling |
| `reason_display_template` | string | Merged context+timer line | Server-composed Line 2 |
| `update_count` | int | Badge circle (§2.12) on Line 2 right | Resets when CSP opens drilldown |
| `last_update_time` | string | Timestamp on Line 1 right | Shown only when `update_count > 0` |
| `executor_name` | string, nullable | Line 2 delegation context | `null` when self or unassigned |
| `is_acknowledged` | boolean | Client-sent on drilldown open | Tells server CSP has seen current state |
| `banner[].severity` | `info \| warning \| critical` | Visual treatment | — |
| `banner[].dismissible` | boolean | Show/hide dismiss | — |

**Removed from v1.0:** `auto_dismiss`, `dismiss_after_seconds`, `execution_mode` — per Component Registry §2.4 v1.1 (no CTA on card, no auto-dismiss, no passive/active distinction).

---

## §8 — Decision Log

37 decisions from v2.3 + 18 additions from Addendum v2.3.1 + 10 amendments from April 9, 2026. Full log preserved in original files + `_old_pre_amendment_v1/`.

| # | Decision | Source |
|---|---|---|
| 1 | Reason + Timer merged into single line | Consultant 2 |
| 4 | 2×2 equal grid (replaces 2-Large + 2-Stacked) | Consultant → Founder approved |
| 8 | 5 functional colors only | Consultant 2 + Reviewer |
| 12 | First-card-visible hard constraint | Consultant 2 |
| 22 | Proof stays in drilldown, not card | Design review → Founder approved |
| 34 | Secondary CTA only if primary incomplete without it → became zero-secondary invariant | Consultant → cross-module |
| 38 | Card = 2 lines, no CTA — every action needs drilldown context | Founder, April 9 2026 |
| 39 | Remove "देखें ›" — tappable affordance is visual, not textual | Founder, April 9 2026 |
| 40 | Update badge `(N)` — server-sent, resets on drilldown open | Founder, April 9 2026 |
| 41 | No passive/active card distinction — all cards behave identically | Founder, April 9 2026 |
| 42 | No auto-dismiss — terminal cards stay until CSP acknowledges | Founder, April 9 2026 |
| 43 | CSP accountability: executor works, system monitors, CSP intervenes on failure | Founder, April 9 2026 |
| 44 | Delegation states: DELEGATED_NOT_STARTED, DELEGATED_IN_PROGRESS, DELEGATED_OVERDUE | Founder, April 9 2026 |
| 45 | Change executor available always in drilldown, not gated by time | Founder, April 9 2026 |
| 46 | CSP does not close tasks — OTP (install) or proof (restore) closes | Founder, April 9 2026 |
| 47 | Unified end transition — Install and Restore share VERIFICATION_PENDING → RESOLVED | Founder, April 9 2026 |
| 48 | Badge is brand-colored circle on Line 2 right (WhatsApp muscle memory) | Founder, April 10 2026 |
| 49 | Timestamp on Line 1 right — when last state change happened | Founder, April 10 2026 |
| 50 | Timeline highlight: bg.brandTint for new items, conditional position (top when updates, bottom when caught up) | Founder + Consultant, April 10 2026 |
| 51 | Timeline capped at 5 items visible, "और देखें" link for overflow | Founder, April 10 2026 |
| 52 | Badge resets to 0 when CSP opens drilldown — continuity: ●N on card = N highlighted rows inside | Founder, April 10 2026 |
| 53 | Timeline always present in drilldown (collapsed at bottom when no updates) | Founder, April 10 2026 |
| 54 | CSP stays inside drilldown after action — no auto-back. Sheet closes → drilldown re-renders. | Founder, April 10 2026 |
| 55 | update_count is server-managed only. App sends is_acknowledged, never manipulates count locally. | Founder, April 10 2026 |
| 56 | If CSP is inside when state changes, server knows (ack sent) → no badge increment for that change. | Founder, April 10 2026 |

---

*CSP App — Home Screen Visual Spec v3.1*
*Screen-specific content only. References Component Registry v1.1 + UX Rules v1.0.*
*Amended: April 9-10, 2026.*
