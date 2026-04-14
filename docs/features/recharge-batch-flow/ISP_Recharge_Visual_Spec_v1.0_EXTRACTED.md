# CSP App — ISP Recharge Visual Spec v1.0

**Date:** 2026-04-14
**Surface:** Recharge ISP (1 screen + 4 dialog variants)
**Status:** EXTRACTED — reverse-engineered from release-01 code, superseded by v1.1 LOCKED
**Derived-from commit:** `ab177c9` (Merge PR #25 — recharge-standard-flow)
**Superseded by:** `ISP_Recharge_Visual_Spec_v1.1_LOCKED.md` (Phase 0 port, 2026-04-14)

> **Historical note:** This file is the **pre-port snapshot** of the Recharge feature as it existed in `wiom-tech/wiom-csp-app-apr09` @ `release-01 @ ab177c9`. It records what the code did *before* the `csp-5-features-v2` PR #5 Phase 0 layout was ported in. It is kept on disk as a historical reference so future reviewers can see the starting point of the port. **For the current state of the Recharge feature, read v1.1 LOCKED instead — this file does not reflect the Phase 0 redesign.**

**Author note:** Extracted from code. No locked upstream spec existed for this feature prior to this document — the team went straight from Flutter mocks to release-01 Kotlin without a visual spec gate. This document was authored in the same session as v1.1 LOCKED so that design, copy, and product had a shared artifact of the *starting point* to audit against the *ending point*.
**Source files inspected:**
- `feature/recharge/src/main/java/com/wiom/csp/feature/recharge/navigation/RechargeRoutes.kt`
- `feature/recharge/src/main/java/com/wiom/csp/feature/recharge/navigation/RechargeNavGraph.kt`
- `feature/recharge/src/main/java/com/wiom/csp/feature/recharge/ui/RechargeCustomerListScreen.kt`
- `feature/recharge/src/main/java/com/wiom/csp/feature/recharge/ui/components/RechargeComponents.kt`
- `feature/recharge/src/main/java/com/wiom/csp/feature/recharge/viewmodel/RechargeViewModel.kt`
- `core/model/src/main/java/com/wiom/csp/core/model/recharge/RechargeModels.kt`
- `core/data/src/main/java/com/wiom/csp/core/data/repository/RechargeRepository.kt`
- `feature/home/src/main/java/com/wiom/csp/feature/home/ui/HomeScreen.kt` (entry-point only)
- `app/src/main/assets/recharge_labels_v1.0_hi_en.json` (WiomLabels bundle)

**Depends on:** Home Screen Visual Spec (batch block card — entry point) · NetBox Visual Spec v2.2 (shared ModuleHeader pattern) · CSP App Component Registry (tokens, shared composables) · WiomLabels `recharge.*` bundle v1.0.

---

## §0 — Governance declaration

> **Label discipline:** Every visible string in this screen resolves through `WiomLabels.get()` or `WiomLabels.format()` against the `recharge.*` keys registered in `app/src/main/assets/recharge_labels_v1.0_hi_en.json`. Zero hardcoded Hindi or English strings in the composables. Verified in code.

> **Token discipline:** Every color, spacing, radius, and typography value in this spec is a named token from `WiomColors`, `WiomSpacing`, `WiomRadius`, `WiomTextStyle` (under `core/common/theme`). Two raw values exist in the current code and are flagged in §11 as drift to fix.

> **Logic discipline:** The client does not decide commission amounts, thresholds, or eligibility. Amounts, status codes and messages come from `RechargeRepository.calculateCommission` / `releaseCommission`. The only client-computed value is the `pendingSince` hours label (see §7 state machine · open question OQ-3).

> **State-driven rendering:** The screen morphs through a single `RechargeUiState` (`Loading` / `Error` / `Loaded`) with a parallel `RechargeDialogState` (`None` / `Confirmation` / `Processing` / `CommissionCalculated` / `CommissionReleased`). One screen, one ViewModel — no per-state screens.

---

## §1 — Purpose / user story

**Who:** The CSP (Channel Service Partner) acting as a collection agent for ISP customers whose monthly recharge is due.
**What:** A batch workflow surface where the CSP sees all customers with a pending recharge ticket, checks off the ones they have collected cash for in the field, and submits the batch to claim commission for those recharges.
**When:** Entered from the Home screen whenever a `RECHARGE` batch card is visible in the task feed, or when a task's CTA action is `COLLECT_RECHARGE`. It is the single destination for the "मुझे आज किसे रिचार्ज करवाना है?" question.
**User question this screen answers:** "Kaun kaun sa customer pending hai, aur maine jinka paisa le liya hai unka commission kaise claim karoon?"

The feature is a single batch-selection screen. The CSP is not booking new services, not renewing plans, and not viewing per-customer history here — they are confirming "I collected money from this set of customers today" to trigger a commission calculation + release pair of backend calls.

---

## §2 — Entry points

| # | Entry source | Trigger | Target |
|---|---|---|---|
| 1 | Home Screen — Batch Block Card | Tap on card body when `batch.batchType == "RECHARGE"` | `AppRoutes.RECHARGE_GRAPH` → `RechargeRoutes.CUSTOMER_LIST` |
| 2 | Home Screen — Batch item CTA | Tap item CTA when `item.ctaAction == "COLLECT_RECHARGE"` | `AppRoutes.RECHARGE_GRAPH` → `RechargeRoutes.CUSTOMER_LIST` |

Both entry points route to the same destination through `navController.navigate(AppRoutes.RECHARGE_GRAPH)`. There is no drawer entry, no deep link, no tab, and no fallback route defined in code. The module is invisible unless the server surfaces a recharge batch on Home.

**Back navigation:** Both the hardware/system back button (`BackHandler`) and the header back arrow route via a single `navigateBack` lambda to `AppRoutes.HOME` using `popUpTo(AppRoutes.HOME_GRAPH, inclusive = false)` with `launchSingleTop` + `restoreState`. The CSP always returns to Home — there is no back-to-previous-screen behavior.

---

## §3 — Navigation map

The recharge module is a single-node nested graph. There is exactly one route inside `RECHARGE_GRAPH_ROUTE`.

| Route constant | Value | Composable | Notes |
|---|---|---|---|
| `RECHARGE_GRAPH_ROUTE` | `"recharge_graph"` | — (nested graph container) | Start destination = `CUSTOMER_LIST` |
| `RechargeRoutes.CUSTOMER_LIST` | `"recharge_customer_list"` | `RechargeCustomerListScreen` | Only destination; shares a single `RechargeViewModel` via `hiltViewModel(parentEntry)` scoped to the graph's back-stack entry |

The four commission dialogs are **not** navigation destinations — they are M3 `AlertDialog` composables rendered inside `RechargeCustomerListScreen` based on `dialogState`. They have no routes and consume no navigation state.

```
RECHARGE_GRAPH_ROUTE ("recharge_graph")
└── RechargeRoutes.CUSTOMER_LIST ("recharge_customer_list")
    └── RechargeCustomerListScreen
        ├── LoadingScreen               ← RechargeUiState.Loading
        ├── ErrorScreen                 ← RechargeUiState.Error
        ├── EmptyState                  ← Loaded + customers.isEmpty()
        ├── Customer LazyColumn         ← Loaded + customers.isNotEmpty()
        ├── ConfirmationDialog          ← dialogState: Confirmation
        ├── ProcessingDialog            ← dialogState: Processing
        ├── CommissionSuccessDialog     ← dialogState: CommissionCalculated
        └── CommissionReleasedDialog    ← dialogState: CommissionReleased
```

---

## §4 — Screen 1 — Recharge Customer List (`RechargeCustomerListScreen`)

**Route:** `recharge_customer_list`
**Composable:** `RechargeCustomerListScreen(navController, viewModel)`
**Primary question:** "Kaun kaun sa customer pending hai, aur maine kaunse collect kar liye?"
**Dominant action:** Batch-select customers → tap `recharge.cta.done` → confirm → release commission.

### §4.1 Scaffold layout

The screen uses Material3 `Scaffold` with:
- `topBar` — `ModuleHeader` (shared composable from `core/common`)
- `bottomBar` — conditional primary CTA button (see §4.3)
- content slot — state-dispatched content (§4.4)

```
┌─────────────────────────────────────────────┐ 0dp
│ [←]  रिचार्ज ISP                      [⟳]  │  ← ModuleHeader · brand.secondary bg (per shared)
├─────────────────────────────────────────────┤
│                                             │
│  (content slot — morphs by uiState)         │
│                                             │
│   LOADING: centred CircularProgressIndicator│
│   ERROR  : icon + "कुछ गलत हो गया" + retry │
│   EMPTY  : "कोई बाकी रिचार्ज नहीं"           │
│   LOADED : LazyColumn of RechargeCustomerCard│
│                                             │
├─────────────────────────────────────────────┤
│ ┌─────────────────────────────────────────┐ │
│ │          रिचार्ज हो गया                  │ │  ← Primary CTA (only if ≥1 selected)
│ └─────────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
         ↑
         navigationBarsPadding() applied on CTA
```

```
┌─────────────────────────────────────────────┐ 0dp
│ [←]  रिचार्ज ISP                      [⟳]  │  ← ModuleHeader · brandSecondary bg
├─────────────────────────────────────────────┤ 48dp
│                                             │
│  (content slot — morphs by uiState)         │
│                                             │
│   LOADING: centred CircularProgressIndicator│
│   ERROR  : icon + "कुछ गलत हो गया" + retry │
│   EMPTY  : "कोई बाकी रिचार्ज नहीं"           │
│   LOADED : LazyColumn of RechargeCustomerCard│
│            (lg horizontal, md vertical,     │
│             md spacedBy between cards)      │
│                                             │
├─────────────────────────────────────────────┤ ← HorizontalDivider (1dp, strokePrimary)
│ [☑︎]  सभी चुनें (N)                           │  ← Select-All row (always visible)
│ ┌─────────────────────────────────────────┐ │
│ │      कनेक्शन चुनें  /  रिचार्ज हो गया (N)    │ │  ← two-state CTA (disabled/enabled)
│ └─────────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
         ↑
         navigationBarsPadding() applied on the bottom-bar Column
```

### §4.2 Top bar — `ModuleHeader`

| Property | Value (from code) |
|---|---|
| Title | `WiomLabels.get("recharge.screen.title")` — "रिचार्ज ISP" / "Recharge ISP" |
| Leading | Back arrow — calls `navigateBack` → Home |
| Trailing action | `IconButton` with `Icons.Default.Refresh`, contentDescription = `recharge.icon.refresh`, tint = `WiomColors.textInverse`, onClick = `viewModel.loadCustomers()` |

The header is the shared `ModuleHeader` composable; no overrides other than the refresh action slot. Background and height are inherited from the shared component (per NetBox Spec v2.2 pattern).

### §4.3 Bottom bar — primary CTA

The CTA is rendered **only** when `uiState is RechargeUiState.Loaded && viewModel.hasSelectedCustomers == true`. When zero customers are checked, or when loading / error / empty, the bottom bar is not drawn at all.

| Property | Value |
|---|---|
| Visibility gate | `uiState is Loaded` AND `customers.any { it.isChecked }` |
| Container color | `WiomColors.brandPrimary` |
| Content color | `WiomColors.textOnBrand` |
| Shape | `RoundedCornerShape(WiomRadius.cta)` |
| Padding | `WiomSpacing.lg` on all sides + `navigationBarsPadding()` |
| Width | `fillMaxWidth()` |
| Label | `WiomLabels.get("recharge.cta.done")` — "रिचार्ज हो गया" / "Recharge Done" |
| Label style | `WiomTextStyle.cta` |
| onClick | `viewModel.onRechargeDoneClicked()` → opens Confirmation dialog |

**Important:** The CTA label reads "रिचार्ज हो गया" ("recharge is done") — this is a *past tense* claim. The CSP is affirming that they have already collected the money for the selected customers. This is not a "process recharge now" action; it is a "confirm completed collections" action. (See §11 Open Question OQ-1.)

### §4.4 Content states

The `Box` content slot switches on `uiState` with a `when` expression:

| `RechargeUiState` | Rendered composable | Source |
|---|---|---|
| `Loading` (data object) | `LoadingScreen(fillMaxSize)` | `RechargeComponents.kt` |
| `Error` (data object) | `ErrorScreen(onRetry = viewModel::loadCustomers, fillMaxSize)` | `RechargeComponents.kt` |
| `Loaded` + `customers.isEmpty()` | `EmptyState(fillMaxSize)` | `RechargeComponents.kt` |
| `Loaded` + customers present | `LazyColumn` of `RechargeCustomerCard`, keyed by `customer.rechargeTicketId`, trailing 80dp Spacer item | inline in screen |

**Bottom spacer:** An 80dp `Spacer` item is added as the last item of the `LazyColumn` so that the last customer card is not visually hidden under the primary CTA button. This is a layout workaround and should be replaced by a named `ctaClearance` token (OQ-22).

**Pull-to-refresh:** None in code. The only refresh mechanism is the header refresh icon.

### §4.5 LOADING state

| Element | Spec |
|---|---|
| Container | `Box`, fillMaxSize, contentAlignment = Center |
| Indicator | `CircularProgressIndicator(color = WiomColors.brandPrimary)` — default M3 size and stroke |
| Copy | None |
| Entry | Set by `init { loadCustomers() }` and by every call to `loadCustomers()` (refresh, retry) |

### §4.6 ERROR state

| Element | Spec | Token |
|---|---|---|
| Layout | `Column`, centred | — |
| Icon | `Icons.Default.Info`, 48dp | `WiomColors.textSecondary` |
| Title | `recharge.error.title` — "कुछ गलत हो गया" / "Something went wrong" | `WiomTextStyle.body`, `WiomColors.textPrimary` |
| Retry link | `recharge.error.retry` — "फिर से कोशिश करें" / "Tap to retry" | `WiomTextStyle.bodySmall`, `WiomColors.brandPrimary`, `clickable` → `viewModel.loadCustomers()` |
| Spacing | `md` between icon and title, `sm` between title and retry | `WiomSpacing` |

The retry link is **text only**, not a button. Tap target is the text itself (no padding around the `clickable`). See §11 OQ-4 for tap-target concern.

### §4.7 EMPTY state

| Element | Spec |
|---|---|
| Container | `Box`, fillMaxSize, centred |
| Copy | `recharge.empty` — "कोई बाकी रिचार्ज नहीं" / "No pending recharges" |
| Style | `WiomTextStyle.body`, `WiomColors.textSecondary` |
| Illustration | None |
| CTA | None (no "go back to Home" link — user uses system back or header back arrow) |

### §4.8 LOADED — customer list

`LazyColumn` rendering one `RechargeCustomerCard` per `RechargeCustomer`, server-ordered (no client sort), keyed by `rechargeTicketId` for stable recomposition.

See §5.1 for the card spec. No sticky headers, no sections, no grouping, no filters, no search.

---

## §5 — Components catalog (`RechargeComponents.kt`)

Seven composables are defined in this file. All are used only inside the recharge module.

### §5.1 `RechargeCustomerCard(customer, onCheckedChange, modifier)`

The primary cell for the customer list. Mirrors `GetPaidCustomerCardWidget` from the Flutter codebase (per code comment).

**Inputs:**

| Param | Type | Role |
|---|---|---|
| `customer` | `RechargeCustomer` | Full domain model — see §8 |
| `onCheckedChange` | `(Boolean) -> Unit` | Invoked on checkbox change OR on card-body tap (both paths toggle the same way) |
| `modifier` | `Modifier` | Default `Modifier` — not used by callers |

**Layout:**

```
┌──[Card · 1dp border · radius.card]──────────┐
│ ┌─────┐  ┌─ info column ─────────────────┐ │
│ │ [☐] │  │ 👤 ग्राहक का नाम                │ │
│ │     │  │ 98765 43210                     │ │
│ │     │  │ NB#201 · IDENT-1234            │ │
│ │     │  │                                 │ │
│ │     │  │ [⚡ 100 Mbps]  [Migrated →100] │ │
│ │     │  │                                 │ │
│ │     │  │ ⓘ 14h पहले से बाकी              │ │
│ │     │  └─────────────────────────────────┘ │
│ └─────┘                                       │
└───────────────────────────────────────────────┘
```

**Card container:**

| Property | Value |
|---|---|
| `fillMaxWidth` | yes |
| Horizontal margin | `WiomSpacing.md` |
| Vertical margin | `WiomSpacing.xs` |
| Shape | `RoundedCornerShape(WiomRadius.card)` |
| Container color | `WiomColors.bgSurface` |
| Elevation | 1dp default |
| Border width | 1dp |
| Border color | `WiomColors.brandSelection` (selected) / `WiomColors.bgSecondary` (unselected) |
| Internal padding | `WiomSpacing.md` |
| Tap | `clickable { onCheckedChange(!customer.isChecked) }` — entire card body is a toggle target |

**Selection visual:** selection state is communicated **only** by the border color swap from `bgSecondary` → `brandSelection` (a pink tint `#FFCCED` per `WiomTokens.kt`). There is no background fill change, no elevation change, and no check mark appears outside the `Checkbox`.

**Row — checkbox:**

| Element | Value |
|---|---|
| Composable | M3 `Checkbox` |
| Checked color | `WiomColors.brandPrimary` |
| Unchecked color | `WiomColors.textHint` |
| `onCheckedChange` | Same lambda as the card-body click |

The checkbox and the card body are redundant tap targets that produce the same action. This is explicit in code, not a bug.

**Row — info column (`weight(1f)`):**

| Line | Content | Style | Color |
|---|---|---|---|
| 1 | `Icons.Default.Person` 18dp + 4dp gap + `customer.customerName` | icon tint `textSecondary`; text `WiomTextStyle.cardIdentity` | `textPrimary` |
| 2 | `customer.customerPhone` | `WiomTextStyle.bodySmall` | `textSecondary` |
| 3 | `"${customer.deviceId} · ${customer.identifier}"` | `WiomTextStyle.bodySmall` | `textSecondary` |
| 4 | `SpeedBadge` + (optional) `MigrationChip`, 8dp gap | — | — |
| 5 | `PendingSinceLabel` (only if `customer.addedTime.isNotEmpty()`) | — | — |

Inter-line spacing is `4.dp` raw between lines 1/2, 2/3, and 4/5, and `WiomSpacing.sm` between line 3 and the badge row. See §11 — 4.dp raw constants are a token drift.

### §5.2 `SpeedBadge(speedLimit, modifier)`

Speed chip next to customer info.

| Property | Value |
|---|---|
| Shape | `RoundedCornerShape(4.dp)` (raw — token drift) |
| Padding | 8dp horizontal, 2dp vertical (raw) |
| Icon | `Icons.Default.Speed` 14dp |
| Label | `recharge.speed.mbps` formatted with `speed` |
| Label style | `WiomTextStyle.bodySmall`, `FontWeight.Medium` |
| Color mapping | If `speedLimit >= 100` → bg `WiomColors.bgPositive`, fg `WiomColors.statePositive`. Else → bg `WiomColors.bgWarning`, fg `WiomColors.stateWarning` |

**Decision boundary:** `>= 100 Mbps` is "positive/good" (green), `< 100 Mbps` is "caution" (orange). This is hardcoded in the component and is the only piece of client-side business logic in the feature. See §11 OQ-2.

### §5.3 `MigrationChip(newSpeed, modifier)`

Rendered alongside `SpeedBadge` only when `customer.isMigratedFrom50To100 == true`.

| Property | Value |
|---|---|
| Shape | `RoundedCornerShape(4.dp)` (raw) |
| Padding | 8dp horizontal, 2dp vertical (raw) |
| Background | `WiomColors.bgBrandTint` |
| Text | `recharge.migration.label` formatted with `speed` → "Migrated → {speed} Mbps" |
| Text style | `WiomTextStyle.bodySmall`, `FontWeight.Medium` |
| Text color | `WiomColors.brandPrimary` |

### §5.4 `PendingSinceLabel(addedTime, modifier)`

Shows how long a customer has been waiting for recharge. Client-computes hours from `customer.addedTime` using `Instant.parse` + `Duration.between(...).toHours()`. On parse failure the hours default to `0L`.

| Condition | Treatment |
|---|---|
| `hoursAgo <= 12` | Plain `Text`, color `textSecondary` |
| `hoursAgo > 12` | Leading `Icons.Default.Info` 14dp in `stateNegative` + 4dp gap + `Text` in `stateNegative` |

| Element | Value |
|---|---|
| Text key | `recharge.pending.since` formatted with `hours` → "{hours}h पहले से बाकी" |
| Text style | `WiomTextStyle.bodySmall` |

**Business rule in client:** The 12-hour overdue threshold is hardcoded in `PendingSinceLabel`. This is a client-side business decision (see §11 OQ-3).

### §5.5 `LoadingScreen(modifier)`

`Box` fillMaxSize, centred, containing `CircularProgressIndicator(color = brandPrimary)`. No text. No timeout handling.

### §5.6 `ErrorScreen(onRetry, modifier)`

See §4.6.

### §5.7 `EmptyState(modifier)`

See §4.7.

---

## §6 — Dialog components (declared inside `RechargeCustomerListScreen.kt`)

All four dialogs are M3 `AlertDialog` instances. They are not navigation destinations.

### §6.1 `ConfirmationDialog`

**Trigger:** Tap of the bottom-bar "रिचार्ज हो गया" CTA when ≥1 customer is selected.
**Data:** `dialog.selectedCount` (Int).

| Element | Spec |
|---|---|
| Dismiss-on-outside | Enabled (`onDismissRequest = onDismiss`) |
| Container color | `WiomColors.bgSurface` |
| Title | `recharge.confirm.title` — "क्या आप पक्के हैं?" / "Are you sure?" — `WiomTextStyle.headerTitle`, `textPrimary` |
| Body line 1 | `recharge.confirm.body` formatted with `count` — "आप {count} ग्राहक(ों) के रिचार्ज की पुष्टि कर रहे हैं।" — `body`, `textPrimary` |
| Body line 2 | `recharge.confirm.warning` — "गलत पुष्टि पर जुर्माना लगेगा।" — `body`, `stateNegative` |
| Primary button | `recharge.confirm.yes` — "हाँ, पक्का" / "Yes, Confirm" — filled `brandPrimary`, `textOnBrand`, `radius.cta`, `cta` style |
| Dismiss button | `recharge.confirm.cancel` — "रद्द करें" / "Cancel" — `TextButton`, `textSecondary`, `ctaSecondary` |
| Gap between body lines | `WiomSpacing.sm` |

On confirm → `viewModel.onConfirmRecharge()` → switches dialog to `Processing` and starts `repository.calculateCommission(items)`.
On dismiss → `viewModel.dismissDialog()` → state returns to `None`, selections retained.

### §6.2 `ProcessingDialog`

**Trigger:** Transient state while `calculateCommission` or `releaseCommission` is in flight.
**Data:** None.

| Element | Spec |
|---|---|
| Dismissable | **No** — `onDismissRequest = { }` (explicit empty lambda) |
| Container | `WiomColors.bgSurface` |
| Content | `Row`, centred — `CircularProgressIndicator` 24dp, stroke 2dp, `brandPrimary` + `WiomSpacing.lg` gap + `recharge.processing` ("प्रोसेस हो रहा है..." / "Processing...") |
| Text style | `WiomTextStyle.body`, `textPrimary` |
| Buttons | None (`confirmButton = {}`) |

### §6.3 `CommissionSuccessDialog` (aka "Calculated → Claim")

**Trigger:** `repository.calculateCommission` returned `isSuccess == true`.
**Data:** `commission.amount: Double`, `pendingRechargeCount: Int`.

| Element | Spec |
|---|---|
| Dismissable | **No** |
| Icon | `Icons.Default.CheckCircle`, 48dp, `statePositive` |
| Title | `recharge.commission.title` — "बढ़िया!" / "Great!" — `headerTitle`, `textPrimary` |
| Body | `recharge.commission.body` formatted with `amount` (rendered via `"%.0f".format(amount)`) — "₹ {amount} कमीशन कुछ घंटों में ट्रांसफर हो जाएगा।" |
| Body style | `WiomTextStyle.body`, `textPrimary` |
| Pending line (if `pendingCount > 0`) | `Row` with `Icons.Default.Info` 16dp in `stateWarning` + `xs` gap + `recharge.commission.pending` formatted with `count` — "{count} रिचार्ज अभी बाकी हैं" — in `stateWarning`, `FontWeight.SemiBold` |
| Primary button label | If `pendingCount > 0` → `recharge.commission.cta.rechargeNow` ("अभी रिचार्ज करें"). Else → `recharge.commission.cta.otherTasks` ("अन्य काम देखें") |
| Primary button tap | `viewModel.onClaimCommission()` → `Processing` → `releaseCommission(items)` |
| Secondary button | **None.** The dialog has no cancel / close option. |

**Important:** The dialog name in the UI state is `CommissionCalculated` but the **copy** framing makes it look like the commission has already been earned. The "claim" verb only exists in the handler name `onClaimCommission()`; the button labels read "recharge more" or "other tasks." See §11 OQ-5.

### §6.4 `CommissionReleasedDialog`

**Trigger:** `repository.releaseCommission` returned `isSuccess == true`.
**Data:** `release.amount: Double`, `pendingRechargeCount: Int`.

| Element | Spec |
|---|---|
| Dismissable | **No** |
| Icon | `Icons.Default.CheckCircle`, 48dp, `statePositive` |
| Title | `recharge.released.title` — "कमीशन मिल गया!" / "Commission Released!" — `headerTitle`, `textPrimary` |
| Body | `recharge.released.body` formatted with `amount` (`"%.0f"`) — "₹ {amount} आपके खाते में जमा हो गया।" |
| Primary button label | If `pendingCount > 0` → `recharge.released.cta.more` ("और रिचार्ज करें"). Else → `recharge.released.cta.otherTasks` ("अन्य काम देखें") |
| Primary button tap | `onDone` → `dismissDialog()` → if `pendingCount > 0` re-fetch via `loadCustomers()`; else `navigateBack()` to Home |

---

## §7 — State machine (`RechargeViewModel`)

### §7.1 `RechargeUiState` — the screen-level state

```
sealed interface RechargeUiState
├── data object Loading
├── data object Error
└── data class Loaded(customers: List<RechargeCustomer>, config: RechargeConfig)
```

### §7.2 `RechargeDialogState` — parallel overlay state

```
sealed interface RechargeDialogState
├── data object None
├── data class Confirmation(selectedCount: Int)
├── data object Processing
├── data class CommissionCalculated(commission, pendingRechargeCount, commissionItems)
└── data class CommissionReleased(release, pendingRechargeCount)
```

### §7.3 Transition table

| # | From | Event | Side effect | To |
|---|---|---|---|---|
| T1 | `uiState=Loading` (on `init`) | — | `repository.getPendingClaims("")` (`flowType` defaults to empty string) | `Loaded` on success / `Error` on failure |
| T2 | `uiState=Error` | Tap retry link | `loadCustomers()` | `Loading` → `Loaded` / `Error` |
| T3 | Any | Tap header refresh | `loadCustomers()` | `Loading` → `Loaded` / `Error` |
| T4 | `uiState=Loaded` | Tap card body or checkbox | `toggleCustomerSelection(index)` — rebuilds `customers` list, flipping `isChecked` on one item | `Loaded` (same list, one flipped) |
| T5 | `Loaded` + ≥1 selected | Tap "रिचार्ज हो गया" CTA | `onRechargeDoneClicked()` — reads selection count | `dialogState=Confirmation(selectedCount)` |
| T6 | `Confirmation` | Tap "रद्द करें" | `dismissDialog()` | `dialogState=None` (selections preserved) |
| T7 | `Confirmation` | Tap "हाँ, पक्का" | `onConfirmRecharge()` — builds `RechargeCommissionItem` list from selected `(nasId, fdmId, rechargeTicketId)`; calls `repository.calculateCommission(items)` | `dialogState=Processing` |
| T8 | `Processing` (calculate) | Result success with `isSuccess=true` | — | `dialogState=CommissionCalculated(commission, pendingCount = total−selected, items)` |
| T9 | `Processing` (calculate) | Result with `isSuccess=false` OR failure | — | `dialogState=None` (silent reset — **no error surface**) |
| T10 | `CommissionCalculated` | Tap "अभी रिचार्ज करें" / "अन्य काम देखें" | `onClaimCommission()` → `repository.releaseCommission(items)` | `dialogState=Processing` |
| T11 | `Processing` (release) | Result success with `isSuccess=true` | — | `dialogState=CommissionReleased(release, pendingCount)` |
| T12 | `Processing` (release) | Result with `isSuccess=false` OR failure | — | `dialogState=None` (silent reset — **no error surface**) |
| T13 | `CommissionReleased` + `pendingCount>0` | Tap "और रिचार्ज करें" | `dismissDialog()` → `loadCustomers()` | `dialogState=None`, `uiState=Loading` → `Loaded` |
| T14 | `CommissionReleased` + `pendingCount==0` | Tap "अन्य काम देखें" | `dismissDialog()` → `navigateBack()` | Home |
| T15 | Any | Back press / header back arrow | `navigateBack()` → `AppRoutes.HOME` with `popUpTo(HOME_GRAPH, inclusive=false)` | Home |

### §7.4 Initialization

`init { loadCustomers() }` — the first thing the ViewModel does is fetch pending claims with an empty `flowType` string. There is no login gate, permission gate, or readiness gate inside the module itself.

### §7.5 Selection computation

`hasSelectedCustomers: Boolean` is a live getter that evaluates `(uiState as? Loaded)?.customers.any { it.isChecked } == true`. The bottom CTA uses this to decide visibility. It is evaluated on every recomposition.

### §7.6 `pendingRechargeCount` derivation

Computed inside `onConfirmRecharge()` as `current.customers.size - selected.size` **at the time of confirm**. This value is frozen into the `CommissionCalculated` state — it is **not** re-derived after recharge. In practice this means: if the CSP had 5 customers loaded and selected 3, `pendingRechargeCount = 2`, and both post-release CTAs ("और रिचार्ज करें" vs "अन्य काम देखें") are driven by this frozen 2.

---

## §8 — Domain model (`core/model/recharge/RechargeModels.kt`)

### §8.1 `RechargeCustomer` (data class)

Fields used by the current UI are marked **USED** below. All fields come from the server domain model; the model mirrors the Flutter payload.

| Field | Type | Default | Used by UI |
|---|---|---|---|
| `accountId` | Int | 0 | — |
| `installerUserId` | Int | 0 | — |
| `lcoAccountId` | Int | 0 | — |
| `nasId` | Int | 0 | **USED** (commission payload key) |
| `fdmId` | Int | 0 | **USED** (commission payload key) |
| `deviceId` | String | `""` | **USED** (line 3 `deviceId · identifier`) |
| `firmware` | String | `""` | — |
| `customerName` | String | `""` | **USED** (line 1) |
| `customerPhone` | String | `""` | **USED** (line 2) |
| `address` | String | `""` | — |
| `identifier` | String | `""` | **USED** (line 3) |
| `wanType` | String | `""` | — |
| `lcoName` | String | `""` | — |
| `phase` | String | `""` | — |
| `routerState` | String | `""` | — |
| `wgStatus` | Int | 0 | — |
| `speedLimit` | Int | 0 | **USED** (SpeedBadge) |
| `timePlanMonths` | Int | 0 | — |
| `deviceId` | String | `""` | **USED** (line 3) |
| `addedTime` | String (ISO instant) | `""` | **USED** (PendingSinceLabel) |
| `modifiedTime` | String | `""` | — |
| `lastPingTime` | String | `""` | — |
| `rechargeTicketId` | Int | 0 | **USED** (LazyColumn key + commission payload) |
| `rechargeRequestId` | Int | 0 | — |
| `customerId` | Int | 0 | — |
| `status` | `RechargeStatus` | `UNKNOWN` | — |
| `fixedIncentive` | Double | 0.0 | — |
| `rechargeProofImageUrl` | String | `""` | — |
| `isMigratedFrom50To100` | Boolean | false | **USED** (MigrationChip gate) |
| `newSpeedLimit` | Int | 0 | **USED** (MigrationChip label) |
| `executionId` | Long | 0L | — |
| `isChecked` | Boolean | false | **USED** (selection UI) — note: client-owned selection state travels on the domain model, not a separate VM collection |

**Orphan fields:** `address`, `firmware`, `wanType`, `lcoName`, `phase`, `routerState`, `wgStatus`, `timePlanMonths`, `modifiedTime`, `lastPingTime`, `rechargeRequestId`, `customerId`, `status`, `fixedIncentive`, `rechargeProofImageUrl`, `executionId`, `accountId`, `installerUserId`, `lcoAccountId` are in the model but not surfaced on the card. See §11 OQ-6.

### §8.2 `RechargeStatus` enum

`@Serializable enum class RechargeStatus { PENDING, IN_PROGRESS, FAILED, SUCCESS, UNKNOWN }` — the 5 values exist in code but **none** of them drives any visual treatment on the card today. The UI renders every customer the same regardless of `status`.

### §8.3 `RechargeConfig` (data class)

```
rechargeProofDate: String? = null
rechargeProofEnabled: Boolean = false
rechargeProofVideoUrl: String? = null
```

Carried in `RechargeUiState.Loaded(config = ...)`. **Not read anywhere in the current UI.** Implies a future "recharge proof" step (image/video capture?) that is not implemented. See §11 OQ-7.

### §8.4 `PendingClaimsResponse`

`{ customers: List<RechargeCustomer>, config: RechargeConfig }` — single wrapper carried end-to-end.

### §8.5 `CalculateCommissionResult` / `ReleaseCommissionResult`

```
amount: Double
status: Int (isSuccess = status == 0)
message: String
```

`status == 0` is the success sentinel. `message` is the only piece of human-readable failure context provided by the backend contract but **is not surfaced anywhere in the UI** — both failure paths silently collapse to `dialogState=None`.

### §8.6 `RechargeCommissionItem`

`{ nasId: Int, fdmId: Int, rechargeTicketId: Int }` — compact payload built from selected customers for both `calculateCommission` and `releaseCommission` requests.

---

## §9 — Copy references

Every string rendered by this module resolves through `WiomLabels.get(key)` or `WiomLabels.format(key, map)`. The full key list, sourced from `app/src/main/assets/recharge_labels_v1.0_hi_en.json` and verified against the composables:

| Key | Used in | Placeholders | Hindi | English |
|---|---|---|---|---|
| `recharge.screen.title` | ModuleHeader title | — | रिचार्ज ISP | Recharge ISP |
| `recharge.icon.refresh` | Refresh icon `contentDescription` | — | रिफ्रेश | Refresh |
| `recharge.cta.done` | Bottom-bar primary CTA | — | रिचार्ज हो गया | Recharge Done |
| `recharge.confirm.title` | Confirmation dialog title | — | क्या आप पक्के हैं? | Are you sure? |
| `recharge.confirm.body` | Confirmation dialog body line 1 | `{count}` | आप {count} ग्राहक(ों) के रिचार्ज की पुष्टि कर रहे हैं। | You are confirming recharge for {count} customer(s). |
| `recharge.confirm.warning` | Confirmation dialog body line 2 | — | गलत पुष्टि पर जुर्माना लगेगा। | Wrong confirmation will lead to penalty. |
| `recharge.confirm.yes` | Confirmation primary button | — | हाँ, पक्का | Yes, Confirm |
| `recharge.confirm.cancel` | Confirmation dismiss button | — | रद्द करें | Cancel |
| `recharge.processing` | Processing dialog | — | प्रोसेस हो रहा है... | Processing... |
| `recharge.commission.title` | CommissionCalculated title | — | बढ़िया! | Great! |
| `recharge.commission.body` | CommissionCalculated body | `{amount}` | ₹ {amount} कमीशन कुछ घंटों में ट्रांसफर हो जाएगा। | ₹ {amount} commission will be transferred within hours. |
| `recharge.commission.pending` | CommissionCalculated pending line | `{count}` | {count} रिचार्ज अभी बाकी हैं | {count} recharges are still pending |
| `recharge.commission.cta.rechargeNow` | CommissionCalculated button (pending>0) | — | अभी रिचार्ज करें | Recharge Now |
| `recharge.commission.cta.otherTasks` | CommissionCalculated button (pending==0) | — | अन्य काम देखें | Check Other Tasks |
| `recharge.released.title` | CommissionReleased title | — | कमीशन मिल गया! | Commission Released! |
| `recharge.released.body` | CommissionReleased body | `{amount}` | ₹ {amount} आपके खाते में जमा हो गया। | ₹ {amount} has been credited to your account. |
| `recharge.released.cta.more` | CommissionReleased button (pending>0) | — | और रिचार्ज करें | Recharge More |
| `recharge.released.cta.otherTasks` | CommissionReleased button (pending==0) | — | अन्य काम देखें | See Other Tasks |
| `recharge.speed.mbps` | SpeedBadge label | `{speed}` | {speed} Mbps | {speed} Mbps |
| `recharge.migration.label` | MigrationChip label | `{speed}` | Migrated → {speed} Mbps | Migrated → {speed} Mbps |
| `recharge.pending.since` | PendingSinceLabel | `{hours}` | {hours}h पहले से बाकी | Pending since {hours}h ago |
| `recharge.error.title` | ErrorScreen title | — | कुछ गलत हो गया | Something went wrong |
| `recharge.error.retry` | ErrorScreen retry link | — | फिर से कोशिश करें | Tap to retry |
| `recharge.empty` | EmptyState | — | कोई बाकी रिचार्ज नहीं | No pending recharges |

**Total:** 24 keys, all registered, all resolved. No orphans. No raw Hindi / English literals in the composables (verified by inspection of both files).

---

## §10 — Design tokens used

All tokens referenced by composables in the recharge module. Grouped by token namespace.

### §10.1 Colors (`WiomColors` via `WiomTokens.kt`)

| Token | Usage |
|---|---|
| `WiomColors.brandPrimary` | Primary CTA bg; confirm button bg; retry link fg; checkbox checked; loading spinner; migration chip text; commission dialog icon placeholder |
| `WiomColors.brandSelection` (brand/200 `#FFCCED`) | Selected card border |
| `WiomColors.bgBrandTint` | MigrationChip background |
| `WiomColors.bgSurface` | Dialog container; customer card container |
| `WiomColors.bgSecondary` | Unselected card border |
| `WiomColors.bgPositive` | SpeedBadge bg when `speed ≥ 100` |
| `WiomColors.bgWarning` | SpeedBadge bg when `speed < 100` |
| `WiomColors.textPrimary` | Customer name, dialog titles, dialog body |
| `WiomColors.textSecondary` | Phone, `deviceId · identifier`, error icon, `PendingSinceLabel` default, cancel button, error retry secondary color, empty state |
| `WiomColors.textHint` | Unchecked checkbox color |
| `WiomColors.textInverse` | Header refresh icon tint |
| `WiomColors.textOnBrand` | Primary CTA content color |
| `WiomColors.statePositive` | SpeedBadge fg when `speed ≥ 100`; CommissionCalculated/Released success icon |
| `WiomColors.stateWarning` | SpeedBadge fg when `speed < 100`; pending-line icon + text in CommissionCalculated |
| `WiomColors.stateNegative` | Confirmation warning line; `PendingSinceLabel` when `hours > 12` |

### §10.2 Spacing (`WiomSpacing`)

Used: `xs`, `sm`, `md`, `lg`. (`xl`, `xxl` not used in this module.)

| Token | Where |
|---|---|
| `xs` | Customer card vertical margin; icon→text gap in pending line and commission-pending line |
| `sm` | Gap after info column rows; dialog line gap; error icon→text gap; refresh→loader spacing |
| `md` | Customer card horizontal margin; customer card internal padding; error icon→title gap; checkbox→info gap |
| `lg` | Bottom CTA padding; processing dialog progress→text gap |

### §10.3 Radius (`WiomRadius`)

| Token | Where |
|---|---|
| `WiomRadius.card` | Customer card shape; customer card border |
| `WiomRadius.cta` | Primary bottom CTA; confirm button; claim button; done button |

### §10.4 Typography (`WiomTextStyle`)

| Token | Where |
|---|---|
| `WiomTextStyle.cardIdentity` | Customer name |
| `WiomTextStyle.body` | Dialog body, error title, empty copy, processing text |
| `WiomTextStyle.bodySmall` | Phone, `deviceId · identifier`, badge labels, migration chip, pending label, error retry link |
| `WiomTextStyle.headerTitle` | Dialog titles |
| `WiomTextStyle.cta` | Primary button labels |
| `WiomTextStyle.ctaSecondary` | Confirmation "रद्द करें" button |

### §10.5 Raw values in code (token drift to correct)

| Raw value | Location | Should be |
|---|---|---|
| `4.dp` (RoundedCornerShape on badges) | `SpeedBadge`, `MigrationChip` | `WiomRadius.chip` or similar |
| `8.dp horizontal, 2.dp vertical` padding on badges | `SpeedBadge`, `MigrationChip` | Named chip padding token |
| `4.dp` gaps between info lines | `RechargeCustomerCard` info column | `WiomSpacing.xs` (or similar) |
| `14.dp`, `16.dp`, `18.dp`, `24.dp`, `48.dp` icon sizes | Various | Named icon-size tokens (if registry defines them) |
| `80.dp` bottom spacer in LazyColumn | `RechargeCustomerListScreen` | CTA-clearance token |
| `1.dp` elevation + border on card | `RechargeCustomerCard` | Elevation/border token |

These are existing raw values in the current code, not something this spec introduces. See §11 OQ-8.

### §10.6 Design system drift from Figma DS (platform-wide, surfaced by this audit)

The Recharge feature uses `WiomTokens.kt` as instructed by `docs/CLAUDE.md` Rule 5. However, `WiomTokens.kt` itself drifts from the canonical Figma design system (`CA_Design-System`, file key `T0klEs1aPBk7BOVZonc8JC`, exposed via the `wiom-design-ui` skill). This is **not a Recharge-specific bug** — it affects every feature. Documented here so the Recharge spec does not silently ratify the drift.

**Severity key:** 🔴 rule violation · 🟠 token drift (wrong value) · 🟡 missing token (falls back to raw dp)

#### §10.6.1 Color drifts — `WiomColors` vs Figma DS

| Role | Figma DS | `WiomColors` | Severity | Notes |
|---|---|---|---|---|
| Surface (card bg) | `#FAF9FC` (warm white) | `bgSurface = #FFFFFF` | 🟠 | Cards appear cooler than Figma. |
| Screen background | `#E8E4F0` (lavender) | `bgScreen = #F5F6F7` | 🟠 | Screen loses Wiom brand tint. |
| Text secondary | `#665E75` (neutral/700) | `textSecondary = #5C5469` | ✅ | Intentional a11y darken (5.0:1 sunlight PASS, per comment in `WiomTokens.kt`). Not a drift. |
| Success text | `#008043` (positive/600) | `statePositive = #2E7D32` (Material green 800) | 🟠 | SpeedBadge green, success-state text throughout the app are MD3, not Wiom. |
| Error text | `#D92130` (negative/600) | `stateNegative = #C62828` (Material red 800) | 🟠 | Overdue pending-label red, error-state text are MD3, not Wiom. |
| Warning text | `#FF8000` (warning/600) | `stateWarning = #BF360C` (Material deep-orange 900) | 🟠 | Warning orange is MD3, not Wiom. |
| Success bg | `#E1FAED` | `bgPositive = #E8F5E9` | 🟠 | SpeedBadge ≥100 Mbps tint is MD3, not Wiom. |
| Error bg | `#FFE5E7` | `bgNegative = #FFEBEE` | 🟠 | |
| Warning bg | `#FFE6CC` | `bgWarning = #FFF3E0` | 🟠 | SpeedBadge <100 Mbps tint is MD3, not Wiom. |

#### §10.6.2 Radius drifts — `WiomRadius` vs Figma DS

| Role | Figma DS | `WiomRadius` | Severity | Notes |
|---|---|---|---|---|
| Main card (`radius-main-card`) | **16dp** | `card = 12dp` | 🟠 | Every card in the app is 4dp tighter than Figma. |
| Primary button / large (`radius-large`) | **24dp** | `cta = 16dp` | 🟠 | Every CTA is 8dp less rounded than Figma. |
| Inner card (`radius-inner-card`) | 12dp | — (not named, collides with `card`) | 🟡 | Figma separates inner vs. main card; code does not. |
| Small chip / tag (`radius-below-24dp`) | 4dp | — | 🟡 | SpeedBadge/MigrationChip fall back to raw `4.dp`. |
| Small card (`radius-below-40dp`) | 8dp | — | 🟡 | No named token. |
| Full pill (`full`) | 888dp | — | 🟡 | No pill/full-round token in `WiomRadius`. |

#### §10.6.3 Shadow / elevation — `WiomElevation` vs Figma DS

Figma defines **five** shadow tokens: `1dp-shadow`, `2dp-shadow` (main), `4dp-shadow`, `pink-glow-4dp`, `green-glow-4dp`. The DS card pattern explicitly says *"Shadow: 2dp-shadow"*.

`WiomElevation` defines **zero** shadow tokens and ships a comment stating *"Tonal elevation (budget GPU constraint). No shadows except menu drawer and modals."* The `RechargeCustomerCard` uses a raw `1.dp` elevation plus a 1dp stroke.

| Severity | 🟠 Deliberate token-level deviation from Figma DS |
|---|---|
| Impact on Recharge | Cards are visually flatter than Figma. No brand `pink-glow-4dp` or `green-glow-4dp` available to highlight selected/overdue rows. |
| Governance question | Is this "flat-card" direction ratified by design, or a one-time engineering shortcut that should be reversed now that devices are faster? See §11 OQ-18. |

#### §10.6.4 Typography drifts — `WiomTextStyle` vs Figma DS

| Aspect | Figma DS | `WiomTextStyle` | Severity | Notes |
|---|---|---|---|---|
| Font family (Hindi) | **Noto Sans Devanagari** | **No `fontFamily` set on any `TextStyle`** | 🔴 | Every Hindi string in the Recharge flow (and the app) renders in the Android system default Devanagari, not Noto Sans Devanagari. Visual identity drift. |
| Font family (Latin) | **Noto Sans** | No `fontFamily` set | 🔴 | Same — Latin falls back to system sans. |
| Weight set | 400 Regular / 600 SemiBold / 700 Bold — **explicitly forbids 500 Medium** | Tokens use only 400/600/700 ✅ **but** `RechargeComponents.kt:174,192` pass `FontWeight.Medium` (500) directly to `Text()` overriding the style | 🔴 | Direct rule violation in `SpeedBadge` and `MigrationChip`. |
| Naming scale | Atomic: `D1_48_Bold`, `T4_16_Bold`, `L1_16_Bold`, `B2_14_Regular`, etc. | Semantic: `chipValue`, `cardIdentity`, `cta`, `body`, `bodySmall`, `headerTitle`, … | 🟡 | Not wrong per se, but makes designer↔engineer cross-ref slow. No mapping table exists. Recharge `headerTitle` = 16sp Bold 28lh maps to Figma `T4_16_Bold` (16sp Bold 24lh) — **line-height differs** (28 vs 24). |
| Scale values | 12/14/16/20/24/32/40/48 | 12/14/16/20 — **no 24/32/40/48** | 🟡 | Any display/title use-site falls back to raw sp. Recharge does not hit this but platform-wide it's a gap. |

#### §10.6.5 Spacing scale — `WiomSpacing` vs Figma DS

| Figma DS token | Value | `WiomSpacing` equivalent |
|---|---|---|
| `space_4` | 4 | `xs` ✅ |
| `space_8` | 8 | `sm` ✅ |
| `space_12` | 12 | `md` ✅ |
| `space_16` | 16 | `lg` ✅ |
| `space_20` | 20 | `xl` ✅ |
| `space_24` | 24 | ❌ missing |
| `space_32` | 32 | ❌ missing |
| `space_40` | 40 | ❌ missing |
| `space_48` | 48 | ❌ missing |
| `space_64` | 64 | ❌ missing |
| `space_72` | 72 | ❌ missing |
| `space_84` | 84 | ❌ missing |
| `xxs` (2dp) | — | Exists in code but has no Figma counterpart |

Recharge does not currently reach past `lg` (16dp), so the missing large-spacing tokens do not affect this feature today — but the 80dp LazyColumn bottom spacer and the badge padding do fall back to raw dp.

#### §10.6.6 Named-pattern conformance — Recharge vs Figma DS "Reusable Patterns"

| Figma pattern | Figma spec | Recharge implementation | Gaps |
|---|---|---|---|
| **Card** (§Reusable Patterns > Card) | 328×auto, white, **16dp radius**, **16dp padding**, 8dp gap, **2dp-shadow** | `fillMaxWidth`, `bgSurface` (#FFFFFF — wrong shade), `WiomRadius.card` = **12dp**, `WiomSpacing.md` = **12dp padding**, **1dp elevation** (not shadow) | 4dp under-radius; 4dp under-padding; no shadow; bg cooler than #FAF9FC |
| **Primary button** (§Reusable Patterns > Primary Button) | 328×**48**, `#D9008D`, **24dp radius**, L1_16_Bold white text, centered | `fillMaxWidth()` (not 328), brand primary ✅, `WiomRadius.cta` = **16dp**, `WiomTextStyle.cta` = 16sp Bold ✅ | 8dp under-radius; width is full-bleed, not 328 centered |
| **Badge** (§Reusable Patterns > Badge) | auto×20, `#FFE5F6` bg, **4dp radius**, **L3_12_Semibold** `#D9008D` text | `MigrationChip`: `bgBrandTint` ✅, raw 4dp radius ✅ (via raw literal), `bodySmall` (12sp **Regular**) + `FontWeight.Medium` override ❌ | 🔴 `FontWeight.Medium` forbidden by DS; should be SemiBold via a proper `L3_12_Semibold` token |

---

## §11 — Edge cases, error states, open questions & gaps

### §11.1 Edge cases handled in code

| # | Case | Behavior |
|---|---|---|
| E1 | Empty server response | Rendered via `EmptyState` — single-line copy, no CTA. |
| E2 | Network/exception during list fetch | `catch` → `Error`. Error screen shows icon + title + tap-to-retry. |
| E3 | CTA tapped with zero selected | CTA is not visible (`hasSelectedCustomers` false). Guarded again in `onRechargeDoneClicked` with `if (selected.isEmpty()) return`. |
| E4 | Checkbox toggled when state is not Loaded | `toggleCustomerSelection` early-returns if `uiState !is Loaded`. |
| E5 | `addedTime` missing | `PendingSinceLabel` is not rendered at all (`if (customer.addedTime.isNotEmpty())`). |
| E6 | `addedTime` unparseable | `Instant.parse` exception caught → `hoursAgo = 0L` → label renders as "0h पहले से बाकी", not overdue. |
| E7 | Migration flag off | `MigrationChip` not rendered. |
| E8 | Back pressed mid-flow | `BackHandler` routes to `navigateBack()` → Home regardless of dialog state. Open dialogs are dismissed by navigation. |
| E9 | Dialog dismissed mid-Processing | `Processing` dialog is non-dismissable (`onDismissRequest = { }`). |

### §11.2 Error states **not** handled (gaps)

| # | Case | Current behavior | Problem |
|---|---|---|---|
| G1 | `calculateCommission` returns `isSuccess=false` (status ≠ 0) | `dialogState = None` — silent. | User sees the Processing dialog disappear with no feedback. No toast, no error dialog, no row-level flag. The `message` field on the result is discarded. |
| G2 | `calculateCommission` call fails (`onFailure`) | Same silent `None`. | Same — no error surfaced. |
| G3 | `releaseCommission` returns `isSuccess=false` | Silent `None`. | Worst case: commission was calculated but release failed. User has no way to know, no retry path from the UI. |
| G4 | `releaseCommission` call fails (`onFailure`) | Silent `None`. | Same. |
| G5 | Offline / no network on CTA tap | Propagates through `Result.onFailure` → G2 / G4. | No offline banner, no queue. |
| G6 | Partial commission (some selected ok, some failed) | Not modeled — backend contract does not carry a partial-success shape. | Unknown. |

### §11.3 Open questions for design / product / backend

| # | Area | Question |
|---|---|---|
| **OQ-1** | Copy / verb framing | The primary CTA "रिचार्ज हो गया" + confirm copy "पुष्टि कर रहे हैं" reads as "I have already collected the money, recording it now." Is the CSP actually executing the recharge from this screen, or only claiming commission on a recharge that happened out-of-band? The VM methods are called `onRechargeDoneClicked` and `releaseCommission`, which support the "claiming commission for work already done" reading. Confirm intent for the locked v2. |
| **OQ-2** | Business rule | Hardcoded speed threshold `speedLimit >= 100` splits `SpeedBadge` into "good" vs "caution" colors. Is 100 Mbps the product decision, or should this come from server config (`RechargeConfig` or per-customer payload)? Currently a client-side business rule → violates rendering skills. |
| **OQ-3** | Business rule | Hardcoded "overdue if pending > 12 hours" in `PendingSinceLabel`. Same concern as OQ-2 — client-side threshold, no server control. |
| **OQ-4** | Tap target | `ErrorScreen` retry link is a bare `Text` with `clickable` — no padding, no button affordance. 48dp minimum tap target not guaranteed. Should it be a proper `TextButton` or filled button? |
| **OQ-5** | Dialog flow copy | `CommissionSuccessDialog` uses the title "बढ़िया!" and body "कमीशन कुछ घंटों में ट्रांसफर हो जाएगा" before the release call is even made. The user then taps "अभी रिचार्ज करें" which does `releaseCommission`. The current framing makes users think the commission is already in flight when the release step hasn't fired. Two possible fixes: (a) rewrite copy to be explicit about the two-step process; (b) collapse into a single backend call and drop the intermediate dialog. Decision needed. |
| **OQ-6** | Data model | ~19 fields on `RechargeCustomer` are unused by the UI (see §8.1). Options: (a) trim the model to what UI uses; (b) surface more fields on the card (address? plan months? LCO name?); (c) keep for future use and document. |
| **OQ-7** | Future feature | `RechargeConfig` (`rechargeProofEnabled`, `rechargeProofDate`, `rechargeProofVideoUrl`) is carried through the UI state but never read. Implies an unshipped "recharge proof" capture step. Confirm scope / timeline / whether this belongs in v1 or later. |
| **OQ-8** | Token compliance | `SpeedBadge` and `MigrationChip` use raw `4.dp`, `8.dp`, `2.dp`, and inter-line `4.dp` gaps inside `RechargeCustomerCard`. These should bind to named tokens per Rule 5 in `docs/CLAUDE.md`. Need design confirmation of the final values before tokenizing. |
| **OQ-9** | Empty state | The empty screen is a centred single line with no illustration and no "back to home" CTA. Should it use the shared empty-state component from the Component Registry? |
| **OQ-10** | Refresh UX | Only refresh mechanism is the header icon. No pull-to-refresh. Is that acceptable for a short-list feature? |
| **OQ-11** | Selection preservation on refresh | Tapping the header refresh while selections exist silently wipes them (fresh `Loaded` state with new customers, server-ordered, no `isChecked` preserved). Is this intended? |
| **OQ-12** | Recharge status enum | `RechargeStatus` has 5 values (PENDING / IN_PROGRESS / FAILED / SUCCESS / UNKNOWN) but none drive visual state. If a customer already has `status=SUCCESS` or `IN_PROGRESS`, should they still be selectable? Should they render with a different pill? |
| **OQ-13** | Customer identity on card | The card shows `customerName`, `customerPhone`, `deviceId · identifier`. The Home spec and NetBox spec use NB# identifiers as the primary line. Is customerName the correct primary identity for CSPs who think in device IDs? |
| **OQ-14** | Flow type parameter | `loadCustomers(flowType: String = "")` and `repository.getPendingClaims(flowType: String = "")` pass an empty string by default and no caller ever supplies a different value. Unclear what `flowType` values exist and whether the UI needs to set them. |
| **OQ-15** | Commission amount format | `"%.0f".format(amount)` renders the commission as a whole rupee with no formatting (no comma grouping, no ₹ symbol from code — only from the label template). Is `₹ 1500` the intended shape vs `₹ 1,500`? |
| **OQ-16** | Confirmation warning tone | "गलत पुष्टि पर जुर्माना लगेगा" is a strong negative framing. Is the penalty real and deterministic, or is this language soft-coded deterrence? Copy decision. |
| **OQ-17** | Two redundant tap targets on card | Checkbox + whole-card-tap both toggle selection. Standard Material pattern is one or the other. Is the dual-target an accessibility choice or an oversight? |
| **OQ-18** | 🟠 Platform — DS drift (governance) | `WiomTokens.kt` systematically drifts from the Figma DS (`T0klEs1aPBk7BOVZonc8JC`) on card radius (12dp vs 16dp), CTA radius (16dp vs 24dp), surface color (`#FFFFFF` vs `#FAF9FC`), screen bg (`#F5F6F7` vs `#E8E4F0`), and success/error/warning semantic colors (MD3 palette vs Wiom `#008043 / #D92130 / #FF8000`). See §10.6.1–§10.6.2. This is an app-wide drift, not Recharge-specific — but every locked visual spec is implicitly ratifying the MD3 values. **Decision needed:** realign `WiomTokens.kt` to Figma DS (cross-feature regression pass required), or amend every locked spec to state that Wiom ships a "sunlight-safe / GPU-budget" variant of the DS. Tracked here as a Recharge-OQ only because this audit surfaced it. |
| **OQ-19** | 🔴 Typography — Noto Sans Devanagari not applied | None of the `WiomTextStyle` tokens set a `fontFamily`. Every Hindi string in the Recharge flow (and in the rest of the app) renders in the Android system default Devanagari, not in Noto Sans Devanagari as required by `wiom-design-ui`. Decision: ship Noto Sans + Noto Sans Devanagari in the app (`assets/fonts/` or Google Fonts runtime), wire into every `TextStyle` via `fontFamily = WiomFontFamily`, and regression-test every locked spec. See §10.6.4. |
| **OQ-20** | 🔴 Typography rule violation — `FontWeight.Medium` in Recharge | `RechargeComponents.kt:174` (SpeedBadge) and `:192` (MigrationChip) pass `FontWeight.Medium` (500) directly to `Text()`, overriding the `WiomTextStyle.bodySmall` token weight. Figma DS explicitly forbids weight 500 — only 400/600/700 are allowed. Fix: replace with a `SemiBold` (600) style — ideally a new `WiomTextStyle.badgeLabel` = 12sp SemiBold 20lh (i.e., the Figma `L3_12_Semibold` token). See §10.6.4 and §10.6.6. |
| **OQ-21** | 🟠 Elevation — no shadow tokens | Figma DS specifies `1dp-shadow`, `2dp-shadow` (main, for cards), `4dp-shadow`, and brand glow variants (`pink-glow-4dp`, `green-glow-4dp`). `WiomElevation` ships zero shadow tokens and uses a raw `1.dp` elevation on the Recharge card. The code's governing comment ("No shadows except menu drawer and modals — GPU budget constraint") is a deliberate deviation from DS. **Decision needed:** ratify the flat-card direction in Figma, or restore `2dp-shadow` on cards and measure GPU impact on the target low-end Bharat device. If brand glow is available, use `pink-glow-4dp` for the selected customer card (currently rendered as a 1dp `brandSelection` stroke). See §10.6.3. |
| **OQ-22** | 🟡 Missing icon-size and bottom-clearance tokens | `RechargeComponents.kt` uses raw `14dp`, `16dp`, `18dp`, `24dp`, `48dp` for icon sizes; `RechargeCustomerListScreen.kt:142` uses a raw `80.dp` Spacer to clear the bottom CTA. Add `WiomIconSize.*` (xs/sm/md/lg/xl) and `WiomSpacing.ctaClearance` to `WiomTokens.kt` so these stop drifting. See §10.5 and §10.6. |

### §11.4 Invariants present in the current code (should hold in v2)

| # | Invariant |
|---|---|
| R-01 | Single recharge screen for all recharge operations — no per-status or per-flow-type screen variants. |
| R-02 | Server-ordered list — no client sort (`itemsIndexed` walks the list in received order). |
| R-03 | Primary CTA never visible without ≥1 selected customer. |
| R-04 | `Processing` dialog is non-dismissable. |
| R-05 | `CommissionCalculated` and `CommissionReleased` dialogs are non-dismissable — user must pick an exit CTA. |
| R-06 | Commission `pendingRechargeCount` is frozen at `onConfirmRecharge` time and never re-derived. |
| R-07 | Back always goes to `AppRoutes.HOME`, not to the previous back-stack entry. |
| R-08 | Every string resolves via `WiomLabels`. |
| R-09 | ViewModel is scoped to the graph's parent entry via `hiltViewModel(parentEntry)` — survives recomposition within the graph but does not survive leaving and re-entering. |

---

## §12 — Validation checklist (for review of the current build)

| # | Check |
|---|---|
| R-1 | Recharge screen opens when tapping a Home batch card with `batchType == "RECHARGE"` |
| R-2 | Recharge screen opens when tapping a batch item CTA with `ctaAction == "COLLECT_RECHARGE"` |
| R-3 | System back and header back both return to Home via `popUpTo(HOME_GRAPH)` |
| R-4 | Header title renders `recharge.screen.title` from WiomLabels |
| R-5 | Header refresh icon re-fetches customer list |
| R-6 | Loading shows centred progress indicator in `brandPrimary` |
| R-7 | Error shows icon + title + tap-to-retry; retry re-fetches |
| R-8 | Empty shows `recharge.empty` copy only |
| R-9 | Loaded list renders one `RechargeCustomerCard` per customer in server order |
| R-10 | Card border color = `brandSelection` when `isChecked`, else `bgSecondary` |
| R-11 | Tapping anywhere on the card toggles selection (checkbox + body both work) |
| R-12 | SpeedBadge is green when `speed >= 100`, orange when `< 100` |
| R-13 | MigrationChip renders only when `isMigratedFrom50To100 == true` |
| R-14 | PendingSinceLabel renders only when `addedTime.isNotEmpty()` |
| R-15 | PendingSinceLabel shows negative-colored info icon when hours > 12 |
| R-16 | CTA "रिचार्ज हो गया" shows only when at least one card is selected |
| R-17 | Tap CTA → ConfirmationDialog with correct `{count}` placeholder |
| R-18 | Confirmation "हाँ, पक्का" → ProcessingDialog → CommissionSuccessDialog (on success) |
| R-19 | CommissionSuccessDialog "अभी रिचार्ज करें" → ProcessingDialog → CommissionReleasedDialog (on success) |
| R-20 | CommissionReleasedDialog `pendingCount > 0` path: tap "और रिचार्ज करें" → reload list |
| R-21 | CommissionReleasedDialog `pendingCount == 0` path: tap "अन्य काम देखें" → back to Home |
| R-22 | ProcessingDialog is non-dismissable |
| R-23 | All dialogs' commission/pending-count copy uses `%.0f` amount formatting |
| R-24 | No raw Hindi strings in `feature/recharge` Kotlin files (run `grep -rn 'Text(".*[अ-ह]' feature/recharge --include="*.kt"`) |
| R-25 | All 24 `recharge.*` keys exist in `recharge_labels_v1.0_hi_en.json` |
| R-26 | CTA bottom button has `navigationBarsPadding()` (gesture-nav clearance) |
| R-27 | LazyColumn has 80dp trailing spacer so last card clears the CTA |
| R-28 | Calculate/release failure does **not** leave the Processing dialog stuck (it collapses to `None`) — **NB: this is current behavior; also triggers G1–G4 in §11.2** |

---

## §13 — What this spec does NOT define

This is a DRAFT extracted from code. The following decisions are explicitly **not** made here and must be resolved before a LOCKED v2:

- Hindi-first copy quality — current copy is functional but not audited against Wiom copy guidelines (casual, positive, benefit-first).
- Recharge proof flow (`RechargeConfig`) — unimplemented.
- Server-driven speed thresholds and overdue thresholds — currently hardcoded.
- Error surfacing for commission failures — currently silent.
- Visual hierarchy between `RechargeStatus` values — unused.
- Accessibility tap-target sizes for the retry link and checkbox.
- Number formatting for commission amounts.
- Behavior under offline / low-connectivity.
- Behavior when a recharge batch is surfaced on Home but the server list is already empty by the time the user arrives (race condition — currently shows EmptyState).

---

*ISP Recharge Visual Spec v1.0 — DRAFT — 2026-04-14 — Wiom Internal*
*Reverse-engineered from commit `ab177c9` (Merge PR #25 — recharge-standard-flow)*
*1 screen · 4 dialogs · 7 reusable composables · 24 WiomLabels keys · 17 open questions*
*Not locked. Awaiting product + design review.*
