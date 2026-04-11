---
feature: Install Flow
current_version: v3
status: Drilldown + action sheets + state transitions built
next_version: v4 (API integration)
code_path: feature/home/ui/drilldowns/install/
spec_path: docs/features/install-flow/
labels: install_labels_v1.4_hi_en.json
dependencies: [Foundation, Home Shell, Task Feed v1]
repository: N/A (uses HomeViewModel — card flow, not independent module)
---

## Version History
| Version | What was built |
|---|---|
| v1 | InstallDrilldownContent (location, scheduling with slot badges, executor, deadline, contact, timeline, exit link) |
| v2 | SlotProposalSheet, ExecutorAssignmentSheet, ExitReasonSheet |
| v3 | CTA routing by execution mode, state machine (AWAITING_SLOT → SLOT_CONFIRMED → SCHEDULED → IN_PROGRESS), card morphing. **Note: v1.5 spec removes CTA from cards — code needs update.** |

## Known Issues
- Hardcoded Hindi removed from UI composables — all from labels JSON
- Section headers use H1 tokens (batchCount) with divider style
- Mock data covers 4 of 8 states (AWAITING_SLOT_PROPOSAL, SLOT_CONFIRMED, SCHEDULED, AWAITING_CUSTOMER_SELECTION)
- Missing mock states: NEEDS_RESCHEDULING, SCHEDULING_FAILED, IN_PROGRESS, INSTALL_SUBMITTED

## Next Session
Read install visual spec → build v4 (API integration — TaskRepository handles Install task data)
