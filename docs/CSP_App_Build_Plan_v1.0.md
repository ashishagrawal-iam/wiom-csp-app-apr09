# CSP App — Engineering Build Plan v1.0

**Date:** March 31, 2026
**For:** Engineering agent (Kotlin / Jetpack Compose / Android)
**Target:** Budget Android (2GB RAM, 5-inch, Android 10+)
**Source of truth:** `csp-app-ux-package/` (27 files)

---

## 0. Read Before Building

### Authority chain

```
README.md                           ← Start here. Precedence rules.
01-foundation/Constitution_v2.1     ← System principles. Don't violate.
01-foundation/Brand_Guardrails_v1.1 ← Visual rules. Don't violate.
CSP_App_Component_Registry_v1_0     ← §1 tokens (ALL colors, spacing, type). §2 shared components. §3 rendering + a11y.
Home_Visual_Spec_v3_0_Refactored    ← Home screen layout only.
Module specs                        ← Consume Component Registry. Module-specific behavior.
Build instructions                  ← Per-module engineer handoff.
08-skills/UX_Agent_Skills_v1.0      ← Design doctrine. Apply everywhere.
```

### Key rendering principle

**Server-driven renderer.** Server sends state projections (labels, colors, field values). Frontend renders what arrives. Frontend NEVER maps state codes to display text, computes metrics, or decides which CTA to show. If a field isn't in the projection → don't show it. If a field IS in the projection → show it exactly as sent.

---

## 1. Scope — What to Build

### IN scope (v1)

| # | Module | Source spec | Screens/surfaces |
|---|---|---|---|
| 1 | **Tokens + shared components** | Component Registry §1 + Component Registry §2a | WiomTokens.kt, shared card, chip, drilldown, sheet, toast components |
| 2 | **Home shell** | Component Registry §2.1 | App header (48dp), menu drawer (260dp), empty/loading/error states |
| 3 | **Assurance Strip** | Strip v1.0 | 2×2 chip grid + 4 bottom-sheet drilldowns |
| 4 | **Banner** | Component Registry §2.5 | Single generic banner component, server-driven |
| 5 | **Task feed** | Component Registry §2.4-8 | Card list renderer (individual, batch, incident) |
| 6 | **Install flow** | Install v1.4 | 7+ card states, 3 action sheets, 1 drilldown |
| 7 | **Restore flow** | Restore v1.0 | 8 card states, 2 action sheets, 1 drilldown (2 variants) |
| 8 | **NetBox cards (Home feed)** | Component Registry §12 reason keys | Pickup/return task cards rendered on Home feed. Card uses shared card container. |
| 9 | **NetBox module (drawer)** | NetBox v2.2 FROZEN | 10 surfaces. Full device management. Code rebuild from v2.2 spec. |
| 10 | **Wallet module (drawer)** | Wallet v1.2 LOCKED | 6 screens. Already specced. |

---

## 2. Build Order

Build in this sequence. Each phase depends on the previous.

### Phase 0: Foundation (build first — everything depends on this)

```
Duration: 2-3 days
Dependencies: None
Output: Token file + 8 shared components
```

**Step 0.1: WiomTokens.kt**

Extract ALL values from Component Registry §1 into a single Kotlin tokens file.

Source: `02-home/CSP_App_Component_Registry_v1_0.md` → Section 1. Theme Token Sheet.

What to extract:

| Category | §1 subsection | Output |
|---|---|---|
| Colors (light theme) | Color Token Table | `object WiomColors { val brandPrimary = Color(0xFFD9008D) ... }` |
| Colors (dark — if defined) | Dark variant column | Same structure, dark values |
| Spacing | Spacing row in token table | `object WiomSpacing { val xs = 4.dp; val sm = 8.dp ... }` |
| Typography | Typography table (16 styles) | `object WiomType { val chipValue = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold) ... }` |
| Elevation | Elevation references | `object WiomElevation { ... }` |
| Radii | radius.card, radius.cta, radius.chip | `object WiomRadius { val card = 12.dp; val cta = 16.dp ... }` |

