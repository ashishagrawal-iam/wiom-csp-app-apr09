# TODO — Production Readiness Stubs & Pending Items

**Last updated:** April 10, 2026 (rev 2)
**Repo:** satyamdarmora/wiom-csp-app-apr09

---

## CRITICAL — Before any release

### 1. Replace hardcoded auth token
- **File:** `core/network/src/main/java/.../di/NetworkModule.kt` (lines 23-25)
- **Current:** Hardcoded JWT QA token in `provideAuthInterceptor()`
- **Action:** Wire `SessionManager.authToken` instead. SessionManager already exists at `core/data/.../session/SessionManager.kt` — fully implemented, just not connected.
- **Owner:** Auth team

### 2. Prod base URL
- **File:** `core/network/src/main/java/.../di/NetworkModule.kt` (line 64)
- **Current:** Hardcoded `https://csp-gateway-service-qa.i2e1agents.in/`
- **Action:** Move to `BuildConfig.BASE_URL` per build variant (staging vs prod). Build variant setup pending.
- **Owner:** DevOps / team

### 3. Firebase `google-services.json`
- **Current:** Not present
- **Action:** Get from Firebase console. One per flavor: `app/src/staging/google-services.json` + `app/src/prod/google-services.json`
- **Blocks:** Crashlytics, Analytics, FCM — all code can be wired but won't function without this file.
- **Owner:** DevOps / team

### 4. Release keystore
- **Current:** App uses debug signing
- **Action:** Generate or provide `.jks` file + alias + passwords. Store passwords in env vars or CI secrets, never in repo.
- **Owner:** DevOps / team

---

## BACKEND BLOCKED — Waiting for API endpoints

### 5. RealTaskRepository
- **Current:** `MockTaskRepository` returns hardcoded data. `CachingTaskRepository` wraps it.
- **File:** `core/data/.../repository/CachingTaskRepository.kt` (line 122: `fetchFromSource()`)
- **Action:** Create `TaskApiService` (Retrofit) with task feed + assurance endpoints. Replace `fetchFromSource()` mock call with real API call.
- **When:** Backend delivers task API endpoints

### 6. RealNetBoxRepository
- **Current:** `MockNetBoxRepository` — read methods return mock data, action methods return `Result.success(Unit)` without server calls.
- **File:** `core/data/.../repository/MockNetBoxRepository.kt` (lines 52-60)
- **Action:** Create `NetBoxApiService` (Retrofit). Implement all 5 action methods + 5 read methods with real API calls.
- **When:** Backend delivers NetBox API endpoints

### 7. RealWalletRepository — mock variant
- **Current:** `RealWalletRepository` exists and calls real API. But `MockWalletRepository` also exists with simulated delays.
- **Action:** Verify real wallet endpoints are stable. Remove mock fallback once confirmed.

---

## READY — Waiting for real API to activate (one-line changes)

These are fully wired in the UI. The code runs. They're neutered only because mock data is static — calling `refreshFromSource()` with mock would overwrite local state changes (e.g., executor you just assigned resets to original). Real API returns latest server state, so this problem disappears.

### 8. Periodic poll
- **File:** `feature/home/.../viewmodel/HomeViewModel.kt` (`startPeriodicPoll`)
- **UI:** 30s loop runs. Body is empty with mock.
- **Activate:** Uncomment `cachingRepo.refreshFromSource()` inside the loop.

### 9. Pull-to-refresh
- **File:** `feature/home/.../viewmodel/HomeViewModel.kt` (`onPullToRefresh`)
- **UI:** Swipe down works, M3 spinner shows.
- **Activate:** Replace `delay(500)` with `cachingRepo.refreshFromSource()`.

### 10. Back-nav refresh
- **File:** `feature/home/.../viewmodel/HomeViewModel.kt` (`onDismissTaskDrilldown`)
- **UI:** Fires when CSP exits drilldown.
- **Activate:** Uncomment `cachingRepo.refreshFromSource()`.

