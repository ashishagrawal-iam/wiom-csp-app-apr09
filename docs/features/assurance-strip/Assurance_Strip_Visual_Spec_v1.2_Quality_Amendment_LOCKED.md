# CSP APP — Assurance Strip Visual Spec
## Amendment v1.2 — Quality Drilldown (M-SD-03) Only
### Status: LOCKED

**Date:** April 2026
**Parent spec:** Assurance Strip Visual Spec v1.0 (LOCKED, March 31, 2026)
**Depends on:**
- Quality OS v1.15 (LOCKED)
- Surface Contract Amendment SC-QD-A-01 (LOCKED)
- WiomLabels JSON — 8 metric keys registered (prerequisite)

**Scope:** This amendment modifies §3.3 (Quality chip) and §7 (Quality Drilldown) of the parent spec only. All other sections (§1–§6, §8–§12) are unchanged. Do not re-read the full parent spec for Quality — read this amendment instead. For all other drilldowns, read the parent spec.

**Why this amendment exists:** Quality OS v1.15 changed composite SLA derivation from domain-state to metric-count. The UI must now explain the system's decision in terms of metrics, not domains. Domains remain as grouping for comprehension — but metrics are the primary explanation surface.

---

## A. Quality Chip Update (replaces §3.3 in parent spec)

### Chip rendering — COMPLIANT state (unchanged)

```
┌────────────────┐
│  [🛡] क्वालिटी  │
│       ✓        │
└────────────────┘
```

No count shown. COMPLIANT = system absorbs minor imperfection. Showing "1 issue" on a COMPLIANT chip creates unnecessary anxiety. State icon only.

### Chip rendering — AT_RISK state (updated)

```
┌────────────────┐
│  [🛡] क्वालिटी  │
│   ⚠ 2 समस्याएं │
└────────────────┘
```

| Element | Spec |
|---|---|
| State icon | ⚠ triangle, 20dp, `state.warning` |
| Count text | `failing_metric_count` + "समस्याएं" |
| Count styling | `type.chipSecondary` (12sp/400), `state.warning` |
| Layout | Icon + count on same line. Count is server-provided integer. |

### Chip rendering — NON_COMPLIANT state (updated)

```
┌────────────────┐
│  [🛡] क्वालिटी  │
│   ✗ 5 समस्याएं │
└────────────────┘
```

Same layout as AT_RISK. State icon = ✗ cross. Color = `state.negative`.

### Chip rendering — RECOVERY state (unchanged)

```
┌────────────────┐
│  [🛡] क्वालिटी  │
│       ↑        │
└────────────────┘
```

No count. Recovery = improving trajectory. State icon only.

### Count copy rule

| State | Chip shows |
|---|---|
| COMPLIANT | State icon only |
| AT_RISK | State icon + "[N] समस्याएं" |
| NON_COMPLIANT | State icon + "[N] समस्याएं" |
| RECOVERY | State icon only |
| INSUFFICIENT_DATA | State icon only (— dash icon) |

**Count source:** `failing_metric_count` from server. Never computed client-side.

### Q-CHIP-OVERRIDE-01 (mandatory — overrides parent spec invariant #6)

Parent spec §9 invariant #6 states: "Quality + काम की स्थिति = state icons. Shaped (✓/⚠/✗/↑). Not text."

**This invariant is updated for Quality chip only as follows:**

| State | Chip renders |
|---|---|
| COMPLIANT | State icon only (✓). No text. Parent invariant applies. |
| RECOVERY | State icon only (↑). No text. Parent invariant applies. |
| INSUFFICIENT_DATA | State icon only (—). No text. Parent invariant applies. |
| AT_RISK | State icon (⚠) AND `failing_metric_count` text. Both required. |
| NON_COMPLIANT | State icon (✗) AND `failing_metric_count` text. Both required. |

**Icon is always present.** Count text is additive — alongside the icon, never replaces it. This preserves icon-as-primary-signal while adding metric-count explanation for degraded states. काम की स्थिति chip is unchanged — icon only in all states.

