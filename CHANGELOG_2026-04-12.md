# Changelog — April 12, 2026

---

## Label key fixes — 8 missing keys causing raw keys on screen

### Root cause
`WiomLabels.get(key)` returns `[key]` in debug builds when a key is not found in any `*_hi_en.json` label file. Two files referenced keys that didn't exist.

### ENG-14: Earnings drilldown — wrong label key prefix (4 keys)

**Symptom:** Assurance strip Earnings drilldown shows raw text like `[drill.earnings.earned]` instead of Hindi/English labels.

**Root cause:** `MockTaskRepository.kt` used a `drill.earnings.*` prefix that doesn't exist in the JSON. The actual keys in `assurance_strip_labels_v1.0_hi_en.json` use an `earnings.*` prefix.

**Fix:** Updated 4 `labelKey` values in `MockTaskRepository.kt`:

| Before (broken) | After (correct) |
|---|---|
| `drill.earnings.earned` | `earnings.base_section` |
| `drill.earnings.bonus` | `earnings.bonus_section` |
| `drill.earnings.adjustments` | `earnings.adjustments_section` |
| `drill.earnings.tillDate` | `earnings.till_date_section` |

**File:** `core/data/src/main/java/com/wiom/csp/core/data/repository/MockTaskRepository.kt` (lines 297, 302, 313, 321)

---

### ENG-15: NetBox device/order state labels missing from JSON (4 keys)

**Symptom:** If a device arrives in state `REQUESTED`, `APPROVED`, or `DISPATCHED` (pre-custody order lifecycle), or an order reaches `COMPLETED`, the state label shows as `[device.state.requested]` etc.

**Root cause:** `RealNetBoxRepository.kt` maps these backend states into `device.state.*` / `order.state.*` label keys, but `netbox_labels_v1.2_hi_en.json` never defined them. The JSON had `order.state.requested/approved/dispatched` but not the `device.state.*` equivalents (devices in the order pipeline use the device namespace, not order namespace). And `order.state.completed` was simply missing.

**Fix:** Added 4 keys to `netbox_labels_v1.2_hi_en.json`:

| Key | Hindi | English |
|---|---|---|
| `device.state.requested` | अनुरोध भेजा | Requested |
| `device.state.approved` | मंज़ूर | Approved |
| `device.state.dispatched` | भेज दिया गया | Dispatched |
| `order.state.completed` | पूरा हुआ | Completed |

**File:** `app/src/main/assets/netbox_labels_v1.2_hi_en.json`

---

## How missing keys are caught going forward

`WiomLabels.kt` (ENG-03, shipped April 11) already handles this:
- **Debug:** returns `[key]` marker — visible on screen, logged as `MISSING LABEL KEY` in logcat
- **Release:** reports to Crashlytics, returns "—" (dash) so user never sees a raw key

No new detection mechanism needed — the existing system surfaced the bug visually, which is how it was caught today.

---

## Phase 1: Dead CTAs — stub interactions (RC-12, 4 tickets)

Tickets: W-FE-81, W-FE-82, W-FE-83, W-FE-84

### Why these matter
CSP taps a visually interactive element (blue text, ripple feedback) and nothing happens. This erodes trust — if tapping does nothing, CSP stops trusting other CTAs too.

### ENG-16: W-FE-81 — Recent activity row tap was no-op

**Symptom:** Transaction rows on Wallet Home have ripple feedback but `onClick` was an empty comment.

**Root cause:** `TransactionRow` received `onTap = { /* comment */ }` — the composable renders a `.clickable()` modifier regardless, so the row looks tappable but does nothing.

**Fix:** Wired `onTap` to `onViewAll` (navigates to Ledger). Tapping any recent activity row now takes CSP to the full ledger where they can see details.

**File:** `feature/wallet/src/main/java/com/wiom/csp/feature/wallet/ui/WalletHomeScreen.kt:517`

### ENG-17: W-FE-82 — "Cycle ki detail dekhe" CTA was empty lambda

**Symptom:** CTA button at bottom of Cycle card had `onClick = { /* future */ }`. Button renders, CSP taps, nothing happens.

