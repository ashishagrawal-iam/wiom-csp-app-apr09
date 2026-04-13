# TODO — Backend Integrations

Consolidates all backend dependencies identified during frontend spec/build work. Items here block full feature delivery but frontend can proceed with mock data.

**Last updated:** 2026-04-13 (after Exposure v1.2 + Earnings v1.1 + UI polish pass)

## Status summary

- **Quality drilldown:** v1.3.2 shipped on frontend. 2 backend items pending (recovered_metrics[], pattern signal trigger).
- **Exposure drilldown:** v1.2 + v1.2.1 shipped on frontend. 7 backend items pending (cap_reason, max_connections, connection_change, floor, zone_classification removal, load_ratio removal, AT_CAP enum).
- **Earnings drilldown:** v1.1 shipped on frontend (happy path). 10 backend items pending (confirmed_net is critical — without it chip and drilldown show different numbers).
- **Wallet:** 1 backend item pending (frozen wallet support contact mechanism).

**Total:** 20 backend items tracked. Without `confirmed_net` and `AT_CAP`, two features run with interim client behavior.

---

## Quality Drilldown (v1.3 / v1.3.2)

### QU-BE-01 — Surface contract: `recovered_metrics[]` per domain
**Status:** BLOCKING — frontend built with mock data
**Context:** v1.3 moved recovered metrics from top-level `recentlyRecoveredMetrics` to per-domain. Backend must return `recovered_metrics[]` inside each domain object in the surface contract response. Empty array = no recovered rows rendered for that domain.
**Frontend status:** Model updated (`QualityDomain.recoveredMetrics: List<QualityMetric>`), mock data populated, UI renders correctly.
**Source:** Quality Amendment v1.3 G-03

### QU-BE-02 — Pattern Signal trigger confirmation
**Status:** PRODUCT DECISION PENDING
**Context:** `has_persistent_issue` flag drives whether the Pattern Signal block appears. Expected trigger: P17 counter active for any domain (CSP has been AT_RISK for multiple consecutive cycles). Actual trigger in backend unclear — if it fires on any single failure, the signal becomes noise. Needs Satyam + Product decision before frontend finalizes rendering logic.
**Frontend status:** Pattern Signal component exists but untested against real trigger data.
**Source:** Quality Amendment v1.3 G-01

---

## Exposure Drilldown (v1.2 LOCKED + v1.2.1 REVISED)

### EX-BE-01 — Add `cap_reason` enum field
**Status:** BLOCKING for full functionality
**Context:** Backend must return `cap_reason` enum when eligibility is blocked or connections are at max. Frontend renders CSP-facing copy based on this field — never infers reason from other fields.
**Enum values:**
- `QUALITY_GATE` — cross-link to Quality drilldown
- `DEMAND_LOW` — "अभी नए connections नहीं हैं"
- `CAPACITY_SPLIT` — must render same as DEMAND_LOW (never surface separately)
- `INFRASTRUCTURE_LIMIT` — "आपका network overload है — Wiom team को बताएं"
- `WIOM_HOLD` — "Wiom team काम कर रही है — जल्द update मिलेगा"

**Source:** Exposure Amendment v1.1 §8.5

### EX-BE-02 — Add `max_connections` integer
**Status:** BLOCKING
**Context:** Server-sent connection limit for this CSP. Used for bar scale and "43/50" display. Load ratio MUST be computed as `active / max_connections` — not `active / theoretical_maximum` or any fixed scale.
**Source:** Exposure Amendment v1.1 §8.4 + invariant E-03

### EX-BE-03 — Add `connection_change_direction` and `connection_change_count`
**Status:** BLOCKING
**Context:** Drives the §8.6 Connection Change Signal displayed on Layer 1.
**Fields:**
- `connection_change_direction`: Enum — `EXPANDED` / `CONTRACTED` / `UNCHANGED`
- `connection_change_count`: Integer — absolute count of change (+5, -3)

**Source:** Exposure Amendment v1.1 §8.6

### EX-BE-04 — Add `floor_connections` integer
**Status:** BLOCKING
**Context:** Minimum guaranteed connections for this CSP. Rendered as "कम से कम [N] connections हमेशा मिलेंगे". Replaces "cap floor" terminology.
**Source:** Exposure Amendment v1.1 §8.4 + surface contract

### EX-BE-05 — Remove `zone_classification` from CSP-facing response
**Status:** CLEANUP
**Context:** `zone_classification` (ZC-A etc.) is an internal routing parameter. Must NOT be returned in CSP-facing API responses. Keep in internal routing service only.
**Frontend status:** Field removed from render in ExposureDrilldown.kt. Model still accepts it but ignores for display.
**Source:** Exposure Amendment v1.1 surface contract removals

