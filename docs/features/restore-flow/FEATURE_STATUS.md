---
feature: Restore Flow
current_version: v3
status: Drilldown (2 variants) + guided proof + diagnose + state transitions
next_version: v4 (API integration)
code_path: feature/home/ui/drilldowns/restore/
spec_path: docs/features/restore-flow/
labels: restore_labels_v1.0_hi_en.json
dependencies: [Foundation, Home Shell, Task Feed v1]
repository: N/A (uses HomeViewModel — card flow, not independent module)
---

## Version History
| Version | What was built |
|---|---|
| v1 | RestoreDrilldownContent (RESPOND_NOW minimal + WORKING resolve-focused), StatusSection, LocationSection |
| v2 | GuidedProofFlow, ProofStepResult, DiagnoseFaultSheet, EscalationBadge, RestoreExecutorSheet |
| v3 | State routing (currentState → correct drilldown variant), CTA routing, diagnose wiring. **Note: v1.1 spec removes CTA from cards — code needs update.** |

## Known Issues
- Escalation badge renders in code but visual verification needed
- GuidedProofFlow internals need visual audit
- Mock data covers 4 of 8 states (RESPOND_NOW, WORKING, ESCALATED_CSP_ACTIVE, VERIFICATION_PENDING + RESOLVED)
- Missing: ESCALATED_PLATFORM_TAKEOVER, CUSTOMER_DENIED, RECLASSIFIED

## Next Session
Read restore visual spec → build v4 (API integration)
