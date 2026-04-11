# Changelog — April 11, 2026

---

## Governance / Docs

### OS amendments merged to `wiom-tech/csp-os-yaml`
- **PR #36** opened: https://github.com/wiom-tech/csp-os-yaml/pull/36
- **Branch:** `add-os-amendments`
- **Files added (10):**
  - `Amendment_Governing_docs/` (central collection, 6 files)
    - `0_Cover_Page.md`
    - `1_Custody_OS_v1_10_Amendment.md`
    - `2_CL_OS_v1_7_Amendment.md`
    - `3_SR_OS_Amendment.md`
    - `4_ESR_v2_20_Amendment.md`
    - `5_Runtime_Architecture_Amendment.md`
  - Placed near parent OS (4 files):
    - `os/1_Custody_OS_v1_10_Amendment.md` (next to Asset_Custody_OS_v1_9_LOCKED.md)
    - `os/2_CL_OS_v1_7_Amendment.md` (next to Connection_Lifecycle_OS_v1_6_LOCKED.md)
    - `os/3_SR_OS_Amendment.md` (next to Support_Resolution_OS_v1_5_LOCKED.md)
    - `os/esr/4_ESR_v2_20_Amendment.md` (next to ESR_v2_26_LOCKED.md)
- **Cover page** and **Runtime Architecture** are cross-cutting — only in governance folder.
- **Status:** Awaiting PR merge (main branch protected).

### OS docs downloaded to `~/Downloads/`
- `Connection_Lifecycle_OS_v1_6_LOCKED.md` (123 KB)
- `Asset_Custody_OS_v1_9_LOCKED.md` (33 KB)

### Memory updated (`MEMORY.md`)
- Added section for Wiom OS docs source (repo: `wiom-tech/csp-os-yaml`, path: `/os/`)
- Current locked versions of all 13 OS files listed

---

## Branch reorganization (csp-app)

**Previously:** `latest-code-april10` had offline blocking accidentally committed.

**Fixed:**
- `latest-code-april10` reset to `d3171ab` (pre-offline state)
- `april-10-offline-version` created with the offline commit
- Both branches force-pushed to remote
- **Result:**
  - `latest-code-april10` — clean main line (no offline blocking)
  - `april-10-offline-version` — same as above + offline blocking + `OFFLINE_STRATEGY.md`

---

## Bugs fixed

### ENG-01: NetBox DeviceDetailScreen infinite loader — FIXED
**Root cause:** `NetBoxViewModel.loadDeviceDetail` had empty `onFailure` handler (`{ /* Loading stays */ }`). On any failure (network drop, 5xx, etc.) the `DeviceDetailUiState` stayed at `Loading` forever.

**Changes:**
1. `NetBoxUiState.kt` — Added `DeviceDetailUiState.Error(messageLabelKey: String)` variant
2. `NetBoxViewModel.kt` — `loadDeviceDetail` now sets `Error` state on failure and resets to `Loading` when called (enables retry)
3. `DeviceDetailScreen.kt` — Added Error branch in `when` — shows error message + retry button (Hindi CTA)
4. `netbox_labels_v1.2_hi_en.json` — Added `netbox.error.deviceLoadFailed` + `netbox.error.retry`

**Still TODO:** Same pattern exists in `loadConditionReport` and `loadDeployedDevices` — flagged in `TODO_2026-04-11.md` §4.

### ENG-03 / ENG-04 / ENG-05 / ENG-06: Label system bugs — FIXED (3-layer fix)

**Bugs reported:**
- ENG-03: `WiomLabels.get()` returns raw key on miss → CSP sees `reason.delegated_working` text
- ENG-04: `reason.delegated*` keys missing from JSON entirely
- ENG-05: RestoreDrilldown shows raw enum `INSTALLATION_DEFECT` to CSP
- ENG-06: RestoreDrilldown shows raw enum `SERVICE_ISSUE` to CSP (same root cause as ENG-05)

**Root cause analysis:**
All 4 bugs stem from two architectural weaknesses:
1. **Silent failure in `WiomLabels.get()`** — returned the raw key string when a key was missing from the map. No log, no crash, no visual marker. Any missing key silently leaked to UI.
2. **Pre-flight check blind spot** — regex `WiomLabels\.(?:get|format)\("([^"]+)"` only catches string literals inside `get()` calls. Could not catch:
   - Keys computed via `when`/variables (e.g., `val key = when(state) { DELEGATED_NOT_STARTED -> "reason.delegated" }; WiomLabels.get(key)`)
   - Keys built via string concatenation (e.g., `"issue." + task.issueType`)

   Yesterday's delegation state additions used the `when` pattern → keys never added to JSON → bug shipped.