---

## B. Quality Drilldown Full Spec (replaces §7 in parent spec)

### B.1 Content hierarchy (mandatory order)

Engineering must implement in this exact sequence. No reordering.

```
1. HEADER
2. P15 VISIBILITY WINDOW BANNER  [conditional]
3. PRIMARY FAILING METRICS        [conditional — if failing_metric_count > 0]
4. DOMAIN BLOCKS                  [always]
5. RECOVERY BLOCK                 [conditional — if composite = RECOVERY]
6. PATTERN SIGNAL                 [conditional — if has_persistent_issue = true]
7. HOW QUALITY WORKS              [always — collapsed]
```

---

### B.2 Header (updated)

#### Standard header (COMPLIANT)

```
[🛡] क्वालिटी — अच्छी
Bonus के लिए eligible हो — Earnings देखें  ←  [only if eligible_below_floor = true]
```

#### Header with issue count (AT_RISK / NON_COMPLIANT)

```
[🛡] क्वालिटी — ध्यान दें
2 चीज़ें खराब हैं
```

| Element | Spec |
|---|---|
| Chip icon | `verified` filled, 20dp, `text.secondary` |
| Label | `[COPY:chip.quality]` — "क्वालिटी" |
| Separator | " — " |
| State word | Server-sent `state_word_hi`. See state word table below. |
| Count line | `failing_metric_count` + " चीज़ें खराब हैं". `type.body` (14sp/400), `state.warning` or `state.negative`. Only when composite ≠ COMPLIANT. |
| `eligible_below_floor` line | "Bonus के लिए eligible हो — Earnings देखें". `type.bodySmall` (12sp/400), `state.info`. Navigation tap → Earnings drilldown. Text link only — no button, no border, no fill. Only when COMPLIANT AND `eligible_below_floor = true`. |

**State word table:**

| Composite state | Header state word |
|---|---|
| COMPLIANT | अच्छी |
| AT_RISK | ध्यान दें |
| NON_COMPLIANT | कमज़ोर |
| RECOVERY | सुधर रही |
| INSUFFICIENT_DATA | — (dash) |

---

### B.3 P15 Visibility Window Banner (unchanged from parent + one addition)

Shown only when P15 window active. Always above Primary Failing Metrics section.

```
┌─ [bg.urgent tint] ──────────────────────┐
│  ⏳ Self-Correction Window              │  ← H1
│  State changed: AT_RISK (was COMPLIANT)  │  ← V1
│  2 चीज़ें खराब हैं                      │  ← V1 (NEW — failing_metric_count)
│  सुधार का समय चल रहा है                 │  ← V1 (state.warning)
│  "अभी सुधारें"                           │  ← V3
└─────────────────────────────────────────┘
```

**Addition from parent spec:** Add `failing_metric_count` line: "[N] चीज़ें खराब हैं". `type.body` (14sp/400), `text.primary`. Positioned below state change line.

**Change from parent spec:** "Consequences activate in: 18 hours" removed. Replaced with "सुधार का समय चल रहा है". Reason: OS §6.3 prohibits publishing consequence timing — it turns the visibility window into a threat timer and breaks the pull model. The new copy signals the correction window is open without leaking when it closes. `type.body` (14sp/400), `state.warning`.

**"अभी सुधारें"** retained — it is a factual self-correction prompt, not a consequence reference. `type.bodySmall`, `text.hint`.

---

### B.4 Primary Failing Metrics Section (NEW)

Rendered only when `failing_metric_count > 0`. Must be **above fold on open** — domain blocks appear below this section. If this section is below fold on any target device, engineering must restructure layout until it is visible without scrolling.

#### Section header

```
ध्यान देने वाली चीज़ें
```

`type.batchCount` (16sp/700), `text.primary`. 16dp above first metric row.

#### Metric row structure

Each item in `primary_failing_metrics` array renders as one row:

