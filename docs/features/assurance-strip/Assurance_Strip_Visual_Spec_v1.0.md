# CSP APP — Assurance Strip Visual Spec v1.0

**Date:** March 31, 2026
**Surface:** Assurance Strip (4 chips + drilldowns on Home screen)
**Depends on:**
- Component Registry v1.0 — tokens, card spec, type icons, "देखें ›"
**Briefs:** Assurance Strip Handoff (FINAL) + M-SD-01 through M-SD-04 (LOCKED)
**Status:** Draft — pending freeze

---

## 0. Objective

```
CSP glances at 4 chips to answer "how am I doing?" in 2 seconds.
Then works through the task feed below.
Strip is a glance surface. Feed is the work surface.
Zero actions anywhere. Read-only.
```

---

## 1. Strip Layout

### Position

Sticky row above the task feed on Home. Below app header. Always visible — does not scroll off screen with the feed.

### Scroll behavior

**No scroll. 2×2 equal grid.** All 4 chips visible without any interaction.

```
┌──────────────┐ ┌──────────────┐
│[🔗] कनेक्शन  │ │[₹] कमाई      │
│ 45 active    │ │ ₹9,000      │
│ (51 total)   │ │              │
└──────────────┘ └──────────────┘
┌──────────────┐ ┌──────────────┐
│[🛡] क्वालिटी  │ │[📍] काम की    │
│     ✓        │ │    स्थिति     │
│              │ │     ✓        │
└──────────────┘ └──────────────┘
```

### Chip sizing

| Property | Value |
|---|---|
| Grid | 2 columns × 2 rows |
| Chip width | ~170dp (fills half screen minus gaps) |
| Chip height | ~72dp (equal for all 4) |
| Inter-chip gap | 8dp horizontal, 8dp vertical |
| Grid padding (left/right) | 12dp |
| Grid padding (top/bottom) | 8dp |
| Background | `bg.surface` — same as Home |
| Border | 1dp `stroke.primary` per chip |
| Radius | `radius.card` (12dp) |

**All chips identical size. All visible at once. No scroll. No hierarchy.**

---

## 2. Chip Component (Shared Template)

```
┌──────────────────────┐
│  [Icon] Label         │
│  Primary value        │
│  (Secondary)          │
└──────────────────────┘
```

| Element | Spec |
|---|---|
| Icon | 16dp, filled, `text.secondary`. Left of label. |
| Label | `type.chipLabel` (12sp/600), `text.secondary` |
| Primary value | `type.chipValue` (20sp/700) |
| Secondary value | `type.chipSecondary` (12sp/400), `text.secondary`. Optional — only Connections uses it. |
| Padding | 10dp internal |
| Tap | Opens drilldown (bottom sheet, ~85% screen height) |

**Connections gets a secondary line ("51 total"). Others show primary value only.**

---

## 3. Per-Chip Specifications

### 3.1 Connections (M-SD-01)

```
┌──────────────────────┐
│  [🔗] कनेक्शन        │
│     45 active        │
│     (51 total)       │
└──────────────────────┘
```

| Property | Value |
|---|---|
| Icon | `link` (filled), 16dp, `text.secondary` |
| Label | `[COPY:chip.connections]` — "कनेक्शन" |
| Primary value | Active connection count + "active". `type.chipValue`, `text.primary`. |
| Secondary value | Total count + "total". `type.chipSecondary`, `text.secondary`. |
| Value source | Server: `active_count`, `total_count` from CL OS via D&A |
| Styling | Neutral — no color coding. Counts are factual. |

**Secondary "(51 total)" shows the gap.** CSP sees 45 active out of 51 — 6 need attention. Pure fact, not projection.

### 3.2 Earnings (M-SD-02)

```
┌────────────────┐
│  [₹] कमाई      │
│   ₹9,000       │
└────────────────┘
```

