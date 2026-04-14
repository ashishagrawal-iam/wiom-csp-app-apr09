---
feature: ISP Recharge (Batch Flow)
current_version: v1.1 LOCKED
status: Phase 0 port locked on release-01, PR ready, 22 OQs open as v2 design backlog
next_version: v2 (API integration + OQ resolution pass)
code_path: feature/recharge/
spec_path: docs/features/recharge-batch-flow/ISP_Recharge_Visual_Spec_v1.1_LOCKED.md
predecessor_spec: docs/features/recharge-batch-flow/ISP_Recharge_Visual_Spec_v1.0_EXTRACTED.md
pr_handoff: docs/features/recharge-batch-flow/PR_HANDOFF.md
dependencies: [Foundation, Home Shell, ModuleHeader, WiomTokens, WiomLabels recharge.* bundle v1.0]
repository: wiom-tech/wiom-csp-app-apr09 @ release-01 (local branch: recharge-phase0-port)
---

## Spec set on disk

| File | Purpose |
|---|---|
| `ISP_Recharge_Visual_Spec_v1.0_EXTRACTED.md` | Pre-port snapshot — reverse-engineered from `release-01 @ ab177c9` before any Phase 0 changes. Historical reference showing the starting point of the port (SpeedBadge / MigrationChip / PendingSinceLabel card, AlertDialog-based flow, conditional bottom-bar CTA, full-screen-less flow). Do not edit. |
| `ISP_Recharge_Visual_Spec_v1.1_LOCKED.md` | Current source of truth. Phase 0 port applied: 2×2 LabeledField grid card, always-visible Select-All + two-state CTA, custom-Dialog Phase 0 shell for 3 dialogs, `CommissionReleased` as no-UI terminal state. 22 open questions for v2 design/product backlog. |
| `PR_HANDOFF.md` | PR description draft for when the branch is opened manually. Summary, test plan, review focus, out-of-scope callouts. |
| `FEATURE_STATUS.md` | This file. |

## v1.1 LOCKED (2026-04-14) — Phase 0 port

**What landed:**
- Extracted v1.0 DRAFT from the release-01 code on 2026-04-14 via screen-by-screen emulator walk (see spec §0 governance, §4–§13).
- Audited the current UI against the Wiom Figma DS (`T0klEs1aPBk7BOVZonc8JC`) using the `wiom-design-ui` skill and documented platform-wide drift in spec §10.6 + OQ-18..22 (surface color, card radius, CTA radius, MD3-vs-Wiom semantic palette, missing Noto Sans Devanagari `fontFamily`, missing shadow tokens, missing icon-size tokens).
- Cross-referenced `csp-5-features-v2` PR #5 and confirmed Phase 0 (`Phase0AcknowledgeScreen.kt`) is the same feature — ported its layout into release-01 while keeping the purple `ModuleHeader` and both API calls (`calculateCommission` + `releaseCommission`) unchanged.
- **Customer card redesigned** (`feature/recharge/ui/components/RechargeComponents.kt`) from "row-stacked info + SpeedBadge + MigrationChip + PendingSinceLabel" to "name row + 2×2 `LabeledField` grid (Phone + Device ID / Speed + User name)" with 1dp / 1.5dp `brandSecondary` selection border. `SpeedBadge`, `MigrationChip`, `PendingSinceLabel` deleted.
- **`maskPhone()` helper** added — returns `*****` + last 5 digits.
- **Bottom bar redesigned** (`feature/recharge/ui/RechargeCustomerListScreen.kt`): always-visible when list is non-empty, Select-All row on top, two-state primary CTA below. Disabled state = "कनेक्शन चुनें" + `brandPrimary.copy(alpha = 0.4f)`; enabled state = "रिचार्ज हो गया ({n})" + full `brandPrimary`.
- **All 3 dialog surfaces migrated** from M3 `AlertDialog` → custom `androidx.compose.ui.window.Dialog` with a shared "Phase 0 shell" (fillMaxWidth clip + `bgSurface` + `radius.card` + `lg` padding + centered column).
  - `ConfirmationDialog` — 48dp green CheckCircle + centered title with `{count}` + body "यह कार्रवाई वापस नहीं हो सकती" + green `statePositive` primary CTA + text-link cancel.
  - `ProcessingDialog` — 48dp `brandPrimary` spinner + "प्रोसेस हो रहा है..." (vertical stack, was horizontal row).
  - `CommissionSuccessDialog` — 48dp green CheckCircle + "बढ़िया!" + amount body + optional `stateWarning` pending-row + brand-pink CTA. **This is the terminal user-facing surface.**