```
┌─────────────────────────────────────────┐
│  समय पर समाधान                          │  ← metric label (H1)
│  87.3%  →  ≥90%  ↓                      │  ← value · threshold · trend
│  लंबे समय से खराब                        │  ← duration_label
└─────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────┐
│  अपटाइम                                 │  ← metric label (H1)
│  93.1%  →  ≥95%  →                      │  ← value · threshold · trend
│  अभी गिरा है (अभी गिना नहीं गया)        │  ← duration_label
└─────────────────────────────────────────┘
```

#### Per metric row — token spec

| Element | Content | Token | Color |
|---|---|---|---|
| Metric label | `WiomLabels.get("quality.metric.[metric_id_suffix]")` | `type.batchCount` (16sp/700) | `text.primary` |
| Current value | `current_value` (exact float — no rounding) | `type.body` (14sp/400) | `text.primary` |
| Separator | " → " | `type.body` | `text.secondary` |
| Threshold | "≥[threshold]%" or "≤[threshold]" depending on metric direction | `type.body` (14sp/400) | `text.secondary` |
| Trend indicator | ↑ / → / ↓ | `type.body` (14sp/400) | See trend color table |
| Duration label | "लंबे समय से खराब" or "अभी गिरा है (अभी गिना नहीं गया)" | `type.bodySmall` (12sp/400) | See duration color table |

**Trend color table:**

| Trend value | Indicator | Color |
|---|---|---|
| IMPROVING | ↑ | `state.positive` |
| STABLE | → | `text.secondary` |
| DECLINING | ↓ | `state.warning` |

**Duration label color table:**

| duration_label | Hindi copy | Color |
|---|---|---|
| SUSTAINED | लंबे समय से खराब | `state.warning` |
| RECENT | अभी गिरा है (अभी गिना नहीं गया) | `text.hint` (lower visual weight — not yet counted) |

**Metric label resolution:**

Resolve via `WiomLabels.get()` using metric_id. Do not hardcode strings.

| metric_id | WiomLabels key |
|---|---|
| QU-M-01 | quality.metric.ontime_install |
| QU-M-02 | quality.metric.first7day_complaint |
| QU-M-03 | quality.metric.tat_resolution |
| QU-M-04 | quality.metric.unresolved_complaints |
| QU-M-05 | quality.metric.uptime |
| QU-M-06 | quality.metric.speed_latency |
| QU-M-07 | quality.metric.service_rating |
| QU-M-08 | quality.metric.complaint_ratio |

**If WiomLabels key missing:** WiomLabels.get() must return fallback string, never raw key. Build conformance test must fail before this happens.

#### Overflow line

If `additional_failing_count > 0`, render below last metric row:

```
+2 और समस्याएं — नीचे देखें
```

`type.bodySmall` (12sp/400), `text.secondary`. Not tappable — informational only. "नीचे देखें" tells CSP remaining metrics are visible in domain blocks below.

#### Recently recovered sub-section

If `recently_recovered_metrics` array is non-empty, render as sub-section below overflow line (or below last metric row if no overflow):

```
अभी ठीक हुआ
─────────────
  समय पर इंस्टॉल     ✓ ठीक हो गया
```

| Element | Token | Color |
|---|---|---|
| Sub-section label "अभी ठीक हुआ" | `type.bodySmall` (12sp/400) | `text.secondary` |
| Metric label | `type.body` (14sp/400) | `text.secondary` |
| "✓ ठीक हो गया" | `type.body` (14sp/400) | `state.positive` |

Renders for one cycle only. If `recently_recovered_metrics` is empty in next API response, section disappears. No client-side state tracking — render if present in payload, do not render if absent.

#### Row spacing and dividers

- 12dp between metric rows within section
- 16dp between section header and first metric row
- 0.5dp `stroke.primary` divider between primary section and domain blocks below
- No card borders on individual metric rows — spacing creates separation

---

### B.5 Domain Blocks (updated)

Fixed order: **II → SS → SR → CE. Always. Never reordered.**