| Property | Value |
|---|---|
| Icon | `currency_rupee` (filled), 16dp, `text.secondary` |
| Label | `[COPY:chip.earnings]` — "कमाई" |
| Primary value | Earned amount (base only — guaranteed). `type.chipValue`, `text.primary`. |
| Value source | Server: `base_total` from Compensation OS |
| Styling | Neutral. Earned = certain money. No color. |

**Certainty rule:** Chip shows earned (final) amount only. Never projected, estimated, or bonus-inclusive total.

### 3.3 Quality (M-SD-03)

```
┌────────────────┐
│  [🛡] क्वालिटी   │
│      ✓         │
└────────────────┘
```

| Property | Value |
|---|---|
| Icon | `verified` (filled), 16dp, `text.secondary` |
| Label | `[COPY:chip.quality]` — "क्वालिटी" |
| Primary value | **State icon only. No text.** |
| Value source | Server: `composite_sla_state` from Quality OS |

**State icon rendering:**

| State | Icon | Size | Color |
|---|---|---|---|
| COMPLIANT | ✓ checkmark | 24dp | `state.positive` (#2E7D32) |
| AT_RISK | ⚠ triangle | 24dp | `state.warning` (#BF360C) |
| NON_COMPLIANT | ✗ cross | 24dp | `state.negative` (#C62828) |
| RECOVERY | ↑ arrow up | 24dp | `state.info` (#0D47A1) |

**Icon shape carries meaning without color** (checkmark vs triangle vs cross vs arrow). Color reinforces. Accessible for colorblind users. Works in sunlight on budget screens.

### 3.4 काम की स्थिति (M-SD-04 — Exposure)

```
┌────────────────┐
│  [📍] काम की स्थिति   │
│      ✓         │
└────────────────┘
```

| Property | Value |
|---|---|
| Icon | `location_on` (filled), 16dp, `text.secondary` |
| Label | `[COPY:chip.kaam_sthiti]` — "काम की स्थिति" |
| Primary value | **State icon only. No text.** |
| Value source | Server: derived from worst-case zone `load_ratio` + `eligibility_status` |

**State icon rendering:**

| Condition | Icon | Color | CSP reads |
|---|---|---|---|
| All zones < 70% load + AUTHORIZED | ✓ | `state.positive` | New work can come |
| Any zone 70-90% | ⚠ | `state.warning` | Filling up |
| Any zone > 90% or at cap | ✗ | `state.negative` | New work stopped |
| Any zone SUSPENDED | ⚠ | `state.warning` | Restricted |
| Any zone REVOKED | ✗ | `state.negative` | Stopped |

**Worst-case rule:** Chip shows the worst state across all zones. For 95% of CSPs (1 zone), this is just that zone's state. For multi-zone CSPs, it surfaces the most urgent signal. Drilldown shows per-zone detail.

---

## 4. Drilldown Pattern (Shared)

All 4 drilldowns use the same container and the same visual hierarchy.

### Container

| Property | Value |
|---|---|
| Type | Bottom sheet overlay |
| Height | ~85% screen height |
| Background | `bg.surface` |
| Top radius | 24dp (same as ACTION_SHEET) |
| Drag handle | 36dp × 4dp, `stroke.secondary`, centered, 12dp from top |
| Dismiss | Swipe down, tap overlay, back gesture |
| Overlay | 40% black on content behind |
| Header | Chip icon (20dp) + label (`type.batchCount`) + state word (for Quality / काम की स्थिति) |
| Content | Scrollable. Block-based sections (see below). |
| CTAs | **ZERO. Read-only everywhere.** |

### Visual hierarchy (from Component Registry §2)

| Level | Token | Color | Role |
|---|---|---|---|
| H1 | `type.batchCount` (16sp/700) | `text.primary` | Section header |
| State | `type.cardIdentity` (14sp/600) | `state.*` (colored) | ✓/⚠/✗ inline with H1 |
| V1 | `type.body` (14sp/400) | `text.primary` | Primary value |
| V2 | `type.bodySmall` (12sp/400) | `text.secondary` | Context/threshold |
| V3 | `type.bodySmall` (12sp/400) | `state.*` or `text.hint` | Gap/hint |

### Block pattern (not rows)

Each section is a visual block with internal hierarchy. 16dp gap between blocks. No borders — spacing creates separation.

### Progressive disclosure

- **Only ONE block expanded by default** — the worst degraded section.
- Priority: NON_COMPLIANT > AT_RISK > RECOVERY > COMPLIANT.
- Tie-break: first in fixed section order.
- If all sections are healthy: expand first section only.
- **Layer 1 = answer. Layer 2 = explanation.** No metrics, thresholds, or gaps on Layer 1.
- CSP taps any collapsed block to expand. Taps again to collapse.

| Layer | Shows | Does NOT show |
|---|---|---|
| Layer 1 (on open) | H1 + State for all sections. One worst section expanded. | Metrics, thresholds, gaps, breakdowns |
| Layer 2 (tap to expand) | V1 + V2 + V3 detail | — |

**Drilldowns are not separate screens.** They extend the chip. Same visual language as Home.

---

## 5. Connections Drilldown (M-SD-01)

### Header

```
[🔗] कनेक्शन — 45 active · 51 total
```

Total appears in drilldown header (not on chip). Both numbers visible immediately.

### Layer 1 (visible on open) — group blocks with counts

**ONE group expanded** (highest urgency with actionable items). Others show H1 + count + ▸.

```
┌─────────────────────────────────────────┐
│  Active                        45    ▾  │  ← EXPANDED (primary group)
│  ⚡ 3 recharge pending                  │  ← actionable hint
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Paused                         3    ▸  │  ← collapsed + ⚡ hint visible
│  ⚡ 1 recharge pending                  │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Deactivating                   1    ▸  │  ← collapsed
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Install pending                2    ▸  │  ← collapsed
└─────────────────────────────────────────┘
```

**Progressive disclosure:**
- ONE group expanded by default (Active — primary portfolio). Others collapsed.
- ⚡ hints visible on collapsed blocks if actionable items exist (answer without expanding).
- Groups with 0 count: Paused/Deactivation/Install hidden. Active always shows (even if 0).
- Tap ▸ → individual connection rows. Tap ▾ → collapse.

### Layer 2 (tap group → individual rows)

### Per-connection row

```
#CN-4021 · सेक्टर 15 · [status detail]  [→]
```

| Field | Spec |
|---|---|
| Connection ID + Locality | `type.body`, `text.primary` |
| Status detail | Varies by group (see below) |
| Chevron → | Only if active task exists. Taps to Home task card. |

**Status detail per group:**

| Group | Detail | Styling |
|---|---|---|
| Active (safe) | "✅ X दिन बाकी" | `text.primary` |
| Active (expiring ≤5 days) | "⚠ X दिन बाकी" | `state.warning` |
| Active (expires today) | "⚠ आज expire होगा" | `state.warning` |
| Active (recharge pending) | "⚡ Recharge pending" | `state.info` |
| Paused (recharge pending) | "⚡ Recharge instruction pending" | `state.info` |
| Paused (awaiting customer) | "Expired — awaiting customer" | `text.secondary` |
| Pending Deactivation | "Deactivation in progress" | `text.secondary` |
| Pending Install | "Install pending" | `text.secondary` |

### Performance

- Lazy load: 20 rows per group. "Load more" on scroll.
- Collapsible group headers (▾/▸).
- Row sort stable between refreshes (by `state_changed_at` within sub-groups).
- Pull-to-refresh triggers re-fetch.

### Cross-links

| Condition | Tappable? | Destination |
|---|---|---|
| Active task exists (restore/install/recharge) | ✓ chevron shown | Home → task card |
| No active task | No chevron | Not tappable |

### Active task indicator

| Task type | Indicator |
|---|---|
| Restore | Red dot + "Restore in progress" |
| Install | Grey dot + "Install in progress" |
| Recharge | ⚡ integrated into status detail |

### Empty states

| Group | If 0 |
|---|---|
| Active | "0 active connections" (important signal — shown) |
| Paused / Pending Deactivation / Pending Install | Section hidden |
| All groups = 0 | `[COPY:empty.no_connections]` |

---

## 6. Earnings Drilldown (M-SD-02)

### Header

```
[₹] कमाई
```

### Comp state banner (if not FULL)

| State | Banner | Styling |
|---|---|---|
| COMP_STATE_FULL | No banner | — |
| BONUS_SUSPENDED | "Bonus paused — base continues" | `state.warning` bg tint |
| FINANCIAL_HOLD | "Hold on balance — base continues" | `state.warning` bg tint |
| PAYOUT_FROZEN | "Payout frozen — earnings recorded" | `state.negative` bg tint |

### Layer 1 (visible on open) — three bucket blocks

**ONE block expanded** (Earned — guaranteed money, always primary). Others show H1 + amount/state + ▸.

```
┌─────────────────────────────────────────┐
│  कमाई (पक्की)                ₹9,000  ▾  │  ← EXPANDED (primary bucket)
│  30 recharges × ₹300                    │  ← V1
│  Last recharge: 2 hours ago             │  ← V2
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Bonus (month-end)     Good · ✓      ▸  │  ← collapsed
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  कटौती                       -₹200   ▸  │  ← collapsed (only if > 0)
└─────────────────────────────────────────┘
```

**Layer 1 = H1 + answer for all blocks.** CSP sees: ₹9,000 earned (expanded with breakdown), Bonus Good ✓ (collapsed), ₹200 deducted (collapsed). Tap ▸ for detail.

**Bonus block expanded:**

```
  Tier: Good
  Rate: ₹[X] per recharge
  Eligibility: ✓ Quality Compliant · ✓ SS Compliant
  Band: Good ≥95% · VG ≥98% · EXC ≥99%
  Last evaluated: Mar 15. Next: Apr 15.
```

When NOT_ELIGIBLE:
```
  Tier: Not Eligible
  Eligibility: ✗ Quality At Risk (need Compliant)
               ✗ SS At Risk (need Compliant)
```

Cross-link: Tier → Quality chip (M3).

**Adjustments expanded:** Device IDs, days, rates.

### Till Date (collapsed — tap to open)

```
┌─────────────────────────────────────────┐
│  ▸ अब तक कुल                           │  ← H1 (collapsed, text.secondary)
└─────────────────────────────────────────┘
```

Expands to: cumulative base + bonus + fee + net. Months active. Historical data — secondary to current cycle.

### Certainty rules (non-negotiable)

- **No projected bonus amount.** Tier + rate + gate. CSP can mentally estimate. System doesn't commit.
- **No combined total** (base + bonus). Mixing guaranteed with conditional = false certainty.
- **"Evaluated at month end"** shown explicitly.

---

## 7. Quality Drilldown (M-SD-03)

### Header

```
[🛡] क्वालिटी — [state word]
```

| Chip state | Header shows |
|---|---|
| ✓ | क्वालिटी — अच्छी |
| ⚠ | क्वालिटी — ध्यान दें |
| ✗ | क्वालिटी — कमज़ोर |
| ↑ | क्वालिटी — सुधर रही |

State word contextualizes the chip icon. Server-sent.

### Summary bar (sticky top)

```
Bonus: [tier] · Eligibility: [gate status]
Last evaluated: [date] · Next: [date]
```

V1 styling for tier/gate. V2 styling for dates. Cross-link: tier → Earnings chip.

### Domain blocks (progressive disclosure)

**Fixed order: II → SS → SR → CE. Always.** Never reordered. Position = spatial memory.

**Degraded domains: expanded. Healthy domains: collapsed.**

**Only ONE degraded block expanded** (worst one). Others show H1 + State + ▸ only.

```
┌─────────────────────────────────────────┐
│  Installation Integrity        ✓     ▸  │  ← collapsed + chevron
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Service Stability       ⚠ At Risk  ▾  │  ← EXPANDED (worst)
│  Uptime: 93%                            │  ← V1
│  Threshold: ≥95%                        │  ← V2
│  2% below                               │  ← V3
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Service Resolution            ✓     ▸  │  ← collapsed
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Complaint Experience          ✓     ▸  │  ← collapsed
└─────────────────────────────────────────┘
```

**▸ = tappable (collapsed). ▾ = expanded (tap to close).** Per Component Registry §2 tap affordance.
**Layer 2 (expanded block) = V1 + V2 + V3.** Metrics + threshold + gap. Explanation.

If 2 domains degraded: expand WORST only (NON_COMPLIANT > AT_RISK). Same level tie-break: first in fixed order. CSP taps the other to investigate.

### Per-domain block (expanded)

| Level | Content | Token |
|---|---|---|
| H1 | Domain name | `type.batchCount` (16sp/700) |
| State | ✓/⚠/✗ + label | `type.cardIdentity` (14sp/600), `state.*` color |
| V1 | Metric value(s) | `type.body` (14sp/400), `text.primary` |
| V2 | Threshold | `type.bodySmall` (12sp/400), `text.secondary` |
| V3 | Gap (AT_RISK/NON_COMPLIANT only) | `type.bodySmall` (12sp/400), `state.warning`/`state.negative` |

### INSUFFICIENT_DATA (special block)

```
┌─────────────────────────────────────────┐
│  Service Stability          — रुका      │  ← H1 + muted state
│  Data कम — evaluate नहीं हुआ            │  ← V2 (text.hint)
│  Bonus/SLA पर कोई असर नहीं              │  ← V2 (text.hint)
└─────────────────────────────────────────┘
```

Always expanded (CSP needs to understand why domain is blank). `text.hint` throughout. Not hidden. Not alarming.

### Recovery Progress (conditional)

Shown only if composite = RECOVERY. Below domains.

```
┌─────────────────────────────────────────┐
│  Recovery                     ↑         │  ← H1 + State (state.info)
│  2 of 3 compliant windows completed     │  ← V1
│  Recovery resets if any domain degrades  │  ← V2 (text.secondary)
└─────────────────────────────────────────┘
```

### Visibility Window P15 (conditional — MOST IMPORTANT)

Shown only if P15 active. Above domains (first thing CSP sees after header).

```
┌─ [state.warning bg tint] ───────────────┐
│  ⏳ Self-Correction Window              │  ← H1
│  State changed: AT_RISK (was COMPLIANT)  │  ← V1
│  Consequences activate in: 18 hours      │  ← V1 (state.warning)
│  "अभी सुधारें"                           │  ← V3
└─────────────────────────────────────────┘
```

**P15 block gets background tint** (`bg.urgent` or equivalent) to distinguish it from domain blocks. This is the self-correction signal — it must be the most visible element when active.

- Countdown server-computed
- No specific consequences named (not this surface's domain)
- **This is the most important feature of this surface**

### Cross-links

| Item | Destination |
|---|---|
| Bonus tier | → Earnings chip (M2) |
| Service Resolution domain (if active restores) | → Home task feed |

---

## 8. काम की स्थिति Drilldown (M-SD-04 — Exposure)

### Header

```
[📍] काम की स्थिति — [state word]
```

| Chip state | Header shows |
|---|---|
| ✓ | काम की स्थिति — अच्छा |
| ⚠ | काम की स्थिति — सीमित |
| ✗ | काम की स्थिति — रुका |

State word contextualizes the chip icon on first view of drilldown. Server-sent.

### Layer 1 (visible on open) — zone block

For 95% of CSPs (1 zone), a single block. Bar is the visual anchor. No numbers on Layer 1.

```
┌─────────────────────────────────────────┐
│  Dwarka South              ✓ Eligible ▾ │  ← EXPANDED (single zone — always)
│  [████████░░] 86% — Filling up          │  ← Bar + state label
└─────────────────────────────────────────┘
```

CSP sees bar + state label → "filling up" in 2 seconds. Tap ▾ to collapse, ▸ to expand detail.

### Layer 2 (tap zone block → expanded detail)

```
  Active: 43 · Pending: 3 · Cap: 50
  ↑ Cap increased by +5
  Cap floor: 30
  Calibrated: Mar 20
  ZC-A (routing classification, not rating)
  Pending installs count toward capacity.
```

Numbers + cap change + context. Explanation for those who want it.

### "How cap works" (always collapsed)

```
┌─────────────────────────────────────────┐
│  ▸ Cap कैसे बढ़ता है?                    │  ← H1 (collapsed, text.secondary)
└─────────────────────────────────────────┘
```

Expands to factual principle paragraph. No internal parameters.

### Per-zone card structure (token mapping)

| Level | Content | Token |
|---|---|---|
| H1 | Zone name + classification | `type.batchCount` (16sp/700) |
| State | Eligibility (✓/⚠/✗) | `type.cardIdentity` (14sp/600), `state.*` |
| Bar | Utilization | 8dp, colored by load ratio |
| V1 | Active · Pending · Cap | `type.body` (14sp/400) |
| V2 | Cap floor, calibration | `type.bodySmall` (12sp/400), `text.secondary` |
| V3 | Cap change (↑/↓) | `type.bodySmall` (12sp/400), `state.*` |

**Utilization bar:**

| Property | Value |
|---|---|
| Height | 8dp |
| Background | `stroke.primary` |
| Fill | `state.positive` (< 70%) / `state.warning` (70-90%) / `state.negative` (> 90%) |
| Width | Proportional to load_ratio |
| Radius | 4dp |

### Capacity status labels

| Load ratio | Label | Color |
|---|---|---|
| < 70% | "Room available" | `text.primary` |
| 70-90% | "Filling up" | `state.warning` |
| > 90% | "Near full" | `state.negative` |
| = 100% | "At cap" | `state.negative` |

### Eligibility labels

| Status | Display | Color |
|---|---|---|
| AUTHORIZED | "✓ Eligible" | `state.positive` |
| SUSPENDED | "⚠ Suspended" | `state.warning` |
| REVOKED | "✗ Revoked" | `state.negative` |

### Cap change (if last calibration changed)

| Direction | Display | Color |
|---|---|---|
| EXPANDED | "↑ Cap increased by +X" | `state.positive` |
| CONTRACTED | "↓ Cap reduced by -X" | `state.warning` |
| UNCHANGED | Not shown | — |

### "How cap works" (collapsed by default)

```
"Cap grows with sustained quality under load.
 Cap contracts if quality degrades.
 Cap never goes below your zone floor.
 Quality is the gate — not request."
```

Cross-link: "Quality" → Quality chip (M3).

### Edge states

| Condition | Behavior |
|---|---|
| 1 zone (95% of CSPs) | Single zone card. Clean. |
| SUSPENDED | "⚠ Suspended" + existing connections shown |
| REVOKED | "✗ Revoked" + connections transitioning |
| Cap at floor | "Cap at floor ([P65])" — muted, factual |
| Cap contracted | "↓ -X" visible for one calibration cycle |
| New CSP | "Initial cap: [P65]" |

---

## 9. Behavioral Invariants (15)

| # | Invariant |
|---|---|
| 1 | **Zero CTAs.** No chip or drilldown changes system state. |
| 2 | **All chips identical size.** No visual hierarchy between chips. |
| 3 | **2×2 equal grid.** All 4 chips visible without interaction. No scroll. |
| 4 | **Strip is sticky.** Above task feed. Never scrolls off. |
| 5 | **Connections = number + secondary total.** Only chip with two values. |
| 6 | **Quality + काम की स्थिति = state icons.** Shaped (✓/⚠/✗/↑). Not text. |
| 7 | **Connections + Earnings = numbers.** Neutral. No color coding. |
| 8 | **Server-composed labels everywhere.** Frontend never maps state codes. |
| 9 | **Per-section freshness.** Different data = different update frequency. |
| 10 | **Certainty rule (Earnings).** No projected/estimated amounts. Earned = final only. |
| 11 | **Domain order fixed (Quality).** II → SS → SR → CE. Never reordered. |
| 12 | **Cross-links = informational.** Never create action surfaces inside drilldowns. |
| 13 | **Cross-link deterministic.** Chevron shown only if navigation leads to exactly one card. |
| 14 | **No dashboard.** No charts, trends, graphs, comparisons, rankings. |
| 15 | **Drilldowns = bottom sheet.** ~85% height. Swipe down to dismiss. |
| 16 | **काम की स्थिति worst-case rule.** Chip shows worst zone state for multi-zone CSPs. |

---

## 10. Component Map

| Need | Source | New? |
|---|---|---|
| Home header, tokens, spacing | Component Registry §1 | No |
| **AssuranceStrip** | — | **Yes** — sticky 2×2 grid row above task feed |
| **ChipComponent** | — | **Yes** — shared template (icon + label + value) |
| **StateIcon** | — | **Yes** — ✓/⚠/✗/↑ shaped icons with color |
| **ChipDrilldownSheet** | — | **Yes** — bottom sheet ~85% height, read-only |
| **GroupedConnectionList** | — | **Yes** — collapsible groups, lazy load, cross-links |
| **UtilizationBar** | — | **Yes** — progress bar with color thresholds |
| **DomainCard (Quality)** | — | **Yes** — metric + threshold + gap per domain |
| **BonusSection (Earnings)** | — | **Yes** — tier + rate + gate, no amount |
| Toast | Component Registry §2.6 | No (reuse) |

8 new components.

---

## 11. What NOT to Build

- No CTAs in any chip or drilldown
- No charts, trends, graphs, or historical comparisons
- No projected/estimated numbers (especially bonus)
- No customer identity in Connections
- No other CSPs' data anywhere
- No Enforcement reasoning in Quality
- No internal parameters (P60, P61, SBP)
- No "improve" or "fix" advisory language
- No mixed earned + conditional totals
- No color-coded connection counts
- No reordering Quality domains by severity
- No hiding INSUFFICIENT_DATA domains
- No animations beyond fade
- No mixed-height chips
- No horizontal scroll — all 4 must be visible at once

---

## 12. Validation Checklist

| # | Check |
|---|---|
| 1 | All 4 chips identical size |
| 2 | 2×2 grid — all 4 visible without interaction |
| 3 | Strip sticky above task feed |
| 4 | Connections chip = number + "(51 total)" secondary |
| 5 | Earnings chip = ₹ amount only (earned, not projected) |
| 6 | Quality chip = state icon only (no text on chip) |
| 7 | काम की स्थिति chip = state icon only (✓/⚠/✗) |
| 8 | Tap chip → bottom sheet drilldown |
| 9 | Zero CTAs in all drilldowns |
| 10 | Connections: grouped list, lazy load, cross-links with chevron |
| 11 | Earnings: 3 buckets, no bonus amount, per-section freshness |
| 12 | Quality: 4 domains fixed order, gap indicators, P15 window |
| 13 | काम की स्थिति: utilization bar, cap details, "how cap works" |
| 14 | INSUFFICIENT_DATA shown (muted), not hidden |
| 15 | P15 visibility window obvious when active |
| 16 | Multi-zone: worst-case state on chip, per-zone in drilldown |
| 17 | Cross-link chevron only if deterministic (exactly one destination) |

---

*Assurance Strip Visual Spec v1.0 | March 31, 2026*
*4 chips (2×2 grid). 4 drilldowns. 0 CTAs. 8 new components. 16 invariants.*
*Depends on: Component Registry v1.0.*