**Instructions for agent:**
- Read §1 line by line. Every color hex, every sp value, every dp value goes into the Kotlin file.
- Use the token NAME from the spec (e.g., `text.primary` → `textPrimary`, `brand.primary` → `brandPrimary`).
- Include contrast ratios as comments (from §1 Sunlight Safe column).
- Include the Devanagari +4dp line height headroom (§14).
- Include letter-spacing 0.3sp on ≤12sp text (§14).

**Step 0.2: Shared Components**

Build these 8 reusable components before any module:

| Component | Source | Used by |
|---|---|---|
| `TaskCard` | Component Registry §2.4 + Component Registry §2.8 (icons), §5a (zero secondary CTA), §5b (lifecycle) | Install, Restore, NetBox (Home feed) |
| `AssuranceChip` | Strip v1.0 §2-3 | Assurance Strip |
| `StateIcon` | Strip v1.0 §3.3-3.4 | Quality chip, काम की स्थिति chip |
| `ChipDrilldownSheet` | Strip v1.0 §4 + Component Registry §2a (hierarchy, blocks, ▸/▾) | All 4 chip drilldowns |
| `ActionSheet` | Component Registry §2 | Install (3 sheets), Restore (2 sheets) |
| `Toast` | Component Registry §2.6 | Install, Restore (rollback feedback) |
| `Banner` | Component Registry §2.5 | Home screen |
| `UtilizationBar` | Strip v1.0 §8 | काम की स्थिति drilldown |

**For each component, read:**
1. The spec section listed above
2. Component Registry §2a for drilldown hierarchy (H1/State/V1/V2/V3 tokens, ▸/▾ affordance, block pattern)
3. Brand Guardrails v1.1 for visual don'ts

---

### Phase 1: Home Shell

```
Duration: 2-3 days
Dependencies: Phase 0 (tokens + shared components)
Output: Working Home screen with header, drawer, empty states, strip placeholder, feed placeholder
```

| Step | What | Source |
|---|---|---|
| 1.1 | App header | Component Registry §2.1 (48dp, brand bg, hamburger, name, bell — bell tap = no-op for now) |
| 1.2 | Menu drawer | Component Registry §2.1.1 (260dp, 3 groups, fixed bottom support. Drawer items that have no destination yet → disabled/greyed or hidden) |
| 1.3 | Home layout | Header → Strip (placeholder) → Banner slot → Task feed (placeholder) |
| 1.4 | Empty states | Component Registry §2.10 (no tasks, first time, loading shimmer, error, offline) |

---

### Phase 2: Assurance Strip

```
Duration: 3-4 days
Dependencies: Phase 0 + Phase 1
Output: 4 chips (2×2 grid) + 4 bottom-sheet drilldowns
Source: 05-assurance-strip/Assurance_Strip_Visual_Spec_v1.0.md
Build ref: 05-assurance-strip/Assurance_Strip_Build_Instructions_v1.0.md
Labels: 05-assurance-strip/assurance_strip_labels_v1.0_hi_en.json (76 keys)
```

| Step | What | Key rules |
|---|---|---|
| 2.1 | Strip container | 2×2 grid. Sticky above feed. All chips same size (~170dp × 72dp). NO scroll. |
| 2.2 | Chip rendering (4) | कनेक्शन = number + secondary. कमाई = ₹ amount. क्वालिटी = StateIcon. काम की स्थिति = StateIcon. |
| 2.3 | Connections drilldown | Grouped list. Lazy load 20 rows. ▸/▾. ONE group expanded (Active). Cross-link chevrons. |
| 2.4 | Earnings drilldown | 3 bucket blocks. ONE expanded (Earned). Certainty rule: NO bonus amounts. |
| 2.5 | Quality drilldown | 4 domain blocks. Fixed order II→SS→SR→CE. ONE worst expanded. P15 window. |
| 2.6 | काम की स्थिति drilldown | Zone block with UtilizationBar. "How cap works" Layer 3. |

**Test:** 17 test cases in build instructions.

---

### Phase 3: Install Flow

**Module:** `feature/home/ui/drilldowns/install/` — NOT a separate feature module. Install drilldowns and action sheets are invoked from the Home feed, displayed over Home, and dismissed back to Home. They are sub-packages of the Home feature.

