# Phase 4: NetBox Module (Drawer, 10 Surfaces)

## Read
1. `docs/phase-4/NetBox_Visual_Spec_v2.2_FROZEN.md` (28 invariants)
2. `docs/phase-4/netbox_labels_v1.2_hi_en.json` (73 keys — add any new keys from v2.2 spec)

## Build
A. Drawer entry: "NetBox / Devices" → NetBox Home
B. 10 surfaces per v2.2 spec
C. Header ⋮ icon → bottom sheet (parallel access: user-initiated actions)
D. Accept-customer-return (no ticket) via ⋮ channel
E. Carry Fee Detail surface (from carry fee strip tap)
F. State-driven renderer within module
G. Also drilldown destination for Home feed NetBox cards (📦)

## CRITICAL
- Two channels: system-driven (task cards from Home) + user-driven (⋮ menu)
- State-driven rendering applies WITHIN the module too
- ⚠ CODE REBUILD: Spec v2.2 changed significantly from earlier versions
- All labels from JSON

## Final step
```bash
./gradlew assembleDebug
```
Install APK. Drawer → NetBox opens. 10 surfaces navigable. ⋮ menu works. Home feed 📦 card taps into NetBox.

## Acceptance
- [ ] 10 surfaces render per v2.2
- [ ] ⋮ bottom sheet works
- [ ] Accept-customer-return without ticket
- [ ] Carry Fee Detail from carry fee tap
- [ ] Home feed 📦 tap → correct NetBox surface
- [ ] Zero hardcoded labels or state logic
- [ ] Debug APK installs and runs on device
