# CSP APP — Assurance Strip Visual Spec
## Amendment v1.2 — Exposure Drilldown (M-SD-04) Only
### Status: LOCKED

**Date:** April 13, 2026
**Parent spec:** Assurance Strip Visual Spec Amendment v1.1 (LOCKED, April 2026)
**Supersedes:** v1.1 §8.1, §8.4, §8.6 only. All other v1.1 sections unchanged.

**Why this amendment exists:**

v1.1 was architecturally correct (eligibility-first, no territory language). On-device review of the v1.1 implementation surfaced four specific UX issues that trace back to unresolved tensions in the v1.1 copy and layout:

1. **Header and eligibility block repeat the same state text.** v1.1 §8.1 header shows `नया काम — मिल सकता है` while §8.3 eligibility block shows `✓ नया काम मिल सकता है`. The same words appear 20 pixels apart. One is noise.

2. **Bar has no context label and contradicts the eligibility block.** At 86% utilization, v1.1 §8.4 specs the bar as `state.warning` orange. But the eligibility block above says `✓ नया काम मिल सकता है` (positive, green). Green-then-orange signals contradict each other. The CSP cannot reconcile "you're fine" with "warning".

3. **Bar is orphaned — no headroom context.** The bar shows `43 / 50`. The CSP has to compute `50 - 43 - 3(pending) = 4 more can be taken` mentally. The most actionable number is the hardest to find.

4. **Connection Change Signal semantically ambiguous.** v1.1 copy "5 और connections मिल सकते हैं — अच्छी quality की वजह से" reads as present-tense availability ("5 more are available"). But the underlying data is a past event ("max grew by 5 at last calibration, from 45 to 50"). CSPs read it as "5 free slots" and get confused when they see `43/50` (which would suggest 7 free slots).

v1.1 was correct in direction but these four issues made the drilldown feel inconsistent on device. v1.2 resolves them.

---

## Changes from v1.1 (summary)

| # | Change | Type | Section |
|---|---|---|---|
| 1 | Header state word removed from §8.1 | Structure | §8.1 |
| 2 | New "headroom line" added above bar in §8.4 — primary action answer | Structure | §8.4 |
| 3 | Bar color neutralized — removed threshold band coloring (`state.warning`/`state.negative`) | Visual | §8.4 |
| 4 | Bar height reduced 8dp → 6dp (de-emphasis) | Visual | §8.4 |
| 5 | Connection Change Signal inlined into count line as `↑+5` / `↓-3` — no separate Layer 1 block | Structure | §8.4 + §8.6 |
| 6 | Copy rewrite: "5 और connections मिल सकते हैं" → **"Limit +5 बढ़ी — अच्छी quality की वजह से"** (past tense, unambiguous) | Copy | §8.6 |
| 7 | "और connections कैसे मिलते हैं?" uses default DrilldownBlock styling (not custom body/secondary override) for consistency with Quality drilldown's "How Quality Works" | Consistency | §8.7 |

**What does NOT change from v1.1:** Content hierarchy order, eligibility block structure (§8.3), blocked reason block (§8.5 logic), cap_reason enum handling, multi-locality approach (§8.8), language rules (no zone/area/cap/territory), surface contract fields, cross-link behavior to Quality drilldown, all invariants E-01 through E-10 (amended below), educational section body text.

---

## B.1 Header (supersedes v1.1 §8.1)

**Changed from v1.1:** State word removed. Header shows only the chip label.

```
[📍] नया काम
```

**Why removed:** The eligibility block (§8.3) is the primary answer to "can I get new work?". It uses large, colored, prominent typography (`batchCount` 16sp/700, `state.positive` or `state.negative`). When the header also shows a shortened version of the same state word 20 pixels above it, the CSP sees the same information twice. This is noise, not redundancy — noise because both versions use different wording, reducing scan clarity rather than reinforcing it.

**Token spec:**

| Element | Implementation | Token | Color |
|---|---|---|---|
| Header icon | `Icons.Filled.LocationOn` | 20dp | `text.secondary` |
| Header label | WiomLabels key `exposure.header.label` → "नया काम" | `type.batchCount` (16sp/700) | `text.primary` |

The `ChipDrilldownSheet` composable's `headerState` parameter should be passed as empty string (or null) for Exposure. The state communication happens entirely in §8.3 eligibility block below.

---