#### Domain block header (updated)

```
┌─────────────────────────────────────────┐
│  Service Stability       ⚠  1/2      ▾  │  ← EXPANDED
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  Installation Integrity  ✓  2/2      ▸  │  ← collapsed
└─────────────────────────────────────────┘
```

| Element | Content | Token | Color |
|---|---|---|---|
| Domain name | Fixed label per domain | `type.batchCount` (16sp/700) | `text.primary` |
| State icon | ✓/⚠/✗ | `type.cardIdentity` (14sp/600) | `state.*` |
| Pass/fail count | "[pass_count]/[evaluated_count]" | `type.bodySmall` (12sp/400) | `text.secondary` |
| Chevron | ▸ collapsed / ▾ expanded | 12dp | `text.hint` |

**Pass/fail count rendering rules:**

| Condition | Display |
|---|---|
| Both metrics evaluated | "[pass_count]/2" e.g. "1/2" or "2/2" |
| 1 metric INSUFFICIENT_DATA | "[pass_count]/1*" e.g. "0/1*" |
| Both metrics INSUFFICIENT_DATA | INSUFFICIENT_DATA indicator (no count) |

When asterisk shown: add footnote below domain block: "* डेटा उपलब्ध नहीं — 1 metric evaluate नहीं हुआ". `type.bodySmall` (12sp/400), `text.hint`.

#### Expansion default rule (updated — metric-first)

Expand the domain that contains the **top item** from `primary_failing_metrics` (array position 0).

If `primary_failing_metrics` is empty (failing_metric_count = 0): expand first domain (Installation Integrity).

If top metric belongs to a domain where both metrics are INSUFFICIENT_DATA: expand the domain containing the second item in `primary_failing_metrics`.

**This replaces the old rule** (expand domain with any sustained_fail metric). The new rule ties expansion directly to what CSP already sees in the primary section — they see a metric at the top, they scroll down, and its domain is already open. Explanation hierarchy is consistent end to end.

#### Domain block expanded — metric rows (updated)

Each expanded domain shows both its metrics. **Critical rule:** if a metric is already shown in the Primary Failing Metrics section (§B.4), render it in compact form inside the domain block — no duration_label. Primary section owns the explanation. Domain block owns the context grouping.

```
┌─────────────────────────────────────────┐
│  Service Stability       ⚠  1/2      ▾  │  ← domain header
│                                          │
│  अपटाइम                                 │  ← metric 1 label
│  93.1%  →  ≥95%  ↓                      │  ← value · threshold · trend only
│                  [shown in primary ↑]    │  ← NO duration_label (compact form)
│                                          │
│  स्पीड और लेटेंसी                        │  ← metric 2 label
│  ✓  99.2%  →  ≥95%  →                   │  ← PASS metric — lighter styling
└─────────────────────────────────────────┘
```

**Compact form rule (metrics shown in primary section):**
- Show: metric label + value + threshold + trend
- Do NOT show: duration_label
- Styling: same as full form but without the third line
- Purpose: avoid showing the same explanation twice

**Full form rule (FAIL metrics NOT in primary section):**
- Show: metric label + value + threshold + trend + duration_label
- This applies to metrics that are failing but didn't make the top 3

**PASS metric rows:** Render with `text.secondary` for all elements. No duration_label. Check ✓ in `state.positive` before label.

**INSUFFICIENT_DATA metric rows:**

```
  [metric label]
  डेटा उपलब्ध नहीं — evaluate नहीं हुआ
  Bonus/SLA पर कोई असर नहीं
```

`text.hint` throughout. No value, no threshold shown.

#### Per-domain block — token summary

