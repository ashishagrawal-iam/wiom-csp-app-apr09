# CSP APP — Assurance Strip Visual Spec
## Amendment v1.3 — Quality Drilldown (M-SD-03) Only
### Status: LOCKED

**Date:** April 2026
**Parent spec:** Assurance Strip Visual Spec v1.0 (LOCKED, March 31, 2026)
**Previous amendment:** v1.2 (LOCKED) — read this file instead, not v1.2
**Depends on:**
- Quality OS v1.15 (LOCKED)
- Surface Contract Amendment SC-QD-A-01 (LOCKED)
- WiomLabels JSON — 8 metric keys + 4 recovery keys registered (prerequisite — see §B.6 for recovery keys)

**Scope:** Supersedes v1.2 for Quality Drilldown (M-SD-03) and §3.3 chip. All other drilldowns: read parent spec v1.0.

**Why this amendment exists:** v1.2 was correct architecturally. v1.3 addresses visual overload — the drilldown had correct structure but simultaneous high-intensity sections competing for attention. This amendment defines a visual weight hierarchy: only one section is loud at a time, others step back. Copy is tightened. Bug fixes applied. Structure preserved.

---

## Changes from v1.2 (summary)

| # | Change | Type |
|---|---|---|
| 1 | Max primary failing metrics: 3 → **2** | Reduction |
| 2 | Header count copy: "खराब हैं" → **"सुधारनी हैं"** | Copy |
| 3 | Remove count line from inside P15 banner | Bug fix |
| 4 | Remove ⏳ emoji from P15 banner title | Copy |
| 5 | P15 banner copy: direct + calm, not alarm | Copy |
| 6 | Remove state icon char from domain trailing text | Bug fix |
| 7 | Move "अभी ठीक हुआ" inside domain blocks, not top-level | Structure |
| 8 | Visual weight hierarchy: one loud section at a time | New rule |
| 9 | Recently recovered: top-level section removed | Structure |

**What does NOT change from v1.2:** Chip spec, Q-CHIP-OVERRIDE-01, content hierarchy order, domain block structure, expansion rule, compact mode, pattern signal, recovery block, cross-links, WiomLabels key mapping, surface contract fields.

---

## A. Quality Chip (unchanged from v1.2 — reproduced for completeness)

### Q-CHIP-OVERRIDE-01 (overrides parent spec invariant #6)

| State | Chip renders |
|---|---|
| COMPLIANT | State icon only (✓). No text. |
| RECOVERY | State icon only (↑). No text. |
| INSUFFICIENT_DATA | State icon only (—). No text. |
| AT_RISK | State icon (⚠) AND `failing_metric_count` text. Both required. |
| NON_COMPLIANT | State icon (✗) AND `failing_metric_count` text. Both required. |

Count text: `failing_metric_count` + " सुधारनी हैं" (updated copy — see §B.2).

---

## B. Quality Drilldown (supersedes v1.2 §B entirely)

### B.1 Content hierarchy (unchanged from v1.2)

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

### B.2 Header (copy update only)

**Updated count line copy:**

| v1.2 | v1.3 |
|---|---|
| "2 चीज़ें खराब हैं" | "2 चीज़ें सुधारनी हैं" |

Rationale: "खराब" (broken/bad) is negative framing. "सुधारनी हैं" (need improvement) is action-oriented and matches the pull model. Applies to header count line AND chip count text.

All other header spec unchanged from v1.2.

---

### B.3 P15 Visibility Window Banner (updated)

Shown only when P15 window active. Always above Primary Failing Metrics section.

```
┌─ [bg.urgent] ───────────────────────────┐
│  Self-Correction Window                  │  ← H1 (no emoji)
│  State changed: AT_RISK (was COMPLIANT)  │  ← V1
│  15 दिन में सुधार करना है               │  ← V1 (state.warning)
│  "अभी सुधारें"                           │  ← V3
└─────────────────────────────────────────┘
```