### 11. updateCount acknowledgement
- **File:** `feature/home/.../viewmodel/HomeViewModel.kt` (`onDismissTaskDrilldown`)
- **Current:** App locally resets `updateCount = 0` simulating server behavior.
- **Activate:** Replace with `cachingRepo.acknowledge(cardId)` API call → server resets count → next refresh picks it up.

---

## ORPHANED COMPONENTS — Built but not connected

### 12. SessionManager
- **File:** `core/data/.../session/SessionManager.kt`
- **Status:** Fully implemented (SharedPrefs: authToken, accountId, cspName, roleLabel). Not used anywhere.
- **Action:** Connect to NetworkModule auth interceptor + login flow.

### 13. AnalyticsTracker
- **File:** `core/data/.../analytics/AnalyticsTracker.kt`
- **Status:** Interface-only stub. ScreenContextHolder exists but never wired.
- **Action:** Implement with Firebase Analytics. Add events: screen_view, card_open, action_taken, wallet_withdraw, error_occurred.

### 14. PendingActionEntity + PendingActionDao — Offline write queue
- **Files:** `core/database/.../entity/PendingActionEntity.kt`, `core/database/.../dao/PendingActionDao.kt`
- **Status:** Room schema exists (id, actionType, payload, createdAt). DI injected. Never used.
- **REQUIRED BEFORE API INTEGRATION.** Without this queue, CSP actions taken offline will be lost the moment the app refreshes from the server.
- **Scope — must queue ALL writes, not just badge reset:**
  - Badge acknowledgement (updateCount reset)
  - Slot proposal submission
  - Executor assignment / reassignment
  - Exit confirmation
  - Restore resolve (proof submission)
  - Diagnose router fault
  - NetBox: initiateReturn, executeBatchReturn, submitConditionReport, submitRequest, acceptReturn, confirmOrderReceipt
  - Wallet: withdraw, transfer, add bank, deactivate (may already have own flow — verify)
- **Pattern:**
  ```kotlin
  suspend fun morphTask(id, transform) {
      updateRoom(id, transform)                        // 1. Optimistic local write
      pendingActionDao.insert(PendingActionEntity(...))// 2. Queue for sync
      syncPendingActions()                             // 3. Best-effort immediate sync
  }
  ```
- **Sync worker:** Separate coroutine that runs on network reconnect. Reads queue, sends each action to server, deletes on success, retries on failure (exponential backoff).
- **Conflict resolution:** Needs real server behavior to design — idempotency keys, last-write-wins, or server arbitration. **Do not guess — wait for backend team to specify.**
- **Why not wire now:** Without a real server, sync has nothing to sync to. The queue would grow forever or need a fake success handler. Real API semantics (errors, retries, idempotency) drive the implementation.

---

## SIMULATED DELAYS — Remove when real API is ready

### 15. Mock delays in ViewModels
- `MockWalletRepository`: delay(300/200/500) per operation
- `InstallViewModel`: delay(1000/500) for optimistic rollback
- `RestoreViewModel`: delay(1000/1500/500/4000) for proof + diagnosis
- NetBox screens: delay(1500) on form submission
- `HomeViewModel.onSlotSubmitted`: delay(3000) simulating customer confirmation

**Action:** Remove all artificial delays when Retrofit handles real latency.

---

## NOT YET BUILT

### 16. Build variants (staging/prod)
- Separate `buildConfigField` for base URL per flavor
- Separate `google-services.json` per flavor
- Release signing config

### 17. Crashlytics + crash reporting
- Firebase Crashlytics dependency + init in Application class
- Non-fatal exception logging in catch blocks
- Breadcrumbs for key user actions