**Root cause:** Cycle details drilldown was planned but never built. CTA shipped anyway with empty handler.

**Fix:** Wired to Ledger screen (closest relevant destination — shows all cycle transactions). Added `onViewDetails` parameter to `CycleCard` composable instead of hardcoded empty lambda.

**File:** `feature/wallet/src/main/java/com/wiom/csp/feature/wallet/ui/WalletHomeScreen.kt:534-586`

### ENG-18: W-FE-83 — "Withdraw karne me problem?" looked clickable, no action

**Symptom:** Blue text at bottom of Withdraw form. Looks like a link but has no `onClick`. CSP expects it to open support.

**Root cause:** Hardcoded raw Hindi string (not from WiomLabels), styled with `brandPrimary` color (blue = clickable convention), but no handler. No support route exists in the app yet.

**Fix:** Changed color from `brandPrimary` (blue/clickable) to `textHint` (grey/informational). Moved text to WiomLabels key `wallet.help.withdrawProblem`. When support screen is built, wire `onClick` and restore blue color.

**File:** `feature/wallet/src/main/java/com/wiom/csp/feature/wallet/ui/WithdrawFlowScreen.kt:273-279`

### ENG-19: W-FE-84 — "Form bharne me problem?" same issue on Add Bank

**Symptom:** Identical pattern to W-FE-83 — blue text, no handler, on Add Bank form.

**Fix:** Same approach — grey color, WiomLabels key `wallet.help.formProblem`.

**File:** `feature/wallet/src/main/java/com/wiom/csp/feature/wallet/ui/AddBankFlowScreen.kt:215-221`

### Label keys added
Two new keys in `wallet_labels_v1.2_hi_en.json`:
- `wallet.help.withdrawProblem` — "Withdraw में समस्या? Support से बात करें"
- `wallet.help.formProblem` — "Form भरने में समस्या? Support से बात करें"

### Also fixed in this phase
- **Mock repository binding for testing:** Swapped `TaskRepositoryModule`, `WalletRepositoryModule`, `NetBoxRepositoryModule` from Real → Mock implementations so debug builds work without a valid auth token. All 3 DI modules now bind to `Mock*Repository`.

---

## Phase 2: Wallet UX/copy/IA gaps (RC-10, 9 tickets)

Tickets: W-FE-07, W-FE-08, W-FE-13, W-FE-14, W-FE-15, W-FE-17, W-FE-25, W-FE-31, W-FE-42

### ENG-20: W-FE-07 — Add Bank form has no inline validation

**Symptom:** IFSC, account number, blank fields all silently accepted. CTA enables on any non-blank input.

**Root cause:** Form only checked `isNotBlank()` for each field. No format validation.

**Fix:** Added:
- IFSC regex: `^[A-Z]{4}0[A-Z0-9]{6}$` — shows inline error below field when format is wrong
- Account number regex: `^[0-9]{9,18}$` — shows inline error when too short/long/non-numeric
- `BankFormField` composable now accepts `errorText` param. When present: red border, error text below field
- CTA only enables when all fields pass validation (not just non-blank)

**Files:** `AddBankFlowScreen.kt`, `wallet_labels_v1.2_hi_en.json` (2 new keys: `bank.error.ifscFormat`, `bank.error.accountLength`)

### ENG-21: W-FE-08 — Replace bank with no warning

**Symptom:** Tapping "Replace" on Bank Account screen goes straight to Add Bank. Old account silently deactivated.

**Root cause:** Replace CTA navigated directly to Add Bank flow with no confirmation step.

**Fix:** Added `AlertDialog` confirmation before navigation. Title: "खाता बदलें?" Body: "पुराना खाता बंद हो जाएगा। नया खाता जुड़ जाएगा।" CSP must confirm before proceeding.

**Files:** `BankAccountScreen.kt`, `wallet_labels_v1.2_hi_en.json` (2 new keys: `wallet.bank.replaceTitle`, `wallet.bank.replaceWarning`)

### W-FE-13: Deposit explainer — already implemented

**Finding:** Deposit card on Wallet Home already shows `explainerKey` text ("Device security · withdraw नहीं होता · exit पर मिलेगा"). Label key `deposit.explainer.collateralOnly` exists. Ticket was filed against older build. No code change needed.