3. **Raw enum passed as display string** — `RestoreDrilldownContent` passed `task.issueType` (a server enum) directly into a format placeholder, without resolving it through `WiomLabels.get()` first. Constitution violation — Rule 2 (no hardcoded business labels in UI code).

**Fix layers:**

**Layer 1 — `WiomLabels.get()` fails loudly (core/common/labels/WiomLabels.kt)**
- Debug builds: log error to Logcat + return `[key]` visible marker on screen → developers catch it during testing
- Release builds: report to Firebase Crashlytics (via reflection so core:common stays dep-free) + return neutral `—` fallback
- `format()` also updated to short-circuit on missing markers so substitutions don't corrupt the placeholder
- `getEn()` updated with same policy
- `core/common` enabled `buildConfig = true` to access `BuildConfig.DEBUG`

**Layer 2a — Added missing keys (home_labels_hi_en.json)**
- `reason.delegated` — "{executor} को दिया है"
- `reason.delegated_working` — "{executor} कर रहा है"
- `reason.delegated_overdue` — "{executor} से देरी हो रही है"
- `issue.SERVICE_ISSUE` — "सेवा में समस्या"
- `issue.INSTALLATION_DEFECT` — "इंस्टॉलेशन में खराबी"
- `issue.DEVICE_FAULT` — "डिवाइस की खराबी" (future-proofing)
- `issue.NETWORK_OUTAGE` — "नेटवर्क बंद" (future-proofing)

**Layer 2b — Resolve enum before passing to format (RestoreDrilldownContent.kt)**
- Added private helper `resolveIssueTypeLabel(issueType: String): String` that does `WiomLabels.get("issue.$issueType")`
- Both call sites (lines ~223, 356) now use this helper
- No more string interpolation inside `WiomLabels.get()` — keeps pre-flight check happy and avoids the "key looks like a template" false positive

**Layer 2c — Substitute {executor} placeholder in Install drilldown (InstallDrilldownContent.kt)**
- Delegation labels have `{executor}` placeholder that `get()` doesn't substitute
- Added conditional: if key starts with `reason.delegated`, use `format(key, mapOf("executor" to task.executorName ?: task.executor?.name ?: ""))`
- Otherwise use plain `get(key)`

**Tests**
- 2 tests needed updates after yesterday's mock data trim (INS-1042 and RESOLVED card no longer in mock)
- `onExecutorAssigned morphs card to delegation state` — now picks any install card from current feed instead of hardcoded INS-1042
- `resolved card removed on drilldown dismiss` → renamed to `non-terminal card persists after drilldown dismiss` since mock no longer has a pre-resolved card; terminal-removal is covered by integration testing
- All 9 unit tests passing (CachingTaskRepositoryTest 3, HomeViewModelTest 6)

