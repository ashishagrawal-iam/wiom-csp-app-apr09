# TODO — Deferred to v2

Features/refinements identified during v1 spec and build work but intentionally deferred. Reasons vary: edge case that's not worth the v1 complexity, product decision pending, or dependency on other v2 work.

**Last updated:** 2026-04-13 (after Exposure v1.2 + Earnings v1.1 build pass)

## Status summary

- **Exposure v1.2 shipped.** Multi-locality (§8.8) deferred to v2 — covers ~5% edge case.
- **Earnings v1.1 shipped.** Home-screen bonus at-risk banner wiring deferred to v2 (depends on backend `bonus_at_risk` signal + mock variants). NetBox cross-link from carry fee block deferred — needs different navigation path than chip drilldowns.
- **Quality v1.3.2 shipped.** Pattern Signal trigger clarification and budget Android sunlight typography verification remain for v2.
- **Wallet:** Frozen wallet support contact action deferred — depends on support infra.

**Total:** 7 v2 items tracked.

---

## Exposure Drilldown

### EX-V2-01 — Multi-locality support (§8.8)
**Scope:** CSPs operating in more than one locality show one block per locality stacked vertically. Worst-state locality expanded by default; others collapsed showing eligibility line only.

**Why deferred:** Affects only ~5% of CSPs per field data. v1 builds for the single-locality common case. Multi-locality adds meaningful complexity (per-locality DrilldownBlock rendering, worst-state expansion logic, locality name display) for a small user segment.

**v1 behavior for multi-locality CSPs:** Render first locality only. Flag in logs if `zones.size > 1` so we have visibility into how many real CSPs this affects.

**v2 implementation approach (assumption):** Each locality becomes a `DrilldownBlock`. Title = locality name (plain text, no "zone" word per language rules). Expanded body = §8.3–§8.6 content stack. Worst-state locality starts expanded via initial state computation.

**Source:** Exposure Amendment v1.1 §8.8

**Status as of v1.2 (April 13, 2026):** All other Exposure refinements (v1.2 + v1.2.1) have shipped. Multi-locality remains the only Exposure item still in v2.

---

## Earnings Drilldown

### EA-V2-01 — Carry fee cross-link to NetBox module
**Scope:** §6.9 carry fee expanded block specifies a "कौन से devices? → देखें" cross-link that should open the NetBox drawer module filtered to idle devices.

**Why deferred:** NetBox is a drawer module, not a chip drilldown. Cross-linking requires a different navigation path than the `onCrossLinkToChip()` pattern used between assurance strip drilldowns. Need to:
1. Expose a NetBox route that accepts a filter parameter (idle devices)
2. Wire navigation through NavController, not ViewModel.onCrossLinkToChip()
3. Confirm with product whether NetBox drawer should open filtered by default

**v1 behavior:** Carry fee block renders the full breakdown (device count × rate × days = total + device IDs) but no cross-link. CSP sees the data but must open NetBox manually if they want more.

**Source:** Earnings Amendment v1.1 §6.9

### EA-V2-02 — Home screen bonus at-risk banner wiring
**Scope:** §6.11 specifies a home screen banner when `bonus_at_risk && current_window_open && composite = COMPLIANT`. Tap opens Earnings drilldown directly to bonus block.

**Why deferred:** Depends on backend `bonus_at_risk` signal AND mock data variant for testing. The existing `WiomBanner` component can render this banner — no new composable needed per Component Registry §2.5. But wiring requires:
1. Backend populates `state.banner` with `type = "bonus_at_risk"` (see EA-BE-09)
2. HomeScreen routes tap by banner type (single switch statement)
3. Mock data variant for at-risk state (currently mock is happy path only)

**v1 behavior:** Drilldown-level at-risk banner renders correctly when mock data populates `bonusAtRisk = true`. Home-level banner not wired yet.

**Source:** Earnings Amendment v1.1 §6.11

## Quality Drilldown

### QU-V2-01 — Pattern Signal component
**Scope:** §B.7 Pattern Signal block — shown when `has_persistent_issue = true`. Copy: "यह समस्या लंबे समय से चल रही है".

**Why deferred:** Trigger semantics are unclear. Product decision pending on whether `has_persistent_issue` fires on P17 counter active (precise, valuable) or any single failure (noisy, adds overwhelm). v1 ships the structural placeholder. v2 finalizes rendering after product clarifies.

**v1 behavior:** Component exists and renders when `data.hasPersistentIssue = true`. Mock data may or may not populate this depending on test case.

**Source:** Quality Amendment v1.3 §B.7 / G-01

### QU-V2-02 — Budget Android sunlight typography verification
**Scope:** Verify `PrimaryMetricRow` font sizes (14sp/600 label + 12sp/400 detail) remain readable at 320dp width in direct sunlight on budget Android devices (CSP persona).

**Why deferred:** Requires physical device testing in field conditions. v1 ships based on spec; v2 refines after observational data.

**Source:** Quality Amendment v1.3.2 G-04

---

## Wallet

### W-V2-01 — Frozen wallet support contact action
**Scope:** Wire the "सहायता के लिए Wiom support से संपर्क करें" InfoStrip to an actual action (WhatsApp / phone / in-app support screen).

**Why deferred:** Depends on support screen or support contact infrastructure (see TODO_Backend_Integrations.md W-BE-01). Once backend/infra is ready, this is a 10-minute wire-up.

**v1 behavior:** Visible but dead text. CSP sees the message but can't act on it.

**Source:** W-FE-31 follow-up flagged in TODO_2026-04-12.md

---

## Cross-cutting

### CC-V2-01 — Component Registry §2.17.1 broader adoption
**Scope:** DrilldownBlock's new `titleStyle`/`titleColor` params introduced for Quality's domain subordination. Other drilldowns could use the pattern selectively (e.g., Earnings "Adjustments" section could be subordinated to "Base/Bonus").

**Why deferred:** No active request. Quality was the driver. Other drilldowns work fine with defaults.

**v1 behavior:** Default styles unchanged everywhere except Quality.

---

## How to use this file

- **When starting v2 work:** Pick items from this file, move them into active development, delete the entry here when resolved.
- **When encountering a new deferral during v1 work:** Add it here with reason, scope, v1 behavior, and source.
- **Don't use this as a dumping ground for ideas.** Only deferrals — things that were identified, evaluated, and consciously pushed out. New ideas go to product/design, not here.

---

*Next review: at start of v2 planning*