## B.4 Utilization Block (supersedes v1.1 §8.4)

Always present. Below the eligibility block. The bar is now a **pure positional indicator**, not an alert.

### B.4.1 Layout — three-tier hierarchy

```
┌──────────────────────────────────────────────┐
│  अभी 4 connections और ले सकते हैं            │  ← HEADROOM (action layer)
│                                               │
│  [████████░░░]  43 / 50  ↑+5                 │  ← POSITION (context layer)
└──────────────────────────────────────────────┘
```

**Three signals, distinct purposes:**

1. **Headroom line** (action) — "You can take N more connections right now". The most actionable number. Above the bar, higher visual weight.
2. **Positional bar + count** (context) — Visual anchor showing "where you are relative to your limit". Neutral colored.
3. **Inline change marker** (history) — Small `↑+5` or `↓-3` next to the count. Shows what changed at last calibration. Low emphasis.

### B.4.2 Headroom Line (NEW in v1.2)

**Primary action layer.** Answers the CSP's actual follow-up question after reading eligibility: "cool, I'm eligible — how many can I actually take right now?"

**Copy:**

```
अभी {count} connections और ले सकते हैं
```

Where `{count} = max_connections - active_count - pending_count`.

**Edge cases:**

| Condition | Copy |
|---|---|
| `headroom > 0` | "अभी {count} connections और ले सकते हैं" |
| `headroom == 0` | "अभी और connections नहीं ले सकते" |
| `headroom < 0` (over-committed) | "अभी और connections नहीं ले सकते" (same as zero case — defensive) |
| `max_connections == 0` (new CSP) | Hide headroom line entirely (use edge state from §8.9 instead) |

**Token spec:**

| Element | Token | Color |
|---|---|---|
| Headroom text | `type.batchCount` (16sp/700) | `text.primary` |
| Gap to bar below | `space.sm` (8dp) | — |

**Why `batchCount` not `body`:** This is the primary action answer after the eligibility gate. It deserves the same weight as the eligibility block text — both are hero statements. Using `body` (14sp/400) would demote it visually and reduce glanceability.

**WiomLabels key:** `exposure.utilization.headroom` → `{"hi": "अभी {count} connections और ले सकते हैं", "en": "You can take {count} more connections right now"}`

### B.4.3 Bar — neutralized (UPDATED)

**Changed from v1.1:** Removed threshold-based fill color (`state.positive`/`state.warning`/`state.negative`). The bar is now **a single neutral fill color regardless of load ratio**.

**Why:** Alert signaling belongs in the eligibility block. A bar colored by thresholds creates competing alerts. If the eligibility block says "green, you're fine" and the bar says "orange, warning", the CSP cannot reconcile them. v1.1 Principle 5 ("Bar is visual anchor for utilization context only. Not the primary signal") explicitly says the bar is context — but the threshold coloring made it a loud signal. v1.2 resolves this tension by making the bar visually what v1.1 intended it to be conceptually.

**Token spec:**

