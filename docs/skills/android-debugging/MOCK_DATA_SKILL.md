---
name: android-mock-data-governance
description: Governs mock data usage in the app — when to use it, how to wire it, how to ensure it applies to ALL operations (reads AND writes), and how to remove it cleanly. Use when adding mock data, switching between mock/live API, or reviewing mock data code.
---

# Mock Data Governance

## 3 Non-Negotiable Rules

### Rule 1: Mock mode applies to ALL operations — reads AND writes

When `useMockData = true`, every operation the user can trigger must use mock behavior. Not just data loading.

| Operation type | Mock behavior |
|---|---|
| Read (load data) | Return mock data objects |
| Write (submit, confirm, create) | Simulate success after brief delay (500-800ms) |
| Poll (status check) | Return mock terminal state |
| Delete | Simulate success |

**Violation:** `loadData()` checks mock flag but `confirmWithdraw()` calls real API. User taps confirm → nothing visible happens → confusion.

**Check:** For every `fun` in the ViewModel that calls `repository.*`, verify it checks `useMockData` first. If mock mode is on, simulate the expected behavior without calling the repository.

### Rule 2: Mock data must be removable in one step

When mock data is removed from a module:
1. Delete the mock scenarios file (e.g., `WalletMockScenarios.kt`)
2. Remove `useMockData`, `activeScenario`, `showScenarioPicker` from UiState
3. Remove all `if (useMockData)` branches from ViewModel
4. Remove scenario picker UI from Screen
5. The module must compile and work with live API only

**No mock references in production code paths.** Mock code must be isolated in clearly marked blocks so removal is mechanical, not investigative.

**Pattern:**
```kotlin
fun confirmAction() {
    if (_uiState.value.useMockData) {
        simulateMockAction()  // clearly separated
        return                // early return — real code below is untouched
    }
    // Real API code — unchanged when mock removed
    repository.doAction()...
}
```

### Rule 3: Mock scenarios must cover all spec states

When mock data exists for a module, every visual state in the spec must have a corresponding mock scenario. This ensures the tester can verify every state without depending on backend data setup.

| What to cover | Example |
|---|---|
| Every wallet state | ACTIVE, HOLD, FROZEN, SETTLING, CLOSED |
| Every CTA state | enabled, disabled (each reason), absent |
| Every conditional element | active withdrawal card (present/absent), banner (each severity) |
| Every role | Owner vs Admin |
| Edge cases | zero balance, no bank account, daily limit |

## Automated check

```bash
# Check: every repository call in ViewModel has a mock guard
grep -n "repository\." feature/*/src/main/java/**/viewmodel/*.kt | grep -v "useMockData" 
# If any line matches AND is inside a function that can be triggered by user → violation
```

## When to add mock data

- During development before API is ready
- For demo/testing scenarios
- Debug-only scenario picker (long-press to access)

## When to remove mock data

- When real API is stable and all scenarios are testable against it
- Before production release
- When explicitly asked to switch to live data

On removal: delete mock files, remove UiState mock fields, remove all `if (useMockData)` blocks, remove scenario picker UI. The ViewModel's real API code should work unchanged.