| Level | Content | Token |
|---|---|---|
| H1 | Domain name | `type.batchCount` (16sp/700) |
| State | ✓/⚠/✗ + count | `type.cardIdentity` (14sp/600), `state.*` |
| Metric label (FAIL) | WiomLabels resolved | `type.body` (14sp/400), `text.primary` |
| Value · threshold · trend (FAIL) | Exact float + threshold + indicator | `type.body` (14sp/400) |
| Duration label (FAIL) | SUSTAINED or RECENT copy | `type.bodySmall` (12sp/400) |
| Metric label (PASS) | WiomLabels resolved | `type.body` (14sp/400), `text.secondary` |
| INSUFFICIENT_DATA copy | Fixed copy | `type.bodySmall` (12sp/400), `text.hint` |

#### Domain names (fixed, do not translate or modify)

| Domain ID | Display name (Hindi) | Display name (English reference) |
|---|---|---|
| QUAL_DOMAIN_II | इंस्टॉलेशन इंटीग्रिटी | Installation Integrity |
| QUAL_DOMAIN_SS | सर्विस स्टेबिलिटी | Service Stability |
| QUAL_DOMAIN_SR | सर्विस रिज़ॉल्यूशन | Service Resolution |
| QUAL_DOMAIN_CE | कस्टमर एक्सपीरियंस | Complaint Experience |

**Domain names are server-sent via WiomLabels keys. Do not hardcode.**

#### INSUFFICIENT_DATA domain block (unchanged from parent)

```
┌─────────────────────────────────────────┐
│  सर्विस स्टेबिलिटी          — रुका      │  ← H1 + muted state
│  Data कम — evaluate नहीं हुआ            │  ← V2 (text.hint)
│  Bonus/SLA पर कोई असर नहीं              │  ← V2 (text.hint)
└─────────────────────────────────────────┘
```

Always expanded. `text.hint` throughout. Not hidden. Not alarming.

---

### B.6 Recovery Block (updated)

Shown only when composite = RECOVERY. Below domain blocks.

```
┌─────────────────────────────────────────┐
│  Recovery                     ↑         │  ← H1 + State (state.info)
│  0 metrics currently failing             │  ← V1 (NEW)
│  2 of 3 compliant windows completed     │  ← V1
│  Recovery resets if any metric fails     │  ← V2 (text.secondary) — updated copy
└─────────────────────────────────────────┘
```

**Addition from parent:** Add "0 metrics currently failing" or "N metrics currently passing" as first V1 line. Source: `failing_metric_count`. When 0 failing: "0 metrics currently failing". `type.body` (14sp/400), `state.positive`.

**Updated copy:** "Recovery resets if any metric fails" (was: "any domain degrades"). Aligns with OS v1.15 metric-level recovery definition.

---

### B.7 Pattern Signal (NEW)

Shown only when `has_persistent_issue = true`. Below Recovery block (or below domain blocks if no recovery).

```
┌─────────────────────────────────────────┐
│  यह समस्या लंबे समय से चल रही है       │
└─────────────────────────────────────────┘
```

| Element | Spec |
|---|---|
| Copy | Exact: "यह समस्या लंबे समय से चल रही है" |
| Styling | `type.bodySmall` (12sp/400), `text.secondary` |
| Background | No tint — plain surface, muted treatment |
| Border | 0.5dp `stroke.primary` left accent only, `state.warning` color |

**What this must NOT contain:**
- No cycle count
- No number of days
- No threshold proximity
- No consequence reference
- No countdown

This is a pattern statement, not a warning. Muted visual treatment is intentional.

---

### B.8 How Quality Works (unchanged from parent — kept for completeness)

Always present. Always collapsed. Always last.

```
┌─────────────────────────────────────────┐
│  ▸ Quality कैसे तय होती है?             │  ← H1 (collapsed, text.secondary)
└─────────────────────────────────────────┘
```

Expands to factual principle paragraph. No internal parameters. No P-numbers. No threshold values.

---

### B.9 Cross-links (updated)

| Item | Condition | Destination | Style |
|---|---|---|---|
| "Earnings देखें" | `eligible_below_floor = true` AND composite = COMPLIANT | Earnings drilldown | Text link — no button |
| "Service Resolution" active restore | SR domain has active tasks | Home task feed | Text link — no button |

