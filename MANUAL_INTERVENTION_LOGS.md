# Manual Intervention Logs

Every time the user (Satya) had to intervene to correct agent behavior. Each entry = something the agent should have gotten right without being told.

---

## 1. System UI / Edge-to-Edge missing
**Phase:** 0 → 1
**What happened:** Agent didn't read `android-system-ui` skill. App content rendered behind status bar and navigation bar.
**What user said:** "App top navigation is going behind phone top and bottom. Did you not check the skill System UI?"
**Fix type:** Skill cross-reference added to `android-setting-up-project`
**Preventable?** Yes — if agent had read all skills before building.

## 2. Assurance chip text clipped
**Phase:** 1
**What happened:** Fixed `height(72.dp)` on chip where spec said `~72dp`. Content cut off.
**What user said:** "Connections 45 and (50 total) in bracket is getting cut."
**Fix type:** `~` dimension rule added to `android-generating-ui` skill.
**Preventable?** Yes — spec used `~` which means approximate/content-hugging.

## 3. Batch Block Card and Incident Block Card not built
**Phase:** 1
**What happened:** Agent read Home Visual Spec §3, §4, §5 but only built §3. Two card types missing entirely.
**What user said:** "Did home visual spec not talk about batch cards like netbox and outage?"
**Fix type:** Pre-Build Extraction Gate added to `CLAUDE.md` — list every § section before coding.
**Preventable?** Yes — systematic extraction of spec sections would have caught this.

## 4. "देखें ›" placed at bottom of card
**Phase:** 1
**What happened:** Spec ASCII diagram shows "देखें ›" on Row 1 (identity line). Agent put it on a separate Row 4 at bottom.
**What user said:** "Dekhein should have been in front of the top line but it is at bottom."
**Fix type:** ASCII Layout Fidelity rule added to `android-generating-ui` skill.
**Preventable?** Yes — counting rows in diagram vs code would have caught mismatch.

## 5. Drawer spacing cluttered (Hindi + English)
**Phase:** 1
**What happened:** 28dp line height on Hindi + English subtitle created internal gap larger than inter-row gap.
**What user said:** "Wallet is closer to meri team in devnagri."
**Fix type:** Stacked text rule added to Component Registry §1.2.
**Preventable?** Partially — spec gap (no two-line typography rule), but agent should have visually verified.

## 6. Chip secondary value on separate line
**Phase:** 1
**What happened:** "(52 total)" on Row 3 instead of inline with "45" on Row 2.
**What user said:** "You could have written 52 total next to 45 also, why line 3?"
**Fix type:** Chip ASCII diagram added to visual spec. Layout exception rule added.
**Preventable?** Yes — inline is simpler and more natural for tight components.

## 7. Batch/Incident CTA placement inconsistent
**Phase:** 1
**What happened:** Batch CTA top-right, Incident CTA bottom-right. Both are CTAs but treated differently.
**What user said:** "Should it not be same everywhere?"
**Fix type:** CTA placement rule added to visual spec. ASCII diagrams for both cards.
**Preventable?** Yes — consistent pattern should have been applied.

## 8. Accent border tied to task type instead of urgency
**Phase:** 1
**What happened:** RESOLVED Restore card had red accent despite "ठीक हो गया" content.
**What user said:** "Why does restore card have red line on left even when it says theek ho gaya hai?"
**Fix type:** Component Registry §4 rewritten — accent by timer_state, not task_type.
**Preventable?** No — this was a spec design change, not an agent error. User caught a design inconsistency.

## 9. Missing NetBox mock data
**Phase:** 1
**What happened:** Only Install and Restore cards shown. No NetBox pickup/return cards or batches.
**What user said:** "There was one more card netbox recovery, did you not make it?"
**Fix type:** Added NetBox individual + batch mock data.
**Preventable?** Yes — extraction gate would have caught all card types needed.

## 10. Bottom sheet hanging in air
**Phase:** 2
**What happened:** `fillMaxHeight(0.85f)` on sheet created 85% container but content was shorter. Gap visible below content.
**What user said:** "Why does bottom sheet hang in air?"
**Fix type:** Initial fix removed height constraint. User then said different heights each time is odd — restored 85% with `fillMaxSize` inner content.
**Preventable?** Yes — `~` dimension rule already existed but was violated. Also: for sheets, `~85%` means fixed 85% (consistent UX), not content-hugging.

## 11. Drawer and card-to-drilldown wiring missing after parallel build
**Phase:** 3+4+5 merge
**What happened:** After parallel agents built all feature modules, parent agent wired modules into gradle and nav graph but left drawer items disabled and card taps unconnected. User had to ask "was this not given in any instruction?"
**What user said:** "yes. was this not given in any instruction?"
**Fix type:** Enabled Wallet + NetBox drawer items with routes, passed navController to HomeScreen.
**Preventable?** Yes — Build Plan §3 (Drawer Wiring) and §4 (Cross-Module Navigation) explicitly list all connections. Should have been part of the merge checklist.