**Changes from v1.2:**

| Element | v1.2 | v1.3 |
|---|---|---|
| Title prefix | ⏳ emoji | No emoji |
| Count line inside banner | "[N] चीज़ें खराब हैं" — present | **Removed** — count already in header above |
| Urgency copy | "सुधार का समय चल रहा है" | "15 दिन में सुधार की ज़रूरत है" |
| Background | `bg.urgent` | `bg.urgent` (unchanged — P15 must interrupt) |

**Why count removed from banner:** Header already shows the count. Repeating inside the banner is redundant signal that adds noise without information. Header owns the count. Banner owns the state change + window signal.

**Why emoji removed:** Emoji adds visual alarm without semantic information. The banner's background tint and direct copy are sufficient urgency signals.

**Why "15 दिन में सुधार की ज़रूरत है" not "don't panic":** P15 is the highest urgency signal in the drilldown. It must demand attention — not reassure. "15 दिन में सुधार की ज़रूरत है" is direct and factual. It tells the CSP exactly what they face without being threatening. "Don't panic" framing would be condescending and would reduce signal strength.

**Background kept at `bg.urgent`:** P15 is the only element that should be loud in the drilldown. Downgrading to `bg.caution` reduces the visual interrupt that P15 requires. The visual weight hierarchy (§B.8 below) manages competition — not color reduction.

**Token spec:**