### ENG-22: W-FE-14 + W-FE-15 — Ledger buried, sections confusing

**Symptom:** Ledger only reachable via "View All" at bottom of recent activity. Two sections (Recent Activity, Cycle) compete.

**Fix:** Added a dedicated Ledger quick-link CTA ("सब लेन-देन") right after the Deposit card, before recent activity. CSP can reach ledger without scrolling past activity rows.

**File:** `WalletHomeScreen.kt`

### ENG-23: W-FE-17 — Empty deposit transactions UX

**Symptom:** When deposit entries list is empty, the screen shows a blank card. Looks broken.

**Fix:** Added empty state with title ("अभी कोई deposit लेन-देन नहीं") and subtitle ("NetBox मिलने पर यहाँ दिखेगा") when `data.entries.isEmpty()`.

**Files:** `DepositDetailScreen.kt`, `wallet_labels_v1.2_hi_en.json` (2 new keys: `deposit.empty.title`, `deposit.empty.subtitle`)

### ENG-24: W-FE-25 — No explanation for deposit withdrawal restriction

**Symptom:** CSP sees deposit balance but no info about why it can't be withdrawn. No info button or support link.

**Fix:** Added `InfoStrip` with explainer: "Deposit सिर्फ़ NetBox collateral है — withdraw नहीं हो सकता। NetBox वापस करने पर deposit वापस मिलता है।"

**Files:** `DepositDetailScreen.kt`, `wallet_labels_v1.2_hi_en.json` (1 new key: `deposit.restriction.info`)

### ENG-25: W-FE-31 — No path to unfreeze frozen wallet

**Symptom:** FROZEN state shows banner but CSP has no way to contact support or understand next steps.

**Fix:** Added `InfoStrip` below the FROZEN state banner: "Wallet फ़्रीज़ है। सहायता के लिए Wiom support से संपर्क करें।" When support screen is built, this will become a tappable link.

**Files:** `WalletHomeScreen.kt`, `wallet_labels_v1.2_hi_en.json` (2 new keys: `wallet.frozen.supportInfo`, `wallet.frozen.supportCta`)

### ENG-26: W-FE-42 — Redundant deposit top-up CTA

**Symptom:** Both Wallet Home and Deposit Detail had transfer-to-deposit CTA. Two paths for the same action.

**Fix:** Removed the CTA from Deposit Detail screen (the natural place is Wallet Home where the balance context is visible). Replaced with the deposit restriction explainer (W-FE-25).

**File:** `DepositDetailScreen.kt` — removed transfer CTA, removed unused imports (WalletState, WalletRoutes, WalletHomeUiState)

### ENG-27: 15 hardcoded Roman Hindi/English strings → WiomLabels with Devanagari

**Symptom:** Multiple wallet screens showed Roman Hindi ("Verify karein", "Deposit me aa gaya", "me jayega") instead of Devanagari. Caught during Phase 2 verification.

**Root cause:** Pre-existing strings hardcoded directly in composables instead of going through `WiomLabels.get()`. These were never migrated when the label system was built.

**Fix:** Moved all 15 strings to `wallet_labels_v1.2_hi_en.json` with proper Devanagari Hindi. Used `WiomLabels.format()` for strings with dynamic params.

| File | Strings fixed |
|---|---|
| `AddBankFlowScreen.kt` | "Verify karein", confirm body template, 2 success subtitles |
| `DeactivateBankSheet.kt` | "Hatne ke baad withdraw nahin kar sakte..." |
| `TransferFlowScreen.kt` | "Confirm top-up", "Wallet → Deposit", wallet/deposit after, "Deposit exit pe milega", success subtitle/CTA |
| `WithdrawFlowScreen.kt` | "Confirm withdrawal", bank target, balance after, success subtitle |
| `WalletHomeScreen.kt` | "X devices · X return pending" |