- **Full-screen success removed (2026-04-14, same day as port).** An earlier iteration added a full-screen `CommissionReleasedScreen` after `releaseCommission` succeeded. Design review killed it: the Success dialog already confirms the commission, a second hero was redundant. `CommissionReleasedScreen` composable deleted; `CommissionReleased` sealed-state member kept on `RechargeDialogState` but now has no UI. A `LaunchedEffect(dialogState)` observes the transition and runs `dismissDialog()` + (`loadCustomers()` | `navigateBack()`). Verified end-to-end on emulator (screenshots `/tmp/recharge-spec-shots/30-list.png` → `33-after.png`): Select-All → CTA → Confirm → Processing → Success dialog → "अन्य काम देखें" → Processing (500ms flash) → **Home**.
- **`RechargeViewModel`** extended with `toggleSelectAll()` + `areAllSelected` + `selectedCount` computed properties. `hasSelectedCustomers` kept for backward compat but unused.
- **Label bundle** (`app/src/main/assets/recharge_labels_v1.0_hi_en.json`): 7 new keys added (`card.label.phone` / `.deviceId` / `.speed` / `.identifier`, `select.all`, `cta.prompt`, `cta.done.count`, `released.cta.otherTasks`). 8 keys orphaned pending cleanup — 4 from the pre-port surface (`cta.done`, `confirm.warning`, `migration.label`, `pending.since`) + 4 from the now-deleted full-screen (`released.title`, `released.body`, `released.cta.more`, `released.cta.otherTasks`). See OQ-24. `confirm.title` / `confirm.body` / `confirm.yes` values replaced.
- **Spec v1.1** (this file's sibling) rewritten: §3 nav map, §4 scaffold + bottom bar + layout, §5 components catalog (now 5 composables not 7), §6 all 4 dialog surfaces, §8.1 field usage, §9 copy table, §10.1–§10.6 tokens + drift, §11.1 edge cases, §11.3 open questions (OQ-2 / OQ-3 / OQ-16 / OQ-20 retired, OQ-23..26 added), §11.4 invariants, §12 validation checklist (33 items, was 28), §13 unchanged.
- Build verified: `./gradlew :app:assembleStagingDebug` → BUILD SUCCESSFUL.
- Install verified: walked all 5 screens on-device — list, confirmation, processing, commission-calculated, commission-released (see `/tmp/recharge-spec-shots/21-released-fullscreen.png`).

**What's still open (blocks v1.1_LOCKED):**
- 22 active OQs (4 retired by port): see spec §11.3. Highest-priority asks for design:
  - **OQ-23** — Overdue/pending-since signal is gone from the card. Resurrect or ratify as intentional.
  - **OQ-25** — ConfirmationDialog primary CTA is green, not brand-pink. Break or keep the convention?
  - **OQ-5** — CommissionSuccessDialog ("बढ़िया!") fires before `releaseCommission` runs — copy vs flow mismatch.
  - **OQ-1** — "रिचार्ज हो गया" CTA framing (past-tense claim) — confirm intent.
  - **OQ-18 / OQ-19 / OQ-21 / OQ-22** — platform-wide DS drift. Not Recharge-specific; needs central DS backlog decision.
- 4 label-bundle orphans: `recharge.cta.done`, `recharge.confirm.warning`, `recharge.migration.label`, `recharge.pending.since` — delete after lock.

**PR:** To be raised off local branch `recharge-phase0-port` against `wiom-tech/wiom-csp-app-apr09:release-01`. Spec + code change in one PR.

## History

- v1.0 DRAFT — 2026-04-14 — reverse-engineered from release-01 code, built emulator walkthrough, raised 22 OQs. Superseded by v1.1 the same day after the Phase 0 port decision.
