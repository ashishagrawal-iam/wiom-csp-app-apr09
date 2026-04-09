---
feature: Task Feed
current_version: v4
status: Individual TaskCard + Batch Block + Incident Block + state machine + card morphing
next_version: v5 (API integration)
code_path: core/common/composables/ (TaskCard, BatchBlockCard, IncidentBlockCard) + feature/home/
spec_path: docs/features/task-feed/
labels: home_labels_hi_en.json
dependencies: [Foundation, Home Shell]
repository: N/A (uses HomeViewModel with MockData.tasks — needs TaskRepository for API)
---

## Version History
| Version | What was built |
|---|---|
| v1 | Generic TaskCard renderer (ONE card for all types, schema-driven) |
| v2 | Batch Block Card (collapsible, grey accent, bottom-right CTA) |
| v3 | Incident Block Card (amber top border, tinted bg, text-only CTA) |
| v4 | State machine in HomeViewModel — card morphing, CTA routing by execution mode |

## Known Issues
- TaskCard uses TaskDetail model (unified) — correct
- Batch/Incident cards still use separate models (BatchBlockData, IncidentBlockData) — could unify
- Feed ordering is mock — server will own order

## Next Session
Build v5: TaskRepository interface + mock implementation, move mock data to repository