```
Duration: 4-5 days
Dependencies: Phase 0 + Phase 1
Output: Install cards on feed + drilldown + 3 action sheets
Source: 03-install/Install_Flow_Visual_Spec_v1.4.md
Build ref: 03-install/Install_Flow_Build_Instructions_v1.4.md
Labels: 03-install/install_labels_v1.4_hi_en.json (49 keys)
```

| Step | What | Key rules |
|---|---|---|
| 3.1 | Card states (7+) | AWAITING_SLOT → AWAITING_CUSTOMER → SLOT_CONFIRMED → SCHEDULED (2 variants) → NEEDS_RESCHEDULING → SCHEDULING_FAILED → IN_PROGRESS → SUBMITTED |
| 3.2 | Slot Proposal Sheet | ACTION_SHEET. 2 date/time slots. |
| 3.3 | Executor Assignment Sheet | ACTION_SHEET. Team selection. Skip option (auto-assign). |
| 3.4 | Install drilldown | Location, Contact, Executor, Exit link (pink 12sp), Timeline (Layer 3). |
| 3.5 | Exit Reason Sheet | ACTION_SHEET. 4 radio options. Confirm required. |
| 3.6 | Dispatch (DIRECT) | Optimistic morph SCHEDULED → IN_PROGRESS. Rollback + toast on failure. |
| 3.7 | Masked call | Drilldown Contact section. Slot day only. `masked_call_available` flag. |

**Critical rules:**
- Zero secondary CTA. Call → drilldown only.
- "शुरू करें" (not "भेजें") for dispatch CTA.
- No optimistic morph for ACTION_SHEET flows.
- IN_PROGRESS + SUBMITTED are card shells only (Onsite module deferred).

**Test:** 24 test cases in build instructions.

---

### Phase 4: Restore Flow

**Module:** `feature/home/ui/drilldowns/restore/` — NOT a separate feature module. Same reasoning as Install (Phase 3).

```
Duration: 4-5 days
Dependencies: Phase 0 + Phase 1
Output: Restore cards on feed + drilldown (2 variants) + 2 action sheets
Source: 04-restore/Restore_Flow_Visual_Spec_v1.0.md
Build ref: 04-restore/Restore_Flow_Build_Instructions_v1.0.md
Labels: 04-restore/restore_labels_v1.0_hi_en.json (42 keys)
```

| Step | What | Key rules |
|---|---|---|
| 4.1 | Card states (8) | RESPOND_NOW → WORKING → ESCALATED_CSP → ESCALATED_PLATFORM → VERIFICATION_PENDING → CUSTOMER_DENIED → RESOLVED → RECLASSIFIED |
| 4.2 | RESPOND_NOW drilldown | Minimal: Status + Location + Start Work. Nothing else. |
| 4.3 | WORKING+ drilldown | Resolve-focused: Status + Guided Proof + Resolve CTA above fold. ▸ collapsed below: Location, Executor, Contact, Diagnose (pink 12sp), Timeline. |
| 4.4 | Guided proof flow | ONE step at a time. Not a checklist. Device Event runs in background. |
| 4.5 | Diagnose Router Fault Sheet | ACTION_SHEET. Within reclass window only. |
| 4.6 | Escalation ⚠ + timer stacking | Per Component Registry §2.8c. When `bg.overdue` + ⚠ → text uses `state.negative`. |
| 4.7 | RESOLVED (time-limited) | 3-5 seconds display → card exits. Per Component Registry §2a. |
| 4.8 | CUSTOMER_DENIED → backward transition | Card re-activates at ESCALATED, tier incremented. Per Component Registry §2b. |