**Navigation link rules (mandatory):**
- No filled background
- No border
- No action icon (no →, no chevron button)
- Color-only affordance acceptable (`state.info` text color)
- Tap opens target surface only — no intermediate state change

---

## C. Component Updates Required

### C.1 Updated: DomainCard

**Changes from parent spec:**
- Add `pass_count` / `fail_count` / `evaluated_count` display in header
- Add asterisk + footnote when `unavailable_count > 0`
- Add 2 MetricRow components per domain (expanded state)
- Update expansion trigger: expand domain containing top item from `primary_failing_metrics`
- MetricRow compact mode: suppress duration_label when metric already shown in primary section

### C.2 New component: MetricRow

Renders one metric with full detail. Used in both Primary Failing Metrics section and expanded DomainCard.

| Property | Spec |
|---|---|
| Height | Variable — 2 lines minimum (label + value row) + 1 line duration_label |
| Padding | 12dp top/bottom per row |
| Divider | No border — spacing only |
| Tap | Not tappable. Read-only. |

**MetricRow inputs:**
- `metric_id`: String — used for WiomLabels lookup
- `current_value`: Float — display exact
- `threshold`: Float — display exact
- `trend`: Enum — render indicator
- `duration_label`: Enum — render Hindi copy
- `metric_state`: Enum — drives color scheme
- `sustained_fail`: Boolean — drives visual weight
- `compact_mode`: Boolean — when true, suppress duration_label (used when metric already shown in primary section)

### C.3 New component: PatternSignal

Renders `has_persistent_issue` pattern statement.

| Property | Spec |
|---|---|
| Height | 40dp |
| Padding | 12dp left/right, 10dp top/bottom |
| Border | 0.5dp left accent, `state.warning` |
| Background | `bg.surface` (no tint) |
| Copy | Fixed: "यह समस्या लंबे समय से चल रही है" |
| Visibility | Conditional on `has_persistent_issue = true` |

### C.4 New component: RecoveredMetricRow

Renders one recovered metric in the "अभी ठीक हुआ" sub-section.

| Property | Spec |
|---|---|
| Content | Metric label + "✓ ठीक हो गया" |
| Styling | `text.secondary` label, `state.positive` ✓ indicator |
| Visibility | Conditional — renders only when `recently_recovered_metrics` non-empty |
| Persistence | One cycle only — stateless render |

---

## D. Updated Behavioral Invariants (Quality Drilldown only)

These replace or add to §9 in the parent spec for Quality drilldown specifically:

| # | Invariant |
|---|---|
| Q-01 | **Metric-first explanation.** Primary failing metrics section appears before domain blocks. Always above fold on open. |
| Q-02 | **Server-sorted metrics.** Primary failing metrics rendered in received array order. No client-side sorting. |
| Q-03 | **Count on chip only when degraded.** COMPLIANT chip shows state icon only — no count even if 1 metric failing. |
| Q-04 | **Domain blocks secondary.** Domain blocks appear below primary failing metrics section. Visual weight of domains must be less than primary section. |
| Q-05 | **SUSTAINED vs RECENT distinction preserved.** SUSTAINED = counted, RECENT = not yet counted. Visual prominence reflects this — SUSTAINED = warning color, RECENT = hint color. |
| Q-06 | **exact values.** `current_value` and `threshold` displayed exactly as returned. No rounding, no truncation. |
| Q-07 | **Pattern signal is stateless.** No cycle count, no timing, no proximity to P17 threshold. Binary signal only. |
| Q-08 | **Navigation links are not CTAs.** Cross-links open read surfaces only. No system state change on tap. Text-only styling. |
| Q-09 | **Recently recovered is stateless.** Render if in payload. Do not track across renders. |
| Q-10 | **Metric labels from WiomLabels only.** No hardcoded strings. Build fails if keys missing. |

---

## E. Updated Validation Checklist (Quality Drilldown)