**What this fix prevents going forward**
Any future missing label key is immediately visible to the developer in debug builds as `[key]` on screen. No more silent failures. If a release build somehow hits a missing key (e.g., server sends a new enum value the app doesn't know yet), Crashlytics logs it and the user sees a neutral `—` instead of a broken string.

**Pre-flight check note:** The regex-based check is not enhanced in this fix. The loud-fail in Layer 1 is a stronger defense because it catches the bug at runtime during development, regardless of how the key is computed. Pre-flight enhancement is noted in TODO_2026-04-11.md for future work.

---

### ENG-02: Wallet error always maps to insufficientBalance — FIXED
**Root cause:** `WalletViewModel.confirmTransfer` hardcoded `errorKey = "wallet.error.insufficientBalance"` on any failure. Network errors, server errors, auth errors — all showed "insufficient balance." Misleading.

**Deeper finding:** Same class of bug in `confirmWithdraw`, `confirmAddBank`, `confirmDeactivate`. Only the withdraw endpoint returns structured error fields (`failure_reason`, `retry_guidance_key`) in its response — the other 3 endpoints don't. Client had no way to distinguish failure types, so developer hardcoded one key per method.

**Fix (client-side workaround):**
1. Added `mapExceptionToErrorKey(error, fallbackKey)` helper in `WalletViewModel.kt`
2. Maps exception type to specific error key:
   - `IOException` (network, timeout, DNS) → `wallet.error.network`
   - `HttpException 401/403` → `wallet.error.authExpired`
   - `HttpException 429` → `wallet.error.rateLimit`
   - `HttpException 5xx` → `wallet.error.server`
   - Otherwise → fallback key (per-method default)
3. Uses class name reflection instead of importing retrofit2 (wallet module doesn't depend on core:network directly)
4. Applied in all 4 write methods: `confirmWithdraw`, `confirmAddBank`, `confirmDeactivate`, `confirmTransfer`
5. Inline comments added: `// TODO: Remove mapException when backend ships structured errors. See TODO_2026-04-11.md §1.1`

**Labels added** (`wallet_labels_v1.2_hi_en.json`):
- `wallet.error.network` — "इंटरनेट कनेक्शन नहीं है। फिर से कोशिश करें।"
- `wallet.error.server` — "सर्वर में कुछ गड़बड़ है। थोड़ी देर बाद कोशिश करें।"
- `wallet.error.authExpired` — "फिर से लॉगिन करें"
- `wallet.error.rateLimit` — "ज़्यादा कोशिश हो गई। थोड़ी देर रुकें।"
- `wallet.error.transferFailedRetryManually` — "Transfer नहीं हो पाया। फिर से कोशिश करें।"

**Known limitation:** Cannot distinguish business failures (e.g., daily limit reached, bank rejected, duplicate account) from each other without structured server response. Workaround shows generic fallback key. Removed when backend ships structured errors — see `TODO_2026-04-11.md` §8 for the cleanup checklist.

---

### ENG-07 / ENG-08 / ENG-09 / ENG-10: Click affordance + chevron spec gap — FIXED (4 bugs + 2 spec additions)

**Bugs reported:**
- ENG-07: ConnectionRowItem shows chevron but has no `.clickable()` → row and chevron both dead
- ENG-08: "सिक्योरिटी जमा करें" rendered as plain Text with pink color (promised tappable) but no click modifier → no navigation to wallet
- ENG-09: SLOT_CONFIRMED card CTA uses `cta.assign` ("चुनें") instead of spec'd `cta.assign_executor` ("व्यक्ति चुनें")
- ENG-10: TransactionRow is expandable but has no visual chevron affordance → users can't discover it

**Root causes:**
1. **Missing click handlers** (ENG-07, ENG-08) — developers built display components without wiring click. The chevron icon and pink color both imply tappability, but no handler existed. Affordance lies.
2. **Label key confusion** (ENG-09) — two similarly-named keys: `cta.assign` ("चुनें", for the button *inside* the executor sheet) vs `cta.assign_executor` ("व्यक्ति चुनें", for the card/drilldown CTA that *opens* the sheet). Developer picked the wrong one.
3. **Missing affordance** (ENG-10) — row was clickable with content-size animation but no visual cue showed expandability.
4. **Cross-cutting: No central chevron spec in Component Registry.** Each feature defined its own chevron size/color (NetBox 16dp, ConnectionsDrilldown 20dp, Wallet default). No shared atom, so implementations drifted.

**Spec additions (Component Registry v1.1):**

**§2.14 — Navigate Chevron Atom** (new)
- Purpose: "tap this row to go to a new screen/sheet"
- Icon: `Icons.Filled.ChevronRight`
- Size: 20dp (Material 3 dense — chosen for Wiom's tight budget-phone row layouts)
- Color: `text.hint` default, `state.warning` urgent, `brand.primary` branded-feature headers
- **Hard rule: chevron shown = row MUST have `.clickable()` modifier**. No chevron if destination is ambiguous.

**§2.15 — Expand Disclosure Atom** (new, WhatsApp video call pattern)
- Purpose: "tap to reveal content in the same sheet (not navigate away)"
- Container: 40dp circular Surface with `bg.secondary` color
- Icon: `Icons.Filled.ExpandMore` (rotated 180° when expanded)
- Icon size: 20dp
- Rotation animation: 200ms ease-in-out on toggle
- State layer: Material 3 ripple automatic on clickable parent
- Chosen over Unicode `▸`/`▾` text characters because Unicode: doesn't scale with system font, inconsistent across Android versions, poor screen reader support, no ripple, no rotation animation
- Follows WhatsApp video call participant list pattern (familiar to Indian semi-urban users)

**§2.16 — Ripple and State Layers** (new, clarifies what's automatic)
- Documents that Material 3 ripple is automatic on any `.clickable()` / `Button` / `IconButton` / `FilledTonalIconButton`
- Hard rule: if it looks tappable, it MUST have one of these primitives. Pink text (`brand.primary`) without `.clickable()` is a bug.
- Ripple color: Material 3 default (`onSurface` at 12% alpha). Custom branded ripple deferred to future design review.

**Fixes:**

**ENG-07 — ConnectionRowItem (ConnectionsDrilldown.kt)**
- Added `onClick: () -> Unit` parameter to `ConnectionRowItem`
- Wrapped Row with `.clickable(onClick = onClick)` when `row.hasActiveTask` — ripple appears automatically
- Updated chevron to §2.14 spec: 20dp, `text.hint` (was 20dp `text.secondary`)
- Added `contentDescription = "Open task"` for accessibility
- Added `onConnectionRowClick(row: ConnectionRow)` handler in `HomeViewModel`:
  - Finds matching task by ID in uiState
  - Closes chip drilldown (`_selectedChip.value = null`)
  - Opens task drilldown (`_selectedTask.value = task`)
- Wired through `HomeScreen.ConnectionsDrilldown(...)` call site

**ENG-08 — Pay deposit link (RequestNewScreen.kt)**
- Added `.clickable { navController.navigate("wallet_deposit") }` to the `request.payDeposit` Text
- Added `import androidx.compose.foundation.clickable`
- Hardcoded route string because NetBox feature module should not depend on Wallet feature module (feature-to-feature deps are forbidden). Documented with inline comment.
- Material 3 ripple appears automatically on tap

**ENG-09 — Assign executor CTA label (ExecutorAssignmentSheet.kt)**
- Current mock data (post-trim to 3 cards) no longer contains INS-1042 SLOT_CONFIRMED, so the original bug is dormant.
- Added inline code comment at `ExecutorAssignmentSheet.kt:118` documenting the semantic distinction:
  - `cta.assign` = "चुनें" (confirm button INSIDE the sheet — correct usage here)
  - `cta.assign_executor` = "व्यक्ति चुनें" (card/drilldown CTA that OPENS the sheet)
  - References Install Visual Spec v1.5 §10
- Verified `HomeViewModel.onSlotSubmitted` correctly uses `cta.assign_executor` when morphing a card to SLOT_CONFIRMED (already fixed earlier in today's work)

**ENG-10 — TransactionRow chevron (WalletComponents.kt)**
- Added `ExpandMore` icon to the first Row of `TransactionRow` (next to amount)
- Icon rotates 180° via `animateFloatAsState` when `entry.isExpanded` changes
- Size: 20dp, color: `text.hint` — matches §2.14 spec
- Added `contentDescription` that describes current state ("Collapse details" / "Expand details")
- Row already had `.clickable()` — ripple was working, just no visual indicator

**DrilldownBlock.kt rewrite (core/common)**
- Replaced Unicode `▸`/`▾` text characters with `Icons.Filled.ExpandMore` + rotation
- Added 200ms 180° rotation animation using `animateFloatAsState`
- Wrapped icon in 40dp circular `Surface` with `bg.secondary` background (WhatsApp video call pattern)
- Icon is 20dp inside the 40dp circle
- Added `contentDescription = "Collapse"/"Expand"` for screen readers
- Row itself still has `.clickable(onClick = onToggle)` — whole row is tappable, circle is the visual affordance
- Per §2.15 Expand Disclosure spec

**Ripple verification (code review):**
All interactive elements verified to have `.clickable()` or equivalent Material 3 component:

| Location | Modifier/Component | Ripple source |
|---|---|---|
| ConnectionRowItem (ENG-07) | `.clickable(onClick = onClick)` | Material 3 default |
| request.payDeposit Text (ENG-08) | `.clickable { navigate }` | Material 3 default |
| TransactionRow (ENG-10) | `.clickable(onClick = onTap)` (existing) | Material 3 default + chevron rotation |
| DrilldownBlock header row | `.clickable(onClick = onToggle)` (existing) | Material 3 default + chevron rotation |
| Load more link (ConnectionsDrilldown) | `.clickable { /* TODO */ }` (existing) | Material 3 default |

No custom ripple configuration added — Material 3 default ripple covers all cases. Branded pink ripple flagged as future enhancement in §2.16 (requires design approval).

---

### ENG-11 / ENG-12 / ENG-13: Drawer back nav + raw enum audit + dead chevron — FIXED

**Bugs reported:**
- ENG-11: Wallet module shows raw enum `INTERVENTION_CREDIT` as transaction label
- ENG-12: Pressing back in wallet closes the app instead of returning to home
- ENG-13: Connections drilldown shows chevron on "Recharge pending" rows, but tap does nothing (no destination)

---

#### ENG-11 — Raw enum leak in wallet ledger (full codebase audit)

**Root cause:** Same bug class as ENG-05/06 (raw server enum → display text), in a different file. Yesterday's fix only touched `RestoreDrilldownContent.kt`. This audit found 3 more instances.

**Full audit findings:**

| Location | Issue | Severity |
|---|---|---|
| `RealWalletRepository.kt:193` | `typeLabel = lc.entryType` — raw `BASE_PAYOUT`/`INTERVENTION_CREDIT`/etc. passed to UI | CRITICAL (main wallet home screen) |
| `WalletComponents.kt:153` (`TransactionRow`) | `Text(text = entry.typeLabel)` — renders the raw string from above | CRITICAL (ledger + deposit + wallet home) |
| `RestoreDrilldownContent.kt:359` (`LocationSection`) | `format("drilldown.issue_type", mapOf("type" to task.issueType))` — raw enum in format placeholder | HIGH (drilldown detail, below fold) |

**Note:** Line 225 of RestoreDrilldownContent (`WorkingDrilldownContent`) was correctly using `resolveIssueTypeLabel()` from yesterday's fix. Line 359 (`LocationSection`) was missed. Both paths now go through the helper.

**Architecture decision: label keys flow through the data layer.**

Previously `LedgerEntry.typeLabel` was treated inconsistently — mock repo stored direct Hinglish strings, real repo stored raw enums. Now both store **label keys** (e.g., `"ledger.type.BASE_PAYOUT"`), and the UI layer always calls `WiomLabels.get(entry.typeLabel)` to resolve. This way:
1. Mock and real repos have identical contract
2. Missing keys surface via ENG-03 loud-fail mechanism (`[ledger.type.X]` in debug)
3. No code path renders an unresolved string

**Fixes:**
1. **`wallet_labels_v1.2_hi_en.json`** — added 18 new label keys:
   - 9 `ledger.type.*` keys for `WalletEntryType` enum: BASE_PAYOUT, BONUS_CREDIT, FPV_RELEASED, INTERVENTION_CREDIT, CARRY_FEE, LIABILITY_AUTO_ADJUST, NETBOX_SECURITY_DEDUCTION, FPV_DEDUCTION, WITHDRAWAL
   - 9 `deposit.type.*` keys for `DepositEntryType` enum: INITIAL_DEPOSIT, DEVICE_ISSUED, DEVICE_RETURN_CREDIT, DAMAGE_CLAIM, LOSS_RECOVERY, SECURITY_PAID, SECURITY_FROM_WALLET, DEPOSIT_FORFEITURE, SETTLEMENT_RELEASE
2. **`RealWalletRepository.kt`** —
   - Line 193 (lastCreditEntry): `typeLabel = "ledger.type.${lc.entryType}"`
   - Line 235 (ledger entry): `typeLabel = reasonLabelKey ?: "ledger.type.$entryType"` (prefer server-sent key, fallback to enum-based)
   - Line 252 (deposit entry): `typeLabel = reasonLabelKey ?: "deposit.type.$entryType"`
3. **`MockWalletRepository.kt`** — 8 hardcoded Hinglish strings replaced with label keys (e.g., `"Recharge se"` → `"ledger.type.BASE_PAYOUT"`). Mock and real now have identical contract.
4. **`WalletComponents.kt:153`** (TransactionRow) — `Text(text = WiomLabels.get(entry.typeLabel))`
5. **`DepositDetailScreen.kt:181`** — same resolution
6. **`RestoreDrilldownContent.kt:359`** (LocationSection) — use `resolveIssueTypeLabel(task.issueType)` helper (already existed from yesterday's ENG-05/06 fix)

---

#### ENG-12 — Wallet back navigation closes the app

**Root cause:** `HomeScreen`'s drawer click handler called `navController.navigate(route)` with no navigation options. This broke the back stack in nested navigation graphs.

When user taps "Wallet" in drawer:
- `navigate("wallet_graph")` — navigates to nested graph start destination
- Expected back stack: `[home, wallet_graph/wallet_home]`
- Actual: Nested nav graphs without `popUpTo`/`launchSingleTop` can leave the back stack in inconsistent state, especially when drawer is involved
- Pressing back from wallet_home → `popBackStack()` returns false → system back → app closes

**Fix:** Added Material 3 standard drawer navigation options to the drawer click handler:

```kotlin
navController.navigate(route) {
    popUpTo(navController.graph.startDestinationId) {
        saveState = true
    }
    launchSingleTop = true
    restoreState = true
}
```

This is the **official Material 3 recommended pattern** for drawer navigation (and bottom nav). It:
- `popUpTo(startDestination)` — clears everything above the start destination to avoid stack bloat
- `saveState = true` — preserves screen state when popping
- `launchSingleTop = true` — doesn't create duplicate entries if user re-taps the same drawer item
- `restoreState = true` — restores preserved state when re-navigating

**Affects both wallet AND netbox modules** — both use the same drawer click handler. Single fix, two modules healed.

---

#### ENG-13 — Dead chevron on "Recharge pending" connection rows

**Root cause:** Two-layer mismatch in mock data.

Layer 1 — Mock data claimed `hasActiveTask = true`:
```kotlin
// MockTaskRepository.kt:257
hasActiveTask = i <= 3,  // first 3 rows claim active task
```

Layer 2 — But no matching task in feed:
- Connection IDs: `CN-4001`, `CN-4002`, `CN-4003`
- Task IDs in mock feed: `INS-1041`, `RST-2087`, `NBX-301`
- No lookup match → `onConnectionRowClick` returns without navigating → chevron does nothing

**Spec violation:** Assurance Strip Visual Spec §289 says:
> "Chevron → Only if active task exists. Taps to Home task card."

And §2.14 Navigate Chevron (added today): "chevron shown = row MUST have `.clickable()` **AND deterministic destination**."

The mock violated the "deterministic destination" rule.

**Fix:**
- Set `hasActiveTask = false` for all Active group connection rows in mock data until a recharge task type exists that matches by connection ID
- Inline comment documents the rule and when to re-enable (when real API provides matching tasks)
- `onConnectionRowClick` handler in HomeViewModel still works correctly — will activate when real API or mock provides matching tasks

**Alternative considered:** Filter `hasActiveTask` dynamically at ViewModel level by checking if the task feed contains a matching ID. Rejected because connection IDs (`CN-*`) and task IDs (`INS-*`, `RST-*`) have different prefixes — the matching logic would need product/backend to define how a connection row maps to a task. Deferred until real API design is clarified.

---

## Build status

- `assembleStagingDebug`: **PASS**
- Pre-flight checks: all 4 checks pass (Hindi hardcoding, empty lambdas, label keys, raw colors)
- APK: `app/build/outputs/apk/staging/debug/app-staging-debug.apk` (phone disconnected at time of last build)

## Test status — 9/9 PASS

| Suite | Tests | Pass | Fail |
|---|---|---|---|
| CachingTaskRepositoryTest | 3 | 3 | 0 |
| HomeViewModelTest | 6 | 6 | 0 |
| **Total** | **9** | **9** | **0** |

- Wallet error mapping not yet unit-tested (add to TODO — tests should verify IOException → `wallet.error.network`, 5xx → `wallet.error.server`, etc.)
- NetBox DeviceDetailScreen error state not yet unit-tested (add to TODO)
- WiomLabels missing-key behavior not yet unit-tested (add to TODO — should verify debug returns `[key]`, release returns `—`)

---

## Discussions (no code change)

### Home banner — conflict resolution
- Discussed: offline banner vs server-sent quality banner race
- Current bug: offline banner overwrites and loses server banner
- Decision: priority stack (CRITICAL > offline > WARNING > INFO), implement later
- Rotation pattern considered but rejected — too much motion for field CSPs
- **Flagged in TODO_2026-04-11.md §2.1**

### Tappable banners
- Discussed: banners should navigate to relevant context on tap
- Decision: add `actionTarget: String?` to `BannerData` schema
- Offline banner remains non-tappable
- **Flagged in TODO_2026-04-11.md §2.2**

### Engineer questions answered
7 questions from engineering team addressed:
1. Computing deadlines — client-side countdown allowed from server-sent `deadline_epoch_ms` timestamp (pure time math, no business logic)
2. Offline-first — already documented in `OFFLINE_STRATEGY.md`
3. Network failures — already handled at CTA level via `OfflineGuard`
4. Pre-flight checks — currently runs on `assembleDebug`, recommendation to add CI later
5. FCM silent refresh — standard pattern; push is a trigger, not data source (security + consistency + size limits)
6. Shared error states — validated concern, added to TODO as §3 (ErrorMapper + ErrorStateComposable + §2.14 spec)
7. SVG assets — decision: bundled via `res/drawable/`, not server-rendered

---

*Companion document: `TODO_2026-04-11.md` — pending work identified today.*