**Critical rules:**
- Red accent ALWAYS (#C62828). Never changes.
- Start Work = ONLY valid first response during RESPOND_NOW.
- ONE CTA per card. Zero secondary. Zero exceptions.
- "देखें ›" on active states + VERIFICATION_PENDING. NOT on terminal/departing.

**Test:** 26 test cases in build instructions.

---

### Phase 5: NetBox (Home Feed Cards)

```
Duration: 1-2 days
Dependencies: Phase 0 + Phase 1
Output: NetBox pickup/return task cards rendered on Home feed
Source: Component Registry §12 (reason keys) + Component Registry §2.8 (📦 icon)
```

NetBox tasks on the Home feed are **standard TaskCard components** with:
- Icon: 📦 `inventory_2` (filled)
- Accent: grey (default)
- Reason keys: `reason.NETBOX_PICKUP_OVERDUE`, `reason.NETBOX_RETURN_OVERDUE`
- CTA: server-sent label
- Drilldown: rendered from NetBox module (Phase 6)

**No new components needed.** The shared TaskCard handles this. Server sends the card projection, renderer shows it.

---

### Phase 6: NetBox Module (Drawer)

```
Duration: 5-7 days
Dependencies: Phase 0 + Phase 1 (drawer navigation)
Output: 10 NetBox surfaces accessible via drawer
Source: 06-netbox/NetBox_Visual_Spec_v2.2_FROZEN.md
Labels: 06-netbox/netbox_labels_v1.2_hi_en.json
```

**⚠ CODE REBUILD REQUIRED.** Spec changed significantly from v1.2 to v2.2. Key changes:
- Header ⋮ action icon + bottom sheet (parallel access channel)
- Carry fee strip → Carry Fee Detail surface
- State-driven renderer architecture
- Two-channel surface design (system-driven action window + user-driven parallel access)

**Agent instructions:**
1. Read NetBox v2.2 FROZEN spec completely before starting.
2. This module has its own internal navigation (10 surfaces).
3. Entry point: drawer item "NetBox / Devices."
4. Also serves as drilldown destination for NetBox Home feed cards (Phase 5).
5. Accept-customer-return (no ticket) lives in the ⋮ parallel access channel — user-initiated, not system-driven.

---

### Phase 7: Wallet Module (Drawer)

```
Duration: 3-4 days
Dependencies: Phase 0 + Phase 1 (drawer navigation)
Output: 6 Wallet screens accessible via drawer
Source: 07-wallet/Wallet_Visual_Spec_v1.2_LOCKED.md
Labels: 07-wallet/wallet_labels_v1.2_hi_en.json
```

Wallet was previously built. This is either a re-build in the new token system or integration of existing code.

**Agent instructions:**
1. Read Wallet v1.2 LOCKED spec.
2. Entry point: drawer item "Wallet."
3. 6 screens — all read-heavy, minimal CTAs (withdraw only).
4. Ensure tokens match WiomTokens.kt (Phase 0).

---

## 3. Drawer Wiring

| Drawer item | Destination | Phase |
|---|---|---|
| Wallet | Wallet module (6 screens) | Phase 7 |
| My Team | **Disabled / hidden in v1** | Deferred |
| NetBox / Devices | NetBox module (10 surfaces) | Phase 6 |
| SLA Details | → Quality chip drilldown (same bottom sheet) | Phase 2 |
| Profile | **Disabled / hidden in v1** | Deferred |
| Policies | **Disabled / hidden in v1** | Deferred |
| Support (fixed bottom) | **Disabled / hidden in v1** | Deferred |

---

## 4. Cross-Module Navigation

| From | To | Mechanism |
|---|---|---|
| Assurance chip tap | Bottom sheet drilldown | ChipDrilldownSheet opens over Home |
| Connection row with active task (chevron →) | Home feed → specific task card | Scroll to card + highlight |
| Quality tier → Earnings | Opens Earnings drilldown | Close current → open target |
| NetBox Home card tap | NetBox module drilldown | Card body tap → module surface |
| Drawer → Wallet | Navigate to Wallet module | Standard navigation |
| Drawer → NetBox | Navigate to NetBox module | Standard navigation |
| Drawer → SLA Details | Open Quality chip drilldown | Same as chip tap |

---

## 5. Universal Build Rules (Apply to Every Phase)

Read these from the spec files. Summarized here for quick reference:

| # | Rule | Source |
|---|---|---|
| 1 | Server-driven labels. Frontend never maps state codes. | All specs |
| 2 | 0 or 1 primary CTA per card. Zero secondary. | Component Registry §2.8a |
| 3 | Exception actions (Exit, Diagnose, Call) → drilldown only. Pink 12sp text link. ONE per drilldown. ≥16dp from CTA. | Component Registry §2a |
| 4 | Drilldown hierarchy: H1/State/V1/V2/V3. 3 font sizes. Zero new tokens. | Component Registry §2a |
| 5 | Progressive disclosure: ONE expanded block. Layer 1 = answer. Layer 2 = explanation. Layer 3 = reference. | Component Registry §2a |
| 6 | ▸/▾ on every collapsible block. | Component Registry §2a |
| 7 | Optimistic UI for DIRECT. No morph for ACTION_SHEET. Rollback + toast on failure. | Component Registry §2, §3 |
| 8 | Type icons: 🏠 Install, 🔧 Restore, 📦 NetBox, ₹ Renewal, ⚠ Outage. | Component Registry §2.8 |
| 9 | "देखें ›" on individual + incident cards. NOT on terminal/departing. | Component Registry §2 |
| 10 | Hindi primary. All strings from labels JSON. English fallback. | All specs |

---

## 6. Per-Phase Checklist (Agent Verification)

After each phase, the agent runs the test cases from the build instructions:

| Phase | Test cases | Source |
|---|---|---|
| 0 | Verify every token from §1 is in WiomTokens.kt | Component Registry §1 |
| 2 | 17 tests | Assurance_Strip_Build_Instructions_v1.0.md §11 |
| 3 | 24 tests | Install_Flow_Build_Instructions_v1.4.md §10 |
| 4 | 26 tests | Restore_Flow_Build_Instructions_v1.0.md §10 |
| 5 | Card renders with 📦 icon + server reason | Manual |
| 6 | 10 surfaces match v2.2 spec | NetBox v2.2 |
| 7 | 6 screens match v1.2 spec | Wallet v1.2 |

---

## 7. Files the Agent Needs per Phase

| Phase | Files to read |
|---|---|
| 0 | `02-home/CSP_App_Component_Registry_v1_0.md` (§1 only, §2), `01-foundation/Brand_Guardrails_v1.1.md` |
| 1 | `02-home/CSP_App_Component_Registry_v1_0.md` (§2.1, §2.5, §2.10) |
| 2 | `05-assurance-strip/Assurance_Strip_Visual_Spec_v1.0.md`, `05-assurance-strip/Assurance_Strip_Build_Instructions_v1.0.md`, `05-assurance-strip/assurance_strip_labels_v1.0_hi_en.json` |
| 3 | `03-install/Install_Flow_Visual_Spec_v1.4.md`, `03-install/Install_Flow_Build_Instructions_v1.4.md`, `03-install/install_labels_v1.4_hi_en.json` |
| 4 | `04-restore/Restore_Flow_Visual_Spec_v1.0.md`, `04-restore/Restore_Flow_Build_Instructions_v1.0.md`, `04-restore/restore_labels_v1.0_hi_en.json` |
| 5 | `02-home/CSP_App_Component_Registry_v1_0.md` (§2.4, §2.8, §12) |
| 6 | `06-netbox/NetBox_Visual_Spec_v2.2_FROZEN.md`, `06-netbox/netbox_labels_v1.2_hi_en.json` |
| 7 | `07-wallet/Wallet_Visual_Spec_v1.2_LOCKED.md`, `07-wallet/wallet_labels_v1.2_hi_en.json` |

**Always also read:** `README.md` (authority chain), `02-home/CSP_App_Component_Registry_v1_0.md` (shared patterns — Component Registry is consumed by EVERY phase).

---

## 8. What Agent Must NOT Do

- Do not invent UI patterns not in the specs
- Do not add colors, fonts, or spacing not in WiomTokens.kt
- Do not add CTAs not specified
- Do not create secondary CTAs on any card
- Do not compute metrics client-side (server computes everything)
- Do not map state codes to display text (server sends display text)
- Do not show projected/estimated amounts in Earnings
- Do not reorder Quality domains
- Do not hide INSUFFICIENT_DATA domains
- Do not add charts, trends, or dashboards
- Do not build modules without a spec and build instruction file in the phase folder

---

*CSP App Engineering Build Plan v1.0 | March 31, 2026*
*7 phases. ~20-25 days engineering estimate. 67 test cases across 3 modules.*
