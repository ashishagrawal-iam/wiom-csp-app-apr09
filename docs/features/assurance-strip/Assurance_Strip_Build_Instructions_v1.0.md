# Assurance Strip — Frontend Build Instructions (v1.0)

**Date:** March 31, 2026
**For:** Frontend engineer (Kotlin/Compose, has Home codebase)
**Scope:** 8 new components + 4 chip renderers + 4 drilldown surfaces

---

## 1. Read These First

| # | File | What you need |
|---|---|---|
| 1 | **CSP App Component Registry v1.0** | §1 tokens. §2 shared components. |
| 2 | **Assurance Strip Visual Spec v1.0** | Strip layout, chip specs, drilldown specs. |
| 3 | **M-SD-01 Connections** | Drilldown: grouped list, recharge states, cross-links. |
| 4 | **M-SD-02 Earnings** | Drilldown: 3 buckets, certainty rules, freshness. |
| 5 | **M-SD-03 Quality** | Drilldown: 4 domains, thresholds, P15 window. |
| 6 | **M-SD-04 Exposure** | Drilldown: per-zone cards, utilization, cap model. |
| 7 | **WiomTokens.kt** | Colors, spacing, typography. |
| 8 | **csp_assurance_strip_labels_v1.0_hi_en.json** | 68 Hindi/English strings. |

---

## 2. What You're Building

A sticky 2×2 chip grid above the Home task feed. 4 chips, all visible. Each opens a read-only bottom sheet drilldown. **Zero actions anywhere.**

### Components (8 new)

| Component | Used for |
|---|---|
| `AssuranceStrip` | Sticky 2×2 grid. Sits above task feed. All 4 chips visible. |
| `ChipComponent` | Shared template: icon + label + value. All 4 chips. |
| `StateIcon` | Shaped icons (✓/⚠/✗/↑) with color. Quality + काम की स्थिति chips. |
| `ChipDrilldownSheet` | Bottom sheet ~85% height. Shared container for all 4 drilldowns. |
| `GroupedConnectionList` | Collapsible groups, lazy load 20 rows, cross-link chevrons. Connections only. |
| `UtilizationBar` | Progress bar with color thresholds. काम की स्थिति drilldown only. |
| `DomainCard` | Metric + threshold + gap per quality domain. Quality drilldown only. |
| `BonusSection` | Tier + rate + gate. No amount. Earnings drilldown only. |

---

## 3. Strip Layout

| Property | Value |
|---|---|
| Position | Sticky. Below app header, above task feed. |
| Scroll | 2×2 equal grid. All 4 visible. No scroll. |
| Chip size | ~170dp wide × ~72dp tall (2×2 grid). All identical. |
| Gap | 8dp between chips |
| Edge padding | 12dp left/right |
| Strip padding | 8dp top/bottom |
| Chip border | 1dp `stroke.primary`, `radius.card` (12dp) |

---

## 4. Chip Rendering

All 4 chips use `ChipComponent`. Same size, same template.

| Chip | Icon | Label | Value | Value type |
|---|---|---|---|---|
| कनेक्शन | `link` (filled) | "कनेक्शन" | `45` | Number, `text.primary` |
| कमाई | `currency_rupee` (filled) | "कमाई" | `₹9,000` | Amount, `text.primary` |
| क्वालिटी | `verified` (filled) | "क्वालिटी" | ✓/⚠/✗/↑ | StateIcon, colored |
| काम की स्थिति | `location_on` (filled) | "काम की स्थिति" | ✓/⚠/✗ | StateIcon, colored |

### StateIcon rendering (Quality + काम की स्थिति)

| State | Shape | Size | Color |
|---|---|---|---|
| Positive | ✓ checkmark | 24dp | `state.positive` |
| Warning | ⚠ triangle | 24dp | `state.warning` |
| Negative | ✗ cross | 24dp | `state.negative` |
| Recovery (Quality only) | ↑ arrow | 24dp | `state.info` |

**Shape carries meaning without color.** Colorblind safe. Sunlight safe.

---

## 5. Drilldown Container (Shared)

| Property | Value |
|---|---|
| Type | Bottom sheet |
| Height | ~85% screen |
| Background | `bg.surface` |
| Top radius | 24dp |
| Handle | 36dp × 4dp, `stroke.secondary` |
| Dismiss | Swipe down, tap overlay, back |
| Overlay | 40% black |
| CTAs | **ZERO** |

### Progressive disclosure (per Component Registry §2 drilldown patterns)

| Rule | Enforcement |
|---|---|
| **ONE expanded block by default** | Worst degraded (Quality), primary (Connections/Earnings), or only block (Exposure). Others collapsed. |
| **▸/▾ on every collapsible block** | ▸ = collapsed (tap to open). ▾ = expanded (tap to close). 12dp, `text.hint`. Without these, blocks look like labels. |
| **Layer 1 = answer** | H1 + State only on collapsed blocks. No metrics, thresholds, breakdowns. |
| **Layer 2 = explanation** | V1 + V2 + V3 on expanded block. Metrics, thresholds, gaps. |
| **Layer 3 = reference** | Always collapsed. `text.secondary` header. Till Date, How Cap Works, Timeline. |

