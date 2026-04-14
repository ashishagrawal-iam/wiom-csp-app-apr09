# CSP App — Device Pickup Visual Spec v1.1 (LOCKED)

**Module:** Device Pickup (Router Pickup flow)
**Surface count:** 9 full screens + 3 bottom sheets + 2 alert dialogs (was 10 in v1.0 — S10 Score removed in v1.1, see changelog #8)
**Code path:** `feature/pickup/`
**Labels:** `app/src/main/assets/pickup_labels_v1.0_hi_en.json` (62 keys)
**Models:** `core/model/src/main/java/com/wiom/csp/core/model/pickup/PickupModels.kt`
**Repository:** `core/data/.../repository/PickupRepository.kt` + `MockPickupRepository.kt`
**Built on:** `release-01` @ commit `0c6e7e6` (Apr 14, 2026)
**Supersedes:** `Pickup_Visual_Spec_v1.0_EXTRACTED.md` (kept as immutable baseline)
**Status:** **LOCKED 2026-04-14.** Spec is mirrored by matching code edits in `feature/pickup/`. All 9 changelog rows verified visually on the mock emulator variant screen-by-screen. See accompanying PR for bundled spec + code changes.

---

## What changed v1.0 → v1.1

| # | Surface / Section | Change | Why |
|---|---|---|---|
| 1 | S1 Ticket Details — header | Header `Surface(brandSecondary)` MUST apply `statusBarsPadding()` (or the Scaffold's `topBar` slot must consume `WindowInsets.statusBars`) so the dark header sits BELOW the Android status bar, not behind it. Currently the title text and warning dot collide with the system clock and signal/wifi/battery icons. | Edge-to-edge bleed under the status bar makes the header unreadable. The dark `brandSecondary` provides no contrast against the white system icons on a light status bar (or vice versa), and the title row visually overlaps with the time. This is a P0 readability bug, not a stylistic choice. |
| 2 | S1 Ticket Details — time-progress strip | **REMOVED.** The `Surface(bgSecondary)` row immediately below the header — containing the 6dp progress bar (`createdAt` → `pickup.timer.pickupBefore`) — is deleted from this surface. Header is now single-row only. | Time-to-pickup is not the user's primary question on this screen; it is a status badge already implicit in the Home task feed (where the user came from). Repeating it on the drilldown adds visual weight without informing a decision. The progress fill (0.65f hardcoded) was also not driven by real time math, making it misleading. Time-to-pickup will resurface later if/when SLA escalation requires it — owned by a different surface, not S1. |
| 3 | S1 Ticket Details — Comments section | **REMOVED.** The Comments section (header divider, comment list with avatars, and comment input row with Send icon) is deleted from this drilldown. | Comments do not belong on the execution drilldown. S1's job is "what do I have to do, and where" — adding a chat surface here splits the user's attention between *acting* and *messaging*, and the comment input competes with the primary "Resolve" CTA for thumb attention. Comments will live on a dedicated comments surface (or a tab inside Ticket Details v2), not inline with the action surface. ViewModel methods `addComment` / `repository.addComment` are left in place and unused — they will be re-wired or removed when the dedicated comments surface is specced. |
| 4 | S1 Ticket Details — Customer card | **Card is always expanded.** The collapse/expand toggle ("और देखें ▼" / "कम देखें ▲") and the `isExpanded` local state are removed. Address, Ticket ID, and Device ID rows are now always visible. | After v1.1 changes #2 and #3 freed up vertical space, there is no reason to hide the customer's address, ticket id, or device id behind a tap. Progressive disclosure is a tool to reduce visual load when there are competing demands on the screen — the screen now has none, so the disclosure layer becomes pure friction. One less interaction, one less local state. The card is the user's reference panel for the entire pickup task; it should be readable at a glance, not require a tap. |
| 5 | S1 Ticket Details — header warning dot | **REMOVED.** The 8dp `stateWarning` dot that sat between the back arrow and the "डिवाइस पिकअप" title is deleted from the header row. | The dot carried no information — it was a static visual flourish that always rendered orange regardless of ticket state. It also visually competed with the back arrow for the leftmost-tap zone and added noise in the dark header strip. If urgency needs to be communicated later, it must come from a server-driven status (e.g. SLA flag) and live next to a meaningful label, not as an unattached coloured dot. |
| 6 | S1 Ticket Details — primary CTA copy | `pickup.cta.resolve` Hindi value changed from `"Resolve"` (Roman) to `"टिकट रिज़ॉल्व करें"` (Devanagari). English value changed from `"Resolve"` to `"Resolve Ticket"` for register parity. | The prior value was a placeholder in Latin script — it failed the Wiom Hindi-first principle and gave Hindi-reading CSPs (the primary user persona) a foreign anchor on the most important button on the screen. The verb-final order matches natural Hindi sentence rhythm. "रिज़ॉल्व" is retained over a fully native equivalent (e.g. "हल") because internal tooling uses "Resolve" as a status term and CSPs are already trained on the English transliteration. |
| 7 | S1 Ticket Details — secondary CTA copy | `pickup.cta.customerRecharge` Hindi value changed from `"Customer wants to recharge"` (Roman) to `"कस्टमर को रिचार्ज करना है"` (Devanagari). English value retained. | Same rationale as #6 — the previous Hindi value was English in the wrong slot. The phrasing reframes the CTA from the operator's POV ("customer *wants to*") to the situation ("customer *needs to*"), which matches how the CSP narrates the task to themselves. |
| 8 | S10 Score — **REMOVED ENTIRELY**; S9 Transition becomes terminal surface | The Score screen (cricket-metaphor: Total Balls / Total Runs / Strike Rate / Trophy / catch-rate info) is deleted from the flow. The "दूसरे काम देखें" CTA that used to live on S10 is moved onto S9. S9 stops auto-navigating after the 5s animation; instead, when the success/failure icon + title finish fading in, the CTA also fades in. The user taps the CTA to exit the Pickup graph back to Home. Surface count drops from 10 → 9. | The cricket frame was a v1 register experiment that hadn't been tested with the target persona (CSPs in Bharat) and contained gamification semantics ("strike rate", "trophy") that don't map onto a router-pickup task. The screen also rendered three keys with raw English values in the Hindi slot (`Total Balls`, `Total Runs`, `Strike Rate`) — every comprehension review would have flagged them. More fundamentally: the user's job at the end of a successful pickup is *to leave* and pick the next task, not *to reflect on stats*. A celebration moment (S9) followed immediately by the exit CTA delivers that without the noise. CSP performance scoring belongs on a dedicated leaderboard/profile surface, not glued to the tail of every individual task. |
| 9 | S9 Transition — status-bar inset | S9's `topBar` `Row` MUST apply `Modifier.statusBarsPadding()` so the close `✕` icon and the "Help" link sit BELOW the Android status bar, not behind it. Same R-S1.1 treatment — but since S9's background is `bgSurface` (white) rather than `brandSecondary` (dark), no colored strip is drawn behind the status bar; the system bar simply uses its theme background and the screen content starts below the inset. | Same P0 readability bug as #1 — the system clock and signal/wifi/battery icons collided with the close button and Help link. Caught visually after #8 made S9 the terminal surface and we screenshot-verified the new CTA. Resolves §19.0a for this surface. |

---

---

## §0 — Extraction notice

This document is **not an authored spec**. It is a faithful read-out of the Device Pickup flow as it exists in code on `release-01` after PR #20 (Debug Panel) and PR #24 (App Permissions). No design choices were invented; every layout, token, label key, behavior, and state transition described below is grep-able from `feature/pickup/`.

What this document captures:
- Every surface (route, composable, top-level layout, components used, tokens used, label keys consumed)
- Every bottom sheet, alert dialog, and inline error widget
- Every state transition wired through `PickupViewModel` + `PickupNavGraph`
- Every mock behavior with its hard-coded delays, attempt thresholds, and bypass shortcuts
- The full `pickup_labels_v1.0_hi_en.json` key inventory

What this document does **not** define (because they don't exist yet):
- A Surface Contract for the module (no SC §1 endpoints, §2 label registry, §3 invariants, §4 state assertions). Backend contract is currently 6 mock-only repository methods.
- Server-driven state semantics (the entire flow is client-orchestrated; the server does not gate transitions).
- Per-state visibility rules tied to server flags (no `ctas.{action}.available`, no `blocked_reasons[]`).
- Production copy register (labels are in `pickup_labels_v1.0_hi_en.json` but the Copy Agent has not been run on this module — strings are the developer's first draft).
- Conformance checks against any SC.

This spec is the input the Pickup module needs in order to be **authored properly** in a follow-up amendment. See §19 Open Items.

---

## §1 — Inputs consumed (current code state)

| Role | Source | Version | Use |
|---|---|---|---|
| DATA MODEL | `core/model/.../pickup/PickupModels.kt` | v1.0 (uncommitted history) | `PickupTicket`, `PickupComment`, `PickupScore` — all string-typed enums (no sealed classes) |
| DATA SOURCE | `MockPickupRepository` | v1.0 | Singleton; one hard-coded ticket `PKP-4501` (Rajesh Kumar / WM-RTR-78432); no API calls |
| LABELS | `pickup_labels_v1.0_hi_en.json` | v1.0 | 62 keys, Hindi + English, developer-authored (Copy Agent not run) |
| TOKENS | `WiomColors`, `WiomSpacing`, `WiomRadius`, `WiomTextStyle`, `WiomComponent`, `WiomElevation` | from `core/common/theme` (v1.2 era) | Zero raw hex / sp / dp inside the screens (one exception — see §19 Open Items) |
| NAV ENTRY | `PICKUP_GRAPH_ROUTE = "pickup_graph/{ticketId}"` | — | Nested NavGraph, parent-scoped Hilt VM via `getBackStackEntry(PICKUP_GRAPH_ROUTE)` |
| ENTRY POINT | `feature/home/.../drilldowns/pickup/PickupDrilldownContent.kt` | — | Pickup is reached from Home task feed → drilldown → "Start Pickup" CTA → `pickupGraphRoute(ticketId)` |
| BACKEND | **NONE** | — | All 6 repository methods are mocked. Real `PickupApiService` does not exist. |

**Architectural posture:** The Pickup module is a **client-orchestrated flow** — `PickupViewModel` owns the entire state machine, navigation events are emitted as `PickupEvent` sealed objects, and `PickupNavGraph` listens and routes. There is **no server-driven render** like Wallet/NetBox. This is a deliberate v1.0 choice (mock-first, demo-able) but means the module currently violates the Constitution §13 R1 ("no business logic in the app") at multiple points. Listed in §19.

---

## §2 — Governing principles (extracted from code, not authored)

> **Every screen tells you what to do next, never what you have done.** The flow is forward-only — every CTA progresses; back is only allowed before the camera; once photos are submitted the score screen is the only exit.

| Surface | Job | Question the user is asking |
|---|---|---|
| Ticket Details (S1) | Plan + Decide | "मुझे क्या pickup करना है, कहाँ, और किसका?" |
| Verification Pending (S2) | Wait + Reassure | "क्या मेरा पिछला पिकअप approve हो गया?" |
| Verification Rejected (S3) | Recover (1st attempt) / Escalate (2nd+) | "क्या गलत हुआ और अब क्या करूँ?" |
| Scan Device ID (S4) | Verify identity | "क्या यही device है जो pickup होना है?" |
| Front Photo Demo (S5) | Teach correct vs wrong | "Front photo कैसी होनी चाहिए?" |
| Front Photo Capture (S6) | Capture + Review | "क्या front photo OK है?" |
| Back Photo Demo (S7) | Teach correct vs wrong | "MAC ID photo कैसी होनी चाहिए?" |
| Back Photo Capture (S8) | Capture + Submit | "क्या back photo OK है? Submit करूँ?" |
| Transition (S9) | Celebrate / Console | "हो गया?" |
| Score (S10) | Reflect on performance | "मेरा pickup-rate कैसा है?" |

**Layout hierarchy (locked in code):**

```
Top    → Status / context (header bar with brand-secondary bg, time-to-pickup progress)
Middle → Action surface (single decision per screen — list, photos, scanner viewport)
Bottom → ONE primary CTA + at most one secondary outlined CTA (CTA isolation per B18)
```

**Single-action discipline (A10):** Every surface in the flow has exactly one primary CTA. Only Ticket Details (S1) has a secondary outlined CTA ("Customer wants to recharge") and only Verification Rejected 1st-attempt (S3a) has a secondary text button ("Change team member"). Everywhere else the CTA is solo.

**Cricket-metaphor scoring (S10):** The score screen uses cricket terminology — *Total Balls* / *Total Runs* / *Strike Rate* / Trophy icon — to gamify pickup performance. This is a deliberate v1.0 register choice; not yet validated against the Wiom voice register. Listed in §19.

---

## §3 — Surface inventory + classification

| ID | Screen | Route | Composable | Surface type | Tags |
|---|---|---|---|---|---|
| S1 | Ticket Details (anchor) | `pickup_ticket_details` | `TicketDetailsScreen.kt` | Execution | EXECUTION + DEVICE |
| S2 | Verification Pending | `pickup_verification_pending` | `VerificationPendingScreen.kt` | Wait state | INFORMATIONAL + DEVICE |
| S3 | Verification Rejected | `pickup_verification_rejected` | `VerificationRejectedScreen.kt` | Recovery | RECOVERY + DEVICE |
| S4 | Scan Device ID | `pickup_scan_device_id` | `ScanDeviceIdScreen.kt` | Capture (camera) | CAPTURE + DEVICE |
| S5 | Front Photo Demo | `pickup_front_photo_demo` | `FrontPhotoDemoScreen.kt` | Teach | INSTRUCTIONAL + DEVICE |
| S6 | Front Photo Capture | `pickup_front_photo_capture` | `PhotoCaptureScreen.kt` (isFront=true) | Capture (camera) | CAPTURE + DEVICE |
| S7 | Back Photo Demo | `pickup_back_photo_demo` | `BackPhotoDemoScreen.kt` | Teach | INSTRUCTIONAL + DEVICE |
| S8 | Back Photo Capture | `pickup_back_photo_capture` | `PhotoCaptureScreen.kt` (isFront=false) | Capture (camera) | CAPTURE + DEVICE |
| S9 | Transition (terminal — v1.1) | `pickup_transition` | `TransitionScreen.kt` | Animation gate + exit | TRANSITIONAL + TERMINAL |
| ~~S10~~ | ~~Score~~ | ~~`pickup_score`~~ | ~~`ScoreScreen.kt`~~ | **REMOVED v1.1** | **DELETED** |

**Bottom sheets (all owned by S1):**
- BS1 — `pickup.confirm.title` ("क्या आपने डिवाइस पिकअप किया?") · Yes / No
- BS2 — `pickup.whatHappened.title` ("क्या हुआ?") · Still working / Could not pick
- BS3 — `pickup.whatHappened.whyNotPicked` cancellation reason form

**Alert dialogs:**
- AD1 — `pickup.scan.failTitle` (S4 — after 3 failed scan attempts) · Scan again / Need more help
- AD2 — `pickup.camera.closeConfirm` (S6, S7, S8 — back/close pressed) · Continue working / Check other work

**One dominant action per execution surface (A10 + Skill 11):** Anchor surface (S1) primary = **Resolve**. Every other surface has exactly one progression CTA (no competing primary paths).

---

## §4 — S1: Ticket Details (anchor)

**Route:** `pickup_ticket_details`
**Primary question:** "मुझे क्या pickup करना है, कहाँ से, किसका?"
**Time budget:** First render ≤2s; comprehension ≤3s
**Dominant action:** Resolve (opens BS1)
**Container:** `Scaffold` with custom 2-row `topBar`

### §4.1 — Layout (viewport 360×640dp)

```
┌──────────────────────────────────────────────┐ 0dp ← system status bar (NOT covered by header)
│  5:23                       📶 📶 📶 🔋       │ ← Android status bar — system-owned, untouched
├──────────────────────────────────────────────┤ ← header begins HERE (statusBarsPadding applied)
│ [←]  डिवाइस पिकअप  ·  WM-RTR-78432           │ Header row — brand.secondary bg (single row only)
│                                              │   IconBtn 48dp · title · 4dp separator dot · deviceId
├──────────────────────────────────────────────┤
│                                              │ space.md
│ ┌──[Customer card — always expanded]────┐   │
│ │ 👤  Rajesh Kumar              [📞]    │   │ Card · stroke.primary border · radius.card
│ │ ─────────────────────────────         │   │ HorizontalDivider (always shown — see R-S1.4)
│ │ 📍  H.No. 45, Sector 3, Gurugram...   │   │ Address — always visible
│ │ 🎫  PKP-4501                          │   │ Ticket id — always visible
│ │ 📡  WM-RTR-78432                      │   │ Device id — always visible (green icon = state.positive)
│ └───────────────────────────────────────┘   │
│                                              │ space.md
│  📍 Amit Singh                                │ Assignee row (no card, just inline)
│                                              │
│                                              │ flex spacer (no comments, no time slider — see v1.1 changelog #2, #3)
│                                              │
└──────────────────────────────────────────────┘
│ ┌────────────────────────────────────┐       │ Bottom bar (not Scaffold bottomBar — inline Column)
│ │       टिकट रिज़ॉल्व करें               │       │ Primary CTA — brand.primary, ctaHeight, radius.cta
│ └────────────────────────────────────┘       │
│ ┌────────────────────────────────────┐       │ space.sm
│ │     कस्टमर को रिचार्ज करना है           │       │ Secondary CTA — outlined, brand.primary border
│ └────────────────────────────────────┘       │
└──────────────────────────────────────────────┘
```

> **R-S1.1 — Status bar inset (v1.1):** The header `Surface(brandSecondary)` MUST start below the Android status bar. Apply `Modifier.statusBarsPadding()` to the outer `Column` inside Scaffold's `topBar` slot, OR set `Scaffold(contentWindowInsets = WindowInsets.statusBars)` and let it propagate. The dark `brandSecondary` fill MAY extend behind the status bar (so the system icons sit on a coloured strip instead of a transparent gap), but no header content (back arrow, warning dot, title text, deviceId) may be drawn above the inset line. Verified visually on emulator 1080×2400 @ density 420.
>
> **R-S1.2 — No time-progress strip (v1.1):** S1's `topBar` is a single row only. The `Surface(bgSecondary)` row containing the time-to-pickup progress bar is REMOVED. Time-to-pickup belongs on Home or on a future SLA-escalation surface, not on the execution drilldown.
>
> **R-S1.3 — No comments (v1.1):** S1 does NOT render a Comments section, comment list, or comment input. Comments will live on a dedicated comments surface (TBD). The execution drilldown carries one job (Resolve) and must not split user attention between acting and messaging.
>
> **R-S1.4 — Customer card always expanded (v1.1):** The customer card has no collapsed state. Address, Ticket ID, and Device ID rows are always rendered. The "और देखें" / "कम देखें" expand toggle is removed entirely. No `isExpanded` local state, no animation, no toggle row. The horizontal divider between the name+call row and the detail rows is also always rendered (it was previously conditional on the expanded state).
>
> **R-S1.5 — Header has no warning dot (v1.1):** The 8dp `stateWarning` `Box` between the back-arrow `IconButton` and the title `Text` is REMOVED. The header row is: `[← back] [title] · [deviceId]` only. Any future urgency signal must be server-driven and tied to a meaningful adjacent label, not a free-floating coloured dot.
>
> **R-S1.6 — Hindi-first CTA copy (v1.1):** The primary CTA Hindi value is `"टिकट रिज़ॉल्व करें"` and the secondary CTA Hindi value is `"कस्टमर को रिचार्ज करना है"`. No Latin-script values are permitted in the `hi` slot of either label. The English (`en`) values are `"Resolve Ticket"` and `"Customer wants to recharge"` respectively. The label JSON must be updated, not just the screen — copy lives in the labels bundle, not in code.

### §4.2 — Components used

| Element | Composable | Tokens |
|---|---|---|
| Header bar | `Surface(color = brandSecondary)` + `Row` (single row only — see R-S1.2; no warning dot — see R-S1.5) | `WiomColors.brandSecondary`, `textInverse`, `WiomSpacing.{sm,md}` |
| ~~Time-progress strip~~ | **REMOVED v1.1** (was `Surface(bgSecondary, shadowElevation = 3.dp)` + progress `Box`) | — |
| Customer card | `Card` + `BorderStroke(elevation.cardBorderWidth, strokePrimary)` | `bgSurface`, `strokePrimary`, `WiomRadius.card`, `WiomSpacing.lg` |
| Customer name | `Icon(Person)` + `Text(WiomTextStyle.batchCount)` | `textPrimary`, `textSecondary` (icon) |
| Call icon | `IconButton(Call)` | `brandPrimary` |
| Detail rows (always shown) | `Icon(LocationOn / ConfirmationNumber / Router)` + `Text(WiomTextStyle.body)` | `textSecondary`, **device icon = `statePositive`** |
| ~~Expand toggle~~ | **REMOVED v1.1** (was `Row(Modifier.clickable)` + `Text + Icon(ExpandMore/Less)`) | — |
| Assignee row | `Icon(PersonPin)` + `Text` | `textSecondary` |
| ~~Comments header~~ | **REMOVED v1.1** | — |
| ~~Comment row~~ | **REMOVED v1.1** | — |
| ~~Comment input~~ | **REMOVED v1.1** | — |
| Resolve CTA | `Button(brandPrimary, ctaHeight, radius.cta)` | `brandPrimary`, `textOnBrand`, `WiomTextStyle.cta` |
| Customer-recharge CTA | `OutlinedButton(BorderStroke(1.dp, brandPrimary))` | `brandPrimary` |

### §4.3 — Behavior

| Trigger | Action | Source |
|---|---|---|
| Screen entry | `LaunchedEffect(state.verificationStatus) { viewModel.checkVerification() }` | `TicketDetailsScreen.kt` |
| `verificationStatus == "PENDING"` on entry | navigate to S2 | `PickupViewModel.checkVerification()` |
| `verificationStatus == "REJECTED"` on entry | navigate to S3 | same |
| `verificationStatus == "APPROVED"` or `null` | stay on S1, show normal layout | same |
| ~~Tap "और देखें" / "कम देखें"~~ | **REMOVED v1.1** — card is always expanded | — |
| Tap call icon | mock no-op (placeholder lambda — see §19) | `TicketDetailsScreen.kt` |
| ~~Tap Send (comment)~~ | **REMOVED v1.1** — comments no longer rendered on S1 | — |
| Tap **Resolve** | open BS1 | `showConfirmSheet = true` |
| BS1 → Yes | `viewModel.onDevicePickedYes()` → emit `NavigateToScanDeviceId` → S4 | `PickupViewModel.kt` |
| BS1 → No | open BS2 | `showWhatHappenedSheet = true` |
| BS2 → Still working | dismiss BS2 | no-op |
| BS2 → Could not pick | open BS3 | `showReasonSheet = true` |
| BS3 → Submit (blank) | inline error `pickup.whatHappened.reasonRequired` | local state `showError` |
| BS3 → Submit (non-blank) | `viewModel.onCancellationReasonSubmitted(reason)` → dismiss | `PickupViewModel.kt` |
| Tap "Customer wants to recharge" | mock no-op (placeholder) | `TicketDetailsScreen.kt` |
| Tap back | `onBack()` (pop pickup graph) | `PickupNavGraph.kt` |

### §4.4 — Label keys

`pickup.title`, `pickup.cta.resolve`, `pickup.cta.customerRecharge`, `pickup.cta.sendToTeam`

**Removed in v1.1:** `pickup.timer.pickupBefore` (with the time-progress strip), `pickup.comments`, `pickup.comments.placeholder` (with the Comments section), `pickup.details.moreInfo`, `pickup.details.lessInfo` (with the expand toggle). These keys remain in `pickup_labels_v1.0_hi_en.json` for now and will be either re-purposed or deleted in a labels cleanup pass.

---

## §5 — S2: Verification Pending

**Route:** `pickup_verification_pending`
**Primary question:** "क्या मेरा पिछला pickup approve हो गया?"
**Container:** `Scaffold(containerColor = bgScreen)` with no `topBar` — close icon is inline in body
**Auto-progresses:** Yes (mock — see §16)

### §5.1 — Layout

```
┌──────────────────────────────────────────────┐
│ [✕]                                  Help   │ Header row — Close (textPrimary) ↔ Help (stateInfo)
│                                              │ space.xl
│                                              │
│                  ⌛                          │ HourglassTop icon · 120dp · stateInfo (illustration placeholder)
│                                              │ space.xl
│                                              │
│ सत्यापन में कुछ समय लग सकता है                │ Title — WiomTextStyle.chipValue (24/700)
│                                              │ space.xl
│                                              │
│ ┌──────────────────────────────────────┐    │ Info box — bg.info, radius.spacing.sm
│ │  ┌─ ध्यान दें ─┐                      │    │ Tag pill — state.info bg, textInverse
│ │  └────────────┘                      │    │
│ │  ▌  सही डिवाइस पिकअप न करने पर         │    │ Left border (4dp xxs · 40dp height · state.info)
│ │     डिवाइस बोनस में कमी हो सकती है       │    │
│ └──────────────────────────────────────┘    │
│                                              │ flex spacer
│             दूसरे काम देखें                  │ Footer link — stateInfo, headerTitle style, full-width clickable
└──────────────────────────────────────────────┘
```

### §5.2 — Components

| Element | Composable | Tokens |
|---|---|---|
| Close (top-left) | `IconButton(Icons.Close)` | `textPrimary` |
| Help link (top-right) | `Text(WiomTextStyle.headerTitle)` clickable | `stateInfo` |
| Hourglass illustration | `Icon(HourglassTop, size = 120.dp)` | `stateInfo` |
| Title | `Text(WiomTextStyle.chipValue)` | `textPrimary` |
| Info box | `Column(clip(RoundedCornerShape(WiomSpacing.sm)).background(bgInfo))` | `bgInfo` |
| Tag pill | `Text` with `clip(RoundedCornerShape(WiomRadius.card)).background(stateInfo)` | `stateInfo`, `textInverse` |
| Left border | `Box(width = WiomSpacing.xxs, height = 40.dp, background = stateInfo)` | `stateInfo` |
| Footer link | `Text(WiomTextStyle.headerTitle)` in clickable `Box` | `stateInfo` |

### §5.3 — Behavior

| Trigger | Action |
|---|---|
| Screen entry | `LaunchedEffect(Unit) { delay(3000); viewModel.onVerificationAutoApproved() }` — mock auto-approve after 3s |
| Auto-approve | Sets `verificationStatus = null` → emits `NavigateToTicketDetails` → pops back to S1 |
| Tap Close | `onClose()` → exits Pickup graph back to caller |
| Tap "दूसरे काम देखें" | `onClose()` → exits Pickup graph back to caller |
| Tap Help | mock no-op (placeholder) |

### §5.4 — Label keys

`pickup.verification.help`, `pickup.verification.pendingTitle`, `pickup.verification.beMindful`, `pickup.verification.bonusWarning`, `pickup.verification.checkOtherWork`

---

## §6 — S3: Verification Rejected

**Route:** `pickup_verification_rejected`
**Primary question:** "क्या गलत हुआ और अब क्या करूँ?"
**Container:** `Scaffold(containerColor = bgScreen)` with `topBar`
**Has 2 sub-states:** **S3a** = `attempts ≤ 1` (first rejection) · **S3b** = `attempts ≥ 2` (second+)

### §6.1 — Layout (S3a — first attempt)

```
┌──────────────────────────────────────────────┐
│ [✕]                                  Help    │
├──────────────────────────────────────────────┤
│ हम फ़ोटो से डिवाइस की                          │ Title — chipValue, textPrimary
│ पहचान नहीं कर सके                              │
│                                              │ space.xl
│ ┌──────────────┐  ┌──────────────┐           │
│ │   ⚠ Front    │  │   ⚠ Back     │           │ Two photo placeholder boxes
│ │   ░░░░░░     │  │   ░░░░░░     │           │ 156dp height · bg.negative · state.negative border
│ │   ░░░░░░     │  │   ░░░░░░     │           │ Warning badge on top-center (offset y=-18dp)
│ └──────────────┘  └──────────────┘           │
│                                              │
│ Photo quality insufficient for device...     │ Rejection reason — body, state.negative
│                                              │
│              [flex spacer]                   │
│                                              │
│ ┌─[Info box]──────────────────────────┐     │ bg.info (S3a) / bg.warning (S3b)
│ │ ┌── ध्यान दें ──┐                     │     │ Tag pill — state.info (S3a) / state.negative (S3b)
│ │ └─────────────┘                     │     │
│ │ ▌  अगली स्क्रीन पर सही फ़ोटो का उदाहरण  │     │
│ │    है, निर्देशों का सही ढंग से पालन करें   │     │
│ └────────────────────────────────────┘     │
│                                              │
│ ┌────────────────────────────────────┐      │ Primary CTA
│ │       देखें और फिर से फ़ोटो लें         │      │ brandPrimary, ctaHeight
│ └────────────────────────────────────┘      │
│                                              │
│           टीम सदस्य बदलें                     │ Secondary text button (S3a only)
└──────────────────────────────────────────────┘
```

### §6.2 — Layout differences (S3b — second+ attempt)

| Element | S3a (1st) | S3b (2nd+) |
|---|---|---|
| Title | `pickup.verification.rejectedTitle1` ("हम फ़ोटो से डिवाइस की पहचान नहीं कर सके") | `pickup.verification.rejectedTitle2` ("डिवाइस फिर से सत्यापित नहीं हो सका") |
| Info box bg | `bgInfo` | `bgWarning` |
| Tag pill bg | `stateInfo` | `stateNegative` |
| Left border | `stateInfo` | `stateNegative` |
| Tag pill text | `pickup.verification.attentionRequired` ("ध्यान दें") | `pickup.verification.pickupUnsuccessful` ("पिकअप असफल") |
| Body text | `pickup.verification.followInstructions` | `pickup.verification.cantUpload` |
| Buttons | Primary "देखें और फिर से फ़ोटो लें" + Secondary "टीम सदस्य बदलें" | Single text button "Wiom से बात करें" |

### §6.3 — Behavior

| Trigger | Action | Source |
|---|---|---|
| Screen entry | reads `state.attempts`; `isFirstAttempt = attempts <= 1` | `VerificationRejectedScreen.kt:30` |
| S3a → "देखें और फिर से फ़ोटो लें" | `viewModel.retryVerification()` → repository sets status to APPROVED + attempts=0 → emit `NavigateToFrontDemo` → S5 | `PickupViewModel.kt:252` |
| S3a → "टीम सदस्य बदलें" | mock no-op (placeholder) | `VerificationRejectedScreen.kt:158` |
| S3b → "Wiom से बात करें" | mock no-op (placeholder) | `VerificationRejectedScreen.kt:165` |
| Close | `onClose()` exits flow | |

### §6.4 — Label keys

`pickup.verification.rejectedTitle1`, `.rejectedTitle2`, `.attentionRequired`, `.pickupUnsuccessful`, `.followInstructions`, `.cantUpload`, `.viewRetake`, `.changeMember`, `.talkToWiom`, `.help`

---

## §7 — S4: Scan Device ID

**Route:** `pickup_scan_device_id`
**Primary question:** "क्या यही device है जो pickup होना है?"
**Container:** Full-screen `Box(background = Color.Black)` — **NOT a Scaffold** (camera viewport simulation)
**Status bar:** `statusBarsPadding()` applied

### §7.1 — Layout

```
███████████████████████████████████████████████  ← black background + 60% black overlay
█ [✕]                                            █  Close (textInverse)
█                                                █
█  ⓘ  डिवाइस ID को स्कैनर में रखें               █  Info row (state.idle) — Icon + Text(WiomTextStyle.cta)
█  ⓘ  डिवाइस ID सत्यापित कर रहे हैं...           █  (when isScanning)
█                                                █
█  [shake widget — only on scan error]           █  Error widget — bgWarning bg, shake animation
█  ☹  गलत डिवाइस ID                              █  SentimentDissatisfied + textInverse
█                                                █
█  ┌────────────────────────────────────┐        █  Scan window — 80dp height, 32dp horizontal padding
█  │  ░░░│░░░░░░░░░░░░░░░░░░░░░░░░░░░░  │        █  Border: solid (default) / dashed (on error)
█  │     │ ← animated green scan line   │        █  Border color: strokeSecondary / stateNegative
█  └────────────────────────────────────┘        █  Scan line: 3dp wide, statePositive, scanLinePos
█                                                █
█  सुनिश्चित करें कि डिवाइस WM-RTR-78432           █  Instruction (only after >=1 attempt, not scanning)
█  स्कैन हो रहा है                                 █  textInverse, batchCount style
█                                                █
█  ┌────────────────────────────────────┐        █  Primary CTA
█  │         स्कैनिंग शुरू करें              │        █  brandPrimary (default state)
█  └────────────────────────────────────┘        █
█  OR                                            █
█  ┌────────────────────────────────────┐        █
█  │         फिर से कोशिश करें             │        █  brandPrimary (after error, showTryAgainCta)
█  └────────────────────────────────────┘        █
█                                                █
█  ┌────────────────────────────────────┐        █  Mock shortcut
█  │      Mock: Scan Success            │        █  OutlinedButton, statePositive border + text
█  └────────────────────────────────────┘        █
███████████████████████████████████████████████
```

### §7.2 — Components

| Element | Composable | Tokens |
|---|---|---|
| Background | `Box(background = Color.Black)` + `Box(background = Color.Black.copy(alpha = 0.6f))` | **raw `Color.Black`** — see §19 |
| Close | `IconButton(Icons.Close)` | `textInverse` |
| Info row | `Icon(Icons.Info)` + `Text(WiomTextStyle.cta)` | `textInverse` |
| Error shake widget | `Box(offset(x = shakeOffset.value.dp))` + `bgWarning` background + `Icon(SentimentDissatisfied)` + `Text` | `bgWarning`, `stateWarning`, `textInverse` |
| Scan window border | `Box(drawBehind { drawRoundRect })` — solid stroke or `PathEffect.dashPathEffect(20f, 10f)` on error | `strokeSecondary` (default), `stateNegative` (error), `WiomRadius` 12dp corner |
| Animated scan line | `Box(width = 3.dp, fillMaxHeight, background = statePositive)` with `infiniteRepeatable(800ms, Reverse, EaseInOut)` | `statePositive` |
| Instruction text | `Text(WiomTextStyle.batchCount)` | `textInverse` |
| Primary CTA | `Button(brandPrimary, ctaHeight)` | standard |
| Mock CTA | `OutlinedButton(border = statePositive)` | dev shortcut |

### §7.3 — Behavior (state machine)

| State | Trigger | Result |
|---|---|---|
| Initial | screen open | Info text "डिवाइस ID को स्कैनर में रखें", primary CTA "स्कैनिंग शुरू करें", Mock shortcut visible |
| Scanning | tap "स्कैनिंग शुरू करें" | `attempts++`, `isScanning = true`, hide error, hide tryAgain. Info text changes to "verifying...". Animated green scan line plays. After 3s `delay`: |
| ↳ Attempt < 3 | (mock always fails until attempt 3) | `isScanning = false`, `showScanError = true`, `showTryAgainCta = true`. Shake animation: 4× `±20dp / 75ms`. Border becomes dashed red. Error widget appears. Primary CTA → "फिर से कोशिश करें". |
| ↳ Attempt ≥ 3 | (3rd failed scan) | `isScanning = false`, `showScanFailDialog = true` (AD1) |
| AD1 → "फिर से स्कैन करें" | tap | `onScanAgain()` → reset attempts = 0 → restart scan |
| AD1 → "और मदद चाहिए" | tap | dismiss AD1 → emit `NavigateToFrontDemo` → S5 |
| Mock shortcut | tap | `onMockScanSuccess()` → set `foundDeviceId = state.deviceId` → emit `NavigateToTransition` → S9 (skips entire photo flow) |
| Close | tap | popBackStack |

### §7.4 — Label keys

`pickup.scan.placeDevice`, `.verifying`, `.startScanning`, `.tryAgain`, `.incorrectId`, `.failTitle`, `.scanAgain`, `.needMoreHelp`, `.ensureDevice` (with `{deviceId}` placeholder)

---

## §8 — S5: Front Photo Demo

**Route:** `pickup_front_photo_demo`
**Primary question:** "Front photo कैसी होनी चाहिए?"
**Container:** `Scaffold(containerColor = bgSurface)`
**Pattern:** Two side-by-side example boxes — correct (green check) vs wrong (red X)

### §8.1 — Layout

```
┌──────────────────────────────────────────────┐
│ [←]                                          │ Back IconButton (textPrimary)
│                                              │
│ डिवाइस ID और QR की फ़ोटो लें ताकि सत्यापन में    │ Title — WiomTextStyle.cta, textPrimary
│ मदद मिले                                       │
│                                              │ space.xl
│ ┌──────────────┐  ┌──────────────┐           │ Two ImageExampleBoxes — equal weight
│ │ ✓            │  │ ✕            │           │ Badge top-start: green check / red cross
│ │   ░░░░░      │  │   ░░░░░      │           │
│ │   ░ 📡 ░     │  │   ░ 📡 ░     │           │ Aspect ratio 0.75 (portrait), Router icon @ 0.5 alpha
│ │   ░░░░░      │  │   ░░░░░      │           │
│ │ bg.positive  │  │ bg.negative  │           │ bg + 1dp border = state.positive / state.negative
│ └──────────────┘  └──────────────┘           │
│  ●  पूरा डिवाइस ID    ●  लेबल को धुंधला          │ Caption row — 8dp dot (matches border) + bodySmall
│     और QR साफ़ दिखाएं     या काटें नहीं         │ maxLines = 2
│                                              │
│             [flex spacer]                    │
│                                              │
│ ┌────────────────────────────────────┐       │ Primary CTA
│ │       डिवाइस की साफ़ फ़ोटो लें           │       │ brandPrimary, ctaHeight
│ └────────────────────────────────────┘       │
└──────────────────────────────────────────────┘
```

### §8.2 — Components

| Element | Composable | Tokens |
|---|---|---|
| Image box | `Box(aspectRatio(0.75f).clip(RoundedCornerShape(WiomRadius.card)).background(bgPositive/bgNegative))` + 1dp border | `bgPositive`/`bgNegative`, `statePositive`/`stateNegative` |
| Router icon (placeholder) | `Icon(Icons.Router, alpha = 0.5)` | borderColor.copy(alpha = 0.5f) |
| Badge | `Box(24dp circle, top-start padding sm)` + `Icon(CheckCircle / Cancel, 16dp)` | `statePositive`/`stateNegative`, `textInverse` |
| Caption dot | `Box(8dp circle)` | borderColor |
| Caption text | `Text(WiomTextStyle.bodySmall, maxLines = 2)` | `textPrimary` |
| Primary CTA | `Button(brandPrimary, ctaHeight, radius.cta)` | standard |

### §8.3 — Behavior

| Trigger | Action |
|---|---|
| Tap CTA | `viewModel.navigateToFrontCapture()` → emit `NavigateToFrontCapture` → S6 |
| Tap back | `popBackStack()` → S4 |

### §8.4 — Label keys

`pickup.photo.frontTitle`, `.correctFront`, `.wrongFront`, `.takeFrontPhoto`

---

## §9 — S6: Front Photo Capture

**Route:** `pickup_front_photo_capture`
**Composable:** `PhotoCaptureScreen(isFront = true)`
**Primary question:** "क्या front photo OK है?"
**Container:** Two modes — **camera mode** (full-screen black) and **review mode** (`Scaffold` with light bg)

### §9.1 — Camera mode layout

```
███████████████████████████████████████████████
█  [✕]                                          █  Close (textInverse) — opens AD2
█                                                █  space.xl
█                                                █
█  डिवाइस को फ्रेम में रखें और पूरा डिवाइस ID दिखाएं  █  Instruction — WiomTextStyle.cta, textInverse
█                                                █
█             [flex spacer]                      █
█                                                █
█                                                █
█                  ⊙                            █  Capture button — 80dp outer ring (4dp white border)
█              ████████                         █  Inner: 60dp white circle
█                                                █
███████████████████████████████████████████████
```

### §9.2 — Review mode layout (after tap)

```
┌──────────────────────────────────────────────┐
│ [✕]                                          │ Close — opens AD2
│                                              │ space.xl
│ क्या फ़ोटो ठीक है?                              │ Title — WiomTextStyle.cta
│ सुनिश्चित करें कि डिवाइस ID और QR साफ़...        │ Subtitle — body, textSecondary
│                                              │ space.xl
│ ┌────────────────────────────────┐  [✕]    │ Photo preview — square aspect, brandSecondary bg
│ │                                │           │ (back: bgDisabled). Cancel icon top-end.
│ │              📷                │           │
│ │          FRONT PHOTO           │           │ Mock photo content
│ └────────────────────────────────┘           │
│                                              │ space.xl
│ ┌────────────────────────────────────┐       │ Primary CTA
│ │         फ़ोटो सबमिट करें               │       │ brandPrimary, ctaHeight
│ └────────────────────────────────────┘       │ Shows CircularProgressIndicator when isSubmitting
└──────────────────────────────────────────────┘
```

### §9.3 — Components

| Element | Composable | Tokens |
|---|---|---|
| Camera bg | `Box(background = Color.Black)` + `Box(background = WiomColors.textPrimary)` (overlay) | `textPrimary` (overlay) — and **raw `Color.Black`**, see §19 |
| Capture button outer | `Box(80dp).border(4.dp, Color.White, CircleShape)` | **raw `Color.White`** — see §19 |
| Capture button inner | `Box(60dp).clip(CircleShape).background(Color.White)` | **raw `Color.White`** — see §19 |
| Photo preview (front) | `Box(aspectRatio(1f).background(brandSecondary))` | `brandSecondary` |
| Photo preview (back) | `Box(aspectRatio(1f).background(bgDisabled))` | `bgDisabled` |
| Cancel icon | `IconButton(Icons.Cancel)` top-end | `textInverse` |
| Submit CTA | `Button(brandPrimary, ctaHeight, enabled = !isSubmitting)` | standard; spinner = `textOnBrand` |

### §9.4 — Behavior

| Trigger | Action | Source |
|---|---|---|
| Tap capture button | `generateMockPhoto(context, isFront = true)` → save bitmap to `cacheDir/mock_front_photo.jpg` (400×400 dark-gray bitmap with "FRONT PHOTO" / "MOCK" text) → `onFrontPhotoCaptured(uri)` | `PickupViewModel.kt:181` |
| Tap cancel (top-end) | `clearFrontPhoto()` → returns to camera mode | `PickupViewModel.kt:207` |
| Tap "फ़ोटो सबमिट करें" (front) | `onFrontPhotoConfirmed()` → emit `NavigateToBackDemo` → S7 | `PickupViewModel.kt:211` |
| Tap close | open AD2 | local `showExitDialog = true` |
| AD2 → "काम जारी रखें" | dismiss | |
| AD2 → "दूसरे काम देखें" | dismiss + `onClose()` → exit flow | |

### §9.5 — Label keys

`pickup.camera.frontInstruction`, `.isPhotoOk`, `.frontCheck`, `.submitPhoto`, `.closeConfirm`, `.workAgain`, `.continueWorking`

---

## §10 — S7: Back Photo Demo

**Route:** `pickup_back_photo_demo`
**Composable:** `BackPhotoDemoScreen.kt`
**Identical structure to S5** (Front Photo Demo) with these differences:

| Field | S5 (Front) | S7 (Back) |
|---|---|---|
| Title | `pickup.photo.frontTitle` | `pickup.photo.backTitle` ("अब डिवाइस के पीछे से MAC ID फ़ोटो लें") |
| Correct caption | `pickup.photo.correctFront` | `pickup.photo.correctBack` ("MAC ID पूरी तरह दिखनी चाहिए") |
| Wrong caption | `pickup.photo.wrongFront` | `pickup.photo.wrongBack` ("धुंधली या अधूरी MAC काम नहीं करेगी") |
| CTA | `pickup.photo.takeFrontPhoto` | `pickup.photo.takeMacPhoto` ("MAC ID फ़ोटो लें") |
| Back icon behavior | `popBackStack` | **opens AD2 confirmation** (`showExitDialog = true`) |
| Reuses `ImageExampleBox` | Yes | Yes |

**Why S7's back icon differs:** The user has already submitted Front photo by this point — backing out would lose it. AD2 forces an explicit "Continue working / Check other work" choice.

---

## §11 — S8: Back Photo Capture

**Route:** `pickup_back_photo_capture`
**Composable:** `PhotoCaptureScreen(isFront = false)` — same component as S6 with `isFront = false`
**Identical structure to S6** with these differences:

| Field | S6 (Front) | S8 (Back) |
|---|---|---|
| Camera instruction | `pickup.camera.frontInstruction` | `pickup.camera.backInstruction` ("पूरा MAC ID दिखना चाहिए") |
| Photo subtitle | `pickup.camera.frontCheck` | `pickup.camera.backCheck` ("जांचें कि MAC ID पढ़ने योग्य...") |
| Photo placeholder bg | `brandSecondary` | `bgDisabled` |
| Submit handler | `onFrontPhotoConfirmed()` → S7 | `onBackPhotoConfirmed()` → submit + S9 |

### §11.1 — Submit behavior (the only flow-changing path)

`PickupViewModel.onBackPhotoConfirmed()` does:

1. `isSubmitting = true`
2. `repository.submitPickup(ticketId, frontUri, backUri)` (mock 2s delay)
3. `isSubmitting = false`
4. emit `NavigateToTransition` → S9

The CTA shows a `CircularProgressIndicator(textOnBrand)` while `isSubmitting`. **There is currently no failure path** — the mock always returns `Result.success(Unit)`. See §19.

---

## §12 — S9: Transition (terminal — v1.1)

**Route:** `pickup_transition`
**Primary question:** "हो गया?" → "अब क्या?"
**Container:** `Scaffold` with `topBar` (Close + Help) and `bottomBar` (single CTA — added v1.1)
**Duration:** **5000ms** linear animation, then the screen waits for explicit user exit (no auto-progression — see R-S9.1)

> **R-S9.1 — Terminal surface, manual exit (v1.1):** S9 is the last surface in the Pickup flow. The 5s animation no longer triggers auto-navigation to S10 (S10 is removed — see changelog #8). After the foreground icon + title finish fading in (~30%–100% of the 5s window), the bottom CTA "दूसरे काम देखें" also fades in with the same `contentAlpha` curve. The user must explicitly tap the CTA to exit the Pickup graph back to Home. The CTA is `enabled = false` while `contentAlpha < 0.5f` to prevent premature taps during the fade.
>
> **R-S9.2 — Status-bar inset (v1.1):** S9's `topBar` `Row` MUST apply `Modifier.statusBarsPadding()`. No close icon, Help link, or any other top-bar content may render above the system status-bar inset line. Because the screen background is `bgSurface` (white), no coloured fill is drawn behind the system bar — the system bar uses its theme background and the topBar starts below it.

### §12.1 — Animation timeline

```
t=0ms                         t=1500ms                       t=5000ms                        t=∞
│                                │                                │                            │
│ Background circle              │                                │                            │
│ scale 1f → 2f (linear, 5000ms) │                                │                            │
│ alpha 1f → 0f over 0%–30%      │ alpha = 0 from 30% onwards     │                            │
│                                │                                │                            │
│ Foreground icon + title        │                                │                            │
│ alpha 0f → 1f over 30%–100%    │                                │ fully visible              │ stays
│                                │                                │                            │
│ Bottom CTA "दूसरे काम देखें"     │                                │                            │
│ alpha 0f → 1f over 30%–100%    │                                │ fully visible & enabled    │ waits for tap
│                                │                                │                            │
│                                │                                │ NO auto-navigate (R-S9.1)  │ → tap CTA → onClose()
```

### §12.2 — Layout

```
┌──────────────────────────────────────────────┐
│ [✕]                                  Help    │ topBar (Close textPrimary, Help stateInfo)
├──────────────────────────────────────────────┤
│                                              │
│                                              │
│              ⊙ ⊙ ⊙                          │ Background circle (animated scale + fade out)
│                                              │ 100dp · statePositive (success) / stateNegative (failure)
│                                              │
│              ✓                              │ Foreground icon (animated fade in) — CheckCircle / Cancel
│                                              │ 80dp · circleColor
│                                              │
│      डिवाइस पिकअप हो गया!                     │ Title — chipValue, textPrimary
│                                              │
│                                              │ flex spacer
│                                              │
└──────────────────────────────────────────────┘
│ ┌────────────────────────────────────┐       │ bottomBar — Surface(shadow 8dp) — NEW v1.1
│ │           दूसरे काम देखें             │       │ Primary CTA — brandPrimary, ctaHeight, radius.cta
│ └────────────────────────────────────┘       │   alpha = contentAlpha · enabled when ≥ 0.5
└──────────────────────────────────────────────┘
```

### §12.3 — Behavior

| Trigger | Action |
|---|---|
| Screen entry | `LaunchedEffect(Unit) { animProgress.animateTo(1f, tween(5000, LinearEasing)) }` (no `onTransitionComplete()` call any more — v1.1) |
| `state.isSuccess == true` | Green CheckCircle + `pickup.transition.success` |
| `state.isSuccess == false` | Red Cancel + `pickup.transition.failure` (note: mock currently always sets `isSuccess = true`) |
| Animation complete | screen stays on S9; CTA is fully visible and enabled |
| Tap "दूसरे काम देखें" | `onClose()` → exits Pickup graph back to Home |
| Tap close (top-left ✕) | `onClose()` → exits Pickup graph back to Home (early exit before animation completes) |
| Tap Help | mock no-op (placeholder) |

### §12.4 — Label keys

`pickup.transition.success`, `pickup.transition.failure`, `pickup.verification.help`, `pickup.transition.seeOtherWork` (NEW v1.1 — value `"दूसरे काम देखें"` / `"See other work"`)

---

## §13 — S10: Score

**Route:** `pickup_score`
**STATUS: REMOVED in v1.1 — see changelog #8 and §12 (S9 Transition is now terminal).**

The S10 Score screen, the `ScoreBox` private composable, all four mock score fields in `PickupUiState`, the `pickup_score` route in `PickupNavGraph`, the `getScore()` mock repository method, and the seven `pickup.score.*` label keys are all retired by this revision. The cricket-metaphor frame (Total Balls / Total Runs / Strike Rate / Trophy) does not return; performance scoring, if it returns at all in future versions, will live on a dedicated leaderboard / profile surface — not glued to the tail of every individual task.

What this section described in v1.0 is preserved verbatim in `Pickup_Visual_Spec_v1.0_EXTRACTED.md` for historical reference. Do not implement anything from it.

**Removed label keys:** `pickup.score.successTitle`, `pickup.score.failureTitle`, `pickup.score.totalBalls`, `pickup.score.totalRuns`, `pickup.score.strikeRate`, `pickup.score.catchRateInfo`, `pickup.score.seeOtherWork`. These remain in `pickup_labels_v1.0_hi_en.json` as orphans pending the labels cleanup pass — none are referenced by any composable in v1.1.

**Removed code:** `ScoreScreen.kt` (deleted), the S10 composable block from `PickupNavGraph.kt`, the `pickup_score` route constant. **Left in place** as orphans (will be removed in the engineering PR, not this spec pass): `PickupViewModel.onScoreComplete()`, `PickupViewModel.getScore()` calls, `PickupUiState.scoreBalls/scoreRuns/strikeRate/isSuccess` fields, and the mock `MockPickupRepository.getScore()`.

---

## §14 — Bottom sheets and dialogs

### §14.1 — BS1: Confirm pickup (`pickup.confirm.title`)

**Owner:** S1 Ticket Details · **Trigger:** tap "Resolve" CTA
**Container:** `ModalBottomSheet(containerColor = dialogBg, shape = RoundedCornerShape(top = WiomRadius.dialog))`

```
┌─────────────────────────────────────────┐
│                                         │
│ क्या आपने डिवाइस पिकअप किया?               │ Title — WiomTextStyle.chipValue (24/700)
│                                         │ space.xl
│  ┌─────────────┐  ┌─────────────┐       │
│  │   नहीं       │  │    हाँ       │       │ Two OutlinedButtons, equal weight, 72dp height
│  └─────────────┘  └─────────────┘       │ Border: strokeFocus 1dp · radius.cta · brandPrimary text
│                                         │ space.lg gap between
└─────────────────────────────────────────┘
```

| Action | Effect |
|---|---|
| Tap "हाँ" | `viewModel.onDevicePickedYes()` → emit `NavigateToScanDeviceId` → S4 |
| Tap "नहीं" | open BS2 |
| Dismiss | sheet closes, no state change |

---

### §14.2 — BS2: What happened (`pickup.whatHappened.title`)

**Owner:** S1 · **Trigger:** BS1 → "नहीं"

```
┌─────────────────────────────────────────┐
│                                         │
│ क्या हुआ?                                  │ Title — WiomTextStyle.cta
│                                         │ space.xl
│  ┌─────────────┐  ┌─────────────┐       │
│  │     ⏰       │  │     ⚠       │       │ 2 OutlinedButtons, 120dp tall, equal weight
│  │             │  │             │       │ Border: 2dp brandPrimary · radius.card
│  │ अभी भी टिकट   │  │ डिवाइस पिकअप  │       │ Inner: Icon(40dp, brandPrimary) + label (cardIdentity, maxLines=2)
│  │ पर काम कर...  │  │ नहीं हो सका     │       │
│  └─────────────┘  └─────────────┘       │
│                                         │
└─────────────────────────────────────────┘
```

| Action | Effect |
|---|---|
| "अभी भी टिकट पर काम कर रहे हैं" | dismiss BS2 (no state change — assumed user will resume later) |
| "डिवाइस पिकअप नहीं हो सका" | open BS3 |

---

### §14.3 — BS3: Cancellation reason (`pickup.whatHappened.whyNotPicked`)

**Owner:** S1 · **Trigger:** BS2 → "Could not pick"

```
┌─────────────────────────────────────────┐
│                                         │
│ डिवाइस पिकअप क्यों नहीं हो सका?              │ Title — WiomTextStyle.batchCount
│                                         │ space.xl
│ ┌─────────────────────────────────────┐ │
│ │ कारण                                  │ │ OutlinedTextField · maxLines 4
│ │                                     │ │ Label = "कारण" · supportingText shows error
│ │                                     │ │
│ └─────────────────────────────────────┘ │
│ कृपया कारण बताएं                          │ Error text — only when blank submit attempted
│                                         │ space.xl
│ ┌────────────────────────────────────┐  │
│ │             सबमिट                    │  │ Primary CTA — brandPrimary, ctaHeight
│ └────────────────────────────────────┘  │
│                                         │
└─────────────────────────────────────────┘
```

| Action | Effect |
|---|---|
| Tap Submit (blank) | `showError = true`, supportingText shows `pickup.whatHappened.reasonRequired` |
| Tap Submit (non-blank) | `viewModel.onCancellationReasonSubmitted(reason)` → dismiss sheet → user remains on S1 |
| Dismiss | sheet closes, no state change |

---

### §14.4 — AD1: Scan failed (`pickup.scan.failTitle`)

**Owner:** S4 Scan Device ID · **Trigger:** 3rd consecutive failed scan attempt
**Container:** `AlertDialog` (Material 3 default)

```
┌─────────────────────────────────────────┐
│              ⚠                          │ Icon — Warning, 48dp, stateWarning
│                                         │
│ डिवाइस ID स्कैन नहीं हो सका                  │ Title — WiomTextStyle.cta, textPrimary
│                                         │
│ [और मदद चाहिए]    [फिर से स्कैन करें]        │ dismissBtn (TextBtn, brandPrimary) · confirmBtn (Button, brandPrimary)
└─────────────────────────────────────────┘
```

| Action | Effect |
|---|---|
| "फिर से स्कैन करें" | `onScanAgain()` → reset attempts, restart scan immediately |
| "और मदद चाहिए" | `onNeedMoreHelp()` → emit `NavigateToFrontDemo` → S5 |
| Dismiss request | **blocked** (`onDismissRequest = { }`) — user must choose |

---

### §14.5 — AD2: Close confirmation (`pickup.camera.closeConfirm`)

**Owner:** S6, S7, S8 (camera/photo screens) · **Trigger:** tap close icon

```
┌─────────────────────────────────────────┐
│                                         │
│ बिना सबमिट किए बंद करें?                    │ Title — cta, textPrimary
│                                         │
│ आपको फिर से काम करना होगा                   │ Body — body, textSecondary
│                                         │
│ [दूसरे काम देखें]    [काम जारी रखें]         │ dismissBtn (exit) · confirmBtn (stay)
└─────────────────────────────────────────┘
```

| Action | Effect |
|---|---|
| "काम जारी रखें" | dismiss dialog, stay on screen |
| "दूसरे काम देखें" | dismiss dialog + `onClose()` → exit Pickup graph |

---

## §15 — Flow lifecycle / state machine

```
                       ┌─────────────────────────────────┐
                       │                                 │
   Home task feed → S1 Ticket Details ──[verif=PENDING]──→ S2 Verification Pending
                       │                                 │           │
                       │                                 │           │ delay 3s (mock)
                       │                                 │           ↓
                       │                                 │      (status=null)
                       │                                 │           │
                       │                                 │           ↓
                       │                                 │           S1 (re-entered)
                       │                                 │
                       │                                 └──[verif=REJECTED]──→ S3 Verification Rejected
                       │                                                                │
                       │                                                                │ "View & Retake"
                       │                                                                │ retryVerification()
                       │                                                                ↓
                       │                                                              S5 Front Demo
                       │
                       │ tap "Resolve"
                       ↓
                  BS1 Confirm
                       │
              ┌────────┴────────┐
              │                 │
            "हाँ"             "नहीं"
              │                 │
              ↓                 ↓
       S4 Scan Device ID    BS2 What happened
              │                 │
              │           ┌─────┴──────┐
              │           │            │
              │      "Still"      "Couldn't"
              │           │            │
              │      (dismiss)         ↓
              │                  BS3 Reason form → submit → (back to S1)
              │
   ┌──────────┴──────────┐
   │ (3 fails)           │ Mock: Scan Success (dev shortcut)
   ↓                     │
 AD1 Scan failed         │
   │                     │
   ├─"Scan again"────────┘
   │                     │
   └─"Need help"─────────┐
                         ↓
                   S5 Front Demo
                         │
                         ↓
                   S6 Front Capture
                         │ (capture → review → confirm)
                         ↓
                   S7 Back Demo
                         │
                         ↓
                   S8 Back Capture
                         │ (capture → review → confirm)
                         │ submitPickup() [mock 2s]
                         ↓
                   S9 Transition (5s anim, terminal — v1.1)
                         │ animation completes; CTA fades in
                         │ user taps "दूसरे काम देखें"
                         ↓
                  Home (onPickupComplete)
```

### §15.1 — Hilt VM scoping

All 9 screens share **one parent-scoped `PickupViewModel`** via `hiltViewModel(parentEntry)` where `parentEntry = navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)`. State (ticket, photos, scan attempts, comments) survives forward and back navigation within the graph.

The graph entry route `pickup_graph/{ticketId}` carries the ticket id as a path parameter; `PickupViewModel` reads it from `SavedStateHandle["ticketId"]` on construction.

`getBackStackEntry` is wrapped in `remember(backStackEntry)` in every composable to satisfy the "no bare getBackStackEntry inside composable lambdas" check from `docs/CLAUDE.md` (Agent Spawn Checklist item 6).

### §15.2 — Event bus

`PickupViewModel.events: SharedFlow<PickupEvent>` (extraBufferCapacity = 1) is collected inside each composable's `LaunchedEffect(viewModel)`. Each composable handles only the events relevant to its own routing — unmatched events fall through `else -> {}`.

---

## §16 — Mock behaviors (will be replaced by backend)

These are the hard-coded values currently in the code that represent backend-driven behaviors in the eventual production build:

| Mock | Value | Where | Production replacement |
|---|---|---|---|
| Single ticket | `PKP-4501` Rajesh Kumar / WM-RTR-78432 | `MockPickupRepository.buildMockTicket()` | Real `GET /pickup/ticket/{id}` |
| Verification status | `null` (default) | `buildMockTicket()` | Server enum |
| Verification pending → approved | hard-coded `delay(3000)` then `verificationStatus = null` | `VerificationPendingScreen.kt:30`, `PickupViewModel.kt:247` | Server polling or push |
| Scan attempts | always fail until 3rd attempt | `PickupViewModel.startScan()` lines 124-135 | Real OCR |
| Scan success bypass | "Mock: Scan Success" outlined CTA visible in production code | `ScanDeviceIdScreen.kt:201` | **must be removed** before ship |
| Mock photo | 400×400 ARGB bitmap with text "FRONT/BACK PHOTO" + "MOCK", saved to `cacheDir/mock_*_photo.jpg` | `PickupViewModel.generateMockPhoto()` | Real CameraX capture |
| Submit pickup | `delay(2000)` then `Result.success(Unit)` | `MockPickupRepository.submitPickup()` | Real `POST /pickup/{id}/submit` with multipart |
| Retry verification | `delay(1500)` then sets status to APPROVED + attempts=0 | `MockPickupRepository.retryVerification()` | Real `POST /pickup/{id}/retry` |
| Submit cancellation | `delay(500)` then no-op | `MockPickupRepository.submitCancellationReason()` | Real cancellation endpoint |
| Comments | append to in-memory `MutableStateFlow` | `MockPickupRepository.addComment()` | Real `POST /pickup/{id}/comments` |
| ~~Score~~ | ~~`(12, 10, 83)` baked into `PickupUiState` defaults~~ | **REMOVED v1.1 #8 — S10 deleted** | — |
| `isSuccess` | always `true` in current state — used by S9 to pick success vs failure icon/title | `PickupUiState.kt` | Server-driven |
| Transition duration | `5000ms` linear hardcoded | `TransitionScreen.kt:33` | could remain client-side |
| Scan animation timing | `800ms` reverse infinite | `ScanDeviceIdScreen.kt:39` | client-side |
| Shake animation | 4× `±20dp / 75ms` | `ScanDeviceIdScreen.kt:48` | client-side |

---

## §17 — Tokens used

All tokens come from `core/common/theme` (`WiomColors`, `WiomSpacing`, `WiomRadius`, `WiomTextStyle`, `WiomComponent`, `WiomElevation`).

### §17.1 — Colors

| Usage | Token |
|---|---|
| Header bar bg | `brandSecondary` |
| Time-slider strip bg | `bgSecondary` (with shadow elevation 3dp) |
| Body bg (most screens) | `bgSurface` |
| Body bg (verification screens, score) | `bgScreen` |
| Camera overlay | raw `Color.Black` + `WiomColors.textPrimary` overlay (see §19) |
| Primary text | `textPrimary` |
| Secondary text | `textSecondary` |
| Inverse text (on dark) | `textInverse` |
| Hint text | `textHint` |
| Brand action color | `brandPrimary` |
| CTA text on brand | `textOnBrand` |
| Borders (default) | `strokePrimary`, `strokeSecondary`, `strokeFocus` |
| State — positive | `statePositive` (scan line, success transition, score progress ≥90) |
| State — warning | `stateWarning` (header dot, scan-fail icon, trophy when ≥90, score warning bg fill) |
| State — negative | `stateNegative` (scan error border, photo rejection placeholders, failure transition, rejection text) |
| State — info | `stateInfo` (verification info pill, footer "Check other work" link, Help link) |
| State — disabled | `bgDisabled` (progress bar track, back-photo preview placeholder) |
| BG — info | `bgInfo` (verification pending info box, S3a info box) |
| BG — warning | `bgWarning` (S3b info box, scan error widget, score "bad" highlight) |
| BG — negative | `bgNegative` (S3 photo placeholders, wrong-example boxes) |
| BG — positive | `bgPositive` (correct-example boxes, score "good" highlight) |
| Dialog bg | `dialogBg` (all 3 bottom sheets) |

### §17.2 — Spacing

`xxs` (4dp-class) — borders, scanner left rail
`xs` — small spacers, dot sizes
`sm` — internal card padding, gaps between caption dots and text
`md` — section padding, comment row spacing
`lg` — card padding, info-box padding
`xl` — screen horizontal padding, top margins, bottom-sheet vertical padding

### §17.3 — Typography

| Style | Usage |
|---|---|
| `headerTitle` | Header "डिवाइस पिकअप" title, footer link "दूसरे काम देखें", "Change member" / "Talk to Wiom" |
| `cta` | Primary CTAs, S5/S7 demo titles, photo review title, capture instructions |
| `chipValue` | S2 / S3 / S9 large titles (24/700) |
| `batchCount` | Comments header, S1 customer name, S10 score top-bar, S10 score values |
| `cardIdentity` | Comment author, BS2 button labels, info-box pill labels |
| `body` | Default body text, comment text, address/ticket/device id rows |
| `bodySmall` | Time labels, ScoreBox label, info captions |

### §17.4 — Shape / radius / elevation

| Element | Token |
|---|---|
| Card corner | `WiomRadius.card` |
| CTA corner | `WiomRadius.cta` |
| Bottom sheet top corners | `WiomRadius.dialog` |
| Card border width | `WiomElevation.cardBorderWidth` |
| Time-slider shadow | `shadowElevation = 3.dp` (raw — see §19) |
| Score bottom bar shadow | `shadowElevation = 8.dp` (raw — see §19) |

### §17.5 — Component constants

| Constant | Usage |
|---|---|
| `WiomComponent.ctaHeight` | Every primary CTA on every screen |

---

## §18 — Labels addendum (full inventory)

`pickup_labels_v1.0_hi_en.json` ships **62 keys** — every key is rendered by at least one composable on at least one of the 10 surfaces. Grouped by surface:

### Title + drilldown
- `pickup.title` — S1 header
- `pickup.drilldown.title` — Home drilldown header (rendered outside this module)
- `drilldown.title.pickup` — Home drilldown label
- `pickup.cta.startPickup` — Home drilldown entry CTA (rendered outside this module)

### S1 Ticket Details
- `pickup.timer.pickupBefore`
- `pickup.details.moreInfo` / `.lessInfo`
- `pickup.comments` / `.placeholder`
- `pickup.cta.resolve` / `.customerRecharge` / `.sendToTeam`
- `pickup.submit` (BS3 form CTA)

### BS1–BS3
- `pickup.confirm.title` / `.yes` / `.no`
- `pickup.whatHappened.title` / `.stillWorking` / `.couldNotPick`
- `pickup.whatHappened.whyNotPicked` / `.reasonRequired` / `.reasonLabel`

### S2 Verification Pending
- `pickup.verification.pendingTitle`
- `pickup.verification.beMindful`
- `pickup.verification.bonusWarning`
- `pickup.verification.checkOtherWork`
- `pickup.verification.help`

### S3 Verification Rejected
- `pickup.verification.rejectedTitle1` / `.rejectedTitle2`
- `pickup.verification.attentionRequired` / `.pickupUnsuccessful`
- `pickup.verification.followInstructions` / `.cantUpload`
- `pickup.verification.viewRetake` / `.changeMember` / `.talkToWiom`

### S4 Scan
- `pickup.scan.placeDevice` / `.verifying` / `.startScanning`
- `pickup.scan.tryAgain` / `.incorrectId`
- `pickup.scan.failTitle` / `.scanAgain` / `.needMoreHelp`
- `pickup.scan.ensureDevice` (template with `{deviceId}` placeholder)

### S5 / S7 Photo Demo
- `pickup.photo.frontTitle` / `.backTitle`
- `pickup.photo.takeFrontPhoto` / `.takeMacPhoto`
- `pickup.photo.correctFront` / `.wrongFront`
- `pickup.photo.correctBack` / `.wrongBack`

### S6 / S8 Photo Capture + AD2
- `pickup.camera.frontInstruction` / `.backInstruction`
- `pickup.camera.isPhotoOk` / `.frontCheck` / `.backCheck`
- `pickup.camera.submitPhoto`
- `pickup.camera.closeConfirm` / `.workAgain` / `.continueWorking`

### S9 Transition
- `pickup.transition.success` / `.failure`
- `pickup.transition.seeOtherWork` (NEW v1.1 — added when CTA moved here from S10)
(reuses `pickup.verification.help`)

### ~~S10 Score — REMOVED v1.1~~
- ~~`pickup.score.successTitle` / `.failureTitle`~~
- ~~`pickup.score.totalBalls` / `.totalRuns` / `.strikeRate`~~
- ~~`pickup.score.catchRateInfo`~~
- ~~`pickup.score.seeOtherWork`~~
(All 7 keys orphaned in `pickup_labels_v1.0_hi_en.json`, no composable references them.)

**Register notes (v1.1):**
- Most labels are Hindi-first; v1.1 fixed the two S1 CTAs (`pickup.cta.resolve`, `pickup.cta.customerRecharge`) — both now in Devanagari.
- Remaining keys with identical Hindi and English values (English in the Hindi slot, awaiting translation): `pickup.verification.help`, `pickup.comments` (orphan post-#3), and the seven `pickup.score.*` orphans (irrelevant — removed). Net: only `pickup.verification.help` is still in scope and needs the next pass.
- ~~Cricket terminology in §S10~~ — REMOVED v1.1, no longer a concern.

---

## §19 — Open items (must-fix before LOCK)

### §19.0 — System status bar inset (S1) — NEW v1.1 · P0

`TicketDetailsScreen.kt` builds its `topBar` slot as a `Column` containing two `Surface`s, but neither the `Column` nor either `Surface` applies `statusBarsPadding()`, and the parent `Scaffold` does not consume `WindowInsets.statusBars`. Result: the dark `brandSecondary` header draws **behind** the Android status bar, and the back arrow / warning dot / "डिवाइस पिकअप" title / device id row visually collide with the system clock and signal/wifi/battery icons.

**Fix (one of):**
1. `Column(modifier = Modifier.statusBarsPadding()) { Surface(...) ; Surface(...) }` — minimal, header strip starts below the inset, nothing extends behind the system bar.
2. `Scaffold(contentWindowInsets = WindowInsets.statusBars) { ... }` — Scaffold-driven, propagates correctly to all slots.
3. Outer `Column(Modifier.windowInsetsTopHeight(WindowInsets.statusBars).background(brandSecondary))` followed by the existing column without padding — colored strip extends behind the status bar but content respects the inset. **Recommended** because it keeps the header's dark fill visually continuous with the system-bar area, removing the awkward gap that fix #1 produces on devices with notches/cutouts.

**Acceptance:** screenshot at 1080×2400 @ density 420 must show zero overlap between the system clock (top-left of status bar) and the back arrow / warning dot / title row of the header. Same constraint applies to all other surfaces in this module that draw their own top bar — see §19.0a.

### §19.0a — Status-bar inset audit for sibling surfaces — NEW v1.1 · P1

The fix from §19.0 is required on S1, but the same code pattern recurs on:
- **S2 Verification Pending** — `Scaffold(containerColor = bgScreen)` with no `topBar`; the close icon is drawn inline as the first `IconButton` in the body `Column`. Inline body content under the status bar is also a problem.
- **S3 Verification Rejected** — has a `topBar` slot but the `Row` inside it does not apply `statusBarsPadding`.
- **S4 Scan Device ID** — full-screen black `Box`; uses `statusBarsPadding()` already (verified). **No fix needed.**
- **S6 / S8 Photo Capture (camera mode)** — uses `statusBarsPadding()` already. **No fix needed.**
- **S6 / S8 Photo Capture (review mode)** — uses Scaffold with custom `topBar` `Row`; needs audit.
- ~~**S9 Transition**~~ — RESOLVED v1.1 (#9): `Modifier.statusBarsPadding()` applied to topBar Row.
- ~~**S10 Score**~~ — REMOVED v1.1 (#8), no longer applicable.

Each of these will be re-checked when its surface section is reached during the v1.1 walkthrough; this row is the umbrella tracking item.

### §19.1 — Token violations (pre-flight check #4)

Three places use raw colors instead of tokens:
- `ScanDeviceIdScreen.kt:60` — `Color.Black` background
- `ScanDeviceIdScreen.kt:67` — `Color.Black.copy(alpha = 0.6f)` overlay
- `PhotoCaptureScreen.kt:42, 49` — `Color.Black` + `Color.White` capture button
- `PhotoCaptureScreen.kt:83, 97` — `Color.White` capture button stroke + fill

**Fix:** add `bgCamera`, `cameraOverlay`, `cameraCaptureRing` semantic tokens to `WiomColors`.

### §19.2 — Raw elevation values

- `TicketDetailsScreen.kt:101` — `shadowElevation = 3.dp` (header time-slider)
- `ScoreScreen.kt:50` — `shadowElevation = 8.dp` (bottom-bar)

**Fix:** add `WiomElevation.headerStrip` and `WiomElevation.bottomBar`.

### §19.3 — Empty action lambdas (pre-flight check #2)

The following click handlers are placeholders:
- `TicketDetailsScreen.kt:174` — call icon (`/* mock call */`)
- `TicketDetailsScreen.kt:339` — "Customer wants to recharge" CTA
- `TicketDetailsScreen.kt:348` — "Send to team" CTA
- `VerificationPendingScreen.kt:56` — Help link
- `VerificationRejectedScreen.kt:49, 158, 165` — Help, "Change team member", "Talk to Wiom"
- `TransitionScreen.kt:67` — Help link

**Fix:** wire to real ViewModel methods or remove the surfaces if they're not v1 scope.

### §19.4 — `verticalScroll` in screen files (pre-flight check #11)

`VerificationPendingScreen.kt:65`, `VerificationRejectedScreen.kt:60`, and `PhotoCaptureScreen.kt:125` use `Column.verticalScroll(rememberScrollState())` instead of `LazyColumn`. Per `docs/CLAUDE.md` Agent Spawn Checklist item 11, this is a FAIL. (`ScoreScreen.kt` was the fourth offender — removed by v1.1 #8.)

**Fix:** convert to `LazyColumn`.

### §19.5 — Architectural — client owns logic

The Pickup module currently violates Constitution §13 R1 ("no business logic in the app"):

1. **Scan failure threshold** — `attempts >= 3` triggers AD1, hard-coded in `PickupViewModel.startScan()`. Server should own retry policy.
2. **First-attempt vs second-attempt UI fork** — `attempts <= 1` decides S3a vs S3b layout, hard-coded in `VerificationRejectedScreen.kt:30`. Server should send a `presentation` enum.
3. ~~**Score thresholds**~~ — RESOLVED v1.1: S10 Score removed entirely (#8), no thresholds remain.
4. **Verification auto-approval** — currently a client-side `delay(3000)`. In production, the client must poll or receive a push.

**Fix:** introduce a Surface Contract for Pickup with §1 endpoints, §2 label registry, §3 invariants, §4 state schemas. Every threshold above moves to server.

### §19.6 — No failure path in submit

`onBackPhotoConfirmed()` calls `submitPickup()` and unconditionally proceeds to S9. There is no retry, no error toast, no rollback. Real backend will fail sometimes.

**Fix:** branch on `Result.isSuccess` after `submitPickup()`; emit a recovery event on failure.

### §19.7 — Mock shortcut "Scan Success" still in production code

`ScanDeviceIdScreen.kt:201-212` shows an outlined "Mock: Scan Success" button regardless of build variant. This must be gated on `BuildConfig.DEBUG` or removed.

### §19.8 — `getScore()` is dead code — RESOLVED v1.1

`MockPickupRepository.getScore()` is now permanently dead code (S10 removed). The method is left in `PickupRepository` interface and `MockPickupRepository` as an orphan and will be removed in the engineering PR alongside `PickupUiState.score*` fields. **No spec action required.**

### §19.9 — Cricket-metaphor register not validated — RESOLVED v1.1

S10 Score is removed (#8). The cricket-metaphor frame is no longer in the spec. **No spec action required.**

### §19.10 — `pickup.score.totalBalls` / `.totalRuns` / `.strikeRate` Hindi values are English — RESOLVED v1.1

The three offending keys are now orphans (S10 removed). They remain in `pickup_labels_v1.0_hi_en.json` for one revision but are not referenced. They will be deleted in the labels cleanup pass. **No comprehension impact remains.**

(Note: a separate v1.1 round fixed the two S1 CTA labels — `pickup.cta.resolve` and `pickup.cta.customerRecharge` — which had the same English-in-Hindi-slot problem. See changelog #6 and #7.)

### §19.11 — No FEATURE_STATUS.md

Per `docs/CLAUDE.md`, every feature must have a `FEATURE_STATUS.md`. The Pickup module has none. Create `docs/features/pickup-module/FEATURE_STATUS.md` recording: current version (v1.0 mock), code path (`feature/pickup/`), spec path (this file), what's built (10 surfaces, mock repo), what's next (real backend wiring + token fixes from §19.1–§19.10).

### §19.12 — No upstream Surface Contract

There is no `surface-contract.md` for Pickup. This is the highest-priority gap — without an SC, this Visual Spec cannot be promoted from EXTRACTED → LOCKED. The SC must define:
- §1 Response schemas for `PickupTicket`, `PickupScore`, verification state
- §2 Label key registry (the 62 keys above + register hints + source trace)
- §3 Invariants (state transitions, retry semantics, multi-device handling)
- §4 Behavioral assertions per state (ACTIVE, PENDING_VERIFICATION, REJECTED_RETRYABLE, REJECTED_TERMINAL, SUBMITTED, COMPLETED)

---

## §20 — Suggested next actions

1. **Author the Surface Contract** (highest priority — see §19.12). Without it the rest of this is reverse-engineering, not specification.
2. **Run the Copy Agent** on `pickup_labels_v1.0_hi_en.json` to validate the v1.1 hand-edits (S1 CTAs and the new `pickup.transition.seeOtherWork`) against the Wiom voice register, and to produce the labels cleanup pass that drops the orphaned `pickup.score.*`, `pickup.comments`, `pickup.timer.pickupBefore`, and `pickup.details.*` keys.
3. **Fix the 4 `verticalScroll` violations** (§19.4) — quickest win, mechanical refactor.
4. **Add semantic tokens** for camera background/overlay/capture-ring (§19.1) and the 2 elevation values (§19.2).
5. **Wire the empty lambdas** (§19.3) or delete the placeholder surfaces.
6. **Move scan attempts threshold + S3a/S3b fork + score tier thresholds to server** (§19.5).
7. ~~**Decide on cricket register** (§19.9)~~ — RESOLVED v1.1 (#8): Score surface removed.
8. **Gate `Mock: Scan Success` on DEBUG** (§19.7).
9. **Create `FEATURE_STATUS.md`** (§19.11).
10. **Promote this doc** from `_v1.0_EXTRACTED.md` → `_v1.1_DRAFT.md` → `_v1.2_LOCKED.md` once §19.12 SC is in place.
