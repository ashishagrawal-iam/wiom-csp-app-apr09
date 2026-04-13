# CSP APP — Assurance Strip Visual Spec
## Amendment v1.1 — Exposure Drilldown (M-SD-04) Only
### Status: LOCKED

**Date:** April 2026
**Parent spec:** Assurance Strip Visual Spec v1.0 (LOCKED, March 31, 2026)
**Scope:** This amendment replaces §8 (काम की स्थिति Drilldown) of the parent spec entirely. Chip spec (§3.4) unchanged — icon only in all states, no count. All other sections unchanged.

---

## Why this amendment exists

The parent spec had three structural problems:

1. **Wrong primary question answered.** Bar was the visual anchor answering "how full?" — but the CSP's actual question is "क्या मुझे नया काम मिलेगा?" Eligibility is the decision signal. Bar is context.
2. **Territory language throughout.** "Zone", "area", "cap" — all reinforce the old cable operator ownership model. Wiom's model is performance-based routing, not territory ownership. Language must reflect this.
3. **Negative states had no actionable explanation.** CSP blocked with no path forward and no understanding of why or what changes it.

---

## Design principles (governs all copy and layout decisions)

1. **Eligibility first, utilization second.** Answer "can I get new work?" before showing how full the system is.
2. **No territory language.** "Zone", "area", "इस area में" — none of these appear anywhere in CSP-facing text. Talk about connections, not geography.
3. **No "Cap" terminology.** Replace with "connections मिल सकते हैं" framing. Cap is an internal system word. CSP thinks in connections.
4. **Every blocked state has a reason and a path.** If the CSP can act: show the action. If they cannot: say so plainly and explain what changes it.
5. **Bar is visual anchor for utilization context only.** Not the primary signal. Stays at full strength (8dp, colored) — but below the eligibility line.

---

## §8. काम की स्थिति Drilldown (M-SD-04 — Exposure)
### Replaces §8 in parent spec entirely

---

### §8.1 Header

```
[📍] नया काम — [state word]
```

| Composite state | Header state word |
|---|---|
| AUTHORIZED (any load) | मिल सकता है |
| AUTHORIZED at cap | अभी नहीं |
| SUSPENDED | रुका है |
| REVOKED | बंद है |

State word is server-sent. No computation in frontend.

---

### §8.2 Content hierarchy (mandatory order)

```
1. ELIGIBILITY BLOCK          [always]
2. UTILIZATION BLOCK          [always — below eligibility]
3. BLOCKED REASON             [conditional — when no new work available]
4. CONNECTION CHANGE SIGNAL   [conditional — when connections changed last calibration]
5. और connections कैसे मिलते हैं?  [always — collapsed]
```

---

### §8.3 Eligibility Block (primary signal)

Always the first thing CSP sees. Answers "क्या मुझे नया काम मिलेगा?" directly.

#### AUTHORIZED state (new work available)

```
┌─────────────────────────────────────────┐
│  ✓ नया काम मिल सकता है                  │
└─────────────────────────────────────────┘
```

| Element | Token | Color |
|---|---|---|
| StateIcon(COMPLIANT) | 20dp | `state.positive` |
| "नया काम मिल सकता है" | `type.batchCount` (16sp/700) | `state.positive` |

#### AUTHORIZED at cap (eligible but full)

```
┌─────────────────────────────────────────┐
│  ✗ नया काम नहीं मिलेगा अभी              │
│  50 में से 50 connections ले चुके हैं    │
│  देखें क्या सुधारना है →                │
└─────────────────────────────────────────┘
```

| Element | Token | Color |
|---|---|---|
| StateIcon(NON_COMPLIANT) | 20dp | `state.negative` |
| Primary line | `type.batchCount` (16sp/700) | `state.negative` |
| Count line | `type.body` (14sp/400) | `text.secondary` |
| Cross-link | `type.body` (14sp/400) | `state.info` |

Cross-link "देखें क्या सुधारना है →" opens Quality drilldown directly. Text link only — no button.

**Why cross-link here:** Connection limit grows with quality performance. CSP improving quality is the direct path to getting more connections. This is the one place where pointing to Quality drilldown is genuinely actionable.

#### SUSPENDED state

```
┌─────────────────────────────────────────┐
│  ✗ नया काम रुका है                      │
│  quality की वजह से नया काम नहीं मिल रहा │
│  देखें क्या सुधारना है →                │
└─────────────────────────────────────────┘
```

