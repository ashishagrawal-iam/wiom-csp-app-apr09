# CSP App Build — Change Log (User-Driven Fixes)

Changes made due to user feedback during the build process. Each entry records what was wrong, why, and what was fixed.

---

## 2026-04-09 — System UI / Edge-to-Edge missing

**Reported by:** Satya
**Symptom:** App header rendered behind phone's status bar. Content went behind bottom navigation bar.
**Root cause:** `android-setting-up-project` skill did not reference `android-system-ui` skill. Agent followed setup steps without reading system UI handling, so `enableEdgeToEdge()` was never called and Scaffold `paddingValues` were never consumed.
**Fix applied:**
1. Added `enableEdgeToEdge()` in `MainActivity.onCreate()` before `setContent`
2. Wrapped HomeScreen content in `Scaffold` with consumed `paddingValues`
3. Added `WindowInsets.navigationBars` padding to toast overlay
**Skill fix:** Added cross-reference in `android-setting-up-project/SKILL.md` Step 3 requiring agent to read and apply `android-system-ui` skill. Added two checklist items to setup checklist.
**Files changed:**
- `app/src/main/java/com/wiom/csp/MainActivity.kt`
- `feature/home/src/main/java/com/wiom/csp/feature/home/ui/HomeScreen.kt`
- `skills/android-setting-up-project/SKILL.md` (source handover doc)

---

## 2026-04-09 — Assurance chip text cut off

**Reported by:** Satya
**Symptom:** Connections chip (45 + "(52 total)") text gets cut at bottom.
**Root cause:** Spec says `~72dp` (approximate) for chip height. Agent hardcoded `Modifier.height(72.dp)` — a fixed constraint. With 3 lines of content + Devanagari +4dp line height headroom, content exceeds 72dp and gets clipped.
**Fix pending:** Change to `Modifier.heightIn(min = 72.dp)` so chip grows to fit content.
**Skill fix:** Added "Approximate vs Fixed Dimensions" rule to `android-generating-ui/SKILL.md` — any spec value with `~` must use content-hugging, not fixed dimension.
**Files to change:**
- `core/common/src/main/java/com/wiom/csp/core/common/composables/AssuranceStrip.kt`

---

## 2026-04-09 — Batch Block Card and Incident Block Card missing entirely

**Reported by:** Satya
**Symptom:** Only Install and Restore task cards shown. No batch blocks (NetBox pickup/return, recharges) or incident blocks (network issue).
**Root cause:** Home Visual Spec v3.0 clearly defines §3 (Task Card), §4 (Batch Block Card), §5 (Incident Block Card) as three distinct card types. Agent read all three sections but only built §3. Rushed to get APK on device without systematically extracting every buildable section from the spec.
**Fix pending:** Build BatchBlockCard composable, IncidentBlockCard composable, data models, and mock data.
**Process fix:** Added "Pre-Build Extraction Gate" to `CLAUDE.md` — before writing ANY code for a phase, agent must list every § section that defines a renderable component, post it to user for confirmation, then build everything on the confirmed list. Phase is not done until every item is verified.
**Files changed:**
- `CLAUDE (3).md` (source handover doc — added Pre-Build Extraction Gate)
- `skills/android-generating-ui/SKILL.md` (added ~ dimension rule)

---

## 2026-04-09 — "देखें ›" placed at bottom of card instead of identity row

**Reported by:** Satya
**Symptom:** "देखें ›" appears as a separate line at the bottom of the task card, below the CTA.
**Root cause:** Spec ASCII diagram clearly shows "देखें ›" right-aligned on the same row as the identity line (Row 1). Agent treated the diagram as a rough illustration and added "देखें ›" as a separate section. Diagram has 3 rows, code produced 4 visual sections.
**Fix pending:** Move "देखें ›" into the identity Row, aligned to trailing edge.
**Skill fix:** Added "ASCII Layout Fidelity" rule to `android-generating-ui/SKILL.md` — count rows in diagram, map each element to its row, build row-by-row, verify count matches.
**Files changed:**
- `skills/android-generating-ui/SKILL.md` (added ASCII Layout Fidelity rule)

---

## 2026-04-09 — Drawer spacing cluttered between Hindi and English

**Reported by:** Satya
**Symptom:** Wallet row visually merges with Meri Team row. Gap within rows (between Hindi+English) is larger than gap between rows.
**Root cause:** `menuItem` text style has lineHeight 28dp (with +4dp Devanagari headroom) designed for single-line items. When stacked with English subtitle, the internal gap exceeds the inter-row gap.
**Fix applied:** Reduced Hindi lineHeight to 22sp in drawer context, used `space.xxs` (2dp) gap between Hindi and English via `Arrangement.spacedBy`, used `bodySmall` style for English.
**Spec fix:** Added "Stacked text rule" to Component Registry §1.2.
**Files changed:**
- `core/common/src/main/java/com/wiom/csp/core/common/composables/WiomDrawer.kt`
- `phase-0-foundation/CSP_App_Component_Registry_v1_0.md`

---

## 2026-04-09 — Accent border changed from task-type to timer-state

