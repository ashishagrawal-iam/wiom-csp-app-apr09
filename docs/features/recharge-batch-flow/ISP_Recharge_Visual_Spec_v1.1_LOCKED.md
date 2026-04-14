# CSP App — ISP Recharge Visual Spec v1.1 LOCKED

**Date:** 2026-04-14
**Surface:** Recharge ISP (1 list screen + 3 dialog variants)
**Status:** LOCKED — Phase 0 port applied, walked end-to-end on release-01 emulator, signed off for PR. The 26 open questions captured in §11.3 remain as design/product backlog for v2; they do *not* block the lock — the visual + behavioral contract in this file is the source of truth for implementation.
**Derived-from commit:** `ab177c9` (Merge PR #25 — recharge-standard-flow) + local Phase 0 port 2026-04-14 (branch: `recharge-phase0-port`)
**Predecessor:** `ISP_Recharge_Visual_Spec_v1.0_EXTRACTED.md` (pre-port snapshot)
**v1.1 changelog:**
- §4 Customer list redesigned to 2×2 labeled-field grid (ported from `csp-5-features-v2` PR #5 Phase 0)
- §4.3 Bottom bar now always-visible with Select-All row + two-state CTA (disabled → "कनेक्शन चुनें", enabled → "रिचार्ज हो गया ({n})")
- §5 `SpeedBadge`, `MigrationChip`, `PendingSinceLabel` **deleted** — replaced by `LabeledField` helper
- §6 all dialogs migrated from M3 `AlertDialog` → custom `Dialog` Phase 0 shell
- §6.4 Full-screen `CommissionReleasedScreen` **removed** — `CommissionSuccessDialog` is now the terminal user-facing surface. `releaseCommission` still runs; the `CommissionReleased` VM state is observed via `LaunchedEffect` and drives navigation as a side effect (reload list or `navigateBack` to Home).
- §9 8 label keys orphaned (OQ-24), 7 new keys added
- §10 raw-dp drift narrower; `FontWeight.Medium` rule violation (pre-port OQ-20) retired
- §11 pre-port OQ-2, OQ-3, OQ-16, OQ-20 marked RESOLVED (retired by port); new OQ-23..26 added
- §12 validation checklist rewritten — 32 items (was 28), R-23..26 full-screen clauses removed

**Author note:** Extracted from code and walked on the running emulator screen-by-screen on 2026-04-14. No locked upstream spec exists. This document records what the code currently does so that design, copy, and product can review it against intent and issue a locked v2 on top.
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

Confirmation / Processing / CommissionCalculated are **not** navigation destinations — they are `androidx.compose.ui.window.Dialog` overlays rendered inside `RechargeCustomerListScreen` based on `dialogState`. `CommissionReleased` is a **terminal VM state with no UI**: a `LaunchedEffect(dialogState)` observes the transition, dismisses the dialog, and triggers one of two side effects — `loadCustomers()` (reload in place) when more recharges are still pending, or `navigateBack()` (pop to Home) when all selected customers were recharged.

```
RECHARGE_GRAPH_ROUTE ("recharge_graph")
└── RechargeRoutes.CUSTOMER_LIST ("recharge_customer_list")
    └── RechargeCustomerListScreen
        ├── LaunchedEffect(dialogState)                ← on CommissionReleased → dismiss + (loadCustomers | navigateBack)
        └── Scaffold
            ├── topBar: ModuleHeader
            ├── bottomBar: RechargeBottomBar          ← Loaded + customers.isNotEmpty()
            ├── content:
            │   ├── LoadingScreen                      ← RechargeUiState.Loading
            │   ├── ErrorScreen                        ← RechargeUiState.Error
            │   ├── EmptyState                         ← Loaded + customers.isEmpty()
            │   └── Customer LazyColumn                ← Loaded + customers.isNotEmpty()
            └── Dialog overlays:
                ├── ConfirmationDialog                 ← dialogState: Confirmation
                ├── ProcessingDialog                   ← dialogState: Processing
                └── CommissionSuccessDialog            ← dialogState: CommissionCalculated  (terminal user-facing surface)
```

---

## §4 — Screen 1 — Recharge Customer List (`RechargeCustomerListScreen`)

**Route:** `recharge_customer_list`
**Composable:** `RechargeCustomerListScreen(navController, viewModel)`
**Primary question:** "Kaun kaun sa customer pending hai, aur maine kaunse collect kar liye?"
**Dominant action:** Batch-select customers → tap two-state CTA → confirm → release commission.

> **Design lineage:** §4–§6 were re-laid-out on 2026-04-14 to mirror the Phase 0 acknowledgment flow from `csp-5-features-v2` PR #5. The previous layout (row-stacked info, SpeedBadge / MigrationChip / PendingSinceLabel chips, conditional-visibility CTA, `AlertDialog` overlays) is retired. The purple `ModuleHeader` and both API calls (`calculateCommission` + `releaseCommission`) are retained unchanged. See git history for the pre-port shape.

### §4.1 Scaffold layout

The screen uses a Material3 `Scaffold` with:
- `topBar` — `ModuleHeader` (shared composable from `core/common`, `brandSecondary` background)
- `bottomBar` — `RechargeBottomBar`: always-visible Select-All row + full-width two-state CTA (see §4.3)
- content slot — state-dispatched content (§4.4)

A sibling `LaunchedEffect(dialogState)` is registered outside the Scaffold but inside the composable body. When the VM emits `RechargeDialogState.CommissionReleased`, the effect dismisses the dialog and dispatches the terminal side effect (reload or navigate back, per §6.4). No UI is rendered for the `CommissionReleased` state.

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

The header is the shared `ModuleHeader` composable; no overrides other than the refresh action slot. Background (`brandSecondary`) and height are inherited from the shared component (per NetBox Spec v2.2 pattern). Deliberately kept purple even after the Phase 0 port — Phase 0 in v2 is header-less, but for release-01 we preserve the module-level header for navigation parity with Wallet / NetBox.

### §4.3 Bottom bar — `RechargeBottomBar` (always visible)

The bottom bar is rendered whenever `uiState is RechargeUiState.Loaded && customers.isNotEmpty()`. Unlike the pre-port design, it is **not** gated on selection — it is always present so the Select-All row stays discoverable and the CTA's disabled state educates the user that a selection is required.

**Container:**

| Property | Value |
|---|---|
| Outer | `Column` · `fillMaxWidth` · `background(WiomColors.bgSurface)` · `navigationBarsPadding()` |
| Top divider | `HorizontalDivider`, 1dp, `WiomColors.strokePrimary` |

**Row 1 — Select-All:**

| Property | Value |
|---|---|
| Layout | `Row` · `fillMaxWidth` · `clickable { toggleSelectAll() }` · padding `start=md, end=lg, top=sm, bottom=xs` |
| Checkbox | M3 `Checkbox`, checked = `viewModel.areAllSelected`, `checkedColor=brandPrimary`, `uncheckedColor=textHint`, `onCheckedChange` → `toggleSelectAll()` |
| Label | `recharge.select.all` formatted with `count = selectedCount` → "सभी चुनें ({n})" / "Select All ({n})" — `WiomTextStyle.cardIdentity`, `textPrimary` |

**Row 2 — Primary CTA:**

| Property | Value |
|---|---|
| Composable | M3 `Button`, `fillMaxWidth`, padding `start=lg, end=lg, top=xs, bottom=lg` |
| Enabled | `selectedCount > 0` |
| Enabled container | `WiomColors.brandPrimary` |
| Disabled container | `WiomColors.brandPrimary.copy(alpha = 0.4f)` |
| Content color | `WiomColors.textOnBrand` (both states) |
| Shape | `RoundedCornerShape(WiomRadius.cta)` |
| Label (disabled) | `recharge.cta.prompt` — "कनेक्शन चुनें" / "Select connections" — `WiomTextStyle.cta` |
| Label (enabled) | `recharge.cta.done.count` formatted with `count = selectedCount` → "रिचार्ज हो गया ({n})" / "Recharge Done ({n})" — `WiomTextStyle.cta` |
| onClick | `viewModel.onRechargeDoneClicked()` → opens Confirmation dialog (no-op when disabled) |

**Important:** The enabled CTA label "रिचार्ज हो गया" reads as a *past-tense* claim ("recharge is done"). The CSP is affirming they have already collected the money for the selected customers. The disabled-state label "कनेक्शन चुनें" ("select connections") is an instruction, not an action. This dual framing is intentional. (See §11 OQ-1.)

### §4.4 Content states

The `Box` content slot switches on `uiState` with a `when` expression:

| `RechargeUiState` | Rendered composable | Source |
|---|---|---|
| `Loading` (data object) | `LoadingScreen(fillMaxSize)` | `RechargeComponents.kt` |
| `Error` (data object) | `ErrorScreen(onRetry = viewModel::loadCustomers, fillMaxSize)` | `RechargeComponents.kt` |
| `Loaded` + `customers.isEmpty()` | `EmptyState(fillMaxSize)` | `RechargeComponents.kt` |
| `Loaded` + customers present | `LazyColumn` of `RechargeCustomerCard`, keyed by `customer.rechargeTicketId` | inline in screen |

**LazyColumn layout:**

| Property | Value |
|---|---|
| `contentPadding` | `PaddingValues(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md)` |
| `verticalArrangement` | `Arrangement.spacedBy(WiomSpacing.md)` |

The pre-port 80dp trailing-Spacer hack is **removed** — since the bottom bar is now owned by `Scaffold.bottomBar`, the Scaffold's `innerPadding` already reserves space under the LazyColumn and no manual offset is needed.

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

Five composables are defined in this file, all used only inside the recharge module. The pre-port catalog had seven — `SpeedBadge`, `MigrationChip`, and `PendingSinceLabel` were deleted on 2026-04-14 as part of the Phase 0 port and replaced by a single `LabeledField` helper that renders an icon + value + label triple inside the 2×2 grid.

### §5.1 `RechargeCustomerCard(customer, onCheckedChange, modifier)`

The primary cell for the customer list. Ported from the `Phase0AcknowledgeScreen` customer card in `csp-5-features-v2` PR #5 — a fillMaxWidth row with a 2×2 labeled-field grid on the left and a trailing checkbox on the right.

**Inputs:**

| Param | Type | Role |
|---|---|---|
| `customer` | `RechargeCustomer` | Full domain model — see §8 |
| `onCheckedChange` | `(Boolean) -> Unit` | Invoked on checkbox change OR on card-body tap (both paths toggle the same way) |
| `modifier` | `Modifier` | Default `Modifier` — not used by callers |

**Layout:**

```
┌──[Card · fillMaxWidth · radius.card · bgSurface · border]─────────┐
│  ग्राहक का नाम                                                [☐]  │ ← name (headerTitle)
│                                                                    │
│  📞  *****43210        💻  WM-D-78901                              │
│  फोन नंबर               डिवाइस ID                                    │
│                                                                    │
│  ⚡  100 Mbps           👤  WIOM-1001                              │
│  स्पीड                  यूज़र नेम                                    │
└────────────────────────────────────────────────────────────────────┘
```

**Card container:**

| Property | Value |
|---|---|
| `fillMaxWidth` | yes |
| Horizontal margin | applied by LazyColumn `contentPadding = lg` (not by the card itself) |
| Vertical gap | applied by LazyColumn `verticalArrangement = spacedBy(md)` (not by the card itself) |
| Shape | `RoundedCornerShape(WiomRadius.card)` — clipped via `Modifier.clip(shape)` |
| Container color | `WiomColors.bgSurface` |
| Elevation | none (tonal, not shadow) |
| Border width | 1.5dp (selected) / 1dp (unselected) |
| Border color | `WiomColors.brandSecondary` (selected) / `WiomColors.strokePrimary` (unselected) |
| Internal padding | `WiomSpacing.lg` on all sides |
| Vertical alignment | `Alignment.Top` |
| Tap | `clickable { onCheckedChange(!customer.isChecked) }` — entire card body is a toggle target |

**Selection visual:** Selection is communicated **only** by the border swap from `strokePrimary` (1dp) → `brandSecondary` (1.5dp deep purple). There is no background fill change, no elevation change, and no tint outside the `Checkbox`. This matches Phase 0's selection convention.

**Row — checkbox (trailing):**

| Element | Value |
|---|---|
| Composable | M3 `Checkbox` |
| Checked color | `WiomColors.brandPrimary` |
| Unchecked color | `WiomColors.textHint` |
| `onCheckedChange` | Same lambda as the card-body click |
| Spacing | `WiomSpacing.md` gap between info column and checkbox (via trailing `Spacer`) |

The checkbox and the card body are redundant tap targets that produce the same action. This is explicit in code, not a bug.

**Info column (`weight(1f)`):**

| Row | Content | Gap below |
|---|---|---|
| Name | `customer.customerName` — `WiomTextStyle.headerTitle`, `textPrimary` | `WiomSpacing.md` |
| Grid row 1 | `LabeledField(Phone, maskPhone(customerPhone), "recharge.card.label.phone")` · `weight(1f)` **+** `LabeledField(Devices, deviceId, "recharge.card.label.deviceId")` · `weight(1f)` | `WiomSpacing.sm` |
| Grid row 2 | `LabeledField(Speed, format("recharge.speed.mbps", speed), "recharge.card.label.speed")` · `weight(1f)` **+** `LabeledField(Person, identifier, "recharge.card.label.identifier")` · `weight(1f)` | — |

**Phone masking rule:** `maskPhone(phone)` strips non-digits and returns `"*****" + last5`. Display format is `*****43210` regardless of input length. This is client-only cosmetic masking — the repository still holds the full number.

### §5.2 `LabeledField(icon, value, label, modifier)` — private helper

The 2×2 grid cell used twice per row inside `RechargeCustomerCard`. Not exported; defined `private` in the same file.

| Property | Value |
|---|---|
| Layout | `Column` — top Row (icon + value) then label beneath |
| Icon | `ImageVector`, 14dp, tint = `WiomColors.textHint` |
| Icon→value gap | `WiomSpacing.xs` |
| Value | `WiomTextStyle.body`, `WiomColors.textPrimary` |
| Label | `WiomTextStyle.bodySmall`, `WiomColors.textHint` |
| Label position | Immediately below the icon+value row (no spacer) |

The label is Hindi-first via `WiomLabels.get()` (see §9). Values are either already-localized user data (customer name, device id, identifier), formatted via a label key (`recharge.speed.mbps`), or client-computed display strings (`maskPhone`).

### §5.3 `LoadingScreen(modifier)`

`Box` fillMaxSize, centred, containing `CircularProgressIndicator(color = brandPrimary)`. No text. No timeout handling.

### §5.4 `ErrorScreen(onRetry, modifier)`

See §4.6.

### §5.5 `EmptyState(modifier)`

See §4.7.

---

## §6 — Dialog components (declared inside `RechargeCustomerListScreen.kt`)

After the Phase 0 port, the four `RechargeDialogState` branches resolve to:

| Branch | Surface | Composable |
|---|---|---|
| `Confirmation` | Custom `androidx.compose.ui.window.Dialog` overlay — Phase 0 shell | `ConfirmationDialog` |
| `Processing` | Custom `Dialog` overlay — Phase 0 shell | `ProcessingDialog` |
| `CommissionCalculated` | Custom `Dialog` overlay — Phase 0 shell — **terminal user-facing surface** | `CommissionSuccessDialog` |
| `CommissionReleased` | **No UI.** `LaunchedEffect(dialogState)` dismisses the dialog and runs `loadCustomers()` (if `pendingCount > 0`) or `navigateBack()` (if `pendingCount == 0`). | — |

All three rendered surfaces follow a single "Phase 0 shell" pattern: a `Column` with `fillMaxWidth` + `clip(RoundedCornerShape(WiomRadius.card))` + `background(WiomColors.bgSurface)` + `padding(WiomSpacing.lg)`, `horizontalAlignment = CenterHorizontally`, and a 48dp top decoration (`CheckCircle` or `CircularProgressIndicator`) → `lg` gap → title → `sm` gap → body → `lg` gap → full-width CTA. All three render inside a `Dialog(onDismissRequest = …)`.

The M3 `AlertDialog` API is no longer used in this surface.

> **Design lineage — why there is no full-screen success:** An earlier iteration of this port (morning of 2026-04-14) introduced a full-screen `CommissionReleasedScreen` that rendered after `releaseCommission` succeeded — 80dp green hero + "रिचार्ज सफल" + earned amount + "अगला रिचार्ज करें" / "अन्य काम देखें" CTA. It was removed the same day after design review: `CommissionSuccessDialog` already confirms the recharge ("बढ़िया! ₹X कमीशन कुछ घंटों में ट्रांसफर हो जाएगा"), so a second success surface on top of it was redundant celebration and slowed the CSP down by one extra tap. The terminal screen the user lands on is now Home (or the reloaded list if more recharges are still pending).

### §6.1 `ConfirmationDialog`

**Trigger:** Tap of the bottom-bar primary CTA when `selectedCount > 0`.
**Data:** `selectedCount: Int`.

| Element | Spec |
|---|---|
| Surface | `Dialog(onDismissRequest = onDismiss)` |
| Dismissable | Tap-outside dismissable — `onDismissRequest → viewModel.dismissDialog()` |
| Shell | `Column` · `fillMaxWidth` · `clip(RoundedCornerShape(WiomRadius.card))` · `background(WiomColors.bgSurface)` · `padding(WiomSpacing.lg)` · `horizontalAlignment = CenterHorizontally` |
| Icon | `Icons.Default.CheckCircle`, 48dp, tint `WiomColors.statePositive` |
| Gap (icon→title) | `WiomSpacing.lg` |
| Title | `recharge.confirm.title` formatted with `count = selectedCount` → "क्या आपने {count} कनेक्शन का रिचार्ज किया?" / "Did you recharge {count} connection(s)?" — `WiomTextStyle.headerTitle`, `textPrimary`, `textAlign = Center` |
| Gap (title→body) | `WiomSpacing.sm` |
| Body | `recharge.confirm.body` — "यह कार्रवाई वापस नहीं हो सकती।" / "This action cannot be undone." — `WiomTextStyle.bodySmall`, `textHint`, `textAlign = Center` |
| Gap (body→CTA) | `WiomSpacing.lg` |
| Primary CTA | `recharge.confirm.yes` — "हाँ, पुष्टि करें" / "Yes, confirm" — `Button`, `fillMaxWidth`, container `WiomColors.brandPrimary`, content `WiomColors.textOnBrand`, shape `RoundedCornerShape(WiomRadius.cta)`, label style `WiomTextStyle.cta` |
| Gap (CTA→cancel) | `WiomSpacing.md` |
| Cancel link | `recharge.confirm.cancel` — "रद्द करें" / "Cancel" — plain `Text`, `WiomTextStyle.ctaSecondary`, `WiomColors.textHint`, `clickable { onDismiss() }` |

On confirm → `viewModel.onConfirmRecharge()` → switches dialog to `Processing` and starts `repository.calculateCommission(items)`.
On dismiss → `viewModel.dismissDialog()` → state returns to `None`, selections retained.

> **Design note — green icon, pink CTA (intentional split):** The 48dp `CheckCircle` at the top is tinted `WiomColors.statePositive` (green `#2E7D32`); the primary CTA is `WiomColors.brandPrimary` (pink `#D9008D`). This is a deliberate split: the icon reads as an "affirmation glyph" that visually matches the "क्या आपने... किया?" question (✓ = yes), while the CTA follows the app-wide convention of pink for forward-actions. The earlier Phase-0 port placed green on both — that was reverted on 2026-04-14 after design review. The Phase 0 reference repo (`csp-5-features-v2` PR #5) *also* still uses green on both, but PR #5's diff shows the author flipped the *bottom-bar* CTA from green → pink while leaving the dialog CTA as green, which suggests their dialog is an open question on their side too. Recharge spec resolves it as: icon green, CTA pink.

### §6.2 `ProcessingDialog`

**Trigger:** Transient state while `calculateCommission` or `releaseCommission` is in flight.
**Data:** None.

| Element | Spec |
|---|---|
| Surface | `Dialog(onDismissRequest = { /* non-dismissable */ })` |
| Shell | Same Phase 0 shell as §6.1 |
| Top decoration | `CircularProgressIndicator`, 48dp, color `WiomColors.brandPrimary`, strokeWidth 3dp |
| Gap (indicator→text) | `WiomSpacing.lg` |
| Body | `recharge.processing` — "प्रोसेस हो रहा है..." / "Processing..." — `WiomTextStyle.body`, `textPrimary`, `textAlign = Center` |
| CTA | None |

The pre-port layout was a horizontal row (spinner + text side by side). The Phase 0 shell stacks them vertically, centered.

### §6.3 `CommissionSuccessDialog` (`CommissionCalculated` state)

**Trigger:** `repository.calculateCommission` returned `isSuccess == true`.
**Data:** `commissionAmount: Double`, `pendingCount: Int`.

| Element | Spec |
|---|---|
| Surface | `Dialog(onDismissRequest = { /* non-dismissable */ })` |
| Shell | Same Phase 0 shell as §6.1 |
| Icon | `Icons.Default.CheckCircle`, 48dp, tint `WiomColors.statePositive` |
| Gap (icon→title) | `WiomSpacing.lg` |
| Title | `recharge.commission.title` — "बढ़िया!" / "Great!" — `WiomTextStyle.headerTitle`, `textPrimary`, `textAlign = Center` |
| Gap (title→body) | `WiomSpacing.sm` |
| Body | `recharge.commission.body` formatted with `amount = "%.0f".format(commissionAmount)` → "₹ {amount} कमीशन कुछ घंटों में ट्रांसफर हो जाएगा।" — `WiomTextStyle.bodySmall`, `textHint`, `textAlign = Center` |
| Optional pending row (if `pendingCount > 0`) | Gap `WiomSpacing.md` → `Row(Alignment.CenterVertically)` with `Icons.Default.Info` 16dp tint `stateWarning` → `xs` gap → `recharge.commission.pending` formatted with `count = pendingCount` → "{count} रिचार्ज अभी बाकी हैं" — `WiomTextStyle.bodySmall`, `stateWarning`, `FontWeight.SemiBold` |
| Gap (body / pending-row → CTA) | `WiomSpacing.lg` |
| Primary CTA | `Button`, `fillMaxWidth`, container `WiomColors.brandPrimary`, content `WiomColors.textOnBrand`, shape `RoundedCornerShape(WiomRadius.cta)`, label style `WiomTextStyle.cta` |
| CTA label (if `pendingCount > 0`) | `recharge.commission.cta.rechargeNow` — "अभी रिचार्ज करें" / "Recharge Now" |
| CTA label (if `pendingCount == 0`) | `recharge.commission.cta.otherTasks` — "अन्य काम देखें" / "Check Other Tasks" |
| CTA onClick | `viewModel.onClaimCommission()` → switches to `Processing` → `releaseCommission(items)` |
| Secondary button / close | **None.** |

**Important:** The ViewModel state name is `CommissionCalculated` but the **copy** framing already treats the commission as earned. The "claim" verb exists only in the handler name `onClaimCommission()`; nothing in the UI tells the user this is a two-step flow. See §11 OQ-5.

### §6.4 `CommissionReleased` — terminal state, no UI (side-effect only)

**Trigger:** `repository.releaseCommission` returned `isSuccess == true`.
**Data carried by the state (consumed by the effect, not rendered):** `release.amount: Double`, `pendingRechargeCount: Int`.

Unlike the other three branches, `CommissionReleased` renders **no composable**. It is a terminal VM state whose sole purpose is to carry the `pendingCount` into a side effect. The screen observes the state via a `LaunchedEffect(dialogState)` declared at the top of `RechargeCustomerListScreen`:

```kotlin
LaunchedEffect(dialogState) {
    val ds = dialogState
    if (ds is RechargeDialogState.CommissionReleased) {
        viewModel.dismissDialog()
        if (ds.pendingRechargeCount > 0) {
            viewModel.loadCustomers()
        } else {
            navigateBack()
        }
    }
}
```

The `when(dialogState) { … is CommissionReleased -> { /* no UI */ } }` branch inside the dialog-overlay block is intentionally empty and annotated.

| Branch | User-visible behavior |
|---|---|
| `pendingCount > 0` | Success dialog → Processing spinner (500ms) → list auto-reloads in place with the just-completed customers removed. CSP continues their batch. |
| `pendingCount == 0` | Success dialog → Processing spinner (500ms) → pops back to Home. CSP is done. |

**Why no second success surface:**
- `CommissionSuccessDialog` (§6.3) already confirms the recharge ("बढ़िया! ₹X कमीशन कुछ घंटों में ट्रांसफर हो जाएगा"). A second "रिचार्ज सफल" hero immediately after is redundant.
- It saves a user tap — the CSP does not have to dismiss a second confirmation to return home.
- The ProcessingDialog briefly re-appears during the `releaseCommission` API call (≈500ms with mock data); this is acceptable because it mirrors the Calculate step and is a familiar signal.

**Invariants this introduces / preserves:**
- `releaseCommission` still fires — commission release is *not* skipped.
- The `CommissionReleased` sealed-interface member is retained in `RechargeDialogState` and still carries `release` + `pendingRechargeCount`. Future surfaces (e.g. a toast / snackbar) can attach to it without re-plumbing.
- Selection state is lost on exit via `loadCustomers()` (which replaces the list wholesale). This is fine — the only customers in flight were just processed.
- Failure paths (§11.2 G3 / G4) are unchanged: release failure still collapses silently to `dialogState = None`, leaving the user on the recharge list with no feedback. This is a pre-existing gap tracked in §11.2.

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
| `customerName` | String | `""` | **USED** (card name row) |
| `customerPhone` | String | `""` | **USED** (grid row 1 — Phone field, masked via `maskPhone()`) |
| `address` | String | `""` | — |
| `identifier` | String | `""` | **USED** (grid row 2 — surfaced as "यूज़र नेम") |
| `wanType` | String | `""` | — |
| `lcoName` | String | `""` | — |
| `phase` | String | `""` | — |
| `routerState` | String | `""` | — |
| `wgStatus` | Int | 0 | — |
| `speedLimit` | Int | 0 | **USED** (grid row 2 — Speed field, formatted via `recharge.speed.mbps`) |
| `timePlanMonths` | Int | 0 | — |
| `deviceId` | String | `""` | **USED** (grid row 1 — Device ID field) |
| `addedTime` | String (ISO instant) | `""` | — (no longer rendered after Phase 0 port — previously drove `PendingSinceLabel`) |
| `modifiedTime` | String | `""` | — |
| `lastPingTime` | String | `""` | — |
| `rechargeTicketId` | Int | 0 | **USED** (LazyColumn key + commission payload) |
| `rechargeRequestId` | Int | 0 | — |
| `customerId` | Int | 0 | — |
| `status` | `RechargeStatus` | `UNKNOWN` | — |
| `fixedIncentive` | Double | 0.0 | — |
| `rechargeProofImageUrl` | String | `""` | — |
| `isMigratedFrom50To100` | Boolean | false | — (no longer rendered after Phase 0 port — previously gated `MigrationChip`) |
| `newSpeedLimit` | Int | 0 | — (no longer rendered after Phase 0 port — previously fed `MigrationChip`) |
| `executionId` | Long | 0L | — |
| `isChecked` | Boolean | false | **USED** (selection UI) — note: client-owned selection state travels on the domain model, not a separate VM collection |

**Orphan fields:** `address`, `firmware`, `wanType`, `lcoName`, `phase`, `routerState`, `wgStatus`, `timePlanMonths`, `addedTime`, `modifiedTime`, `lastPingTime`, `rechargeRequestId`, `customerId`, `status`, `fixedIncentive`, `rechargeProofImageUrl`, `isMigratedFrom50To100`, `newSpeedLimit`, `executionId`, `accountId`, `installerUserId`, `lcoAccountId` are in the model but not surfaced on the card. After the Phase 0 port three previously-used fields — `addedTime`, `isMigratedFrom50To100`, `newSpeedLimit` — joined the orphan list because `SpeedBadge` / `MigrationChip` / `PendingSinceLabel` were deleted. See §11 OQ-6 and §11 OQ-23.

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
| `recharge.select.all` | Bottom-bar Select-All row | `{count}` | सभी चुनें ({count}) | Select All ({count}) |
| `recharge.cta.prompt` | Bottom-bar primary CTA (disabled — no selection) | — | कनेक्शन चुनें | Select connections |
| `recharge.cta.done.count` | Bottom-bar primary CTA (enabled — has selection) | `{count}` | रिचार्ज हो गया ({count}) | Recharge Done ({count}) |
| `recharge.card.label.phone` | Customer card grid — Phone field label | — | फोन नंबर | Phone number |
| `recharge.card.label.deviceId` | Customer card grid — Device ID field label | — | डिवाइस ID | Device ID |
| `recharge.card.label.speed` | Customer card grid — Speed field label | — | स्पीड | Speed |
| `recharge.card.label.identifier` | Customer card grid — Identifier field label (surfaced as "User name") | — | यूज़र नेम | User name |
| `recharge.speed.mbps` | Customer card grid — Speed field value | `{speed}` | {speed} Mbps | {speed} Mbps |
| `recharge.confirm.title` | Confirmation dialog title | `{count}` | क्या आपने {count} कनेक्शन का रिचार्ज किया? | Did you recharge {count} connection(s)? |
| `recharge.confirm.body` | Confirmation dialog body | — | यह कार्रवाई वापस नहीं हो सकती। | This action cannot be undone. |
| `recharge.confirm.yes` | Confirmation primary CTA (green) | — | हाँ, पुष्टि करें | Yes, confirm |
| `recharge.confirm.cancel` | Confirmation dismiss link | — | रद्द करें | Cancel |
| `recharge.processing` | Processing dialog body | — | प्रोसेस हो रहा है... | Processing... |
| `recharge.commission.title` | CommissionCalculated title | — | बढ़िया! | Great! |
| `recharge.commission.body` | CommissionCalculated body | `{amount}` | ₹ {amount} कमीशन कुछ घंटों में ट्रांसफर हो जाएगा। | ₹ {amount} commission will be transferred within hours. |
| `recharge.commission.pending` | CommissionCalculated pending row | `{count}` | {count} रिचार्ज अभी बाकी हैं | {count} recharges are still pending |
| `recharge.commission.cta.rechargeNow` | CommissionCalculated CTA (pending>0) | — | अभी रिचार्ज करें | Recharge Now |
| `recharge.commission.cta.otherTasks` | CommissionCalculated CTA (pending==0) | — | अन्य काम देखें | Check Other Tasks |
| `recharge.released.title` | CommissionReleasedScreen title | — | रिचार्ज सफल | Recharge Successful |
| `recharge.released.body` | CommissionReleasedScreen body | `{amount}` | आपने ₹{amount} कमाए | You earned ₹{amount} |
| `recharge.released.cta.more` | CommissionReleasedScreen CTA (pending>0) | — | अगला रिचार्ज करें | Next Recharge |
| `recharge.released.cta.otherTasks` | CommissionReleasedScreen CTA (pending==0) | — | अन्य काम देखें | See Other Tasks |
| `recharge.error.title` | ErrorScreen title | — | कुछ गलत हो गया | Something went wrong |
| `recharge.error.retry` | ErrorScreen retry link | — | फिर से कोशिश करें | Tap to retry |
| `recharge.empty` | EmptyState | — | कोई बाकी रिचार्ज नहीं | No pending recharges |

**Total:** 27 keys resolved by composables, all registered in the JSON bundle.

**Orphan keys in the JSON bundle (registered but not referenced after Phase 0 port):** `recharge.cta.done`, `recharge.confirm.warning`, `recharge.migration.label`, `recharge.pending.since`. These are the copy keys the pre-port code used for `SpeedBadge` / `MigrationChip` / `PendingSinceLabel` / the Confirmation warning line / the pre-Select-All CTA. Kept in the bundle for now pending a cleanup pass — see §11 OQ-24.

No raw Hindi / English literals in the composables (verified by inspection).

---

## §10 — Design tokens used

All tokens referenced by composables in the recharge module. Grouped by token namespace.

### §10.1 Colors (`WiomColors` via `WiomTokens.kt`)

| Token | Usage |
|---|---|
| `WiomColors.brandPrimary` | Bottom-bar CTA bg (enabled + disabled@40%); Checkbox `checkedColor` (card & Select-All); loading spinner; retry link fg; Processing-dialog spinner; CommissionCalculated CTA bg |
| `WiomColors.brandSecondary` | Selected customer card border (1.5dp) |
| `WiomColors.strokePrimary` | Unselected customer card border (1dp); bottom-bar top `HorizontalDivider` |
| `WiomColors.bgSurface` | Customer card background; bottom-bar Column background; all three `Dialog` shells |
| `WiomColors.textPrimary` | Customer name; `LabeledField` value; dialog titles; processing text; Select-All label; empty-state copy (via bodySmall default) |
| `WiomColors.textSecondary` | ErrorScreen icon tint; EmptyState copy |
| `WiomColors.textHint` | `LabeledField` icon tint; `LabeledField` label; Checkbox `uncheckedColor`; Confirmation dialog body + cancel link; CommissionCalculated body text |
| `WiomColors.textInverse` | ModuleHeader refresh icon tint |
| `WiomColors.textOnBrand` | All primary-CTA content colors (bottom bar, ConfirmationDialog, CommissionCalculated) |
| `WiomColors.statePositive` | ConfirmationDialog CheckCircle tint (affirmation glyph); CommissionCalculated CheckCircle tint |
| `WiomColors.stateWarning` | CommissionCalculated pending-row icon + text |

### §10.2 Spacing (`WiomSpacing`)

Used: `xs`, `sm`, `md`, `lg`. (`xxs`, `xl` not used in this module.)

| Token | Where |
|---|---|
| `xs` | `LabeledField` icon→value gap; bottom-bar Select-All row bottom padding; bottom-bar CTA top padding; CommissionCalculated pending-row icon→text gap |
| `sm` | Grid row 1 → grid row 2 gap inside card; dialog title→body gap; error icon→title gap; bottom-bar Select-All row top padding |
| `md` | LazyColumn vertical contentPadding; LazyColumn `spacedBy` between cards; card name→grid row 1 gap; card info-column→checkbox trailing gap; bottom-bar Select-All row start padding; dialog CTA→cancel gap; CommissionCalculated body→pending-row gap |
| `lg` | LazyColumn horizontal contentPadding; customer card internal padding; bottom-bar CTA start/end/bottom padding; all dialog shell padding; all dialog icon→title + body→CTA gaps |

### §10.3 Radius (`WiomRadius`)

| Token | Where |
|---|---|
| `WiomRadius.card` | Customer card clip shape; all three `Dialog` shell clip shapes |
| `WiomRadius.cta` | Bottom-bar primary CTA; ConfirmationDialog primary CTA; CommissionCalculated primary CTA |

### §10.4 Typography (`WiomTextStyle`)

| Token | Where |
|---|---|
| `WiomTextStyle.headerTitle` | Customer card name row; all dialog/success titles |
| `WiomTextStyle.body` | ProcessingDialog text; ErrorScreen title; EmptyState copy; `LabeledField` value; CommissionReleasedScreen body |
| `WiomTextStyle.bodySmall` | `LabeledField` label; ConfirmationDialog body + cancel link; CommissionCalculated body + pending-row text; ErrorScreen retry link |
| `WiomTextStyle.cta` | All primary-CTA labels (bottom bar, Confirmation, CommissionCalculated, CommissionReleasedScreen) |
| `WiomTextStyle.ctaSecondary` | ConfirmationDialog cancel link |
| `WiomTextStyle.cardIdentity` | Bottom-bar Select-All label |

### §10.5 Raw values in code (token drift to flag)

| Raw value | Location | Should be |
|---|---|---|
| `14.dp` icon size | `LabeledField` | Named icon-size token (e.g. `iconInline`) |
| `48.dp` icon / decoration size | all 3 dialog surfaces | Named decoration-size token |
| `3.dp` strokeWidth | `ProcessingDialog` spinner | Named token |
| `1.dp` / `1.5.dp` card border width | `RechargeCustomerCard` | Named stroke-width token |
| `0.4f` disabled-alpha | bottom-bar CTA | Named disabled-container-alpha token |

Fewer drifts than the pre-port spec because the raw-dp badge/chip shapes, badge padding, and 4.dp info-column gaps disappeared with the `SpeedBadge` / `MigrationChip` / `PendingSinceLabel` deletions. The `FontWeight.Medium` rule violation (pre-port OQ-20) is also gone — no composable in the Recharge flow passes `FontWeight.Medium` any more. See §11 OQ-8.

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
| **Card** (§Reusable Patterns > Card) | 328×auto, white, **16dp radius**, **16dp padding**, 8dp gap, **2dp-shadow** | `fillMaxWidth`, `bgSurface` (#FFFFFF — wrong shade), `WiomRadius.card` = **12dp**, padding `WiomSpacing.lg` = **16dp** ✅, **no shadow** (1dp stroke instead) | 4dp under-radius; bg cooler than #FAF9FC; no shadow; gap between cards is `md` (12dp) instead of 8dp |
| **Primary button** (§Reusable Patterns > Primary Button) | 328×**48**, `#D9008D`, **24dp radius**, L1_16_Bold white text, centered | `fillMaxWidth()` (not 328), brand primary ✅, `WiomRadius.cta` = **16dp**, `WiomTextStyle.cta` = 16sp Bold ✅ | 8dp under-radius; width is full-bleed, not 328 centered |
| **Badge** (§Reusable Patterns > Badge) | auto×20, `#FFE5F6` bg, **4dp radius**, **L3_12_Semibold** `#D9008D` text | Not used in Recharge after the Phase 0 port (pre-port `SpeedBadge` / `MigrationChip` are deleted) | 🟡 Token gap remains at the platform level: no `badgeLabel` style, no chip-radius token. The platform still cannot render a compliant Figma badge, even though Recharge no longer exercises it. |

---

## §11 — Edge cases, error states, open questions & gaps

### §11.1 Edge cases handled in code

| # | Case | Behavior |
|---|---|---|
| E1 | Empty server response | Rendered via `EmptyState` — single-line copy, no CTA. |
| E2 | Network/exception during list fetch | `catch` → `Error`. Error screen shows icon + title + tap-to-retry. |
| E3 | CTA tapped with zero selected | CTA is visible but disabled (label = "कनेक्शन चुनें", container alpha 0.4). `onClick` is a no-op when `selectedCount == 0`; `onRechargeDoneClicked` also guards with `if (selected.isEmpty()) return`. |
| E4 | Checkbox toggled when state is not Loaded | `toggleCustomerSelection` and `toggleSelectAll` both early-return if `uiState !is Loaded`. |
| E5 | Select-All tapped with zero customers | `toggleSelectAll` short-circuits on the early-return above — no-op. Bottom bar itself is only drawn when the list is non-empty, so this path is guarded twice. |
| E6 | Phone number shorter than 5 digits | `maskPhone()` falls back to `"*****" + digits` (the full remaining digits). The 5-digit minimum is not enforced — mock data always has 10. |
| E7 | Back pressed mid-flow | `BackHandler` routes to `navigateBack()` → Home regardless of dialog state. Open dialogs are dismissed by navigation. If the user hits back while the VM is in the transient `CommissionReleased` state (between the `LaunchedEffect` firing and the first recomposition), the nav still resolves to Home — the effect's own `navigateBack()` becomes a no-op because the screen is already being disposed. |
| E8 | Dialog dismissed mid-Processing | `Processing` dialog is non-dismissable (`onDismissRequest = { }`). |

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
| **OQ-1** | Copy / verb framing | The primary CTA "रिचार्ज हो गया ({n})" + confirm copy "क्या आपने {n} कनेक्शन का रिचार्ज किया?" still reads as "I have already collected the money, recording it now." Is the CSP actually executing the recharge from this screen, or only claiming commission on a recharge that happened out-of-band? The VM methods are called `onRechargeDoneClicked` and `releaseCommission`, which support the "claiming commission for work already done" reading. Confirm intent for the locked v2. |
| **OQ-2** | ✅ RESOLVED (retired by Phase 0 port) | Pre-port OQ-2 asked about the hardcoded `speedLimit >= 100` threshold in `SpeedBadge`. `SpeedBadge` was deleted on 2026-04-14 — speed is now rendered as a plain value in the card grid with no client-side business rule. No action required. |
| **OQ-3** | ✅ RESOLVED (retired by Phase 0 port) | Pre-port OQ-3 asked about the hardcoded 12-hour "overdue" threshold in `PendingSinceLabel`. `PendingSinceLabel` was deleted on 2026-04-14 — the card no longer surfaces pending-since information at all. See §11.3 OQ-25 below for the new question this opens: should overdue hours be resurrected, and if so, where? |
| **OQ-4** | Tap target | `ErrorScreen` retry link is a bare `Text` with `clickable` — no padding, no button affordance. 48dp minimum tap target not guaranteed. Should it be a proper `TextButton` or filled button? |
| **OQ-5** | Dialog flow copy | `CommissionSuccessDialog` shows the title "बढ़िया!" and body "कमीशन कुछ घंटों में ट्रांसफर हो जाएगा" before the release call is even made. When the user taps the CTA, `releaseCommission` fires in the background (≈500ms ProcessingDialog flash) and the screen auto-navigates on success — there is no second confirmation. Technically the user is told "commission is coming" at a moment when the release API has not run yet. Two possible fixes: (a) rewrite the copy to be state-neutral ("we'll process your commission"); (b) collapse calculate+release into a single backend call and delete the `CommissionCalculated` intermediate state entirely. Decision needed. |
| **OQ-6** | Data model | After the Phase 0 port, ~22 fields on `RechargeCustomer` are unused by the UI — including three that *were* used pre-port (`addedTime`, `isMigratedFrom50To100`, `newSpeedLimit`). Options: (a) trim the model to what UI uses; (b) surface more fields on the card (address? plan months? LCO name?); (c) keep for future use and document. |
| **OQ-7** | Future feature | `RechargeConfig` (`rechargeProofEnabled`, `rechargeProofDate`, `rechargeProofVideoUrl`) is carried through the UI state but never read. Implies an unshipped "recharge proof" capture step. Confirm scope / timeline / whether this belongs in v1 or later. |
| **OQ-8** | Token compliance | After the Phase 0 port, the remaining raw-dp drift in Recharge is narrower but not zero: icon sizes (14dp / 48dp / 80dp), stroke widths (1dp / 1.5dp / 3dp), and the disabled-container alpha (0.4f) are all raw literals. These should bind to named tokens per Rule 5 in `docs/CLAUDE.md`. See §10.5. |
| **OQ-9** | Empty state | The empty screen is a centred single line with no illustration and no "back to home" CTA. Should it use the shared empty-state component from the Component Registry? |
| **OQ-10** | Refresh UX | Only refresh mechanism is the header icon. No pull-to-refresh. Is that acceptable for a short-list feature? |
| **OQ-11** | Selection preservation on refresh | Tapping the header refresh while selections exist silently wipes them (fresh `Loaded` state with new customers, server-ordered, no `isChecked` preserved). Is this intended? |
| **OQ-12** | Recharge status enum | `RechargeStatus` has 5 values (PENDING / IN_PROGRESS / FAILED / SUCCESS / UNKNOWN) but none drive visual state. If a customer already has `status=SUCCESS` or `IN_PROGRESS`, should they still be selectable? Should they render with a different pill? |
| **OQ-13** | Customer identity on card | The card shows `customerName` (name row) + `deviceId` + `identifier` in the grid. The Home spec and NetBox spec use NB# identifiers as the primary line. Is customerName the correct primary identity for CSPs who think in device IDs? |
| **OQ-14** | Flow type parameter | `loadCustomers(flowType: String = "")` and `repository.getPendingClaims(flowType: String = "")` pass an empty string by default and no caller ever supplies a different value. Unclear what `flowType` values exist and whether the UI needs to set them. |
| **OQ-15** | Commission amount format | `"%.0f".format(amount)` renders the commission as a whole rupee with no formatting (no comma grouping, no ₹ symbol from code — only from the label template). Is `₹ 1500` the intended shape vs `₹ 1,500`? |
| **OQ-16** | ✅ RESOLVED (retired by Phase 0 port) | Pre-port OQ-16 asked about the strong negative framing of the Confirmation warning line ("गलत पुष्टि पर जुर्माना लगेगा"). That line was deleted in the Phase 0 port — the confirm body is now the neutral "यह कार्रवाई वापस नहीं हो सकती।" Copy is softer, penalty language is gone. See §11.3 OQ-26 for the new question. |
| **OQ-17** | Two redundant tap targets on card | Checkbox + whole-card-tap both toggle selection. Standard Material pattern is one or the other. Is the dual-target an accessibility choice or an oversight? |
| **OQ-18** | 🟠 Platform — DS drift (governance) | `WiomTokens.kt` systematically drifts from the Figma DS (`T0klEs1aPBk7BOVZonc8JC`) on card radius (12dp vs 16dp), CTA radius (16dp vs 24dp), surface color (`#FFFFFF` vs `#FAF9FC`), screen bg (`#F5F6F7` vs `#E8E4F0`), and success/error/warning semantic colors (MD3 palette vs Wiom `#008043 / #D92130 / #FF8000`). See §10.6.1–§10.6.2. This is an app-wide drift, not Recharge-specific — but every locked visual spec is implicitly ratifying the MD3 values. **Decision needed:** realign `WiomTokens.kt` to Figma DS (cross-feature regression pass required), or amend every locked spec to state that Wiom ships a "sunlight-safe / GPU-budget" variant of the DS. Tracked here as a Recharge-OQ only because this audit surfaced it. |
| **OQ-19** | 🔴 Typography — Noto Sans Devanagari not applied | None of the `WiomTextStyle` tokens set a `fontFamily`. Every Hindi string in the Recharge flow (and in the rest of the app) renders in the Android system default Devanagari, not in Noto Sans Devanagari as required by `wiom-design-ui`. Decision: ship Noto Sans + Noto Sans Devanagari in the app (`assets/fonts/` or Google Fonts runtime), wire into every `TextStyle` via `fontFamily = WiomFontFamily`, and regression-test every locked spec. See §10.6.4. |
| **OQ-20** | ✅ RESOLVED (retired by Phase 0 port) | Pre-port OQ-20 flagged `FontWeight.Medium` (500) violations in `SpeedBadge` (line 174) and `MigrationChip` (line 192). Both composables were deleted on 2026-04-14. Rechecked: no composable in `feature/recharge` passes `FontWeight.Medium` any more — the only `FontWeight` override left is `FontWeight.SemiBold` on the CommissionCalculated pending-row, which is compliant (600 is on the DS allowlist). The platform-level question (why isn't 500 banned at the lint level?) remains and belongs in the central DS backlog, not this spec. |
| **OQ-21** | 🟠 Elevation — no shadow tokens | Figma DS specifies `1dp-shadow`, `2dp-shadow` (main, for cards), `4dp-shadow`, and brand glow variants (`pink-glow-4dp`, `green-glow-4dp`). `WiomElevation` ships zero shadow tokens and uses a raw stroke on the Recharge card (1dp unselected / 1.5dp selected). The code's governing comment ("No shadows except menu drawer and modals — GPU budget constraint") is a deliberate deviation from DS. **Decision needed:** ratify the flat-card direction in Figma, or restore `2dp-shadow` on cards and measure GPU impact on the target low-end Bharat device. If brand glow is available, use `pink-glow-4dp` for the selected customer card (currently rendered as a 1.5dp `brandSecondary` stroke). See §10.6.3. |
| **OQ-22** | 🟡 Missing icon-size and stroke-width tokens | `RechargeComponents.kt` uses raw `14.dp` for field icons; `RechargeCustomerListScreen.kt` uses raw `48.dp` for dialog decorations, `80.dp` for the success hero, `3.dp` for spinner stroke, and `1.dp` / `1.5.dp` for card borders. Add `WiomIconSize.*` (xs/sm/md/lg/xl), `WiomStroke.*` (cardDefault / cardSelected / spinner), and `WiomComponent.successHero = 80.dp` to `WiomTokens.kt` so these stop drifting. See §10.5. |
| **OQ-23** | 🟡 Overdue / pending-since information is no longer surfaced | The Phase 0 grid shows Phone / Device ID / Speed / User name. It does **not** show how long a customer has been waiting. Pre-port, `PendingSinceLabel` rendered "{hours}h पहले से बाकी" with a negative-color icon when `hoursAgo > 12`. After the port, `addedTime` is orphaned on the model. **Decision needed:** should overdue signals return — e.g. a top-of-card pill, a left-accent border driven by hours, or a sorted-by-urgency list? If yes, the threshold should come from server config (pre-port OQ-3's concern still applies). If no, design should ratify "urgency is invisible on this surface" as intentional. |
| **OQ-24** | 🟢 Orphaned label keys after Phase 0 port | Eight `recharge.*` keys are now registered but unreferenced: `recharge.cta.done`, `recharge.confirm.warning`, `recharge.migration.label`, `recharge.pending.since`, `recharge.released.title`, `recharge.released.body`, `recharge.released.cta.more`, `recharge.released.cta.otherTasks`. They should be deleted from `recharge_labels_v1.0_hi_en.json` once the Phase 0 port is locked. Kept for now to avoid losing the copy in case design wants to restore the surfaces. |
| **OQ-25** | ✅ RESOLVED (2026-04-14) | ConfirmationDialog primary CTA was flipped from green `statePositive` to `brandPrimary` pink per design review — restores convention with every other primary CTA in the app. The 48dp `CheckCircle` icon is retained in green `statePositive` as an intentional affirmation glyph (matches the "क्या आपने... किया?" framing). See §6.1 design note. |
| **OQ-26** | 🟢 Phone masking format | `maskPhone()` returns `*****` + last 5 digits. The result `*****43210` hides the area code / operator prefix but exposes enough to identify the customer in a small LCO area. Two alternatives: (a) `+91 98*** ***10` (show first 2 + last 2), (b) `••• ••• 3210` (show only last 4 with dot separators). Decision needed for v2. |

### §11.4 Invariants present in the current code (should hold in v2)

| # | Invariant |
|---|---|
| R-01 | Single recharge screen for all recharge operations — no per-status or per-flow-type screen variants. |
| R-02 | Server-ordered list — no client sort (`itemsIndexed` walks the list in received order). |
| R-03 | Primary CTA is **always** visible when the list is non-empty — disabled-with-prompt-label ("कनेक्शन चुनें") when `selectedCount == 0`, enabled-with-count-label ("रिचार्ज हो गया ({n})") when `selectedCount > 0`. Select-All row shares the same visibility. |
| R-04 | `Processing` dialog is non-dismissable. |
| R-05 | `CommissionCalculated` dialog and the full-screen `CommissionReleasedScreen` are non-dismissable via tap-outside — user must pick an exit CTA (CommissionReleasedScreen also accepts system back via `BackHandler` which runs `onDone`). |
| R-06 | Commission `pendingRechargeCount` is frozen at `onConfirmRecharge` time and never re-derived. |
| R-07 | Back always goes to `AppRoutes.HOME`, not to the previous back-stack entry. |
| R-08 | Every string resolves via `WiomLabels`. |
| R-09 | ViewModel is scoped to the graph's parent entry via `hiltViewModel(parentEntry)` — survives recomposition within the graph but does not survive leaving and re-entering. |
| R-10 | `CommissionReleased` is a no-UI terminal state. A `LaunchedEffect(dialogState)` observes it, dismisses the dialog, and performs one of two navigation side effects (`loadCustomers()` or `navigateBack()`) based on `pendingRechargeCount`. No composable renders for this state. |

---

## §12 — Validation checklist (for review of the current build)

| # | Check |
|---|---|
| R-1 | Recharge screen opens when tapping a Home batch card with `batchType == "RECHARGE"` |
| R-2 | Recharge screen opens when tapping a batch item CTA with `ctaAction == "COLLECT_RECHARGE"` |
| R-3 | System back and header back both return to Home via `popUpTo(HOME_GRAPH)` |
| R-4 | Header title renders `recharge.screen.title` from WiomLabels; purple `brandSecondary` bg retained |
| R-5 | Header refresh icon re-fetches customer list |
| R-6 | Loading shows centred progress indicator in `brandPrimary` |
| R-7 | Error shows icon + title + tap-to-retry; retry re-fetches |
| R-8 | Empty shows `recharge.empty` copy only |
| R-9 | Loaded list renders one `RechargeCustomerCard` per customer in server order, `lg` horizontal padding, `md` vertical padding, `md` `spacedBy` between cards |
| R-10 | Card border = 1dp `strokePrimary` unselected / 1.5dp `brandSecondary` selected |
| R-11 | Tapping anywhere on the card toggles selection (checkbox + body both work) |
| R-12 | Card renders name row + 2×2 grid (Phone + Device ID / Speed + User name) with `LabeledField` helper — no `SpeedBadge`, no `MigrationChip`, no `PendingSinceLabel` |
| R-13 | Phone value is masked via `maskPhone()` → `*****` + last 5 digits |
| R-14 | Bottom bar is always visible when `uiState is Loaded && customers.isNotEmpty()` — Select-All row on top, primary CTA below |
| R-15 | Bottom-bar CTA label = "कनेक्शन चुनें" when disabled, "रिचार्ज हो गया ({n})" when enabled |
| R-16 | Bottom-bar CTA is disabled when `selectedCount == 0` (`brandPrimary.copy(alpha = 0.4f)`) |
| R-17 | Select-All row checkbox reflects `areAllSelected`, tapping anywhere on the row toggles all |
| R-18 | Select-All label = "सभी चुनें ({selectedCount})" |
| R-19 | Tap enabled CTA → ConfirmationDialog with title formatted by `selectedCount` |
| R-20 | ConfirmationDialog has a 48dp green `statePositive` CheckCircle (affirmation glyph), brand-pink `brandPrimary` primary CTA "हाँ, पुष्टि करें", and a `textHint` text-link cancel — no red warning line |
| R-21 | Confirmation "हाँ, पुष्टि करें" → ProcessingDialog (≈300ms) → CommissionSuccessDialog (on success) |
| R-22 | CommissionSuccessDialog shows "बढ़िया!" title + amount body + (optional) pending-row + full-width brand-pink CTA. No full-screen success renders after this dialog. |
| R-23 | CommissionSuccessDialog CTA `pendingCount > 0` = "अभी रिचार्ज करें", tap → ProcessingDialog (≈500ms) → list auto-reloads in place (CSP continues batch) |
| R-24 | CommissionSuccessDialog CTA `pendingCount == 0` = "अन्य काम देखें", tap → ProcessingDialog (≈500ms) → `navigateBack()` to Home (CSP is done) |
| R-25 | `LaunchedEffect(dialogState)` fires exactly once per `CommissionReleased` transition — dismisses the dialog and performs the side effect. No composable renders for `CommissionReleased`. |
| R-26 | ProcessingDialog and CommissionSuccessDialog use custom `Dialog` (not `AlertDialog`), Phase 0 shell: `bgSurface`, `radius.card`, `lg` padding, centered column |
| R-27 | ProcessingDialog is non-dismissable (`onDismissRequest = { }`) |
| R-28 | All amount-bearing copy uses `"%.0f".format(amount)` |
| R-29 | No raw Hindi strings in `feature/recharge` Kotlin files (run `grep -rn 'Text(".*[अ-ह]' feature/recharge --include="*.kt"`) |
| R-30 | All `recharge.*` keys referenced by composables exist in `recharge_labels_v1.0_hi_en.json` (orphan keys OK, missing keys FAIL) |
| R-31 | No composable in `feature/recharge` passes `FontWeight.Medium` (500) — rule violation from pre-port is fixed |
| R-32 | Calculate/release failure collapses Processing to `None` — **NB: same G1–G4 gap from §11.2 still present** |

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