Replaces Quality-related rows in §12 of parent spec:

| # | Check |
|---|---|
| Q-1 | Quality chip shows issue count when AT_RISK or NON_COMPLIANT |
| Q-2 | Quality chip shows state icon only when COMPLIANT or RECOVERY |
| Q-3 | Drilldown header shows "[N] चीज़ें खराब हैं" when not COMPLIANT |
| Q-4 | "ध्यान देने वाली चीज़ें" section appears above fold on open |
| Q-5 | Primary section absent when failing_metric_count = 0 |
| Q-6 | Metric rows render in received array order (no client sort) |
| Q-7 | SUSTAINED metrics: "लंबे समय से खराब" in state.warning |
| Q-8 | RECENT metrics: "अभी गिरा है (अभी गिना नहीं गया)" in text.hint |
| Q-9 | Domain headers show pass/fail count (e.g. "1/2") |
| Q-10 | Asterisk and footnote shown when unavailable_count > 0 |
| Q-11 | Domain blocks appear below primary section |
| Q-12 | Expanded domain shows 2 metric rows with value, threshold, trend |
| Q-13 | PASS metric rows rendered in text.secondary (lighter) |
| Q-14 | Pattern signal shows "यह समस्या लंबे समय से चल रही है" when has_persistent_issue true |
| Q-15 | Pattern signal absent when has_persistent_issue false |
| Q-16 | No cycle count, no timing, no number in pattern signal text |
| Q-17 | eligible_below_floor link text-only (no button styling) |
| Q-18 | eligible_below_floor link absent when composite ≠ COMPLIANT |
| Q-19 | current_value rendered exact — not rounded |
| Q-20 | All metric labels resolved via WiomLabels — no hardcoded strings |
| Q-21 | "अभी ठीक हुआ" section renders for one cycle only |
| Q-22 | "अभी ठीक हुआ" absent when recently_recovered_metrics empty |
| Q-23 | Domain order fixed: II → SS → SR → CE |
| Q-24 | P15 banner includes "[N] चीज़ें खराब हैं" line |
| Q-25 | Recovery block includes "N metrics currently failing" line |
| Q-26 | Above-fold verified on budget Android device (CSP persona device class) |
| Q-27 | P15 banner does NOT show consequence countdown or timing |
| Q-28 | P15 banner shows "सुधार का समय चल रहा है" not "Consequences activate in X hours" |
| Q-29 | Domain expansion matches top item in primary_failing_metrics array |
| Q-30 | Metrics shown in primary section render in compact form (no duration_label) inside domain |

---

## F. What NOT to Build (Quality Drilldown additions)

Additions to parent spec §11 for Quality drilldown:

- No cycle count in pattern signal
- No P17 threshold proximity in any field
- No client-side metric sorting — render received order only
- No rounded values — exact floats only
- No hardcoded metric label strings
- No button styling on cross-surface navigation links
- No "improve this metric" advisory language
- No consequence timeline or enforcement references in quality drilldown
- No competitor comparison or percentile
- No bonus amount in quality drilldown (bonus amount belongs in Earnings drilldown only)
- No consequence countdown in P15 banner — timing of consequences must not be published
- No duration_label on compact metric rows (metrics already shown in primary section)
- No client-side expansion logic based on domain state — expansion follows primary_failing_metrics array

---

*Assurance Strip Visual Spec Amendment v1.2 — Quality Drilldown (M-SD-03) only*
*April 2026 — Wiom Internal — LOCKED*
*Parent: Assurance Strip Visual Spec v1.0 | Depends on: Quality OS v1.15 + SC-QD-A-01*
*3 new components: MetricRow (with compact_mode), PatternSignal, RecoveredMetricRow*
*2 updated components: Quality Chip (Q-CHIP-OVERRIDE-01), DomainCard*
*30 validation checks*
*Changes from v1.1: chip invariant override explicit, expansion rule metric-first, domain compact mode, P15 consequence countdown removed and replaced with OS-aligned copy*
