# CSP APP — Assurance Strip Visual Spec
## Amendment v1.2.1 — Exposure Drilldown (M-SD-04) Revision
### Status: REVISED — supersedes v1.2 LOCKED

**Date:** April 13, 2026
**Parent spec:** Exposure Drilldown Amendment v1.2 LOCKED (April 13, 2026)
**Revision scope:** Two corrections to v1.2 LOCKED. All other v1.2 content unchanged.

---

## What changed from v1.2 LOCKED

### Change 1 — Token name correction (§B.4.3, E-21)

**v1.2 LOCKED:** Bar fill color `stroke.neutral.secondary` (#D7D3E0)
**v1.2.1:** Bar fill color **`stroke.secondary`** (#D7D3E0)

**Why:** The token `stroke.neutral.secondary` does not exist in the Component Registry (§1.4). The registry defines `stroke.primary` and `stroke.secondary`. The hex value (#D7D3E0) was correct; the token name was a typo. Corrected throughout.

### Change 2 — Over-committed state architecture (EX-BE-07)

**v1.2 LOCKED:** Introduced `over_committed: Boolean` flag as a new surface contract field. Client checks this flag alongside `eligibility` to render the at-cap state.

**v1.2.1:** **Expand the `eligibility` enum with a new `AT_CAP` state.** Server returns `AT_CAP` (not `AUTHORIZED`) when `active + pending >= max_connections`. Client renders the at-cap eligibility block when `eligibility == "AT_CAP"`. The `over_committed` flag is removed from the surface contract.

**Why expand the enum instead of adding a flag:**

1. **Single source of truth.** The `eligibility` enum already drives the eligibility block rendering. Adding a second field (`over_committed`) creates a two-source check where client logic has to combine them. Extending the enum keeps all eligibility-related state in one field.

2. **Server-authoritative state.** The at-cap condition is a state the server owns (it knows the max, it knows the counts). The client should never infer eligibility from raw counts — that's exactly what v1.1's client-side `active + pending >= max_connections` check did, which created the over-committed contradiction risk. Moving this into the enum forces server-side computation.

3. **Extensibility.** Future states (e.g. `FROZEN`, `PENDING_REVIEW`) can be added as enum values without growing the number of boolean flags.

4. **No new fields.** Simpler surface contract change — existing `eligibility` field accepts one more value, no new field added.

5. **Consistent with Wallet/Payment OS pattern.** Other OS domains in the app use enum expansions, not boolean flag additions. This maintains architectural consistency.

**Trade-off:** Slightly larger enum in the schema, but this is a one-time schema change. The `over_committed` flag approach would require every future consumer of eligibility to also check the flag — that cost compounds over time.

---

## Revised surface contract

### `eligibility` enum — expanded (supersedes v1.1 §8.3 + v1.2 LOCKED)

| Value | Meaning | Client renders |
|---|---|---|
| `AUTHORIZED` | New work available, headroom > 0 | §8.3 AUTHORIZED block (green) |
| `AT_CAP` | **NEW** — eligible but at/over capacity. `active + pending >= max_connections` | §8.3 AUTHORIZED at cap block (red, with cross-link to Quality) |
| `SUSPENDED` | Blocked on quality or other reason — see `cap_reason` | §8.3 SUSPENDED block (red) |
| `REVOKED` | Removed from routing entirely | §8.3 REVOKED block (red, support contact only) |

**Client MUST NOT compute `AT_CAP` from `active + pending >= max_connections`.** This computation belongs server-side. The client receives `eligibility == "AT_CAP"` directly.

### Client-side logic simplification

**v1.1/v1.2 LOCKED client logic (deprecated):**
```kotlin
val atCap = zone.activeCount + zone.pendingCount >= zone.maxConnections && zone.maxConnections > 0
when {
    zone.eligibility == "AUTHORIZED" && !atCap -> /* positive block */
    zone.eligibility == "AUTHORIZED" && atCap -> /* at-cap block */
    zone.eligibility == "SUSPENDED" -> /* suspended block */
    zone.eligibility == "REVOKED" -> /* revoked block */
}
```

**v1.2.1 client logic:**
```kotlin
when (zone.eligibility) {
    "AUTHORIZED" -> /* positive block */
    "AT_CAP" -> /* at-cap block */
    "SUSPENDED" -> /* suspended block */
    "REVOKED" -> /* revoked block */
    else -> /* edge state */
}
```

No client-side arithmetic. No contradiction risk. Single source of truth.

---

## Revised §B.4.3 Bar token spec

Replaces the v1.2 LOCKED token table for the bar:

| Element | Value |
|---|---|
| Bar height | 6dp (unchanged) |
| Bar background | `stroke.primary` (#E8E4F0) (unchanged) |
| Bar fill color | **`stroke.secondary` (#D7D3E0) — single color regardless of load** (corrected from `stroke.neutral.secondary`) |
| Bar width proportional to | `(active_count + pending_count) / max_connections` (unchanged) |
| Bar radius | 3dp (unchanged) |
| Count label | "{active} / {max}" (unchanged) |
| Count label token | `type.body` (14sp/400), `text.secondary` (unchanged) |
| Inline change marker | `↑+{count}` or `↓-{count}` (unchanged) |
| Gap bar → count | `space.sm` (8dp) (unchanged) |

---

## Revised EX-BE-07 (supersedes v1.2 LOCKED EX-BE-07)

| # | Item | Owner | Status |
|---|---|---|---|
| EX-BE-07 | **Expand `eligibility` enum with `AT_CAP` state.** Backend must return `AT_CAP` (not `AUTHORIZED`) when `active + pending >= max_connections`. Eliminates client-side arithmetic for at-cap detection and prevents over-committed contradictions. Removes any need for a separate `over_committed` boolean flag. | Backend | Must resolve before Exposure drilldown build sign-off |

---

## Revised validation check E-21

**v1.2 LOCKED:** Bar fill color is `stroke.neutral.secondary` (#D7D3E0) regardless of load
**v1.2.1:** Bar fill color is **`stroke.secondary`** (#D7D3E0) regardless of load

---

## New validation check E-28 (added in v1.2.1)

| # | Check |
|---|---|
| E-28 | Eligibility state is received from server via `eligibility` enum. Client MUST NOT compute `AT_CAP` from `active + pending >= max_connections`. At-cap state is server-authoritative. |

---

## What does NOT change from v1.2 LOCKED

Everything else. All of v1.2 LOCKED stands as-written:

- §B.1 header (state word removed)
- §B.4.1 three-tier layout
- §B.4.2 headroom line
- §B.4.3 bar (only the token name corrected; everything else unchanged)
- §B.4.4 inline change marker (`↑+5` next to count)
- §B.4.5 Layer 2 expanded details
- §B.6 past-tense copy ("Limit +5 बढ़ी")
- §B.7 default DrilldownBlock styling for educational section
- All invariants E-01 through E-14
- Language rules
- All other surface contract fields (EX-BE-01 through EX-BE-06)

---

## Summary

v1.2.1 is a minor revision containing two corrections:

1. ✓ Typo: `stroke.neutral.secondary` → `stroke.secondary` (token name doesn't exist in registry)
2. ✓ Architecture: `over_committed` flag → `AT_CAP` enum value (single source of truth, server-authoritative)

Neither change alters v1.2's visual design or UX decisions. Both are corrections to surface contract and token naming that make the spec buildable without ambiguity.

**Effort to apply vs v1.2 LOCKED:** 2 lines of code (token reference) + client logic simplification (enum when-branch) + backend enum addition. ~10 minutes of engineering.

---

*Assurance Strip Visual Spec Amendment v1.2.1 — Exposure Drilldown (M-SD-04) Revision*
*April 13, 2026 — Wiom Internal — REVISED*
*Parent: v1.2 LOCKED | Supersedes token reference in §B.4.3 + EX-BE-07 approach*
*Depends on: Quality OS + parent spec v1.0*
*1 new validation check (E-28) · 1 correction to E-21 · 1 revised surface contract item (EX-BE-07)*