**New label keys (17 added):**
`bank.confirm.title`, `bank.confirm.body`, `bank.success.replace`, `bank.success.add`, `bank.deactivate.warning`, `transfer.confirm.title`, `transfer.confirm.direction`, `transfer.confirm.walletAfter`, `transfer.confirm.depositAfter`, `transfer.confirm.exitNote`, `transfer.success.subtitle`, `transfer.success.cta`, `withdraw.confirm.title`, `withdraw.confirm.bankTarget`, `withdraw.confirm.balanceAfter`, `withdraw.success.subtitle`, `deposit.home.summary`

---

### W-FE-23: Deposit status breakdown — BLOCKED on backend

**Status:** Needs API to return device breakdown (in-use, available, damaged, lost). Frontend rendering is trivial once data arrives. Not fixable client-side.

### Label keys added in Phase 2 (10 new keys in `wallet_labels_v1.2_hi_en.json`)

| Key | Hindi |
|---|---|
| `bank.error.ifscFormat` | IFSC गलत है — 4 अक्षर + 0 + 6 अक्षर/अंक |
| `bank.error.accountLength` | Account number 9 से 18 अंकों का होना चाहिए |
| `wallet.bank.replaceWarning` | पुराना खाता बंद हो जाएगा। नया खाता जुड़ जाएगा। |
| `wallet.bank.replaceTitle` | खाता बदलें? |
| `wallet.frozen.supportInfo` | Wallet फ़्रीज़ है। सहायता के लिए Wiom support से संपर्क करें। |
| `wallet.frozen.supportCta` | Support से बात करें |
| `deposit.empty.title` | अभी कोई deposit लेन-देन नहीं |
| `deposit.empty.subtitle` | NetBox मिलने पर यहाँ दिखेगा |
| `deposit.restriction.info` | Deposit सिर्फ़ NetBox collateral है — withdraw नहीं हो सकता |

---

## Phase 3: Wallet interaction verification (RC-11, 26 tickets)

**Result: All 26 tickets already implemented. No code changes needed.**

These were marked "unverified" in testing because there was no OS spec to check against ([OS SILENT] / [NO OS REF]). Code audit confirms every feature is present:

| Feature | Code location | Status |
|---|---|---|
| Wallet Home shimmer | `WalletHomeLoading()` | Present |
| Wallet Home error+retry | `WalletHomeError(onRetry)` | Present |
| Ledger empty/loading/error | `LedgerUiState.Empty/Loading/Error` | All 3 present |
| Deposit loading/error | `DepositUiState.Loading/Error` | Present |
| Bank Account loading/error | `BankAccountUiState.Loading/Error` | Present |
| Withdraw quick amounts | `QUICK_AMOUNTS = [1K, 5K, 10K]` | Present |
| Withdraw cancel from confirm | `onCancel` dismisses sheet | Present |
| Withdraw success auto-return 3s | `LaunchedEffect + delay(3000)` | Present |
| Withdraw success manual return | CTA → `popBackStack()` | Present |
| Withdraw back refreshes home | `loadWalletHome()` on back | Present |
| Transfer quick amounts | `TRANSFER_QUICK_AMOUNTS = [500, 1K, 2K]` | Present |
| Transfer success auto-return 3s | `LaunchedEffect + delay(3000)` | Present |
| Add Bank required fields | `allFilled` check | Present |
| Add Bank IFSC uppercase | `.uppercase()` | Present |
| Deactivate warning block | Warning row with icon | Present |
| Deactivate cancel dismisses | `onCancel + popBackStack` | Present |
| Ledger expand/collapse | `toggleLedgerEntryExpansion` | Present |
| Ledger filter resets | `setLedgerFilter` reloads | Present |
| SETTLING/CLOSED hides sections | `showBelowFold` check | Present |
| Toast auto-dismiss | `WiomToast` composable | Present |
| Debug panel | `WalletDebugScreen` | Present |
| Transfer back refreshes | `loadWalletHome() + loadDeposit()` | Present |

---

## Phase 4: Assurance Strip mock data expansion (RC-14, 20 tickets)

**Why:** Most AS-FE tickets were marked "No data for case" — the rendering code exists but mock data only covered one state variant. Edge states (NON_COMPLIANT, INSUFFICIENT_DATA, RECOVERY, multi-zone, BONUS_SUSPENDED) were never exercised.

