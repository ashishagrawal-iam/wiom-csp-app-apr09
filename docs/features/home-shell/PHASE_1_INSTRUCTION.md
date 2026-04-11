# Phase 1: Home Shell + Generic Renderers

## Read
1. `docs/phase-0/CSP_App_Component_Registry_v1_1.md` — §2 (Shared Components: Header, CTA atoms, Card, Banner, Toast, ActionSheet, Type Icons, State Icons, Empty States)
2. `docs/phase-1/Home_Visual_Spec_v3_1.md` — Home screen layout, Assurance Strip, Task Card, Batch, Drilldown, Interaction Rules. Key:
   - Card = 2 lines (identity + context/urgency), no CTA on card, tap → drilldown
   - Update badge `(N)`, no passive/active distinction, no auto-dismiss
   - Card morphing, backward transitions
   - Type icons, card lifecycle, timer stacking
   - Drilldown hierarchy (read-only bottom sheet vs full-screen action drilldown)
   - Assurance Strip = 2×2 grid
3. `skills/android-rendering/SKILL.md` — 6 build rules
4. `skills/android-generating-ui/SKILL.md` — composable patterns
5. `docs/phase-1/home_labels_hi_en.json` — 80 Hindi/English keys

## Build
A. Home layout: Header (48dp) → Assurance Strip (2×2 grid, 4 chip slots) → Banner slot → Task feed (LazyColumn)
B. Menu drawer (260dp, 3 groups + fixed bottom support)
C. **Generic TaskCard renderer** — schema[type][state] → identity line + reason line + 0-1 CTA. Handles DIRECT/ACTION_SHEET/DRILLDOWN_REQUIRED. NO per-type screens.
D. AssuranceChip component (icon + label + value OR StateIcon)
E. ActionSheet container (bottom sheet with structured input)
F. DrilldownSheet container (bottom sheet ~85%, ▸/▾ blocks, H1/State/V1/V2/V3)
G. Toast component
H. Banner component (single, server-driven)
I. Empty states (no tasks, shimmer, error, offline)

## CRITICAL
- ONE generic TaskCard. No InstallCard.kt, RestoreCard.kt. (Rendering Rule 3)
- All labels from JSON. Zero hardcoded Hindi. (Rendering Rule 2)
- Bell icon = no-op. Deferred drawer items = disabled/hidden.
- Strip + feed = mock data (connected in Phase 2-3).

## Final step
```bash
./gradlew assembleDebug
```
Install APK. Home screen shows: header, 2×2 chip grid (mock), empty task feed with shimmer → empty state. Drawer opens. Cards render from mock schema.

## Acceptance
- [ ] Header renders (48dp, brand bg, hamburger, name, bell)
- [ ] Drawer opens with groups + support
- [ ] 2×2 chip grid visible (mock data)
- [ ] TaskCard renders from mock schema (3 execution modes work)
- [ ] Type icons render (🏠🔧📦₹⚠)
- [ ] Timer states render (normal/urgent/overdue)
- [ ] Passive card works (no CTA, body tappable)
- [ ] ActionSheet, DrilldownSheet, Toast all functional
- [ ] Empty states render
- [ ] "देखें ›" on card trailing edge
- [ ] Zero per-type screen files
- [ ] Debug APK installs and runs on device
