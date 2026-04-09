# Phase 2: Assurance Strip (4 Chips + 4 Drilldowns)

## Read
1. `docs/phase-2/Assurance_Strip_Visual_Spec_v1.0.md` (16 invariants)
2. `docs/phase-2/Assurance_Strip_Build_Instructions_v1.0.md` (17 test cases)
3. `docs/phase-2/assurance_strip_labels_v1.0_hi_en.json` (76 keys)
4. Re-read `docs/phase-0/CSP_App_Component_Registry_v1_0.md` §2 (shared components — drilldown, card, CTA patterns)

## Build
A. 4 chips in 2×2 grid:
   - कनेक्शन: number + "(51 total)" secondary
   - कमाई: ₹ amount (earned only — NO projected/bonus amounts)
   - क्वालिटी: StateIcon (✓/⚠/✗/↑) — NO text on chip
   - काम की स्थिति: StateIcon (✓/⚠/✗) — worst-case zone state
B. 4 drilldowns using DrilldownSheet from Phase 1:
   - Connections: grouped list. ONE group expanded (Active). ▸/▾. Lazy load 20. Cross-link chevrons only if deterministic.
   - Earnings: 3 bucket blocks. ONE expanded (Earned). NO bonus amounts. Till Date = Layer 3.
   - Quality: 4 domain blocks. Fixed order II→SS→SR→CE. ONE worst expanded. P15 window. INSUFFICIENT_DATA muted.
   - काम की स्थिति: zone block with UtilizationBar. "How cap works" Layer 3.

## CRITICAL
- Chips data-driven (Rendering Rule 4). No hardcoded chip count/order/type switches.
- ONE expanded block per drilldown. Layer 1 = answer. Layer 2 = explanation.
- All 76 labels from JSON.

## Final step
```bash
./gradlew assembleDebug
```
Install APK. Home shows 2×2 chip grid with mock data. Tap each chip → drilldown opens with blocks, ▸/▾, progressive disclosure.

## Acceptance (17 test cases in build instructions, plus)
- [ ] 2×2 grid, all 4 visible without scroll
- [ ] Quality/काम की स्थिति = shaped icons, not text
- [ ] ONE block expanded per drilldown, rest ▸
- [ ] P15 window renders when active
- [ ] Connections 200+ rows < 1s
- [ ] Earnings: zero bonus amounts
- [ ] Quality domains never reorder
- [ ] Debug APK installs and runs on device