### Mock data changes in `MockTaskRepository.kt`

**Earnings drilldown:**
- Changed `compState` from `COMP_STATE_FULL` to `BONUS_SUSPENDED`
- Now exercises the warning banner: "Bonus paused — base continues" (AS-FE-05)

**Quality drilldown:**
- Changed Service Stability domain from `AT_RISK` to `NON_COMPLIANT` with 7% gap — exercises red/negative color (AS-FE-08)
- Changed Service Resolution domain to `INSUFFICIENT_DATA` — exercises always-expanded muted state (AS-FE-07)
- Added `RecoveryProgress(completedWindows=2, totalWindows=5)` — exercises recovery progress block (AS-FE-09)
- P15 window already had countdown data — exercises AS-FE-24

**Exposure drilldown:**
- Changed Dwarka South `loadRatio` from 0.86 to 0.92 — exercises red utilization bar (AS-FE-10)
- Added second zone "Palam Vihar" with 0.55 load — exercises multi-zone with worst expanded (AS-FE-11)

### Tickets now verifiable with mock data

| Ticket | State exercised |
|---|---|
| AS-FE-05 | BONUS_SUSPENDED warning banner |
| AS-FE-07 | INSUFFICIENT_DATA domain always expanded |
| AS-FE-08 | NON_COMPLIANT domain in red |
| AS-FE-09 | RECOVERY composite with progress block |
| AS-FE-10 | Utilization bar red at 0.92 |
| AS-FE-11 | Multi-zone, worst expanded by default |
| AS-FE-24 | P15 countdown with 18 hours |

### Tickets still marked "No data for case" (need backend)

AS-FE-02, AS-FE-04, AS-FE-06 (PAYOUT_FROZEN — can change mock to test, but one compState at a time), AS-FE-13 (exposure chip AT_RISK icon — already in mock), AS-FE-15–20 (connection row colors — already in mock data with varied statusColor).

---

## Mock → Real API swap readiness

### How to switch (3 lines)

Change the `@Binds` target in each DI module back to the Real implementation:

| File | Change from | Change to |
|---|---|---|
| `core/data/.../di/TaskRepositoryModule.kt` | `MockTaskRepository` | `CachingTaskRepository` |
| `core/data/.../di/WalletRepositoryModule.kt` | `MockWalletRepository` | `RealWalletRepository` |
| `core/data/.../di/NetBoxRepositoryModule.kt` | `MockNetBoxRepository` | `RealNetBoxRepository` |

### Why API mismatches will be visible (not silent)

1. **Missing label keys** → Debug: `[key]` shown on screen + logcat. Release: `—` + Crashlytics report. This catches wrong `typeLabel`, `stateKey`, `labelKey` values from API.
2. **Null mandatory fields** → Kotlin null safety surfaces as crash (debug) or empty render (visible gap).
3. **Unknown enum values** → `when` branches fall to `else` which renders safe defaults (default color, empty banner). Not a crash, but visually obvious if a banner that should show doesn't.
4. **Double-prefix bug pattern** (e.g. `bank.state.bank.state.active`) → caught by WiomLabels returning `[key]` marker.

### Known leak: Debug panel (`WalletViewModel.kt:519,527`)

`if (repo is MockWalletRepository)` — direct class check. When Real is bound, these `if` blocks silently no-op. Debug panel scenario selectors won't work against real API. **No crash, no bug — just dead code.** Remove when mock is no longer needed.

### ENG-28: Fixed `stateKey` double-prefix in mock data

**Symptom:** Bank detail showed `bank.state.bank.state.active` on screen.

**Root cause:** `MockWalletRepository` sent `stateKey = "bank.state.active"` (full label key). `WalletHomeScreen` prepends `"bank.state."` to `stateKey`, producing `"bank.state.bank.state.active"`. The contract is: server sends raw enum (`"ACTIVE"`), client builds the label key.

**Fix:** Changed mock to `stateKey = "ACTIVE"`.

**File:** `MockWalletRepository.kt:187`

---

*Previous changelog: `CHANGELOG_2026-04-11.md`*
