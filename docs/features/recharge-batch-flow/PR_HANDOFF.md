# PR Handoff — Recharge Phase 0 port (release-01)

**Branch:** `recharge-phase0-port` (local, off `upstream/release-01 @ ab177c9`)
**Target:** `wiom-tech/wiom-csp-app-apr09:release-01`
**Author:** Built in pair with Claude Code, walked screen-by-screen on the staging debug emulator build.
**Date prepared:** 2026-04-14
**Stashed (not in PR):** `MainActivity.kt` skip-login dev hack · `gradle.properties` heap bump — both in local `stash@{0}`.

---

## 1. Proposed PR title

```
Recharge Phase 0 port — customer list redesign + dialog simplification
```

---

## 2. Summary (PR body top)

This PR ports the ISP Recharge batch flow to the `csp-5-features-v2` PR #5 Phase 0 layout, plus tightens a few Home-feed details that surfaced during the screen-by-screen walk.

**Customer list**
- `RechargeCustomerCard` redesigned: name row + 2×2 `LabeledField` grid (Phone + Device ID / Speed + User name). Phone is masked via `maskPhone()` to `***** + last5`.
- `SpeedBadge`, `MigrationChip`, `PendingSinceLabel` **deleted** — replaced by the shared `LabeledField` helper.
- Bottom bar is now always visible when the list is non-empty: Select-All row on top + full-width two-state primary CTA below. Disabled state shows "कनेक्शन चुनें" at 40% alpha; enabled state shows "रिचार्ज हो गया ({n})".
- `LazyColumn` `contentPadding` replaces the pre-port 80dp bottom-spacer hack.

**Dialog flow**
- All dialogs migrated from M3 `AlertDialog` → custom `androidx.compose.ui.window.Dialog` with a shared "Phase 0 shell" (clip + `bgSurface` + `lg` padding + centered column).
- `ConfirmationDialog` — 48dp green `CheckCircle` (affirmation glyph, retained from Phase 0) + title with `{count}` placeholder + single-line body "यह कार्रवाई वापस नहीं हो सकती।" + **brand-pink** primary CTA (restored convention after design review) + `textHint` text-link cancel.
- `ProcessingDialog` — vertical Phase 0 shell (was a horizontal row). 48dp `brandPrimary` spinner + "प्रोसेस हो रहा है...".
- `CommissionSuccessDialog` is now the **terminal user-facing surface**. 48dp green `CheckCircle` + "बढ़िया!" + amount body + optional `stateWarning` pending-row + brand-pink full-width CTA.
- The earlier port iteration added a full-screen `CommissionReleasedScreen` after `releaseCommission`. **Removed** per design review — `CommissionSuccessDialog` already confirms the commission, a second hero was redundant celebration and cost one extra tap. `releaseCommission` still fires; a `LaunchedEffect(dialogState)` observes the `CommissionReleased` state and runs `dismissDialog()` + (`loadCustomers()` if more recharges pending, else `navigateBack()` to Home).

**Home feed cleanup** (not originally in scope but surfaced during the walk)
- `BatchBlockCard`: removed "देखें →" expand CTA + inline-accordion + dead `BatchRow` helper. Whole-card tap navigation preserved. Applies to all batch block cards (Recharge + Netbox Returns both lose their "देखें →").

**Upstream compile fix** (required to build the branch)
- `HomeViewModel.kt`: 1-line `import android.util.Log` — `HomeViewModel.kt:214` uses `Log.e` without an import. This is a pre-existing bug in `release-01`. Without it, the branch cannot compile. Unrelated to the Phase 0 port.

**Label bundle** (`recharge_labels_v1.0_hi_en.json`)
- 7 new keys: `recharge.card.label.phone`, `.deviceId`, `.speed`, `.identifier`; `recharge.select.all`; `recharge.cta.prompt`; `recharge.cta.done.count`.
- 6 value rewrites: `recharge.confirm.title` / `.body` / `.yes`; `recharge.released.title` / `.body` / `.cta.more`.
- 8 keys are now orphans (registered but unreferenced after the port): `recharge.cta.done`, `recharge.confirm.warning`, `recharge.migration.label`, `recharge.pending.since`, `recharge.released.title`, `recharge.released.body`, `recharge.released.cta.more`, `recharge.released.cta.otherTasks`. **Kept in the bundle intentionally** so the copy isn't lost if design wants to resurrect any of the removed surfaces. To delete in a post-lock cleanup pass — tracked as OQ-24 in the spec.