| Element | Token | Color |
|---|---|---|
| Title "Self-Correction Window" | `type.batchCount` (16sp/700) | `text.primary` on `bg.urgent` |
| State change line | `type.body` (14sp/400) | `text.primary` |
| Window copy "15 दिन में सुधार की ज़रूरत है" | `type.body` (14sp/400) | `state.warning` |
| "अभी सुधारें" | `type.bodySmall` (12sp/400) | `text.hint` |
| Background | `bg.urgent` (#FFF3E0) | — |
| Border | 1dp `state.warning` | — |

---

### B.4 Primary Failing Metrics Section (updated — max 2, no recovered sub-section)

Rendered only when `failing_metric_count > 0`. Must be above fold on open.

**Change from v1.2:** Max items reduced from 3 to **2**. Two failing metrics is sufficient to answer "what's wrong." Third metric adds visual weight without meaningful additional clarity. Remaining failing metrics visible in domain blocks below.

**Change from v1.2:** "अभी ठीक हुआ" sub-section removed from this location. Moved inside domain blocks (see §B.5).

#### Section header

```
[⚠] ध्यान देने वाली चीज़ें
```

| Element | Implementation | Token | Color |
|---|---|---|---|
| Leading icon | Material Icon: `warning_amber` 16dp | — | `state.warning` (AT_RISK) / `state.negative` (NON_COMPLIANT) |
| Label "ध्यान देने वाली चीज़ें" | WiomLabels key `quality.primary.sectionHeader` | `type.batchCount` (16sp/700) | `text.primary` |
| Gap icon → label | 8dp | — | — |

**Icon color rule:** Matches composite state — `state.warning` for AT_RISK, `state.negative` for NON_COMPLIANT. Aligns with Earnings and Connections drilldown section header patterns.

16dp above first metric row. 16dp below P15 banner or drilldown header (whichever precedes it).

#### Metric rows

Each item in `primary_failing_metrics` array (max 2 items rendered):

```
┌─────────────────────────────────────────┐
│  समय पर समाधान                          │  ← metric label
│  87.3%  →  ≥90%  ↓                      │  ← value · threshold · trend
│  लंबे समय से खराब                        │  ← duration_label (SUSTAINED only)
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  अपटाइम                                 │  ← metric label
│  93.1%  →  ≥95%  →                      │  ← value · threshold · trend
│  अभी गिरा है (अभी गिना नहीं गया)        │  ← duration_label (RECENT)
└─────────────────────────────────────────┘
```

#### Per-metric row — icon implementation spec (replaces v1.2 §B.4 token table)

Engineers must use the following icon implementations. Do NOT use literal Unicode text characters for state signals.

| Element | Implementation | Composable / Icon | Size | Color |
|---|---|---|---|---|
| Metric label | Text (WiomLabels resolved) | — | `type.batchCount` (16sp/700), `text.primary` | — |
| Current value | Text (exact float) | — | `type.body` (14sp/400), `text.primary` | — |
| Value → threshold separator | **Icon** | `Icons.Filled.ArrowForward` | 14dp | `text.secondary` |
| Threshold qualifier ≥ / ≤ | **Plain text string** — keep as text (mathematical operator, not state signal) | — | `type.body` (14sp/400) | `text.secondary` |
| Threshold value | Text | — | `type.body` (14sp/400), `text.secondary` | — |
| Trend IMPROVING | **Icon** | `Icons.Filled.TrendingUp` | 16dp | `state.positive` |
| Trend STABLE | **Icon** | `Icons.Filled.TrendingFlat` | 16dp | `text.secondary` |
| Trend DECLINING | **Icon** | `Icons.Filled.TrendingDown` | 16dp | `state.warning` |
| PASS prefix in domain block | **StateIcon composable** | `StateIcon(COMPLIANT)` | 16dp | `state.positive` |
| Duration label | Text (WiomLabels resolved) | — | `type.bodySmall` (12sp/400) | See duration table |

**Explicit text-character replacements (DO NOT use these):**

| Character | Do NOT use | Use instead |
|---|---|---|
| ✓ (U+2713) | As PASS prefix | `StateIcon(COMPLIANT)` composable |
| → between value and threshold | As text | `Icons.Filled.ArrowForward` 14dp |
| ↑ for trend | As text | `Icons.Filled.TrendingUp` 16dp |
| → for stable trend | As text | `Icons.Filled.TrendingFlat` 16dp |
| ↓ for trend | As text | `Icons.Filled.TrendingDown` 16dp |

**≥ and ≤ are the only permitted text characters** for non-label, non-value content. These are mathematical operators, not state signals — plain text is correct and consistent.

**Duration label colors** (unchanged from v1.2):

| duration_label | Hindi copy | Color |
|---|---|---|
| SUSTAINED | लंबे समय से खराब | `state.warning` |
| RECENT | अभी गिरा है (अभी गिना नहीं गया) | `text.hint` |

**WiomLabels key mapping** (unchanged from v1.2):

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

#### Overflow line (updated)

If `additional_failing_count > 0` OR if `primary_failing_metrics` has more than 2 items:

```
+2 और समस्याएं — नीचे देखें
```

`type.bodySmall` (12sp/400), `text.secondary`. Not tappable.

**Overflow count formula:** `additional_failing_count` + (items in array beyond position 1). Server sends `additional_failing_count` for metrics not in the array. Frontend adds any array items beyond index 1 that were not rendered.

#### Spacing and dividers (unchanged from v1.2)

- 12dp between metric rows
- 16dp between section header and first row
- 0.5dp `stroke.primary` divider between primary section and domain blocks

---

### B.5 Domain Blocks (updated — recovered metrics moved here)

Fixed order: **II → SS → SR → CE. Always. Never reordered.**

Domain block header, pass/fail count, expansion default rule, compact mode rule: all unchanged from v1.2 §B.5.

#### Domain block expanded — updated to include recovered metrics

Each expanded domain shows both its metrics AND any recently recovered metrics for that domain:

```
┌─────────────────────────────────────────┐
│  सर्विस रिज़ॉल्यूशन   ⚠  1/2      ▾    │  ← domain header
│                                          │
│  समय पर समाधान                          │  ← FAIL metric (compact — shown in primary)
│  87.3%  →  ≥90%  ↓                      │  ← no duration_label (compact mode)
│                                          │
│  अनसुलझी शिकायतें                        │  ← PASS metric
│  ✓  2  →  ≤5  →                         │  ← lighter styling
│                                          │
│  ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─   │  ← dashed divider (if recovered present)
│  ✓ समय पर इंस्टॉल  ठीक हो गया          │  ← recovered metric (if applicable)
└─────────────────────────────────────────┘
```

**Recently recovered placement rule:**

- Show recovered metrics for a domain ONLY inside that domain's expanded block
- Dashed divider (0.5dp `stroke.secondary`, dashed) separates metric rows from recovered rows
- Recovered row format: ✓ [metric label]  [copy:metric.recovered] — "ठीक हो गया"
- Recovered row styling: `text.secondary` for label, `state.positive` for ✓ and "ठीक हो गया"
- Renders for one cycle only — stateless render, no client tracking
- If domain is collapsed: recovered metrics not visible (inside collapsed block)

**Why moved from top-level to domain block:** Recovered metrics are contextual to their domain — a CSP seeing "समय पर इंस्टॉल ठीक हो गया" inside the Installation Integrity block understands it immediately. At the top level it was a floating signal with no context anchor.

---

### B.6 Recovery Block (updated — G-02 resolved)

Shown only when composite = RECOVERY. Below domain blocks.

```
┌─────────────────────────────────────────┐
│  [↑] वापसी जारी है                      │  ← H1 + StateIcon (state.info)
│  0 metrics अभी खराब नहीं हैं            │  ← V1
│  3 में से 2 अच्छे windows पूरे हुए      │  ← V1
│  किसी metric के खराब होने पर reset होगा  │  ← V2 (text.secondary)
└─────────────────────────────────────────┘
```

**All 4 labels now in Hindi — G-02 resolved, not deferred:**

| Label | Hindi copy | WiomLabels key |
|---|---|---|
| Block title | "वापसी जारी है" | `quality.recovery.title` |
| Metric status (0 failing) | "0 metrics अभी खराब नहीं हैं" | `quality.recovery.metricsOk` |
| Window progress | "[N] में से [M] अच्छे windows पूरे हुए" | `quality.recovery.windowProgress` |
| Reset warning | "किसी metric के खराब होने पर reset होगा" | `quality.recovery.resetWarning` |

**StateIcon:** Block title uses StateIcon `trending_up` 16dp at `state.info` — not text character ↑.

**Data sources:** `failing_metric_count` for metric status line. Server-sent `recovery_windows_completed` and `recovery_windows_required` for window progress line.

---

### B.7 Pattern Signal (unchanged from v1.2)

**Prerequisite investigation before build:** Confirm when `has_persistent_issue` fires. Expected: P17 counter active for any domain (CSP has been AT_RISK for multiple consecutive cycles). If actual trigger is broader (fires on any single failure), needs product decision on whether signal adds value or noise. Confirm with Satyam before engineering builds this component.

---

### B.8 Visual Weight Hierarchy (NEW — core addition in v1.3)

**Rule:** Only ONE section in the drilldown is high-intensity at any time. When a high-intensity section is present, all other sections reduce to medium or light intensity. This prevents simultaneous competition across sections.

**Intensity levels:**

| Level | Meaning | Visual treatment |
|---|---|---|
| HIGH | Primary signal — demands attention | Full color, strong contrast, prominent sizing |
| MEDIUM | Supporting signal — available, not competing | Reduced contrast, standard sizing |
| LIGHT | Context — scannable, not competing | `text.secondary` or `text.hint`, reduced sizing |

**Intensity assignment by state:**

#### When P15 is active:

| Section | Intensity | Treatment |
|---|---|---|
| P15 banner | HIGH | `bg.urgent`, full color, full text |
| Primary failing metrics | MEDIUM | Render normally but section header in `text.secondary` (not `text.primary`) |
| Domain blocks | LIGHT | Domain headers in `text.secondary`. State icons still colored. Counts in `text.hint`. |
| Recovery / Pattern / How Quality Works | LIGHT | `text.secondary` throughout |

**Rationale:** When P15 is active, the correction window is the primary signal. Everything else supports it, not competes with it.

#### When P15 is NOT active (normal AT_RISK / NON_COMPLIANT):

| Section | Intensity | Treatment |
|---|---|---|
| Primary failing metrics | HIGH | Full color, section header in `text.primary` |
| Domain blocks | MEDIUM | Domain headers in `text.primary`. Standard rendering. |
| Pattern signal (if present) | LIGHT | Muted treatment as specified in B.7 |
| Recovery / How Quality Works | LIGHT | `text.secondary` throughout |

#### When composite = COMPLIANT or RECOVERY:

| Section | Intensity | Treatment |
|---|---|---|
| Domain blocks | MEDIUM | Standard rendering — one domain expanded |
| Recovery block (if RECOVERY) | HIGH | `state.info` color, full text |
| All others | LIGHT | `text.secondary` |

**Implementation note:** Intensity affects color tokens only — not layout, not visibility, not sizing. A LIGHT section is still fully present and readable. It simply does not compete visually with the HIGH section.

**Invariant:** If no P15 is active AND failing_metric_count = 0 (COMPLIANT), no section is HIGH. Drilldown is calm throughout — MEDIUM for open domain, LIGHT for everything else.

---

### B.9 Cross-links (unchanged from v1.2)

---

## C. Component Updates

### C.1 Updated: DomainCard (add recovered metrics)

**Change from v1.2:** DomainCard expanded state now accepts `recovered_metrics[]` array per domain from the surface contract. Renders recovered metric rows below a dashed divider inside the expanded block. See §B.5 for full spec.

**New input:** `recovered_metrics`: Array of MetricObject — metrics that were FAIL last cycle, PASS this cycle, within this domain. Empty array = no recovered rows rendered.

### C.2 Updated: MetricRow (unchanged inputs, new intensity_level input)

**New input:** `intensity_level`: Enum (HIGH / MEDIUM / LIGHT) — drives color token selection per §B.8 hierarchy. Defaults to HIGH if not provided.

### C.3 PatternSignal (unchanged from v1.2)

### C.4 RecoveredMetricRow (moved — no longer top-level)

Now rendered exclusively inside DomainCard expanded state. Component spec unchanged. Location: inside domain block below dashed divider.

---

## D. Updated Behavioral Invariants

Replaces D section from v1.2. Changes marked NEW or UPDATED:

| # | Invariant | Status |
|---|---|---|
| Q-01 | Metric-first explanation. Primary failing metrics above fold. | Unchanged |
| Q-02 | Server-sorted metrics. No client sort. | Unchanged |
| Q-03 | Count on chip only when degraded. | Unchanged |
| Q-04 | Domain blocks secondary to primary failing metrics section. | Unchanged |
| Q-05 | SUSTAINED vs RECENT distinction preserved. | Unchanged |
| Q-06 | Exact values. No rounding. | Unchanged |
| Q-07 | Pattern signal is stateless. | Unchanged |
| Q-08 | Navigation links are not CTAs. | Unchanged |
| Q-09 | Recently recovered is stateless. | Unchanged |
| Q-10 | Metric labels from WiomLabels only. | Unchanged |
| Q-11 | **Only one HIGH-intensity section at a time.** When P15 active: P15 = HIGH, metrics = MEDIUM, domains = LIGHT. When no P15: metrics = HIGH, domains = MEDIUM. See §B.8. | NEW |
| Q-12 | **Max 2 primary failing metrics rendered.** Third and beyond visible in domain blocks only. | NEW |
| Q-13 | **Recovered metrics render inside domain blocks only.** Never as a top-level section. | NEW |
| Q-14 | **P15 banner has no count line.** Count lives in header only. Banner owns state change signal. | NEW |
| Q-15 | **No emoji in P15 banner title.** Background tint + direct copy are sufficient urgency signals. | NEW |
| Q-16 | **P15 color stays `bg.urgent`.** P15 is the highest urgency signal. Color must not be softened. | NEW |

---

## E. Updated Validation Checklist

Replaces E section from v1.2. New checks added, unchanged checks retained:

| # | Check |
|---|---|
| Q-1 | Quality chip shows issue count when AT_RISK or NON_COMPLIANT |
| Q-2 | Quality chip shows state icon only when COMPLIANT or RECOVERY |
| Q-3 | Drilldown header shows "[N] चीज़ें सुधारनी हैं" (not "खराब हैं") |
| Q-4 | Primary failing metrics section appears above fold on open |
| Q-5 | Primary section absent when failing_metric_count = 0 |
| Q-6 | Metric rows render in received array order (no client sort) |
| Q-7 | SUSTAINED metrics: "लंबे समय से खराब" in state.warning |
| Q-8 | RECENT metrics: "अभी गिरा है (अभी गिना नहीं गया)" in text.hint |
| Q-9 | Domain headers show pass/fail count (e.g. "1/2") only — no state icon char in trailing text |
| Q-10 | Asterisk and footnote shown when unavailable_count > 0 |
| Q-11 | Domain blocks appear below primary section |
| Q-12 | Expanded domain shows 2 metric rows with value, threshold, trend |
| Q-13 | PASS metric rows rendered in text.secondary (lighter) |
| Q-14 | Pattern signal shows "यह समस्या लंबे समय से चल रही है" when has_persistent_issue true |
| Q-15 | Pattern signal absent when has_persistent_issue false |
| Q-16 | No cycle count, no timing in pattern signal |
| Q-17 | eligible_below_floor link text-only styling |
| Q-18 | eligible_below_floor link absent when composite ≠ COMPLIANT |
| Q-19 | current_value rendered exact — not rounded |
| Q-20 | All metric labels resolved via WiomLabels — no hardcoded strings |
| Q-21 | Recovered metrics render inside domain block only — not as top-level section |
| Q-22 | Recovered metrics absent when recently_recovered_metrics empty for that domain |
| Q-23 | Domain order fixed: II → SS → SR → CE |
| Q-24 | P15 banner has NO count line — count in header only |
| Q-25 | P15 banner title has NO emoji |
| Q-26 | P15 banner background is bg.urgent — not bg.caution |
| Q-27 | When P15 active: primary metrics section header in text.secondary (MEDIUM intensity) |
| Q-28 | When P15 active: domain block headers in text.secondary (LIGHT intensity) |
| Q-29 | When no P15: primary metrics section header in text.primary (HIGH intensity) |
| Q-30 | Max 2 metric rows rendered in primary section |
| Q-31 | Overflow line shows correct count (additional_failing_count + unrendered array items) |
| Q-32 | Domain expansion matches top item in primary_failing_metrics[0] |
| Q-33 | Metrics shown in primary section render in compact form in domain (no duration_label) |
| Q-34 | Recovery block renders all 4 WiomLabels keys correctly: `quality.recovery.title`, `quality.recovery.metricsOk`, `quality.recovery.windowProgress`, `quality.recovery.resetWarning` — all in Hindi, no English strings |
| Q-35 | Above-fold verified on budget Android device (CSP persona device class) |

---

## F. What NOT to Build (updated)

All items from v1.2 retained. Additions:

- No emoji in P15 banner title or any drilldown section title
- No "अभी ठीक हुआ" as a top-level section — recovered metrics go inside domain blocks only
- No more than 2 metric rows in the primary failing metrics section
- No count line inside P15 banner — count belongs in header only
- No simultaneous HIGH-intensity styling on multiple sections — one loud signal at a time
- No `bg.caution` on P15 banner — `bg.urgent` is required
- No state icon character in domain trailing text — StateIcon composable + count only

---

## G. Open Items (non-blocking)

| # | Item | Owner | Priority |
|---|---|---|---|
| G-01 | Pattern Signal (`has_persistent_issue`) trigger confirmation — verify fires on P17 counter active, not any failure | Satyam + Product | Before build |
| G-02 | ~~Recovery block copy~~ | ~~Copy Agent~~ | **RESOLVED in v1.3** — all 4 labels now in Hindi with WiomLabels keys (see §B.6) |
| G-03 | Surface contract update — `recovered_metrics[]` per domain needed in payload | Backend | Before build |

---


---

## H. Engineering Implementation Note — DrilldownBlock Pattern

**Context:** The three other drilldowns (Connections, Earnings, Exposure) use `DrilldownBlock` as their structural container for every section. Quality drilldown must follow the same pattern for component consistency.

**Rule:** Every named section in this spec maps to a `DrilldownBlock` instance. The content hierarchy defined in §B.1 is implemented as a vertical stack of `DrilldownBlock` components. Quality does not introduce new structural primitives — it uses the same container system as the other three drilldowns.

**Section → DrilldownBlock mapping:**

| Section | DrilldownBlock variant | Notes |
|---|---|---|
| P15 Visibility Window Banner | `DrilldownBlock.alert` | Background tint override: `bg.urgent`. Not collapsible. |
| Primary Failing Metrics | `DrilldownBlock.standard` | Header "ध्यान देने वाली चीज़ें". Not collapsible. Contains MetricRow children. |
| Domain block (each of 4) | `DrilldownBlock.collapsible` | Header = domain name + StateIcon + count. Expand/collapse per §B.5 rules. |
| Recovery block | `DrilldownBlock.standard` | Conditional. Not collapsible. |
| Pattern Signal | `DrilldownBlock.accent` | Left accent border variant. Not collapsible. |
| How Quality Works | `DrilldownBlock.collapsible` | Always collapsed by default. |

**What is NOT a structural change:** The content inside each DrilldownBlock — the metric-first hierarchy, visual weight rules, max-2 metric cap, compact mode, domain expansion logic — is all governed by Quality OS v1.15 and this spec. DrilldownBlock is a container. Content decisions are not negotiable via a structural refactor.

**If DrilldownBlock needs extension:** P15 banner requires `bg.urgent` background tint — this may need a new `DrilldownBlock.alert` variant if it doesn't exist. This is a component extension, not a spec change. Engineering team to confirm variant exists or create it.

**StateIcon usage:** StateIcon composable is used for all state signals in Quality drilldown — chip, domain headers, recovery block. No text-character state icons anywhere. This is already consistent with the other drilldowns.

**WiomLabels / Copy Agent:** All strings in Quality drilldown resolve via WiomLabels.get() or Copy Agent keys. No hardcoded strings. Consistent with other drilldowns.

**Summary:** Quality drilldown uses the same structural system as the other three. The content it puts inside that system is different because Quality OS v1.15 has different data requirements. Pattern consistency = structural container. Content decisions are not affected by this note.


---

*Assurance Strip Visual Spec Amendment v1.3 — Quality Drilldown (M-SD-03) only*
*April 2026 — Wiom Internal — LOCKED*
*Parent: v1.0 | Previous: v1.2 (superseded by this file)*
*Depends on: Quality OS v1.15 + SC-QD-A-01*
*Key changes from v1.2: visual weight hierarchy, max 2 primary metrics, recovered metrics inside domains, P15 copy + emoji fix, count removed from P15 banner, copy softened to "सुधारनी हैं", P15 window copy "सुधार की ज़रूरत है", DrilldownBlock implementation note, MetricRow uses StateIcon+Material icons (no text chars), Recovery block all-Hindi (G-02 resolved), leading icon on primary section header*
*35 validation checks · 16 invariants · 3 open items*
