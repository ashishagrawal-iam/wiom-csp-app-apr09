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