**Visual spec + FEATURE_STATUS**
- New: `docs/features/recharge-batch-flow/ISP_Recharge_Visual_Spec_v1.1_LOCKED.md` (~900 lines). Full reverse-engineering of the ported code + 22 open questions for design/product backlog (down from 26 after 4 pre-port OQs were marked RESOLVED).
- New: `docs/features/recharge-batch-flow/ISP_Recharge_Visual_Spec_v1.0_EXTRACTED.md` (~850 lines). Pre-port snapshot — the starting point of the port, kept on disk as historical reference. Do not edit.
- New: `docs/features/recharge-batch-flow/PR_HANDOFF.md` (this file).
- Rewritten: `docs/features/recharge-batch-flow/FEATURE_STATUS.md`.

---

## 3. Files in this PR

```
feature/recharge/src/main/java/com/wiom/csp/feature/recharge/ui/RechargeCustomerListScreen.kt     (major rewrite)
feature/recharge/src/main/java/com/wiom/csp/feature/recharge/ui/components/RechargeComponents.kt   (major rewrite, 3 composables deleted)
feature/recharge/src/main/java/com/wiom/csp/feature/recharge/viewmodel/RechargeViewModel.kt        (toggleSelectAll + areAllSelected + selectedCount added)
feature/home/src/main/java/com/wiom/csp/feature/home/ui/feed/BatchBlockCard.kt                     (CTA + accordion + BatchRow helper removed)
feature/home/src/main/java/com/wiom/csp/feature/home/viewmodel/HomeViewModel.kt                    (upstream 1-line Log import fix)
app/src/main/assets/recharge_labels_v1.0_hi_en.json                                                 (7 new + 6 rewrites + 8 orphans)
docs/features/recharge-batch-flow/ISP_Recharge_Visual_Spec_v1.0_EXTRACTED.md                        (new — historical pre-port snapshot)
docs/features/recharge-batch-flow/ISP_Recharge_Visual_Spec_v1.1_LOCKED.md                           (new — current source of truth)
docs/features/recharge-batch-flow/PR_HANDOFF.md                                                     (new — this file)
docs/features/recharge-batch-flow/FEATURE_STATUS.md                                                 (rewritten)
```

Total: **10 files** (6 code + 1 label bundle + 3 new docs + 1 rewritten doc).

---

## 4. Test plan

**Build**
- [ ] `./gradlew :app:assembleStagingDebug` passes from a clean clone of the branch with no manual patches.
- [ ] Preflight checks (hardcoded Hindi / empty lambdas / missing label keys / raw hex) all PASS — bundled in the app module's preflight task.

**Recharge flow — happy path (all selected)**
- [ ] Home → tap "4 रिचार्ज बाकी" batch card → lands on Recharge list with 4 customers, all unchecked, bottom CTA disabled showing "कनेक्शन चुनें".
- [ ] Tap Select-All row → all 4 cards get the 1.5dp `brandSecondary` selection border, CTA enables, label becomes "रिचार्ज हो गया (4)".
- [ ] Tap CTA → ConfirmationDialog: 48dp green `CheckCircle`, title "क्या आपने 4 कनेक्शन का रिचार्ज किया?", body "यह कार्रवाई वापस नहीं हो सकती।", pink primary CTA "हाँ, पुष्टि करें", muted cancel "रद्द करें".
- [ ] Tap "हाँ, पुष्टि करें" → brief ProcessingDialog (~300ms) → CommissionSuccessDialog: 48dp green `CheckCircle`, "बढ़िया!", "₹ 100 कमीशन कुछ घंटों में ट्रांसफर हो जाएगा।", pink "अन्य काम देखें" CTA (no pending-row since `pendingCount == 0`).
- [ ] Tap "अन्य काम देखें" → brief ProcessingDialog (~500ms) → **Home**. Verify no full-screen success state renders in between.

