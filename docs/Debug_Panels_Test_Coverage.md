# Debug Panels — Test Coverage Matrix

QA reference for the 4 in-app debug panels available in `staging-debug` builds.
Each panel is reached by tapping the 🐛 (bug) icon on the corresponding module header.

| Panel | Entry point |
|---|---|
| Home | 🐛 in `WiomHeader` (top bar of Home screen) |
| Assurance Strip | 🐛 in top-right corner of Assurance strip |
| Restore Flow | 🐛 in `TaskDrilldownScreen` header (RESTORE drilldowns only) |
| NetBox Flow | 🐛 in NetBox `TopAppBar` |

**Pattern:** FilterChip selections take effect only when **Apply** is tapped (returns to the source screen). **Trigger Events** fire instantly to simulate live backend pushes.

---

## 🏠 Home Debug Panel

### Apply-gated configuration

| Field | Values | Cases enabled |
|---|---|---|
| Banner Severity | NONE / WARNING / CRITICAL / INFO | Empty-state UI without banner; warning vs error styling; critical interrupt flow; informational tone |
| Banner Dismissible | Yes / No | Verify ✕ button presence; persistent banner UX |
| Banner Type | capability_reset / quality_review / payout_pending / system_notice | Each banner-type icon, copy, and CTA hint |
| Task Feed Composition | ALL / INSTALL_ONLY / RESTORE_ONLY / NETBOX_ONLY / EMPTY | Empty-feed illustration; single-type focus QA; per-type card rendering |
| Task Count | 0 / 1 / 3 / 5 / 10 | Empty list, single-card layout, scroll behavior, performance with many cards |
| Batch Block | NONE / RECHARGE_ONLY / NETBOX_RETURN_ONLY / BOTH | Verify each batch type renders independently; both-stacked layout |
| Batch Item Count | 1 / 4 / 8 / 15 | "1 item" singular copy, normal density, overflow behavior in long batch |
| Incident Block | NONE / OPEN / RESOLVED / MULTIPLE | Hide vs show; resolved-state styling; stacked multiple incidents |
| Incident Severity | minor / major / critical | Color/icon variant per severity |
| CSP Profile | HAPPY / NEW_CSP / VETERAN | Onboarding empty-state vs experienced operator differences |

### Trigger Events (instant fire)

- **Add new RESTORE task** → tests push-driven feed insertion
- **Remove top task** → tests reactive removal animation
- **Banner appears mid-session** → tests live banner injection
- **Incident escalates** → tests in-place incident state change
- **Pull-to-refresh simulation** → tests refresh spinner & reload

---

## 📊 Assurance Strip Debug Panel

### Apply-gated configuration

| Field | Values | Cases enabled |
|---|---|---|
| Connection Count | 0 / 5 / 25 / 45 / 100 | Zero-state chip, low/normal/saturated count rendering, big-number truncation |
| Recharge Pending | 0 / 3 / 10 | Hide vs show recharge-pending badge; secondary value placement |
| Quality State | COMPLIANT / AT_RISK / BLOCKED / RECOVERING | All 4 SLA chip states + colors |
| Failing Metric Count | 0..5 | "X समस्याएं" pluralization + count badge |
| Earnings Comp State | FULL / PARTIAL / NONE / BONUS_AT_RISK | All compensation regimes (full payout, partial, none, at-risk warning) |
| Earnings Amount | ₹0 / ₹2,500 / ₹9,000 / ₹47,300 | Zero earnings empty-state, currency formatting, large-number layout |
| Bonus Window | NO_WINDOW / OPEN_ON_TRACK / OPEN_AT_RISK / CONFIRMED_GOOD / CONFIRMED_EXCELLENT / EXPIRED | All 6 bonus-window UI states (drilldown card variants) |
| Exposure Eligibility | AUTHORIZED / FROZEN_QUALITY / FROZEN_DEMAND / DEACTIVATED | Each exposure regime including blocked variants with reason copy |
| Exposure Trajectory | EXPANDED / REDUCED / UNCHANGED + count | Up/down/flat indicators with delta number |
| Quality Domains | ALL_HEALTHY / ONE_AT_RISK / TWO_AT_RISK / RECOVERY_IN_PROGRESS / INSUFFICIENT_DATA | Domain-level QA across all SLA drilldown rows |
| P15 Window | NONE / ACTIVE_RECOVERY / ACTIVE_GRACE | Hide vs show recovery countdown banner |

