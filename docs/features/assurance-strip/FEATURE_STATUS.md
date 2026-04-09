---
feature: Assurance Strip
current_version: v2
status: 4 chips + 4 drilldowns built with mock data
next_version: v3 (API integration)
code_path: feature/home/ui/ (AssuranceStrip, AssuranceChip, StateIcon + drilldowns in feature/home/ui/)
spec_path: docs/features/assurance-strip/ (spec to be moved here)
labels: assurance_strip_labels_v1.0_hi_en.json
dependencies: [Foundation, Home Shell]
repository: N/A (uses HomeViewModel — part of Home screen)
---

## Version History
| Version | What was built |
|---|---|
| v1 | 4 chips in 2×2 grid, sticky above feed, mock data, equal heights |
| v2 | 4 drilldowns (Connections grouped list, Earnings 3 buckets, Quality 4 domains + P15, Exposure zone + UtilizationBar) |

## Known Issues
- Chip drilldowns use separate mock data (MockDrilldownData) — should be unified with API response
- Quality P15 window uses hardcoded mock data

## Next Session
Read assurance strip visual spec → build v3 (replace MockDrilldownData with repository pattern + API integration)
