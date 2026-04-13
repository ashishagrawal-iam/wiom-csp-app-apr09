# CSP APP — Assurance Strip Visual Spec
## Amendment v1.1 — Earnings Drilldown (M-SD-02) Only
### Status: LOCKED

**Date:** April 2026
**Parent spec:** Assurance Strip Visual Spec v1.0 (LOCKED, March 31, 2026)
**Depends on:**
- Quality OS Eligibility & Bonus Thesis v1.2 (LOCKED)
- Compensation OS v2.3 (LOCKED)
**Scope:** This amendment replaces §6 (Earnings Drilldown) of the parent spec entirely. Also introduces a new chip signal for the Earnings chip (§3.2 partial update). All other sections unchanged.

---

## Why this amendment exists

The parent spec had five structural problems:

1. **Wrong income model.** Chip and drilldown showed base earnings only. Real net = base + pickup fee − carry fee + confirmed bonus. CSP's mental math didn't match the app.
2. **Bonus conflated with guaranteed earnings.** Bonus was shown inside the "पक्की कमाई" block — mixing conditional with guaranteed breaks the certainty principle.
3. **Bonus mechanics opaque.** "Band: Good ≥95% · VG ≥98%" leaks internal metric percentages. CSP doesn't know what 95% refers to. Thesis defines two separate bonus metrics (peak-hour speed + latency) — these are not the same as eligibility metrics.
4. **No proactive bonus risk signal.** CSP had no way to know their bonus tier was at risk before the window closed.
5. **Language throughout is English.** Comp state banners, labels, cross-links all in English. Inconsistent with Quality and Exposure drilldown standards.

---

## §3.2 Earnings Chip — partial update (replaces chip value spec only)

### Standard state (no bonus risk)

```
┌────────────────┐
│  [₹] कमाई      │
│   ₹9,750       │
└────────────────┘
```

Primary value = **confirmed net** = base earnings + confirmed bonus + pickup − carry fee.

This is the same number shown as "पक्की कमाई" in the drilldown cycle summary. Chip and drilldown must show the same truth — if they differ, the CSP's first question is "कौन सा सही है?" which breaks trust immediately.

**Why net and not base:** The chip is the single truth signal for the CSP's financial reality. Base alone excludes confirmed bonus, confirmed pickup, and confirmed carry deductions — all of which are real and already settled. Showing only base creates a number the drilldown doesn't match.

**On carry fee volatility:** Carry fee accrues daily and makes the net number change day to day. This is acceptable — the transparent breakdown in the drilldown cycle summary explains exactly why the number changed. A number that changes with a visible explanation is more trustworthy than a number that doesn't match the drilldown at all.

**Data source:** Server-sent `confirmed_net` field from Compensation OS. Never computed client-side.

### Bonus at risk state (new)

```
┌────────────────┐
│  [₹] कमाई      │
│   ₹9,750  ⚠   │
└────────────────┘
```

| Element | Spec |
|---|---|
| Warning indicator | `warning_amber` icon 12dp, `state.warning`, trailing the amount |
| Trigger | Server-sent `bonus_at_risk = true` flag |
| Meaning | Network Quality metrics sustained below Good threshold + current bonus window still open |
| Frontend rule | Render if present in payload. Never compute client-side. |

**Q-CHIP-EARNINGS-01:** The ⚠ indicator is secondary to the ₹ amount. It does not replace the amount. It signals something needs attention without competing with the primary number.

---

## §6. Earnings Drilldown (M-SD-02) — full replacement

### §6.1 Content hierarchy (mandatory order)

```
1. HEADER
2. BONUS AT-RISK BANNER       [conditional]
3. COMP STATE BANNER          [conditional — if not COMP_STATE_FULL]
4. CYCLE SUMMARY              [always]
5. BASE EARNINGS BLOCK        [always — expanded by default]
6. BONUS BLOCK                [always]
7. PICKUP FEE BLOCK           [conditional — if > 0]
8. CARRY FEE BLOCK            [conditional — if > 0]
9. अब तक की कमाई             [always — collapsed]
```

---

### §6.2 Header

```
[₹] कमाई
```

Unchanged from parent spec.

---

### §6.3 Bonus At-Risk Banner (NEW — conditional)

Shown only when `bonus_at_risk = true` AND `current_window_open = true`.

Disappears when: metrics recover above Good threshold, OR current bonus window closes.

