---
feature: Foundation
current_version: v1 (complete)
status: Tokens, theme, shared components, project scaffold — all done
next_version: N/A — foundation is stable unless Component Registry is amended
code_path: core/common/theme/ (WiomTokens, WiomTheme) + core/common/composables/ (shared components)
spec_path: docs/features/foundation/
labels: N/A (foundation has no labels — labels belong to features)
dependencies: None
---

## What's here
- Constitution_v2.1.md — system principles
- Brand_Guardrails_v1.1.md — visual rules
- CSP_App_Component_Registry_v1_1.md — tokens (§1), shared components (§2), rendering/a11y (§3), accent rules (§4), CSP accountability model (§5)

## Built components
- WiomTokens.kt — all colors, typography, spacing, radius, elevation from Component Registry §1
- WiomTheme.kt — Material 3 theme
- ModuleHeader.kt — drawer module header (brand.secondary bg, back arrow)
- WiomHeader.kt — Home header (hamburger, CSP name, bell)
- WiomDrawer.kt — drawer with groups + support
- WiomBanner.kt — severity-based banner
- WiomToast.kt — 2-second auto-dismiss
- StateIcon.kt — ✓/⚠/✗/↑ shaped icons
- ChipDrilldownSheet.kt — ~85% height bottom sheet container
- DrilldownBlock.kt — ▸/▾ expandable block
- EmptyStates.kt — no tasks, shimmer, error, offline
