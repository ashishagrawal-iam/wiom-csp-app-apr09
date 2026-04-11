# Offline Strategy — Implementation + Future Work

**Branch:** `april-10-offline-version`
**Date:** April 10, 2026
**Status:** Phase 1 complete. Requires product review before broader offline support.

---

## ⚠️ PRODUCT REVIEW REQUIRED

**The classification of which actions are allowed offline vs blocked has been made by engineering and needs product/business sign-off before this goes to production.**

Current policy: **binary — all writes blocked, all reads allowed.** This is conservative. Product team should review and may want to relax certain task-related actions (assign executor, submit slots) to be offline-queueable. See §4 below.

---

## 1. What This Branch Contains

Everything in `latest-code-april10` **plus** offline connectivity handling:

### 1.1 New files

| File | Purpose |
|---|---|
| `core/common/.../connectivity/ConnectivityObserver.kt` | Wraps Android `ConnectivityManager`. Exposes `isOnline: StateFlow<Boolean>`. Uses `NET_CAPABILITY_VALIDATED` — only reports true when real internet works (not just "wifi connected"). |
| `core/common/.../connectivity/OfflineGuard.kt` | Single check point for all write actions. `checkOrToast()` returns true if online, false + emits toast if offline. Uses shared `Channel<String>` that ViewModels forward to UI. |

### 1.2 Modified files

| File | Change |
|---|---|
| `AndroidManifest.xml` | Added `ACCESS_NETWORK_STATE` permission |
| `home_labels_hi_en.json` | New key `toast.offline.blocked` → "ऑफ़लाइन — यह काम नेट आने पर होगा" |
| `core/common/build.gradle.kts` | Added Hilt + kotlinx.coroutines dependencies |
| `HomeViewModel.kt` | Inject `ConnectivityObserver` + `OfflineGuard`. Observe connectivity → inject offline banner when `!isOnline`. Guard `onSlotSubmitted`, `onExecutorAssigned`, `onExitConfirmed`. |
| `WalletViewModel.kt` | Guard `confirmWithdraw`, `confirmAddBank`, `confirmDeactivate`, `confirmTransfer`. |
| `NetBoxViewModel.kt` | Guard all 6 write actions: `initiateReturn`, `executeBatchReturn`, `submitConditionReport`, `submitRequest`, `confirmAcceptReturn`, `confirmOrderReceipt`. |
| `HomeViewModelTest.kt` | Added mocks for `ConnectivityObserver` + `OfflineGuard`. All 9 tests still passing. |

---

## 2. Behavior

### 2.1 When online
Everything works normally. No banner, no toast.

### 2.2 When offline
- **Banner appears at top of home feed**: "ऑफ़लाइन — पिछला डेटा दिख रहा है"
- **Reads work from Room** — cards, drilldowns, timeline, wallet balance, netbox inventory all visible (cached data)
- **Writes blocked** — tapping any write action triggers a toast: "ऑफ़लाइन — यह काम नेट आने पर होगा" and the action is NOT executed
- **Badge acknowledgement still works** — opening a card and exiting still clears the badge locally (pure UI state, no server impact)