### EX-BE-06 — Remove raw `load_ratio` float from response
**Status:** CLEANUP
**Context:** Replace with concrete `active` and `max_connections` counts. Frontend computes bar width from counts, never receives a pre-computed ratio. Supports invariant E-04 ("connection counts not percentages").
**Source:** Exposure Amendment v1.1 surface contract removals

### EX-BE-07 — Expand `eligibility` enum with `AT_CAP` state (v1.2.1)
**Status:** BLOCKING for at-cap state rendering
**Context:** v1.2.1 revision replaces the v1.2 LOCKED `over_committed: Boolean` flag approach with an expanded `eligibility` enum. Server must return `AT_CAP` (not `AUTHORIZED`) when `active + pending >= max_connections`.

**Why the enum expansion instead of a flag:**
- Single source of truth — eligibility enum drives the entire eligibility block rendering
- Server-authoritative state — client MUST NOT compute at-cap from counts (eliminates contradiction risk)
- Extensible — future states (FROZEN, PENDING_REVIEW) can be added without new boolean fields
- Architecturally consistent with Wallet/Payment OS enum patterns

**Eligibility enum — expanded:**
| Value | Meaning | Client renders |
|---|---|---|
| `AUTHORIZED` | New work available, headroom > 0 | Positive block (green) |
| `AT_CAP` | **NEW** — eligible but at/over capacity | At-cap block (red) + cross-link to Quality |
| `SUSPENDED` | Blocked on quality or other reason — see `cap_reason` | Suspended block (red) |
| `REVOKED` | Removed from routing entirely | Revoked block (red) + support contact |

**Frontend status:** Client uses `when (zone.eligibility) { "AUTHORIZED", "AT_CAP", "SUSPENDED", "REVOKED" }`. No client-side `active + pending >= max` arithmetic. Until backend ships the `AT_CAP` value, all AUTHORIZED CSPs render the positive block (which is correct interim behavior — trust the server signal).

**Source:** Exposure Amendment v1.2.1 REVISED

---

## Earnings Drilldown (v1.1 LOCKED)

### EA-BE-01 — `confirmed_net` (THE critical field)
**Status:** BLOCKING — chip and drilldown will show different numbers without it
**Context:** Chip value and drilldown "पक्की कमाई" must show the same number. Server must compute and return `confirmed_net = base + confirmed_bonus + pickup − carry`. Never computed client-side.
**Frontend status:** Mock renders it; real API path defaults to `baseTotalDisplay` as best-effort fallback.
**Source:** Earnings Amendment v1.1 §6.5 + chip §3.2

### EA-BE-02 — Cycle breakdown fields
**Status:** BLOCKING for cycle summary
**Context:** Separate fields for each category (never combined):
- `base_total_paise` + `base_total_display`
- `confirmed_bonus_total_paise` + display
- `pickup_fee_total_paise` + display
- `carry_fee_total_paise` + display
- `recharge_count` + `rate_per_recharge_display`
- `last_recharge_relative_time` + `last_recharge_reference_short`
- `cycle_label` (e.g., "इस महीने · 1–30 अप्रैल")
**Source:** Earnings Amendment v1.1 §6.5

### EA-BE-03 — `bonus_windows[]` array
**Status:** BLOCKING for bonus block
**Context:** Per-window structure with `start_date`, `end_date`, `range_display`, `status` (CONFIRMED/OPEN), `tier_label` (BASE/GOOD/EXCELLENT), `recharge_count`, `rate_per_recharge_display`, `total_payout_paise` (null if open), `total_payout_display`.
**Source:** Earnings Amendment v1.1 §6.7 + surface contract

### EA-BE-04 — Bonus at-risk signals
**Status:** BLOCKING for at-risk banner (drilldown §6.3 + home §6.11)
**Context:** All four must fire together for banner to show:
- `bonus_at_risk: Boolean`
- `days_below_threshold: Integer`
- `at_risk_metric: Enum (SPEED/LATENCY/BOTH)`
- `current_window_open: Boolean`

Banner disappears when metrics recover OR window closes. Server-computed. Never inferred client-side.
**Source:** Earnings Amendment v1.1 §6.3 + §6.11

### EA-BE-05 — `network_quality_state` and `composite_quality_state`
**Status:** BLOCKING for bonus block state rendering
**Context:**
- `network_quality_state`: Enum — `HEALTHY` / `AT_RISK` / `BELOW_FLOOR`. Drives "COMPLIANT-below-floor" distinct state vs. normal display.
- `composite_quality_state`: Enum — `COMPLIANT` / `AT_RISK` / `NON_COMPLIANT`. Drives NOT_ELIGIBLE bonus state.