Same token spec as AUTHORIZED at cap. Cross-link opens Quality drilldown.

#### REVOKED state

```
┌─────────────────────────────────────────┐
│  ✗ नया काम बंद है                       │
│  Wiom team से बात करें                  │
└─────────────────────────────────────────┘
```

No cross-link to Quality. Support contact only. Tap "Wiom team से बात करें" → support channel (WhatsApp / call).

---

### §8.4 Utilization Block (context signal)

Always present. Below eligibility block. Bar is the visual anchor for utilization context.

```
┌─────────────────────────────────────────┐
│  [████████░░]  43 / 50                  │  ← Bar + connection count
└─────────────────────────────────────────┘
```

| Element | Spec |
|---|---|
| Bar height | 8dp |
| Bar background | `stroke.primary` |
| Bar fill | `state.positive` (< 70%) / `state.warning` (70–90%) / `state.negative` (> 90%) |
| Bar width | Proportional to `load_ratio` = `active / max_connections`. NOT active / theoretical maximum. |
| Bar radius | 4dp |
| Count label | "[active] / [max_connections]" — concrete connection counts, not percentage |
| Count token | `type.body` (14sp/400), `text.secondary` |
| Gap bar → count | 8dp |

**Critical:** Bar width is `active / max_connections` where `max_connections` is the server-sent connection limit for this CSP. Not a fixed scale. Not a theoretical maximum. If `max_connections = 50` and `active = 43`, bar fills to 86% of bar width.

**No percentage shown.** "43 / 50" is concrete and immediately understood — "43 connections ले लिए, 7 और ले सकता हूँ." A percentage requires mental arithmetic. Connection counts do not.

**Layer 2 (tap utilization block to expand):**

```
  Active: 43 · Install pending: 3
  कम से कम 30 connections हमेशा मिलेंगे
  Mar 20 को update हुआ
  Install pending भी count होते हैं
```

| Element | Token | Color |
|---|---|---|
| Active + pending counts | `type.body` (14sp/400) | `text.primary` |
| Floor line | `type.bodySmall` (12sp/400) | `text.secondary` |
| Calibration date | `type.bodySmall` (12sp/400) | `text.hint` |
| Pending note | `type.bodySmall` (12sp/400) | `text.hint` |

**Language changes from parent spec:**

| Parent spec | This amendment |
|---|---|
| "Cap: 50" | Removed — max_connections shown in bar count only |
| "Cap floor: 30" | "कम से कम 30 connections हमेशा मिलेंगे" |
| "Calibrated: Mar 20" | "Mar 20 को update हुआ" |
| "ZC-A (routing classification)" | Removed — internal parameter, not for CSP |
| "Pending installs count toward capacity" | "Install pending भी count होते हैं" |

---

### §8.5 Blocked Reason Block (conditional)

Shown only when new work is unavailable. Gives the reason in CSP language. Different copy per `cap_reason` field from server.

**Surface contract requirement:** Backend must return `cap_reason` enum when eligibility is blocked or connections are at max. Frontend renders copy based on this field — never infers reason from other fields.

| `cap_reason` value | CSP sees | Action path |
|---|---|---|
| `QUALITY_GATE` | Already shown in §8.3 eligibility block | Quality drilldown |
| `DEMAND_LOW` | "अभी नए connections नहीं हैं" | None |
| `CAPACITY_SPLIT` | Same as `DEMAND_LOW` — never surfaces separately | None |
| `INFRASTRUCTURE_LIMIT` | "आपका network overload है — Wiom team को बताएं" | Support contact |
| `WIOM_HOLD` | "Wiom team काम कर रही है — जल्द update मिलेगा" | None |

**`CAPACITY_SPLIT` rationale:** This reason code must never surface to the CSP. Wiom routes connections to the best-positioned CSP for each customer — there is no "split." Showing this reason would trigger territory ownership thinking which contradicts Wiom's model. Treat as `DEMAND_LOW` in all frontend rendering.

**Token spec for reason block:**

| Element | Token | Color |
|---|---|---|
| Reason text | `type.body` (14sp/400) | `text.secondary` |
| Action link (support) | `type.body` (14sp/400) | `state.info` |
| Background | `bg.surface` | — |
| Border | None | — |

---