| Element | Value |
|---|---|
| Bar height | **6dp** (was 8dp — de-emphasized) |
| Bar background | `stroke.primary` (#E8E4F0) |
| Bar fill color | **`stroke.neutral.secondary` (#D7D3E0) — single color regardless of load** |
| Bar width proportional to | `(active_count + pending_count) / max_connections` |
| Bar radius | 3dp (scaled with height) |
| Count label | "{active} / {max}" — unchanged from v1.1 |
| Count label token | `type.body` (14sp/400), `text.secondary` |
| Inline change marker | `↑+{count}` or `↓-{count}` — see §B.6 |
| Gap bar → count | `space.sm` (8dp) |

**Critical:** Bar width formula includes pending. v1.1 used `active / max`. v1.2 uses `(active + pending) / max` because install-pending connections count toward the limit per v1.1 §8.4 ("Install pending भी count होते हैं"). The bar should reflect the same math the headroom line uses.

### B.4.4 Inline Change Marker (UPDATED — moved from §8.6)

**Changed from v1.1:** The standalone Connection Change Signal line (v1.1 §8.6) is removed. The change is now inlined as a small marker next to the count:

```
43 / 50  ↑+5
```

**Marker spec:**

| State | Display | Icon | Color |
|---|---|---|---|
| EXPANDED | `↑+{count}` | `Icons.Filled.TrendingUp` 14dp | `state.positive` |
| CONTRACTED | `↓-{count}` | `Icons.Filled.TrendingDown` 14dp | `state.warning` |
| UNCHANGED | Not shown | — | — |

**Token spec for marker:**

| Element | Token | Color |
|---|---|---|
| Icon | 14dp (smaller than 16dp used in v1.1 standalone) | Per state above |
| Count text | `type.bodySmall` (12sp/400) | Per state above |
| Gap count → marker | `space.xs` (4dp) |

**Why inlined not separate line:** The change IS about the number. Putting the `↑+5` right next to `43/50` makes the context instant and unambiguous. A separate line of text describing the change in words creates a separate cognitive event and (per the v1.1 issue) is semantically ambiguous ("+5 available" vs "+5 happened").

### B.4.5 Layer 2 — expanded details (unchanged content, updated copy for change signal)

Tap the utilization block to expand. Layer 2 content is unchanged from v1.1 in principle, with one addition: the full change signal copy is now shown HERE (not on Layer 1).

```
Active: 43 · Install pending: 3
कम से कम 30 connections हमेशा मिलेंगे
Mar 20 को update हुआ
Install pending भी count होते हैं
Limit +5 बढ़ी — अच्छी quality की वजह से        [only when connection_change_direction != UNCHANGED]
```

**Layer 2 tokens unchanged from v1.1.** New field below:

| Element | Token | Color |
|---|---|---|
| Change signal expanded copy | `type.bodySmall` (12sp/400) | `state.positive` (EXPANDED) / `state.warning` (CONTRACTED) |

---

## B.6 Connection Change Signal (supersedes v1.1 §8.6)

**Changed from v1.1:** No longer a standalone Layer 1 block. Split into two representations:

1. **Inline marker** next to the count in the utilization block (Layer 1) — see §B.4.4
2. **Full explanation** in Layer 2 expanded details — see §B.4.5

### B.6.1 Copy (UPDATED — past tense, unambiguous)

**v1.1 copy (deprecated):**
- EXPANDED: "5 और connections मिल सकते हैं — अच्छी quality की वजह से"
- CONTRACTED: "3 connections कम हुए — quality सुधारने पर वापस मिलेंगे"

**v1.2 copy:**
- EXPANDED: **"Limit +{count} बढ़ी — अच्छी quality की वजह से"**
- CONTRACTED: **"Limit -{count} कम हुई — quality सुधारने पर वापस मिलेगी"**

**Rationale:**

v1.1 used "मिल सकते हैं" (can be obtained) which reads as **present-tense availability**. A CSP seeing `43/50` then reading "5 और connections मिल सकते हैं" interprets it as "5 free slots". But `50 - 43 = 7` free slots (or `50 - 43 - 3 = 4` with pending), not 5. The math doesn't match the reading, so the CSP loses trust in either the number or the claim.

v1.2 uses **"बढ़ी"** (past perfect: "has grown"). This unambiguously frames the event as historical — your limit grew, from (implicitly) 45 to 50. It doesn't claim anything about present availability (that's the headroom line's job).

**Why "Limit" and not "सीमा":** "Limit" is a technical loanword that the spec already permits (alongside "Active", "Install pending"). It is short, precise, and CSPs already understand it in the context of connection limits. The Hindi word "सीमा" would be fine but feels formal; "Limit" matches the conversational register of the other copy in this drilldown.

**Symmetric forward action path (CONTRACTED only):** The suffix "quality सुधारने पर वापस मिलेगी" (improve quality to regain it) is forward-looking — it tells the CSP the path to recovery. Preserved from v1.1.

### B.6.2 WiomLabels key updates

| Key | v1.1 (deprecated) | v1.2 (current) |
|---|---|---|
| `exposure.change.expanded` | "{count} और connections मिल सकते हैं — अच्छी quality की वजह से" | "Limit +{count} बढ़ी — अच्छी quality की वजह से" |
| `exposure.change.contracted` | "{count} connections कम हुए — quality सुधारने पर वापस मिलेंगे" | "Limit -{count} कम हुई — quality सुधारने पर वापस मिलेगी" |

---

## B.7 "और connections कैसे मिलते हैं?" (minor update)

Content unchanged from v1.1 §8.7. Only rendering changed:

**Changed from v1.1:** In the v1.1 implementation, this section used custom `DrilldownBlock` styling (`titleStyle = body`, `titleColor = textSecondary`). For consistency with Quality drilldown's analogous "How Quality Works" section which uses **default** `DrilldownBlock` styling (`batchCount` 16sp/700, `text.primary`), Exposure must use the same defaults.

**Rationale:** Both sections serve the same purpose — always-last, always-collapsed, educational section explaining the underlying system model. They should look identical across drilldowns. v1.1's custom styling was an oversight; v1.2 corrects it.

Body content and cross-link unchanged from v1.1 §8.7.

---

## Updated Behavioral Invariants

All v1.1 invariants E-01 through E-10 retained. Amendments and additions:

| # | Invariant | Status |
|---|---|---|
| E-01 | **Eligibility first.** | Unchanged |
| E-02 | **No territory language.** | Unchanged |
| E-03 | **Bar scale is `(active + pending) / max_connections`.** (v1.2 clarification: includes pending) | Updated |
| E-04 | **Connection counts not percentages.** | Unchanged |
| E-05 | **CAPACITY_SPLIT never surfaces.** | Unchanged |
| E-06 | **cap_reason drives blocked copy.** | Unchanged |
| E-07 | ~~Connection change surfaces on Layer 1 as standalone block.~~ → **Connection change surfaces as inline marker next to count on Layer 1; full explanation in Layer 2.** | Superseded |
| E-08 | **Cross-link to Quality only when QUALITY_GATE or at-cap.** | Unchanged |
| E-09 | **"और connections कैसे मिलते हैं?" always present, always collapsed, always last, uses default DrilldownBlock styling.** | Updated — added styling requirement |
| E-10 | **Zero CTAs.** | Unchanged |
| E-11 | **Header shows chip label only — no state word.** State communication happens in eligibility block. | NEW |
| E-12 | **Headroom line is primary action layer.** Above the bar, `batchCount` weight. Computed as `max - (active + pending)`. | NEW |
| E-13 | **Bar fill color is neutral.** No threshold band coloring. Single fill color regardless of load. Alert signaling belongs in eligibility block. | NEW |
| E-14 | **Connection change copy uses past tense ("बढ़ी" / "कम हुई"), not present-tense availability ("मिल सकते हैं").** | NEW |

---

## Updated Validation Checklist

All v1.1 checks E-1 through E-16 retained where not superseded. New checks:

| # | Check | Status |
|---|---|---|
| E-1 | Eligibility line appears above bar on open | Unchanged |
| E-2 | Bar width proportional to `(active + pending) / max_connections` | Updated (includes pending) |
| E-3 | Connection count shown as "43/50" — no percentage label | Unchanged |
| E-4 | No "zone", "area", "cap", "territory" in any visible text | Unchanged |
| E-5 | QUALITY_GATE state shows cross-link to Quality drilldown | Unchanged |
| E-6 | REVOKED state shows support contact only — no Quality cross-link | Unchanged |
| E-7 | CAPACITY_SPLIT renders same as DEMAND_LOW | Unchanged |
| E-8 | INFRASTRUCTURE_LIMIT shows "आपका network overload है" copy | Unchanged |
| E-9 | ~~Connection change signal visible on Layer 1 as standalone line~~ | Superseded |
| E-10 | Connection change absent when UNCHANGED | Unchanged |
| E-11 | "और connections कैसे मिलते हैं?" always collapsed by default | Unchanged |
| E-12 | No English status words (Eligible, Suspended, Revoked) in any visible text | Unchanged |
| E-13 | Floor shown as "कम से कम [N] connections हमेशा मिलेंगे" — not "Cap floor: N" | Unchanged |
| E-14 | ZC-A or any routing classification absent from CSP view | Unchanged |
| E-15 | Multi-locality: worst-state locality expanded, others collapsed (v2 only) | Unchanged |
| E-16 | Locality name shown without "zone" word for multi-locality CSPs (v2 only) | Unchanged |
| E-17 | Header shows only "नया काम" — no state word suffix | NEW |
| E-18 | Headroom line "अभी {count} connections और ले सकते हैं" appears above bar | NEW |
| E-19 | Headroom count formula: `max - (active + pending)` | NEW |
| E-20 | Headroom line hidden when `max_connections == 0` (new CSP state) | NEW |
| E-21 | Bar fill color is `stroke.neutral.secondary` (#D7D3E0) regardless of load | NEW |
| E-22 | Bar height is 6dp (not 8dp) | NEW |
| E-23 | Connection change shown as inline marker `↑+5` or `↓-3` next to count — not as standalone line | NEW |
| E-24 | Connection change marker icon 14dp, text `bodySmall` (12sp/400) | NEW |
| E-25 | Connection change copy uses "Limit +5 बढ़ी" (past tense) — not "5 और connections मिल सकते हैं" | NEW |
| E-26 | Layer 2 expanded details include full change signal copy when direction != UNCHANGED | NEW |
| E-27 | "और connections कैसे मिलते हैं?" DrilldownBlock uses default `batchCount` + `textPrimary` (no custom override) | NEW |

---

## What NOT to Build (updated)

All v1.1 "What NOT to Build" items retained. Additions:

- **No state word in header.** v1.2 removes this explicitly. Do not re-add "मिल सकता है" / "अभी नहीं" / "रुका है" / "बंद है" as a header suffix.
- **No threshold-based bar coloring.** Bar fill is ONE color regardless of load ratio. Do not bring back `state.positive`/`state.warning`/`state.negative` fill bands.
- **No standalone Connection Change Signal block on Layer 1.** The inline marker is the Layer 1 representation. Full copy is in Layer 2 only.
- **No present-tense copy for connection change.** The change is historical — copy must use past tense ("बढ़ी" / "कम हुई"). Do not revert to "मिल सकते हैं" or similar present-tense framing.
- **No custom styling on "और connections कैसे मिलते हैं?" DrilldownBlock.** Use the default `DrilldownBlock` props. This section must visually match Quality's "How Quality Works".

---

## Open Items (carried over from v1.1, plus v1.2 addition)

| # | Item | Owner | Status |
|---|---|---|---|
| EX-V2-01 | Multi-locality rendering (§8.8) | Product + Engineering | Deferred to v2 |
| EX-BE-01..06 | Surface contract fields (cap_reason, max_connections, etc.) | Backend | Tracked in TODO_Backend_Integrations.md |
| EX-BE-07 | Over-committed state surface contract flag — when `active + pending > max_connections`, backend must return an explicit `over_committed: Boolean` flag so the eligibility block can render the correct blocked state. Without this flag, a CSP over their max_connections would see "✓ नया काम मिल सकता है" in the eligibility block while the headroom line simultaneously shows zero — a contradiction. Eligibility block must receive this as a server signal, not compute it client-side. | Backend | Open — must resolve before Exposure drilldown build sign-off |

---

## Language Rules (unchanged)

All v1.1 language rules retained. Reproduced for reference:

| Prohibited | Use instead |
|---|---|
| "Zone" | No replacement — remove the concept entirely |
| "Area" / "इस area में" | No replacement |
| "Cap" (as a word) | "connections मिल सकते हैं" or `max_connections` count |
| "Territory" | No replacement |
| "Capacity split" | Never surfaces to CSP |
| "Room available" / "Filling up" / "Near full" / "At cap" | "43/50" count + headroom line |
| English status words (Eligible, Suspended, Revoked, Authorized) | Hindi equivalents |

**v1.2 addition:** "Limit" is permitted as a technical loanword (not a status word). It means the same in Hindi usage when referring to `max_connections`. Parallel to "Active", "Install pending" which v1.1 already permits.

---

## Summary

v1.2 resolves 4 specific UX issues found in v1.1 on-device implementation:

1. ✓ Header duplication with eligibility block — state word removed from header
2. ✓ Bar coloring contradicting eligibility — bar neutralized, single fill color
3. ✓ Bar lacking context — headroom line added as primary action answer
4. ✓ Change signal ambiguity — inlined as marker + past-tense copy

None of these touch v1.1's architectural decisions: eligibility-first, no territory language, connection counts not percentages, cap_reason drives blocked copy, cross-link to Quality, educational section. v1.2 is a refinement pass, not a restructure.

---

*Assurance Strip Visual Spec Amendment v1.2 — Exposure Drilldown (M-SD-04) only*
*April 13, 2026 — Wiom Internal — LOCKED*
*Parent: v1.1 LOCKED | Supersedes v1.1 §8.1, §8.4, §8.6 only*
*Depends on: Quality OS + parent spec v1.0*
*4 new invariants (E-11..E-14) · 11 new validation checks (E-17..E-27) · 7 summary changes · 0 new open items*