---

## 6. Connections Drilldown

**Performance-critical.** 10-500 connections. Must handle scale.

**Layer 1 (on open):** Group blocks with counts + actionable hints (⚡ X recharge pending). NOT individual rows.
**Layer 2 (tap group):** Individual connection rows. Lazy load 20 per group.

- Groups with actionable items: expanded with hint
- Groups with no action: collapsed (H1 + count only)
- Stable sort within groups (⚡ first, ⚠ second, safe last)
- Cross-link chevron → only if `has_active_task = true` (deterministic destination)
- Pull-to-refresh. Freshness: "Last updated: X" if > 5 min

**Test:** 200+ connections loads in < 1 second on budget Android.

---

## 7. Earnings Drilldown

**Layer 1 (on open):** 3 bucket blocks. Each block: H1 + amount/tier + one-line context.
**Layer 2 (tap block):** Expanded detail (breakdown, bands, gate status).

- Earned block: most prominent (₹ amount as H1 companion)
- Bonus block: tier + gate visible at Layer 1. **No projected amount.** Detail on tap.
- Adjustments block: only shown if > 0
- Till Date: collapsed by default (historical, secondary)
- Comp state banner at top if not FULL (bg tint, not just text)
- Per-section freshness at V2 level

**Certainty rule: no combined total (base + bonus). No projected amounts.**

---

## 8. Quality Drilldown

**Layer 1 (on open):** 4 domain blocks. Degraded = expanded. Healthy = collapsed.
**Layer 2 (tap domain):** Metrics + thresholds + gap detail.

- **Degraded domains (⚠/✗): expanded by default.** CSP sees problem + gap immediately.
- **Healthy domains (✓): collapsed.** One-line: H1 + ✓. Tap to expand if curious.
- Fixed order: **II → SS → SR → CE. Never reorder.**
- P15 Visibility Window: **above domains when active.** Background tint. Countdown. Most important feature.
- INSUFFICIENT_DATA: shown muted (text.hint), not hidden. Always expanded.
- Recovery: conditional block below domains.
- Summary bar: sticky top. Bonus tier + gate + evaluation dates.

---

## 9. काम की स्थिति Drilldown

**Layer 1 (on open):** Zone block with utilization bar as visual anchor.
**Layer 2 (tap zone):** Cap floor, calibration, classification detail.

- For 95% of CSPs: single zone block. Clean.
- Utilization bar: 8dp height, colored by load ratio (visual scanning anchor)
- Cap change (↑/↓) shown at Layer 1 if last calibration changed
- "How cap works": always collapsed. Tap to read principle.
- Cross-links: active count → Connections chip, quality → Quality chip
- "How cap works" section: collapsed by default, static text
- Cross-links: active count → Connections chip, quality → Quality chip

---

## 10. What NOT to Build

- No CTAs anywhere (chips or drilldowns)
- No charts, trends, graphs
- No projected/estimated numbers
- No customer identity in Connections
- No other CSPs' data
- No Enforcement reasoning
- No internal parameters
- No "improve" advisory language
- No mixed earned + conditional totals
- No color on connection counts
- No reordering Quality domains
- No hiding INSUFFICIENT_DATA
- No mixed-height chips
- No horizontal scroll — all 4 chips must be visible at once

---

## 11. Test Checklist

| # | Test | Pass |
|---|---|---|
| 1 | All chips identical size | ~170dp × ~72dp (2×2 grid) |
| 2 | 2×2 equal grid | All 4 visible, no scroll |
| 3 | Strip sticky | Doesn't scroll with feed |
| 4 | कनेक्शन = number + secondary | "45 active (51 total)", neutral |
| 5 | कमाई = earned amount | "₹9,000", neutral |
| 6 | क्वालिटी = state icon | ✓/⚠/✗/↑, shaped + colored |
| 7 | काम की स्थिति = state icon | ✓/⚠/✗, shaped + colored |
| 8 | Tap chip → bottom sheet | ~85% height, swipe to dismiss |
| 9 | Zero CTAs everywhere | No buttons in any drilldown |
| 10 | Connections: 200+ loads < 1s | Lazy load, grouped, collapsible |
| 11 | Earnings: no bonus amount | Tier + rate + gate only |
| 12 | Quality: fixed domain order | II → SS → SR → CE always |
| 13 | Quality: P15 window visible | Countdown shown when active |
| 14 | काम की स्थिति: utilization bar | Colored by load ratio |
| 15 | Cross-links: chevron only if deterministic | Exactly one destination per chevron. No chevron if ambiguous. |
| 16 | INSUFFICIENT_DATA visible | Muted, not hidden |
| 17 | Per-section freshness | Different data, different timestamps |

---

*Assurance Strip Build Instructions v1.0 | March 31, 2026*