```
┌─ [bg.warning] ──────────────────────────────┐
│  ⚠ Speed [X] दिनों से कम है                │  ← factual pattern statement
│  अभी सुधारो तो bonus बन सकता है             │  ← consequence + action
└─────────────────────────────────────────────┘
```

| Element | Token | Color |
|---|---|---|
| Icon `warning_amber` 16dp | — | `state.warning` |
| Pattern line | `type.body` (14sp/400) | `text.primary` |
| Action line | `type.bodySmall` (12sp/400) | `state.warning` |
| Background | `bg.warning` (#FFF3E0) | — |
| Border | 1dp `state.warning` | — |

**Copy rules:**
- "Speed [X] दिनों से कम है" — X is server-sent `days_below_threshold` integer. Not computed client-side.
- If latency is the degrading metric: "Latency [X] दिनों से खराब है"
- If both degrading: "Speed और latency [X] दिनों से कम हैं"
- Banner must NOT say "bonus रुका है" — bonus is not yet blocked, it is at risk. Only fires when window is still open and outcome is still changeable.
- Banner does NOT appear when composite is AT_RISK — in that case bonus is already blocked and the Quality drilldown handles it. No double messaging.

**Surface contract field required:** `bonus_at_risk: Boolean`, `days_below_threshold: Integer`, `at_risk_metric: Enum (SPEED / LATENCY / BOTH)`, `current_window_open: Boolean`

---

### §6.4 Comp State Banners (updated — Hindi copy)

Shown only when comp state ≠ COMP_STATE_FULL. Replaces English banners from parent spec.

| State | Banner copy | Background |
|---|---|---|
| COMP_STATE_FULL | No banner | — |
| BONUS_SUSPENDED | "Bonus रुका है — base कमाई जारी है" | `bg.warning` |
| FINANCIAL_HOLD | "Balance hold पर है — base कमाई जारी है" | `bg.warning` |
| PAYOUT_FROZEN | "Payout रुका है — कमाई record हो रही है" | `bg.negative` |

**Token spec per banner:**

| Element | Token | Color |
|---|---|---|
| Icon | `info_outline` 16dp | `state.warning` / `state.negative` |
| Copy | `type.body` (14sp/400) | `text.primary` on bg tint |
| Background | Per table above | — |

---

### §6.5 Cycle Summary (NEW)

Always visible. Appears between banners and bucket blocks. Shows the full transparent breakdown so the CSP can verify the net without any hidden arithmetic.

**Three concept categories — always separated, never mixed:**

| Category | What it is | Examples |
|---|---|---|
| कमाई | System-credited performance earnings | Base recharge income + confirmed bonus |
| pickup से | Cash physically collected from customer | NetBox pickup fee |
| carry fee | System-charged cost for idle devices | Daily deduction per idle device |

```
┌─────────────────────────────────────────────┐
│  इस महीने · 1–30 अप्रैल                      │  ← cycle label, server-sent
│                                              │
│  कमाई           ₹9,000   (30 recharge)      │  ← base earnings
│                 +₹500    (bonus ✓)           │  ← confirmed bonus window 1
│  pickup से      +₹500                        │  ← cash collected
│  carry fee      −₹250                        │  ← system deduction
│  ─────────────────────────────────          │
│  पक्की कमाई      ₹9,750                      │  ← confirmed net
│                                              │
│  + Bonus (अगर मिला)   अभी तय नहीं  ⏳       │  ← pending window, no amount
└─────────────────────────────────────────────┘
```

**Three category rules:**

- **कमाई** = base earnings + confirmed bonus (closed windows only). Never includes open windows.
- **pickup से** = shown only when `pickup_fee_total > 0`. Omit line entirely if zero.
- **carry fee** = shown only when `carry_fee_total > 0`. Omit line entirely if zero.
- **पक्की कमाई** = sum of all three categories. Always the bottom line. Always the authoritative confirmed net.

**"+ Bonus (अगर मिला)" line:**
- Shows only when at least one bonus window is still open in current cycle
- Never shows a rupee amount — "अभी तय नहीं" always
- ⏳ icon indicates evaluation pending
- When all windows closed and confirmed: line disappears, bonus already in कमाई row above
- **Certainty rule:** This line is clearly conditional, never included in पक्की कमाई

**Why transparent breakdown matters:**
CSP can verify: 30 × ₹300 = ₹9,000 ✓, +₹500 pickup, −₹250 carry = ₹9,750. No hidden arithmetic. No "ये कैसे बना?" question.

| Element | Token | Color |
|---|---|---|
| Cycle label | `type.bodySmall` (12sp/400) | `text.secondary` |
| Category labels (कमाई / pickup से / carry fee) | `type.bodySmall` (12sp/400) | `text.secondary` |
| Line amounts (base, bonus, pickup) | `type.body` (14sp/400) | `text.primary` |
| Carry fee amount | `type.body` (14sp/400) | `state.negative` |
| Bonus confirmed ✓ label | `type.bodySmall` (12sp/400) | `state.positive` |
| Divider line | 0.5dp `stroke.primary` | — |
| "पक्की कमाई" label | `type.batchCount` (16sp/700) | `text.primary` |
| Confirmed net amount | `type.batchCount` (16sp/700) | `text.primary` |
| Bonus pending line | `type.body` (14sp/400) | `text.hint` |
| ⏳ icon | 14dp | `text.hint` |

---

### §6.6 Base Earnings Block (updated)

Expanded by default. Always the primary bucket.

```
┌─────────────────────────────────────────────┐
│  कमाई (पक्की)               ₹9,000  ▾       │  ← EXPANDED
│  30 recharge × ₹300                         │  ← V1
│  आखिरी recharge 2 घंटे पहले · #91234        │  ← V2 with reference
└─────────────────────────────────────────────┘
```

| Element | Token | Color |
|---|---|---|
| Block header "कमाई (पक्की)" | `type.batchCount` (16sp/700) | `text.primary` |
| Amount | `type.batchCount` (16sp/700) | `state.positive` |
| "N recharge × ₹[rate]" | `type.body` (14sp/400) | `text.primary` |
| "आखिरी recharge" line | `type.bodySmall` (12sp/400) | `text.secondary` |
| Reference #XXXXX | `type.bodySmall` (12sp/400) | `text.hint` |

**Data sources:** `base_total` from Compensation OS. `recharge_count` and `rate_per_recharge` from Compensation OS. `last_recharge_relative_time` and `reference_short` from ledger.

---

### §6.7 Bonus Block (updated — replaces parent spec bonus block entirely)

#### Block header (collapsed state)

When at least one window is confirmed:
```
┌─────────────────────────────────────────────┐
│  Bonus                         ₹500  ▸      │  ← confirmed amount only
└─────────────────────────────────────────────┘
```

When no windows confirmed yet (early in cycle):
```
┌─────────────────────────────────────────────┐
│  Bonus                  अभी तय नहीं  ▸      │
└─────────────────────────────────────────────┘
```

When composite = AT_RISK or NON_COMPLIANT (not eligible):
```
┌─────────────────────────────────────────────┐
│  Bonus                        नहीं मिलेगा  ▸│
└─────────────────────────────────────────────┘
```

#### Block expanded state

```
┌─────────────────────────────────────────────┐
│  Bonus                                   ▾  │
│                                             │
│  ┌───────────────────────────────────────┐ │
│  │ 1–15 अप्रैल                           │ │  ← window 1
│  │ दोनों अच्छे · 15 × ₹33 = ₹500  ✓    │ │  ← confirmed post-facto
│  └───────────────────────────────────────┘ │
│                                             │
│  ┌───────────────────────────────────────┐ │
│  │ 16–30 अप्रैल          अभी तय नहीं ⏳  │ │  ← window 2 open
│  │ ⚠ speed ध्यान चाहती है               │ │  ← if at risk
│  │ अभी सुधारो तो bonus बन सकता है         │ │
│  └───────────────────────────────────────┘ │
│                                             │
│  ▸ Bonus कब कितना मिलता है?                 │  ← collapsed explainer
└─────────────────────────────────────────────┘
```

#### Window row spec

| Condition | Display |
|---|---|
| Window closed, bonus confirmed | Date range + tier in plain Hindi + formula "N × ₹[rate] = ₹[total]" + ✓ |
| Window open, metrics healthy | Date range + "अभी तय नहीं" + ⏳ |
| Window open, at risk | Date range + "अभी तय नहीं" + ⏳ + "⚠ [metric] ध्यान चाहती है — अभी सुधारो तो bonus बन सकता है" |
| Composite AT_RISK/NON_COMPLIANT | Date range + "नहीं मिलेगा" + "सभी काम ठीक करो — देखें →" |

**Tier labels in Hindi (not system names):**

| Tier | Hindi label | Condition |
|---|---|---|
| Base | एक अच्छा | At least 1 metric above Good |
| Good | दोनों अच्छे | Both above Good |
| Excellent | एक बेहतरीन | Both above Good + at least 1 above Excellent |

**Formula display (confirmed windows only):**
"[recharge_count] × ₹[rate_per_recharge] = ₹[total]"
- All three values are server-sent, post-facto confirmed
- Never shown for open windows — no amount possible before evaluation

#### "Bonus कब कितना मिलता है?" — collapsed explainer

Always present inside bonus block. Always collapsed by default.

```
  Customers को speed और latency जितनी अच्छी मिले,
  उतना ज़्यादा bonus:

  एक अच्छा     → ₹[Z]/recharge
  दोनों अच्छे  → ₹[Y]/recharge
  एक बेहतरीन  → ₹[X]/recharge

  Bonus के लिए ज़रूरी:
  · सभी काम ठीक हों  देखें →
  · customers को अच्छी speed और latency मिले
```

**Copy rules:**
- Rate values ₹[Z]/₹[Y]/₹[X] are server-sent from Compensation OS — not hardcoded
- "सभी काम ठीक हों देखें →" — navigation tap opens Quality drilldown. Text link only — no button.
- No percentages, no metric IDs, no system parameter names
- "Customers को अच्छी speed और latency मिले" — frames both metrics as customer benefit, not technical requirement

#### NOT_ELIGIBLE state (composite AT_RISK or NON_COMPLIANT)

```
┌─────────────────────────────────────────────┐
│  Bonus                        नहीं मिलेगा  ▾│
│                                             │
│  सभी काम ठीक नहीं हैं                       │
│  Quality ठीक करो → देखें                   │
│                                             │
│  ▸ Bonus कब कितना मिलता है?                 │
└─────────────────────────────────────────────┘
```

No window rows shown. No rate table. Just the eligibility block and the collapsed explainer.
Cross-link "देखें →" opens Quality drilldown directly.

#### COMPLIANT but below bonus floor (§6.4 thesis edge case)

```
┌─────────────────────────────────────────────┐
│  Bonus                  अभी नहीं मिल रहा  ▾ │
│                                             │
│  Bonus के लिए eligible हो                   │
│  Speed और latency और अच्छी करो              │
│  तो bonus मिलेगा                            │
│                                             │
│  ▸ Bonus कब कितना मिलता है?                 │
└─────────────────────────────────────────────┘
```

Distinct from NOT_ELIGIBLE — no cross-link to Quality drilldown (quality is fine). No warning color. Plain informational. CSP knows what to improve (network quality) without being alarmed.

---

### §6.8 "pickup से" Block (conditional)

Shown only when `pickup_fee_total > 0` in the cycle.

```
┌─────────────────────────────────────────────┐
│  pickup से                     +₹500  ▸     │  ← collapsed, amount visible
└─────────────────────────────────────────────┘
```

Expanded:
```
  5 pickups × ₹100
  आखिरी pickup [date]
```

**Label rule:** "pickup से" — not "pickup fee", not "कमाई", not "उठाने का पैसा". Short, conversational, matches the cycle summary category label. Consistent across chip, cycle summary, and block header.

**Color:** `state.positive` for the amount — cash received is positive.

---

### §6.9 Carry Fee Block (conditional)

Shown only when `carry_fee_total > 0` in the cycle. Amount always visible at collapsed state — carry fee is real money leaving the CSP's wallet, must be visible without tapping.

```
┌─────────────────────────────────────────────┐
│  carry fee (idle devices)     −₹250  ▸      │  ← collapsed, amount visible
└─────────────────────────────────────────────┘
```

Expanded:
```
  3 devices × ₹10/day × 8 days = ₹240
  1 device × ₹5/day × 2 days = ₹10
  [device IDs — compact format]
```

**Label rule:** "carry fee (idle devices)" — plain language, explains the cause. No abbreviations.

**Color:** `state.negative` for the amount — deduction.

**Cross-link to Netbox drilldown:** "कौन से devices? देखें →" navigation link at bottom of expanded block. Opens Netbox drilldown filtered to idle devices. Text link only.

---

### §6.10 अब तक की कमाई (updated)

Always present. Always collapsed. Always last.

```
┌─────────────────────────────────────────────┐
│  ▸ अब तक की कमाई          ₹47,300           │  ← total visible on header line
└─────────────────────────────────────────────┘
```

Cumulative total shown on the collapsed header line itself — CSP sees the headline without tapping.

Expands to:

```
  Wiom से जुड़े: 8 महीने
  ─────────────────────
  मार्च 2026        ₹9,100  ✓
  फरवरी 2026        ₹8,750  ✓
  जनवरी 2026        ₹7,200  ✓
  ...
```

| Element | Token | Color |
|---|---|---|
| "अब तक की कमाई" label | `type.body` (14sp/400) | `text.secondary` |
| Cumulative total | `type.body` (14sp/400) | `text.primary` |
| "Wiom से जुड़े" | `type.bodySmall` (12sp/400) | `text.hint` |
| Month rows | `type.body` (14sp/400) | `text.primary` |
| Month amounts | `type.body` (14sp/400) | `text.primary` |
| ✓ confirmed | StateIcon(COMPLIANT) 12dp | `state.positive` |

**Cumulative total = confirmed net across all cycles.** Includes base + confirmed bonus + pickup − carry. Never includes pending amounts.

---

## §6.11 Home screen banner — bonus at risk (NEW)

**Location:** Home screen — above task feed. Same position as Netbox order banner.

**Component:** SystemBanner (existing component).

**Trigger conditions (ALL must be true):**
1. `bonus_at_risk = true` from Earnings API
2. `current_window_open = true` — at least one bonus window still open in current cycle
3. Composite SLA = COMPLIANT — if AT_RISK, Quality drilldown handles it. No double messaging.

**Dismiss:** Not user-dismissable. Disappears only when metrics recover above Good threshold OR current window closes.

```
┌─────────────────────────────────────────────┐
│ ⚠  Speed [X] दिनों से कम है                │
│    अभी सुधारो तो bonus बन सकता है →        │
└─────────────────────────────────────────────┘
```

| `at_risk_metric` value | Banner copy |
|---|---|
| `SPEED` | "Speed [X] दिनों से कम है" |
| `LATENCY` | "Latency [X] दिनों से खराब है" |
| `BOTH` | "Speed और latency [X] दिनों से कम हैं" |

| Element | Token | Color |
|---|---|---|
| Icon `warning_amber` 16dp | — | `state.warning` |
| Pattern line | `type.body` (14sp/400) | `text.primary` |
| Action line | `type.bodySmall` (12sp/400) | `state.warning` |
| Background | `bg.warning` | — |
| Tap | Full banner tappable → opens Earnings drilldown directly to Bonus block | — |

**X days:** Server-sent `days_below_threshold`. Frontend renders. Never computes.

---

## Surface contract additions required

Backend must add the following fields to the Earnings drilldown API response:

| Field | Type | Notes |
|---|---|---|
| `bonus_at_risk` | Boolean | True when Network Quality metric(s) sustained below Good threshold AND current window open |
| `days_below_threshold` | Integer | Number of days metric has been below threshold. Only present when `bonus_at_risk = true` |
| `at_risk_metric` | Enum | `SPEED` / `LATENCY` / `BOTH`. Only present when `bonus_at_risk = true` |
| `current_window_open` | Boolean | Whether at least one bonus evaluation window is still open in current cycle |
| `confirmed_bonus_total` | Integer | Sum of all closed, confirmed bonus windows in current cycle |
| `bonus_windows[]` | Array | Per-window: `start_date`, `end_date`, `status` (CONFIRMED/OPEN), `tier_label` (BASE/GOOD/EXCELLENT), `recharge_count`, `rate_per_recharge`, `total_payout` (null if open) |
| `network_quality_state` | Enum | `HEALTHY` / `AT_RISK` / `BELOW_FLOOR`. Drives bonus block state in drilldown |
| `confirmed_net` | Integer | Confirmed net = base + confirmed bonus + pickup − carry. This is the chip primary value. Server-computes and sends — never computed client-side. |
| `pickup_fee_total` | Integer | Cycle total. Zero = "pickup से" block hidden |
| `carry_fee_total` | Integer | Cycle total. Zero = block hidden |
| `cumulative_net` | Integer | All-time confirmed net across all cycles |
| `months_active` | Integer | Months since CSP joined Wiom |

---

## Certainty rules (non-negotiable — carried from parent spec)

- **No projected bonus amount.** Open windows show "अभी तय नहीं" only. Never show an estimated rupee amount for an open window.
- **No combined total.** "पक्की कमाई" never includes pending bonus. These are structurally separate numbers.
- **Confirmed bonus is post-facto.** Formula "N × ₹[rate] = ₹[total]" only appears for closed, evaluated windows.
- **Pickup fee is not earnings.** Labeled "pickup fee" — never "कमाई."
- **Carry fee always visible.** Amount shown at collapsed state — never hidden until tap.

---

## Updated behavioral invariants

| # | Invariant |
|---|---|
| E-01 | **Confirmed net only in cycle summary.** "पक्की कमाई" = base + confirmed bonus + pickup − carry. Never includes pending bonus. |
| E-02 | **Bonus windows show formula only when confirmed.** Open windows show "अभी तय नहीं" — no amount, no estimate. |
| E-03 | **Bonus at-risk banner fires only when actionable.** Both `bonus_at_risk = true` AND `current_window_open = true` required. When window closes, banner disappears. |
| E-04 | **No double messaging.** When composite AT_RISK — bonus is already blocked. Bonus at-risk banner does NOT appear. Quality drilldown handles it. |
| E-05 | **Tier labels are Hindi plain language.** "एक अच्छा / दोनों अच्छे / एक बेहतरीन" — no system tier names, no percentages, no metric IDs. |
| E-06 | **Rate values are server-sent.** Never hardcode ₹[Z]/₹[Y]/₹[X] rates. Always from Compensation OS. |
| E-07 | **Carry fee amount visible at collapsed state.** CSP should never have to tap to discover how much is being deducted. |
| E-08 | **Cumulative total on collapsed header.** "अब तक की कमाई ₹47,300" — total visible without expanding. |
| E-09 | **Navigation links only.** "देखें →" cross-links open read surfaces only. No state changes from Earnings drilldown. |
| E-10 | **COMPLIANT-below-floor is not AT_RISK.** These are distinct states. Below-floor shows a calm improvement nudge. AT_RISK shows the eligibility block. Never conflate. |

---

## Validation checklist

| # | Check |
|---|---|
| E-1 | Cycle summary shows "पक्की कमाई" as confirmed net (base + confirmed bonus + pickup − carry) |
| E-2 | Pending bonus line shows "अभी तय नहीं" — no rupee amount |
| E-3 | Base earnings block expanded by default |
| E-4 | Bonus block shows confirmed windows with formula, open windows without amount |
| E-5 | Bonus at-risk banner absent when composite is AT_RISK |
| E-6 | Bonus at-risk banner absent when `current_window_open = false` |
| E-7 | Tier labels in Hindi — no "Good / VG / EXC" English tier names |
| E-8 | Rate values from server — not hardcoded |
| E-9 | Pickup fee labeled "pickup fee" — not "कमाई" |
| E-10 | Carry fee amount visible at collapsed state |
| E-11 | "Bonus कब कितना मिलता है?" collapsed by default inside bonus block |
| E-12 | Cross-link "देखें →" opens Quality drilldown — text link only, no button |
| E-13 | COMPLIANT-below-floor state distinct from AT_RISK state — different copy, no warning color |
| E-14 | Cumulative total visible on collapsed "अब तक की कमाई" header |
| E-15 | Comp state banners in Hindi — no English banner copy |
| E-16 | Home banner X days from server-sent `days_below_threshold` — never client-computed |
| E-17 | Carry fee expanded view shows per-device breakdown with cross-link to Netbox |
| E-18 | All-time cumulative net excludes pending amounts |

---

*Assurance Strip Visual Spec Amendment v1.1 — Earnings Drilldown (M-SD-02) only*
*April 2026 — Wiom Internal — LOCKED*
*Parent: Assurance Strip Visual Spec v1.0*
*Depends on: Quality OS Eligibility & Bonus Thesis v1.2 + Compensation OS v2.3*
*Key changes: income model corrected, chip shows confirmed net (not base), three-concept breakdown explicit (कमाई / pickup से / carry fee), transparent arithmetic in cycle summary, "pickup fee" → "pickup से" throughout, bonus risk copy "बन सकता है" (not "बढ़ सकता है"), bonus windows post-facto, at-risk banner with sustained pattern trigger, Hindi throughout, carry fee always visible, cumulative total on collapsed header*
*18 validation checks · 10 invariants · 11 new surface contract fields*