**Recharge flow — partial selection (pending remaining)**
- [ ] On fresh list, tap only 1 customer card body → card border turns purple, CTA label becomes "रिचार्ज हो गया (1)".
- [ ] Tap CTA → Confirm → Processing → CommissionSuccess shows the pending-row in `stateWarning` ("3 रिचार्ज अभी बाकी हैं") and the CTA reads "अभी रिचार्ज करें".
- [ ] Tap "अभी रिचार्ज करें" → Processing (~500ms) → **list reloads in place** with the just-processed customer removed (3 customers remaining, none selected).

**Edge cases**
- [ ] Tap cancel link in ConfirmationDialog → dialog dismisses, selections retained.
- [ ] Tap outside the ConfirmationDialog → same dismiss behavior.
- [ ] Tap system back while on any screen → goes to Home (`popUpTo(HOME_GRAPH)`).
- [ ] Phone numbers in the card grid all render as `*****43210` (first 5 digits masked).
- [ ] Select-All checkbox reflects mixed/full state correctly as you toggle individual cards.

**Home feed**
- [ ] Home "4 रिचार्ज बाकी" card has no "देखें →" link; tapping anywhere on the card still opens the recharge list.
- [ ] Home "4 नेटबॉक्स वापसी" card also has no "देखें →"; whole-card tap still works.
- [ ] Home "इलाके में नेटवर्क समस्या" incident card **still has** its "स्थिति देखें →" link (different card type, deliberately untouched).

**Regression smoke**
- [ ] Wallet, NetBox, Home drawer modules still open from the drawer — no compile-time or navigation-level breakage from the `BatchBlockCard` refactor.
- [ ] `HomeViewModel` still compiles and the home feed still loads without errors.

---

## 5. Review focus areas (where to pay attention)

1. **§6.1 design split** — Icon is `statePositive` green (affirmation glyph), primary CTA is `brandPrimary` pink (convention). This is the only surface in the Recharge flow with a mixed-color dialog. If the design team disagrees, they can flip the icon to `brandPrimary` in a 1-line change. See spec §6.1 design note + OQ-25.

2. **Terminal-dialog pattern for `CommissionReleased`** (§6.4 + spec §11.4 R-10). We removed the full-screen success mid-session, so the VM state is observed via `LaunchedEffect` instead of rendered. This is an unusual pattern for the codebase — reviewers should sanity-check that the side effect timing is acceptable (there is a ~500ms ProcessingDialog flash between the Success dialog CTA tap and the final destination).

3. **Home `BatchBlockCard` scope** — we removed the inline accordion + expand-CTA. This affects **all** batch block cards, not just the Recharge one. The Home Visual Spec (`docs/features/home-shell/Home_Visual_Spec_v3_1.md` §4) likely documents the accordion as intended behavior — **that spec is now out of sync and should be amended in a follow-up Home-feature PR**. This PR does not touch the Home spec.

4. **`HomeViewModel.kt` Log import** — 1-line fix, unrelated to the port but required to compile the branch. Call out in review if you'd prefer this as a separate PR; I'm happy to split.

5. **Orphaned label keys** — 8 keys are retained in the bundle even though they are no longer referenced (see §9 OQ-24 in the LOCKED spec for the list + rationale). If you'd rather delete them now, it's a 1-commit follow-up.

6. **DS drift OQs** (§10.6, OQ-18..22) — platform-wide drift between `WiomTokens.kt` and the Figma DS (`T0klEs1aPBk7BOVZonc8JC`). Not Recharge-specific; flagged here because this audit surfaced them. Needs central design-system decision; should not block this PR.

---

## 6. Out-of-scope / known follow-ups

- **Home Visual Spec amendment** — update `docs/features/home-shell/Home_Visual_Spec_v3_1.md` §4 to reflect the removed accordion/CTA. Separate PR.
- **Label bundle cleanup** — delete 8 orphan keys after v1.1 is locked upstream. Separate commit or follow-up PR.
- **`WiomTokens.kt` DS realignment** — OQ-18..22 call out platform-wide drift (card radius, CTA radius, surface color, Noto Sans Devanagari `fontFamily`, shadow tokens, icon-size tokens). Needs a central DS governance decision before a regression pass. Not this PR.
- **`RechargeCustomer` model trim** — 22 fields are unused on the card after the port (OQ-6). Either trim the model or document which fields are reserved for v2 surfaces.
- **Overdue / pending-since resurrection** (OQ-23) — the port removed `PendingSinceLabel`, so the card no longer shows urgency. If design wants urgency back, it likely needs a server-driven signal (OQ-2, OQ-3 still apply).
- **CommissionSuccess copy revision** (OQ-5) — the "बढ़िया!" framing technically pre-announces the commission before `releaseCommission` has run. Either rewrite the copy as state-neutral, or collapse calculate+release into a single backend call and delete the intermediate `CommissionCalculated` state.
- **Phone masking format** (OQ-26) — `maskPhone` returns `*****43210`. Alternatives: `+91 98*** ***10`, `••• ••• 3210`. Design call.
- **Remove `MainActivity.kt` skip-login hack** — stashed locally (`stash@{0}`) during this work. Never belonged in the codebase. Drop the stash entry after the PR lands.
- **Keep or drop `gradle.properties` heap bump** — stashed locally. If other engineers are hitting the same dex-merge OOM, consider upstreaming; otherwise leave it as a personal dev setup.