### 18. Firebase Analytics
- Wire AnalyticsTracker (#13) to Firebase
- Key events: task_open, action_taken, drilldown_enter, wallet_flow, error

### 19. FCM push notifications
- `WiomFirebaseMessagingService` — parse payload, trigger `refreshFromSource()`
- Notification channel for Android 8+
- Token registration to backend

### 20. Tests
- ViewModel tests (HomeViewModel, WalletViewModel, NetBoxViewModel)
- Repository tests (CachingTaskRepository with in-memory Room)
- UI tests for critical flows

### 21. Security hardening
- Certificate pinning in OkHttp
- Encrypted SharedPreferences for auth tokens
- ProGuard rules for Retrofit/OkHttp

### 22. Login flow
- Login screen → authenticate → store token in SessionManager
- Token refresh interceptor (401 → refresh → retry)
- Logout → clear SessionManager + Room
- **Owner:** Auth team

---

## SPEC/DOC STALE ITEMS

### 23. Build Instructions docs
- `Install_Flow_Build_Instructions_v1.4.md` — still references old CTA-on-card pattern
- `Restore_Flow_Build_Instructions_v1.0.md` — still references old CTA-on-card pattern
- **Action:** Update when next build instruction revision is needed

### 24. Label keys
- New states (DELEGATED_*, VERIFICATION_PENDING, RESOLVED) need label keys in `home_labels_hi_en.json`
- Keys: `reason.delegated`, `reason.delegated_working`, `reason.delegated_overdue`, `reason.verifying`, `reason.resolved`
- **Action:** Add to JSON before next APK

---

---

## CODE QUALITY — Fix before release

### 25. collectAsState → collectAsStateWithLifecycle (Wallet module)
- **Problem:** All 8 Wallet screens use `.collectAsState()` instead of `.collectAsStateWithLifecycle()`. This keeps the Flow active even when the screen is in the background (e.g. screen off, app backgrounded), causing unnecessary work and potential state delivery to an invisible UI.
- **Affected files:**
  - `WalletHomeScreen.kt` — `homeState`, `actorRole`, `toastMessage`
  - `WalletLedgerScreen.kt` — `ledgerState`, `currentFilter`
  - `BankAccountScreen.kt` — `bankState`, `actorRole`
  - `DepositDetailScreen.kt` — `depositState`, `homeState`
  - `WithdrawFlowScreen.kt` — `state`
  - `TransferFlowScreen.kt` — `state`
  - `AddBankFlowScreen.kt` — `state`
  - `DeactivateBankSheet.kt` — `state`
- **Action:** Replace all `.collectAsState()` calls with `.collectAsStateWithLifecycle()`. Home and NetBox modules already do this correctly.

---

## MANIFEST — Missing permissions

### 26. POST_NOTIFICATIONS permission (Android 13+)
- **File:** `app/src/main/AndroidManifest.xml`
- **Current:** Only `INTERNET` is declared.
- **Problem:** `WiomFirebaseMessagingService` attempts to show local notifications. On Android 13+ (API 33+), this requires a runtime-requestable permission. The service already has a `SecurityException` catch (line 89-91) indicating awareness — but the permission is not declared, so the catch fires silently every time.
- **Action:** Add `<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>`. Request it at runtime on first app open (or before first meaningful notification moment).

### 27. ACCESS_NETWORK_STATE permission
- **File:** `app/src/main/AndroidManifest.xml`
- **Problem:** The app needs to check connectivity before making API calls and to drive the "No Network" UI state (open item). `ConnectivityManager.getNetworkCapabilities()` requires this permission.
- **Action:** Add `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>`.

---

## ARCHITECTURE — Dependency hygiene

### 28. Transitive dependency leak: core:network exposed via core:data
- **File:** `core/data/build.gradle.kts` (line 21)
- **Current:** `api(project(":core:network"))` — leaks all Retrofit service interfaces transitively to every module that depends on `core:data` (i.e. all feature modules).
- **Risk:** Feature modules can currently import and call `WalletApiService` directly, bypassing the repository layer. This won't cause a runtime crash today but breaks the architectural contract.
- **Action:** Change to `implementation(project(":core:network"))`. Feature modules that need network-adjacent types should receive them through repository return types only.

---

## FEATURES — Not yet built (continued)

### 29. Deep links
- **Files:** `app/src/main/AndroidManifest.xml`, `app/.../navigation/AppNavGraph.kt`
- **Current:** Only `MAIN/LAUNCHER` intent filter. No `android:autoVerify`, no `https` scheme intent filter. NavGraph has no `deepLinks` parameter on any `composable()` call.
- **Needed for:** FCM notification taps (open specific task drilldown), potential agent-to-CSP share links.
- **Action:** Add `<intent-filter android:autoVerify="true">` with `https` scheme to `MainActivity`. Add `navDeepLink { uriPattern = "..." }` to relevant composable destinations in `AppNavGraph`.

### 30. Background sync worker (WorkManager) — offline queue replay
- **Depends on:** #14 (PendingActionEntity wired), #5/#6 (real API endpoints)
- **Current:** No background sync mechanism exists. Pending actions (once wired) have no replay path when network returns.
- **Action:** Implement a `SyncWorker` (WorkManager `CoroutineWorker`) that: reads `PendingActionDao.getAll()` → dispatches each to the appropriate API → deletes on success → retries with exponential backoff on failure. Schedule with `Constraints.Builder().setRequiredNetworkType(CONNECTED)` so it triggers automatically when network is restored.
- **Note:** A Foreground Service is NOT needed for this. WorkManager handles it correctly within OS battery and background execution limits. A Foreground Service becomes relevant only when file upload (Install proof photos) lands — that's a separate item.

### 31. Error states — shared Visual Spec + composables
- **Current:** Error handling is inconsistent across modules. `HomeUiState.Error` is never triggered. Wallet emits per-call errors with no consistent UI treatment. NetBox has no error states.
- **Action:** Define a shared Error States Visual Spec (analogous to `WiomTokens`) covering: no-network banner, write-action failure toast, server error with retry, session expired, empty state per module. Add corresponding composables to `core:common/composables/`. This prevents each module spec from defining its own error UI independently.

---

## BUILD & SECURITY — Incomplete items

### 32. ProGuard rules — expand coverage
- **File:** `app/proguard-rules.pro`
- **Current:** Only 2 rules — `keepattributes *Annotation*` and `keep kotlinx.serialization.**`. This is insufficient for a release build.
- **Missing rules for:**
  - **Retrofit:** Interface methods stripped by R8 without explicit keep rules
  - **Hilt/Dagger:** Generated component classes need protection
  - **Room:** Entity and DAO classes
  - **Firebase:** Crashlytics stack trace restoration requires source mapping upload + keep rules
  - **Timber:** Can be stripped safely in release (intentional)
- **Action:** Add rules for each library. Reference each library's official ProGuard documentation. Enable `mappingFileOutput` in release build config for Crashlytics stack deobfuscation.

---

---

## INTEGRATIONS & PLATFORM

### 33. 3rd party integrations
- Payment gateway, maps, identity verification — not yet identified or scoped.
- **Action:** List required integrations, confirm SDK choices, add to `libs.versions.toml`.

### 34. 3rd party SDK integration
- SDKs requiring native setup (e.g. Juspay, Clevertap, Branch) need `Application.onCreate` init, manifest entries, and ProGuard rules.
- **Action:** Add per-SDK init in `WiomCspApplication.kt`. Do not init in any other class.

### 35. NetBox scan library
- NetBox device intake/return flows require barcode or QR scanning.
- **Action:** Evaluate ML Kit Barcode Scanning (`com.google.mlkit:barcode-scanning`) vs ZXing. Add to `feature/netbox` build.gradle only — no other module needs it.

### 36. Permission flow parity
- `POST_NOTIFICATIONS` is requested on LoginScreen (added). `ACCESS_NETWORK_STATE` is declared but no runtime check exists. Camera permission needed for NetBox scan (#35) has no request flow.
- **Action:** Audit all `<uses-permission>` entries in `AndroidManifest.xml`. For each, confirm there is a matching runtime request flow with rationale UI.

### 37. Structured logging
- `Timber` is wired but only used ad-hoc. No consistent log levels, no tag convention, no redaction of PII (phone numbers, tokens) in logs.
- **Action:** Define a log wrapper in `core/common` that: enforces tag format (`[Module/Class]`), strips PII in release builds, and maps to `Timber.d/e/w` by severity. One-line swap for all existing `Timber.*` calls.

---

*This file is the single source of truth for all pending items. Update status here as items are completed.*
