---
feature: NetBox Module
current_version: v1
status: 10 surfaces built, NO repository pattern (needs refactor)
next_version: v1.5 (refactor to repository pattern + debug panel)
code_path: feature/netbox/
spec_path: docs/features/netbox-module/
labels: netbox_labels_v1.2_hi_en.json
dependencies: [Foundation]
repository: MISSING — hardcoded mock data in ViewModel (violates Feature Module Template)
---

## Version History
| Version | What was built |
|---|---|
| v1 | All 10 surfaces (Home, CarryFee, Inventory, DeviceDetail, ReturnFlow, BatchSelect, ConditionReport, RequestNew, AcceptReturn, OrderDetail), header with ⋮ bottom sheet, internal navigation |

## Known Issues (CRITICAL)
- **No repository pattern** — mock data hardcoded in ViewModel. Cannot swap to real backend without rewrite.
- **No debug panel** — cannot test state variants without code changes.
- Both violate the Feature Module Template (architecture skill).

## Next Session — MUST DO BEFORE API INTEGRATION
1. Create NetBoxRepository interface + MockNetBoxRepository
2. Move all mock data from ViewModel to MockNetBoxRepository
3. Add Hilt DI binding
4. Add debug panel
5. THEN proceed to API integration