### §8.6 Connection Change Signal (conditional)

Shown on Layer 1 when connections changed at last calibration. Visible for one calibration cycle, then disappears.

```
↑ 5 और connections मिल सकते हैं — अच्छी quality की वजह से
```

or

```
↓ 3 connections कम हुए — quality सुधारने पर वापस मिलेंगे
```

| Direction | Copy | Icon | Color |
|---|---|---|---|
| EXPANDED | "5 और connections मिल सकते हैं — अच्छी quality की वजह से" | `Icons.Filled.TrendingUp` 16dp | `state.positive` |
| CONTRACTED | "3 connections कम हुए — quality सुधारने पर वापस मिलेंगे" | `Icons.Filled.TrendingDown` 16dp | `state.warning` |
| UNCHANGED | Not shown | — | — |

**Why surface this on Layer 1:** Connection change is the most actionable positive or negative signal the CSP receives. Hiding it in Layer 2 means most CSPs never see it. It directly connects their quality performance to their earning capacity — which is the core Wiom mental model.

**Token spec:**

| Element | Token | Color |
|---|---|---|
| Icon | 16dp Material | Per direction table |
| Text | `type.body` (14sp/400) | Per direction table |
| Background | None — inline with utilization block | — |

---

### §8.7 "और connections कैसे मिलते हैं?" (always collapsed)

Always present. Always last. Always collapsed by default.

```
┌─────────────────────────────────────────┐
│  ▸ और connections कैसे मिलते हैं?       │  ← H1 (collapsed, text.secondary)
└─────────────────────────────────────────┘
```

Expands to:

```
Wiom आपको connections तब भेजता है जब:
· आपकी quality अच्छी हो
· customers की demand हो
· network में जगह हो

तीनों सही हों तो connections अपने आप बढ़ते हैं।
कोई request नहीं करनी।
```

**Copy rules:**
- No "zone", "area", "cap", "territory" anywhere
- No internal parameter names (P65, P66, load_ratio)
- No comparison with other CSPs
- Pure principle statement — effort + system = outcome

Cross-link at bottom of expanded text: "Quality कैसी है → देखें" opens Quality drilldown.

---

### §8.8 Multi-locality CSPs (edge case — 5% of CSPs)

For CSPs operating in more than one locality, show one block per locality stacked vertically. Each block follows the same structure as §8.3–§8.6.

**Locality name display:**

Show locality name as a plain label above each eligibility block. No "zone" word. No ownership language.

```
Dwarka South
✓ नया काम मिल सकता है
[████████░░]  43 / 50
```

Worst-state locality expanded by default. Others collapsed showing eligibility line only.

---

### §8.9 Edge states

| State | Display |
|---|---|
| New CSP (first calibration pending) | "अभी connections set हो रहे हैं — जल्द update मिलेगा" |
| Floor reached (connections at minimum) | "कम से कम [N] connections हमेशा मिलेंगे" — muted, reassuring |
| Contracted last cycle | Connection change signal (§8.6) visible for one cycle |
| All INSUFFICIENT_DATA | "अभी data नहीं है — जल्द update मिलेगा" |

---

## Surface contract additions required

Backend must add the following fields to the Exposure drilldown API response:

| Field | Type | Notes |
|---|---|---|
| `cap_reason` | Enum | `QUALITY_GATE` / `DEMAND_LOW` / `CAPACITY_SPLIT` / `INFRASTRUCTURE_LIMIT` / `WIOM_HOLD`. Required when connections blocked or at max. |
| `max_connections` | Integer | Server-sent connection limit for this CSP. Used for bar scale and "43/50" display. Must be `active / max_connections` for load_ratio, not active / theoretical max. |
| `connection_change_direction` | Enum | `EXPANDED` / `CONTRACTED` / `UNCHANGED`. For §8.6 signal. |
| `connection_change_count` | Integer | Absolute count of change (+5, -3). Shown in §8.6 copy. |
| `floor_connections` | Integer | Minimum guaranteed connections. Replaces "cap floor" in display. |

**Removed from API response (CSP-facing layer):**
- `zone_classification` (ZC-A etc.) — internal routing parameter, not for CSP
- Raw `load_ratio` float — replaced by `active` and `max_connections` counts

---

## Language rules (apply to all copy in this drilldown)

These are hard rules. No exceptions.