**Reported by:** Satya
**Symptom:** RESOLVED Restore card ("ठीक हो गया") had red accent border and red icon — contradicted the "fixed" content.
**Root cause:** Component Registry §4 tied accent to task type (Restore = always red). But red accent on a resolved/normal card sends wrong urgency signal.
**Design change:** Accent border now driven by `timer_state`: overdue = red, urgent = amber, normal = grey. Icon color remains tied to task type (§2.8) — Restore icon stays red because Restore is inherently urgent by definition.
**Spec changed:** Component Registry §4 rewritten — accent table now keyed by timer_state, with rationale.
**Code changed:**
- `core/model/src/main/java/com/wiom/csp/core/model/TaskCardData.kt` — removed `AccentType` enum
- `core/common/src/main/java/com/wiom/csp/core/common/composables/TaskCard.kt` — accent from `timerState`
- `core/common/src/main/java/com/wiom/csp/core/common/theme/WiomTokens.kt` — updated accent token comments
- `feature/home/src/main/java/com/wiom/csp/feature/home/mock/MockData.kt` — removed AccentType references
- `phase-0-foundation/CSP_App_Component_Registry_v1_0.md` — §4 rewritten

---

## 2026-04-09 — Chip secondary value on separate line + unequal chip heights

**Reported by:** Satya
**Symptom:** "(52 total)" on line 3 of Connections chip. Quality chip shorter than Connections chip.
**Root cause:** Spec listed primary and secondary as separate fields in a table — agent assumed separate lines. No ASCII diagram existed for chip internals. Chips used `heightIn(min=72.dp)` which let them grow independently.
**Spec fix:** Added ASCII chip layout diagram to Home Visual Spec §2 showing 2 rows only: Row 1 = icon + label, Row 2 = value + secondary inline. Added "Layout exception rule" — default to inline when no diagram exists.
**Code fix:** Secondary value now inline after primary on same Row. Chips use `IntrinsicSize.Max` on each strip row so all chips match tallest height.
**Files changed:**
- `Home_Visual_Spec_v3_0_Refactored.md` — added chip ASCII diagram + layout exception rule
- `core/common/src/main/java/com/wiom/csp/core/common/composables/AssuranceChip.kt` — secondary inline
- `core/common/src/main/java/com/wiom/csp/core/common/composables/AssuranceStrip.kt` — IntrinsicSize.Max

---

## 2026-04-09 — Batch/Incident CTA placement inconsistent with each other

**Reported by:** Satya
**Symptom:** Batch "देखें" was top-right (Row 1), Incident "स्थिति देखें →" was bottom-right (Row 3). Both are CTAs but placed differently.
**Root cause:** No ASCII diagrams existed for batch or incident cards. Agent placed batch CTA on Row 1 and incident CTA on Row 3 without a consistent rule.
**Design decision:** Non-task cards (batch + incident) use text-only CTA link at bottom-right. Individual task cards use "देखें ›" as drilldown affordance on Row 1 (top-right). These are distinct: Row 1 affordance = "open detail", bottom CTA = "take action."
**Spec fix:** Added ASCII diagrams for batch collapsed/expanded and incident card. Added "CTA placement rule for non-task cards" to §4.
**Code fix:** Batch "देखें →" moved to bottom-right, matching incident pattern.
**Files changed:**
- `Home_Visual_Spec_v3_0_Refactored.md` — added §4 and §5 ASCII diagrams + CTA placement rule
- `core/common/src/main/java/com/wiom/csp/core/common/composables/BatchBlockCard.kt` — CTA bottom-right

---

## 2026-04-09 — Missing NetBox mock data on feed

**Reported by:** Satya
**Symptom:** Only Install and Restore individual cards + recharge batch shown. No NetBox cards.
**Root cause:** Build Plan Phase 5 defines NetBox home feed cards as standard TaskCard components. Labels JSON has `batch.netbox.pickup.title` and `batch.netbox.return.title`. Mock data only had recharge batch.
**Fix:** Added NetBox overdue individual task card (router icon, PICKUP_OVERDUE) and NetBox return batch block to mock data.
**Files changed:**
- `feature/home/src/main/java/com/wiom/csp/feature/home/mock/MockData.kt` — added NetBox task + batch

---

## 2026-04-09 — Bottom sheet hanging in air (85% fixed height)

**Reported by:** Satya
**Symptom:** Drilldown bottom sheet had empty space at bottom — content at top, gap below.
**Root cause:** `fillMaxHeight(0.85f)` forced sheet to always be 85% of screen height regardless of content size. Content shorter than 85% left visible gap. This is the same `~` dimension violation — spec says `~85%` meaning max, not fixed.
**Fix:** Removed `fillMaxHeight(0.85f)`. Sheet now uses `skipPartiallyExpanded = true` which expands to content naturally.
**Final fix:** Restored `fillMaxHeight(0.85f)` for consistent sheet height. Made inner content `fillMaxSize` + scrollable column `weight(1f)` so content fills from top, white space at bottom inside sheet.
**Rule clarification:** `~85%` for sheets means "always 85%" (consistent UX), not "up to 85%". The `~` content-hugging rule applies to components like chips, not full-screen overlays.
**Files changed:**
- `core/common/src/main/java/com/wiom/csp/core/common/composables/ChipDrilldownSheet.kt`