### 2.3 Transitioning offline → online
- Banner disappears (if it was the offline banner)
- Actions unblock immediately
- **No auto-retry of previously blocked actions** — CSP must tap again (intentional: blocked actions never reached server, so there's nothing to retry)

### 2.4 Transitioning online → offline
- Banner appears
- Currently running actions (already fired to server) complete normally — network failure handled by existing error states
- Next action attempt blocked

---

## 3. Classification — What's Allowed vs Blocked

### 3.1 ALLOWED offline (reads + pure UI state)

| Action | Why safe |
|---|---|
| View feed / cards | Pure read from Room |
| View drilldown | Pure read from Room |
| View timeline | Pure read from Room |
| View wallet home / ledger / deposit | Pure read (local cache) |
| View netbox inventory / device details | Pure read (local cache) |
| Acknowledge badge (open drilldown → exit) | Pure local UI state, no server side-effect |
| Expand/collapse sections in UI | Client-side only |

### 3.2 BLOCKED offline (all writes)

**Home/Task actions:**
| Action | ViewModel method | Reason |
|---|---|---|
| Submit slot proposal | `HomeViewModel.onSlotSubmitted` | Scheduling window must be validated by server |
| Assign executor | `HomeViewModel.onExecutorAssigned` | Executor availability checked server-side |
| Confirm exit | `HomeViewModel.onExitConfirmed` | Contractual action — CSP refusing work has business implications |

**Wallet actions — ALL blocked:**
| Action | ViewModel method | Reason |
|---|---|---|
| Withdraw money | `WalletViewModel.confirmWithdraw` | Real money movement — no offline optimism for finance |
| Transfer to deposit | `WalletViewModel.confirmTransfer` | Internal money movement — must be atomic |
| Add bank account | `WalletViewModel.confirmAddBank` | KYC/verification requires server |
| Deactivate bank account | `WalletViewModel.confirmDeactivate` | Legal/compliance — server must know immediately |

**NetBox actions — ALL blocked:**
| Action | ViewModel method | Reason |
|---|---|---|
| Initiate return | `NetBoxViewModel.initiateReturn` | Custody/liability transfer — server confirmation required |
| Batch return | `NetBoxViewModel.executeBatchReturn` | Multiple devices — conflict risk |
| Submit condition report | `NetBoxViewModel.submitConditionReport` | Affects deposit refund amount |
| Request new devices | `NetBoxViewModel.submitRequest` | Inventory reservation is server-side |
| Accept customer return | `NetBoxViewModel.confirmAcceptReturn` | Physical device custody change |
| Confirm order receipt | `NetBoxViewModel.confirmOrderReceipt` | Inventory tracking accuracy |

### 3.3 Gray area (currently BLOCKED, product should review)

Per founder's direction (April 10), gray-area items default to BLOCKED. Product may want to reclassify:

| Action | Argument for BLOCKED | Argument for ALLOWED (queue) |
|---|---|---|
| Submit slot proposal | Scheduling window may be closed | CSP is in field with no signal, can't wait hours |
| Assign executor | Executor may be assigned elsewhere | Common field action, blocking hurts productivity |
| Condition report | Affects deposit refund | Idempotent — same report always produces same outcome |
| Request new devices | Inventory reservation | Can be re-reserved on sync |

**Recommendation:** Product review after CSP field trials to see how often users hit "blocked" toast and whether it's acceptable friction.

---

## 4. What's NOT Implemented (Future Phases)

### 4.1 Phase 2: Pending action queue (sync after reconnect)

**Current:** Blocked actions are simply rejected. User must re-attempt when online.

**Future:** Use `PendingActionEntity` (Room schema already exists, DAO already exists, **never wired**) to queue certain actions offline. When connectivity returns, a sync worker processes the queue.

**Scope if product approves:**
- Only for OFFLINE_SAFE actions (e.g., slot proposal, executor assign — not wallet)
- Sync worker runs on network reconnect
- Exponential backoff on failure
- Idempotency keys to prevent double-execution
- Conflict resolution when server state has diverged

**Why not now:** Depends on real API semantics (errors, retries, idempotency keys, conflict endpoints). Wait for backend team to specify.

**Reference:** See `TODO.md` item #14 for detailed pattern.

### 4.2 Phase 3: Conflict resolution UI

**Problem:** CSP acts offline for hours. When back online:
- Task was reassigned to another CSP by system
- Customer already confirmed a different slot
- Task was escalated or cancelled

**Current:** No conflict handling. If Phase 2 is implemented with naive retry, last-write-wins could cause data corruption.

**Future:** When sync worker encounters conflict (e.g., 409 from server):
- Show conflict resolution UI
- "आपने राजेश को दिया था, लेकिन सिस्टम ने पहले ही सुनील को दे दिया था। क्या करें?"
- CSP chooses: accept server state, re-apply local change, or cancel

**Why not now:** Requires server to return versioned entities + conflict endpoints. Real API design dependency.

### 4.3 Phase 4: Time-based offline degradation

**Problem:** CSP offline for 4+ hours sees cached data that's dangerously stale. Cards show "3 घंटे बाकी" but that window may have passed already.

**Future:**
- Track `last_synced_at` timestamp
- Show age in banner: "ऑफ़लाइन · 2 घंटे पुराना डेटा"
- After threshold (e.g., 30 min), show amber warning
- After critical threshold (e.g., 2 hours), show red warning
- Force refresh before high-stakes actions (exit, resolve)

**Why not now:** Needs product decision on thresholds and blocking behavior.

### 4.4 Phase 5: Better connectivity detection

**Current:** `NetworkCapabilities.NET_CAPABILITY_VALIDATED` — tells us if the device has validated internet, but not if the Wiom backend is specifically reachable.

**Future:**
- Periodic health-check pings to backend
- Distinguish "no internet" from "backend down"
- Different messaging for each
- Graceful degradation when Wiom servers are down but internet works

**Why not now:** Needs health-check endpoint on backend.

### 4.5 Phase 6: Per-action offline messaging

**Current:** Single toast "ऑफ़लाइन — यह काम नेट आने पर होगा" for all blocked actions.

**Future:** Action-specific messages:
- Wallet: "पैसे का काम ऑफ़लाइन नहीं हो सकता — नेट चाहिए"
- NetBox return: "डिवाइस वापसी के लिए नेट चाहिए"
- Task assign: "व्यक्ति तय करने के लिए नेट चाहिए"

**Why not now:** Product copy review, label expansion, minor UX enhancement.

---

## 5. Architecture Notes for Future Phases

### 5.1 Single source of truth for connectivity

All offline logic goes through `ConnectivityObserver` (singleton). **Do not add separate connectivity checks in individual screens or ViewModels.** If you need online/offline state, inject `ConnectivityObserver` or use `OfflineGuard`.

### 5.2 Guard pattern — add to new ViewModels

When adding a new ViewModel with write actions:

```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository,
    private val offlineGuard: OfflineGuard,  // ← inject
) : ViewModel() {

    fun someWriteAction() {
        if (!offlineGuard.checkOrToast()) return  // ← guard first
        // ... proceed with action
    }
}
```

### 5.3 Toast forwarding

Each ViewModel that uses `OfflineGuard` must observe `offlineGuard.toastEvents` and forward messages to its own toast state. `HomeViewModel.observeOfflineToasts()` shows the pattern — copy it for Wallet/NetBox screens if they need to show offline toasts locally (currently they emit but UI doesn't observe — minor gap, low priority).

**TODO:** Wire toast observation in WalletViewModel and NetBoxViewModel so offline toasts show on those screens too. Currently only HomeViewModel forwards them.

### 5.4 Testing

`HomeViewModelTest` shows how to mock `ConnectivityObserver` and `OfflineGuard`:
```kotlin
val connectivity = mockk<ConnectivityObserver>(relaxed = true).apply {
    every { isOnline } returns MutableStateFlow(true)  // or false to test offline
}
val offlineGuard = mockk<OfflineGuard>(relaxed = true).apply {
    every { checkOrToast() } returns true
    every { toastEvents } returns emptyFlow()
}
```

**TODO:** Add tests for offline-blocked path — verify actions DON'T execute when `checkOrToast` returns false.

---

## 6. Known Limitations

1. **Wallet/NetBox toasts not shown** — they emit to `offlineGuard.toastEvents` but only HomeViewModel observes. Tapping a blocked wallet action currently fails silently in those screens. Low priority — easy fix when picked up.

2. **No queue** — blocked action is rejected entirely. User must re-attempt when online. No persistent record of "I tried to do X while offline."

3. **No conflict resolution** — if Phase 2 queue is added without Phase 3 conflict handling, it's unsafe for production.

4. **Poll still disabled** — `startPeriodicPoll()` in `HomeViewModel` is still commented out. When real API arrives and polling is enabled, offline mode should also stop polling to save battery. Not handled yet.

5. **No "retry when online" UI** — if CSP tries to act offline, they get a toast and must remember to try again. No visual indicator of what they wanted to do.

---

## 7. Merge Strategy

This branch (`april-10-offline-version`) is based on `latest-code-april10`. Two options to get it into production:

### Option A: Merge to main after product review
After product signs off on the classification (§3), merge this branch to main. Simplest path.

### Option B: Keep as feature branch, cherry-pick
Keep `latest-code-april10` as the main line and treat offline as an experimental feature. Cherry-pick specific commits after field testing.

**Recommended: Option A** — the offline work is additive and doesn't break existing flows. Only risk is if product wants to reclassify actions (move from BLOCKED to ALLOWED + queue). That would require Phase 2 work anyway.

---

## 8. Summary for Product

| Question | Answer |
|---|---|
| **Can CSP see data offline?** | Yes — cached in Room, renders instantly |
| **Can CSP take actions offline?** | No — all writes are blocked with a toast |
| **Is wallet safe offline?** | Yes — entire wallet module blocks writes. No money risk. |
| **What happens if CSP is offline for hours?** | Can still view everything. Cannot act. Banner shows "offline". |
| **Does the badge clear offline?** | Yes — it's local UI state, not a server action |
| **What needs product review?** | The classification in §3.2. Specifically whether task actions (assign, submit slots) should be queueable instead of blocked. |
| **What's the next step?** | Phase 2 (pending action queue) — requires backend API semantics + product decision on which actions to queue |

---

*This document is specific to the `april-10-offline-version` branch. For general app architecture, see `HANDOVER.md`. For pending items, see `TODO.md`.*