Two separate signals for two different bonus block states. Client renders based on both.
**Source:** Earnings Amendment v1.1 §6.7 NOT_ELIGIBLE + below-floor states

### EA-BE-06 — Bonus rate fields from Compensation OS
**Status:** BLOCKING for "Bonus कब कितना मिलता है?" explainer
**Context:** Rate per recharge for each tier, as display strings:
- `bonus_rate_base_per_recharge_display` — "₹[Z]/recharge"
- `bonus_rate_good_per_recharge_display` — "₹[Y]/recharge"
- `bonus_rate_excellent_per_recharge_display` — "₹[X]/recharge"

**Never hardcode ₹ values in client.** Always server-sent from Compensation OS.
**Source:** Earnings Amendment v1.1 §6.7 explainer + E-06 invariant

### EA-BE-07 — Pickup and carry fee detail fields
**Status:** BLOCKING for block detail content
**Context:**
- Pickup: `pickup_count`, `pickup_rate_display`, `last_pickup_date`
- Carry fee: `carry_fee_line_items[]` with `device_count`, `rate_per_day_display`, `days`, `line_total_display`, `device_ids_compact`
**Source:** Earnings Amendment v1.1 §6.8 + §6.9

### EA-BE-08 — Cumulative fields
**Status:** BLOCKING for "अब तक की कमाई"
**Context:**
- `cumulative_net_paise` + `cumulative_net_display` — all-time net (excludes pending amounts per E-18 invariant)
- `months_active` — integer
- `cumulative_monthly[]` — array of per-month entries with `month_label`, `net_display`, `confirmed: Boolean`

**Question for product:** Does `cumulative_net` include current open cycle? Default assumption: YES.
**Source:** Earnings Amendment v1.1 §6.10

### EA-BE-09 — Home screen bonus at-risk banner (reuses §2.5 banner contract)
**Status:** BLOCKING for home banner wiring
**Context:** Home screen banner is driven by the existing `state.banner` field (`BannerData`). Server must populate this field with a `type = "bonus_at_risk"` variant when all §6.11 conditions are true. Client uses existing `WiomBanner` component (not a new `SystemBanner`).

**Conflict resolution per Component Registry §2.5:** max 1 banner visible. Server owns priority when multiple banners would fire (e.g., bonus-at-risk + NetBox order).

**New field requirement:** `banner.type` strings extended to include `"bonus_at_risk"`. Existing types (netbox_order, etc.) unchanged.

**Tappable routing:** When `banner.type == "bonus_at_risk"`, tap opens Earnings drilldown directly to bonus block. Client handles routing via existing chip-click path. Server returns the banner, client routes the tap.

**Source:** Earnings Amendment v1.1 §6.11 + Component Registry §2.5

### EA-BE-10 — Spec naming correction
**Status:** DOCUMENTATION
**Context:** Earnings v1.1 spec §6.11 refers to a "SystemBanner (existing component)". This is a naming error — the existing component is `WiomBanner`. No new composable should be created. Spec will be updated in a revision; in the meantime, client uses `WiomBanner` and this TODO entry documents the disambiguation.
**Source:** Earnings Amendment v1.1 §6.11 + Component Registry §2.5

---

## Wallet

### W-BE-01 — W-FE-31: Frozen wallet support contact mechanism
**Status:** PLACEHOLDER UI — no backend action mechanism
**Context:** The InfoStrip below the FROZEN state banner says "सहायता के लिए Wiom support से संपर्क करें" but has NO tappable action, NO phone/chat link, NO navigation. Label key `wallet.frozen.supportCta` exists but is unwired.
**What's needed:**
- Support screen route OR support contact endpoint (WhatsApp deep link, call intent, in-app chat)
- Wire `wallet.frozen.supportCta` as a tappable action
**Frontend status:** Visible-but-dead guidance shipped. Flagged in TODO_2026-04-12.md as known gap.
**Source:** W-FE-31 fix (other agent, Apr 12), flagged for follow-up

---

## How to use this file

- **Frontend builds that depend on backend fields:** Use mock data. Flag the dependency in the commit message.
- **Backend team:** Work through this list when prioritizing surface contract updates. Each entry has enough context to implement without a separate meeting.
- **When a backend field ships:** Mark the corresponding item as `RESOLVED` here with date and surface contract version. Do not delete — preserve history.

---

*Next review: when backend delivers any of the above fields*