---

## 7. Spec open questions — 22 active OQs

Full list in `ISP_Recharge_Visual_Spec_v1.1_LOCKED.md` §11.3. Highlights by priority:

**🔴 Rule violations** — 1 active
- OQ-19: Noto Sans Devanagari `fontFamily` is not applied to any `WiomTextStyle`. App-wide. Needs central DS fix.

**🟠 Drift / convention** — 5 active
- OQ-18: `WiomTokens.kt` vs Figma DS drift across colors / radius / bg / semantic palette.
- OQ-21: No shadow tokens in `WiomElevation`.
- OQ-1: "रिचार्ज हो गया" CTA framing reads as past-tense — is this intentional?
- OQ-5: CommissionSuccess announces commission before `releaseCommission` fires.
- OQ-16: "गलत पुष्टि पर जुर्माना लगेगा" warning tone (softened to "यह कार्रवाई वापस नहीं हो सकती" in this PR, but the underlying "is there a real penalty?" question remains).

**🟡 Token gaps** — 2 active
- OQ-8: Remaining raw-dp drift in Recharge code (14dp, 48dp, 3dp strokes).
- OQ-22: Missing `WiomIconSize.*` / `WiomStroke.*` tokens.

**🟢 Small / cleanup** — 14 active
- OQ-2 / OQ-3: Client-side speed threshold + 12h overdue threshold (now moot because components were deleted — auto-resolved but tracking in case urgency returns).
- OQ-4: ErrorScreen retry link tap target.
- OQ-6: RechargeCustomer orphan fields.
- OQ-7: `RechargeConfig` unused.
- OQ-9: Empty state polish.
- OQ-10: No pull-to-refresh.
- OQ-11: Selection wipe on refresh.
- OQ-12: `RechargeStatus` enum never drives visuals.
- OQ-13: Customer identity hierarchy.
- OQ-14: `flowType` parameter purpose.
- OQ-15: Commission amount formatting.
- OQ-17: Two redundant tap targets on card.
- OQ-23: Overdue/pending-since no longer surfaced.
- OQ-24: 8 orphan label keys to delete post-lock.
- OQ-26: Phone masking format alternatives.

**✅ Resolved during this port:** OQ-2, OQ-3 (components deleted), OQ-16 (warning line softened), OQ-20 (FontWeight.Medium violations gone), OQ-25 (Confirmation CTA flipped to brand-pink).

---

## 8. Rollback plan

If this PR needs to be reverted:
1. `git revert <merge-commit>` — the PR is a single feature branch; revert is clean.
2. The 8 orphan label keys will become live again (no harm, they're just unused).
3. The Home batch cards will re-gain their "देखें →" expand CTA and inline accordion.
4. Re-extract the `Log` import fix separately if needed (it's a pre-existing upstream bug).

No schema migrations. No API changes. No shared-state mutations. Low-risk revert.

---

## 9. `gh pr create` command (for when you're ready)

```bash
git push -u origin recharge-phase0-port

gh pr create \
  --base release-01 \
  --head ashishagrawal-iam:recharge-phase0-port \
  --repo wiom-tech/wiom-csp-app-apr09 \
  --title "Recharge Phase 0 port — customer list redesign + dialog simplification" \
  --body-file docs/features/recharge-batch-flow/PR_HANDOFF.md
```

(Or strip the sections above "Proposed PR title" and paste only the Summary + Test plan + Review focus + Out-of-scope into the PR body — your call on how much review context to surface.)