### Trigger Events

- **Quality state degrades** (compliant → at-risk) → live state transition animation
- **New recharge collected** → earnings tick-up animation
- **Connection added** → exposure +1 reactivity
- **P15 window starts** → in-session window banner activation

---

## 🔧 Restore Flow Debug Panel

### Apply-gated configuration

| Field | Values | Cases enabled |
|---|---|---|
| Card State | AWAITING_DETAILS / RESPOND_NOW / WORKING / VERIFICATION_PENDING / RESOLVED / RECLASSIFIED / EXPIRED / DEFERRED / CANCELLED / ESCALATED | All 10 SC v1.1 card states with their drilldown layouts, badge color, and CTA |
| Timer State | NORMAL / URGENT / OVERDUE | Card accent color + timer icon variant per urgency |
| Escalation Tier | 0 / 1 / 2 / 3 | Tier badge progression and copy escalation per INV-R-* |
| Issue Type | SERVICE_ISSUE / INSTALLATION_DEFECT / NETWORK_OUTAGE / EQUIPMENT_FAILURE / CUSTOMER_REPORTED | Issue-type icon + classification copy |
| Proof Steps Config | ZERO_STEPS / 1_AUTO_0_MANUAL / 1_AUTO_2_MANUAL_PENDING / 1_AUTO_2_MANUAL_PASS / 1_AUTO_2_MANUAL_1_FAIL | Resolve CTA enable/disable matrix; FAIL retry affordance; auto-pass display |
| Diagnose Available | Yes / No | Diagnose link presence + sheet wiring |
| Masked Call Available | Yes / No | Call button presence + masked-number copy |
| Executor | SELF / OTHER | Self vs assigned-to-other display branches |
| Can Reassign | Yes / No | Reassign sheet trigger gating |
| Customer Phone Available | Yes / No | Call CTA disabled state when no phone |

### Trigger Events

- **Customer denied service** → state morph to DEFERRED with reason
- **Auto-resolve** → backend-driven RESOLVED transition (skips proof)
- **Backend reassigns executor** → in-session executor swap
- **Timer escalates to OVERDUE** → live timer color/copy change
- **Reclassification confirmed** → state morph to RECLASSIFIED
- **Proof step auto-completes** → step list reactive update + resolve CTA enable

---

## 📦 NetBox Flow Debug Panel

### Apply-gated configuration

| Field | Values | Cases enabled |
|---|---|---|
| Inventory Count | 0 / 1 / 3 / 8 / 15 boxes | Empty state, singular item, normal list, long-scroll behavior |
| Inventory State Mix | ALL_GOOD / SOME_DAMAGED / ALL_DAMAGED / MIXED_AGES | Per-box status mix; all-bad worst-case styling |
| Box Age Distribution | NEW (0-7d) / RECENT (8-30d) / AGED (30-90d) / OLD (90d+) / EXPIRED | Age badge color + carry-fee accumulation copy |
| Carry Fee State | NONE / ACCRUING / DUE_THIS_CYCLE / OVERDUE / WRITTEN_OFF | All 5 fee lifecycle banners + colors |
| Carry Fee Amount | ₹0 / ₹50 / ₹250 / ₹1,200 | Zero hidden, small/medium/large currency rendering |
| Pickup Status | NONE_PENDING / 1_PENDING / 3_PENDING / OVERDUE | Pickup chip variants + overdue alert state |
| Device Condition | GOOD / MINOR_WEAR / MAJOR_DAMAGE / NON_RETURNABLE | Condition badge + return-blocked branch |
| Return Eligibility | ELIGIBLE / BLOCKED_DAMAGE / BLOCKED_LOCATION / BLOCKED_DOC | Each blocked-reason copy + disabled "वापस करें" CTA |

### Trigger Events

- **New box assigned** → inventory list grows in real time
- **Pickup overdue alert** → banner injection + color change
- **Carry fee tick** → +1 day accumulation animation
- **Damage report submitted** → box state morph + condition update
- **Box returned successfully** → list shrink animation + success toast

---

## Summary

- **40 apply-gated config dimensions** across 4 panels
- **20 instant-fire trigger events**
- Combinations enable QA of every documented SC state, every empty-state, every error/blocked branch, and every reactive transition — **without backend involvement**

## Build availability

- ✅ `staging-debug` (this is where QA tests)
- ❌ `prod` / `release` builds — debug entry points are not compiled in