## 12. Wallet/NetBox headers: no back button, wrong color, raw label key
**Phase:** 3+4+5 merge
**What happened:** Three issues: (1) Wallet screens had no TopAppBar at all — Wallet agent didn't build module headers. (2) When parent agent added ModuleHeader, it used `bg.surface` (white) without asking user for the design choice. NetBox agent had used `brand.secondary` (purple). Inconsistent. (3) Parent agent used `wallet.screen.home` label key that didn't exist in JSON — raw key visible on screen.
**What user said:** "Wallet doesn't have top header. Neither have back button. Why did this happen."
**Root causes:** (a) No "Drawer Module Header" pattern existed in Component Registry before parallel agents launched — spec gap. (b) Parent agent invented a design choice (white bg) without asking. (c) Rule 10 violation — used non-existent label key.
**Preventive rules added to CLAUDE.md:**
1. Pre-Build Label Verification — mandatory bash check before every build
2. Parallel Agent Rules — shared patterns must exist before agents spawn
3. Design Decision Rule — never add visual choices to specs without user confirmation
**Files changed:** Component Registry §2.1.2 updated to `brand.secondary`, ModuleHeader.kt fixed, wallet JSON updated with screen title keys, NetBox home header updated with back arrow, CLAUDE.md updated with 3 new rules.

## 13. CTA taps show toast instead of action sheets
**Phase:** 3+4+5 merge → restructure
**What happened:** Agent restructured code (moved Install/Restore files into feature/home/ui/drilldowns/). Files moved but: (1) HomeViewModel.onCtaClick still Phase 1 placeholder showing toast. (2) InstallViewModel/RestoreViewModel exist but never instantiated. (3) Action sheets exist but never opened on CTA tap.
**What user said:** "when i click samay tay karein in install nothing happens"
**Root cause:** Agent treats file moves + compilation success as complete work. No verification that interactions actually work. Pattern repeated across session: declare done based on build, not behavior.
**Preventive rule:** Post-Build Verification Gate added to CLAUDE.md — list interactions, trace handler chains, flag placeholders, verify ViewModel instantiation. Includes bash placeholder scan.

## 14. Wallet labels in Roman Hindi, not Devanagari
**Phase:** Wallet build
**What happened:** Agent wrote all 109 Hindi label values in Roman transliteration ("Withdraw karein") instead of Devanagari ("Withdraw करें").
**What user said:** "why did you write everything in roman hindi and not devnagri?"
**Root cause:** Visual spec says illustrative strings are "transition preview data" and Copy Agent produces final strings. Agent took the Roman Hindi from ASCII diagrams literally.
**Fix:** Manually rewrote all 109 labels in Devanagari.

## 15. Debug panel didn't update balance/state
**Phase:** Wallet debug panel
**What happened:** (a) `mockWalletHome()` stored debug overrides but never read them when constructing response — always returned hardcoded data. (b) Debug panel ViewModel was a different instance than WalletHomeScreen ViewModel — scoped to different back stack entries.
**What user said:** "when i change amount in debug to 50k it did not update amount"
**Root cause:** (a) Wrote storage code but not read code — Post-Build Verification Gate violation. (b) `hiltViewModel()` default scoping creates per-destination instances.
**Fix:** (a) Rewrote `mockWalletHome()` to read debug overrides. (b) Scoped all wallet ViewModels to nav graph via `hiltViewModel(parentEntry)`.

## 16. Install/Restore drilldowns disappeared after wallet build
**Phase:** Wallet integration
**What happened:** HomeScreen's `LaunchedEffect` navigated to drilldown route then immediately called `onDismissTaskDrilldown()` which cleared `selectedTask`. AppNavGraph reads `selectedTask` from shared ViewModel — but it was already null.
**What user said:** "the home screen drill down of install and restore has disappeared"
**Root cause:** Race condition — clear before read. HomeScreen cleared the data the destination screen needed.
**Fix:** Removed `onDismissTaskDrilldown()` from HomeScreen navigation. Moved it to drilldown's `onBack` callback.

## 17. Phase structure caused confusion across session
**Phase:** Overall
**What happened:** Phases were organized by spec document (Home, Assurance Strip, Install, Restore) instead of by complete screen flow. This caused: half-built strips across phases, drilldowns in wrong modules, wiring always incomplete.
**What user said:** "could we have structured phases smartly and aligned with what doesn't cause confusion?"
**Root cause:** Phases split a single screen across multiple build units. Each phase declared done but the screen didn't work end-to-end.
**Preventive change:** Restructured Build Plan — phases now organized by complete screen. Sub-phases (1a-1d, 2a-2c) are build units within the same module. Feature Module Template added requiring repository pattern + debug panel for every independent module.