| Prohibited | Use instead |
|---|---|
| "Zone" | No replacement — remove the concept entirely |
| "Area" / "इस area में" | No replacement — remove geographic reference |
| "Cap" | "connections मिल सकते हैं" or max_connections count |
| "Territory" | No replacement |
| "Capacity split" | Never surfaces to CSP |
| "Room available" / "Filling up" / "Near full" / "At cap" | "43/50" count + bar color |
| English status words (Eligible, Suspended, Revoked, Authorized) | Hindi equivalents per this spec |

---

## Updated token summary

| Element | Token | Color |
|---|---|---|
| Eligibility line (positive) | `type.batchCount` (16sp/700) | `state.positive` |
| Eligibility line (negative) | `type.batchCount` (16sp/700) | `state.negative` |
| Bar | 8dp, `radius` 4dp | Per load ratio — unchanged |
| Connection count "43/50" | `type.body` (14sp/400) | `text.secondary` |
| Reason text | `type.body` (14sp/400) | `text.secondary` |
| Connection change signal | `type.body` (14sp/400) | `state.positive` / `state.warning` |
| Collapsed section header | `type.body` (14sp/400) | `text.secondary` |
| Layer 2 detail | `type.bodySmall` (12sp/400) | `text.secondary` / `text.hint` |
| Cross-links | `type.body` (14sp/400) | `state.info` |

---

## Behavioral invariants (Exposure drilldown)

| # | Invariant |
|---|---|
| E-01 | **Eligibility first.** Eligibility block always above utilization bar. Bar never dominates the primary question. |
| E-02 | **No territory language.** "Zone", "area", "territory", "cap" never appear in CSP-facing text. |
| E-03 | **Bar scale is active / max_connections.** Never active / theoretical maximum. |
| E-04 | **Connection counts not percentages.** "43/50" always. Never "86%" in isolation. |
| E-05 | **CAPACITY_SPLIT never surfaces.** Always renders as DEMAND_LOW. |
| E-06 | **cap_reason drives blocked copy.** Frontend never infers reason from other fields. |
| E-07 | **Connection change surfaces on Layer 1.** Never hidden in Layer 2. |
| E-08 | **Cross-link to Quality only when QUALITY_GATE or at-cap.** Not for DEMAND_LOW, WIOM_HOLD, or INFRASTRUCTURE_LIMIT. |
| E-09 | **"और connections कैसे मिलते हैं?" always present, always collapsed, always last.** |
| E-10 | **Zero CTAs.** All interactions are navigation or explanation. No state changes from this drilldown. |

---

## Validation checklist

| # | Check |
|---|---|
| E-1 | Eligibility line appears above bar on open |
| E-2 | Bar width proportional to active / max_connections (not fixed scale) |
| E-3 | Connection count shown as "43/50" — no percentage label |
| E-4 | No "zone", "area", "cap", "territory" in any visible text |
| E-5 | QUALITY_GATE state shows cross-link to Quality drilldown |
| E-6 | REVOKED state shows support contact only — no Quality cross-link |
| E-7 | CAPACITY_SPLIT renders same as DEMAND_LOW |
| E-8 | INFRASTRUCTURE_LIMIT shows "आपका network overload है" copy |
| E-9 | Connection change signal visible on Layer 1 when EXPANDED or CONTRACTED |
| E-10 | Connection change absent when UNCHANGED |
| E-11 | "और connections कैसे मिलते हैं?" always collapsed by default |
| E-12 | No English status words (Eligible, Suspended, Revoked) in any visible text |
| E-13 | Floor shown as "कम से कम [N] connections हमेशा मिलेंगे" — not "Cap floor: N" |
| E-14 | ZC-A or any routing classification absent from CSP view |
| E-15 | Multi-locality: worst-state locality expanded, others collapsed |
| E-16 | Locality name shown without "zone" word for multi-locality CSPs |

---

*Assurance Strip Visual Spec Amendment v1.1 — Exposure Drilldown (M-SD-04) only*
*April 2026 — Wiom Internal — LOCKED*
*Parent: Assurance Strip Visual Spec v1.0*
*Key changes: eligibility-first layout, territory language removed, connection count replaces percentage, cap_reason field added, connection change surfaces on Layer 1, negative state copy with action paths, "और connections कैसे मिलते हैं?" educative section*
*16 validation checks · 10 invariants · 5 new surface contract fields*
