# CSP App — NetBox Visual Spec v2.2

**Date:** March 25, 2026
**Surface:** NetBox / Devices (10 surfaces)
**Depends on:** Home Screen Visual Spec v2.3 §1 (all tokens reused)
**Supersedes:** NetBox Visual Spec v2.1
**Status:** FROZEN — v2.2. Pending code + copy build.

---

## What changed v2.1 → v2.2

| # | Change | Why |
|---|---|---|
| 1 | Links section removed from main flow | Text links looked like FAQ, got buried at scroll depth |
| 2 | Header action icon (⋮) + bottom sheet added | Parallel access channel: user-initiated actions always reachable, never competing with system cards |
| 3 | System and user trigger types separated | System-initiated (cards) vs user-initiated (⋮ bottom sheet) — two channels, zero competition. Accept return elevated as primary sheet item. |

## What changed v2.0 → v2.1

| # | Change | Why |
|---|---|---|
| 1 | Carry fee strip inside summary bar, tappable → new Carry Fee Detail surface | ₹340/दिन must lead to "which ones?" in one tap |
| 2 | Carry Fee Detail shows return CTAs per device | Contextual action acceleration. Same component, same server call, different entry context. |
| 3 | Links moved BELOW action window cards | Top = what's wrong. Middle = what to fix. Bottom = what else. |
| 4 | Request New moved to bottom section | Secondary intent must not compete with primary action (superseded by v2.2 bottom sheet) |
| 5 | No subset count in summary ("17 NetBox पर") | Magnitude only (₹340/दिन). Breakdown in drilldown. |

---

## Governing Principles

> Home tells you what to do. Secondary screens tell you what you have.

| Surface | Job | Question |
|---|---|---|
| Action Window (§1) | Execute | "मुझे अभी क्या करना है?" |
| Carry Fee Detail (§1c) | See cost + act | "कहाँ कट रहा है? वापस करूँ?" |
| Inventory View (§1b) | Explore / Audit | "मेरे पास क्या है?" |

**Layout hierarchy (locked):**

```
Top    → What is wrong (₹ bleed via summary bar)
Middle → What to fix (action window cards)
Bottom → What else you can do (links)
```

---

## Design Decisions (28)

### Carried from v2.0

| # | Decision |
|---|---|
| 1 | Flat list, server order, no grouping |
| 2 | Device detail: State → Cost → Action → Outcome → Timeline |
| 3 | Consequence = server-driven |
| 4 | No progress bars |
| 5 | CUSTODIED = "इंस्टॉल बाकी" |
| 6 | Primary focus = `is_primary_focus` from server |
| 7 | Accent = decision-relevance (orange/red/grey) |
| 8 | All flows = full-screen |
| 9 | Batch = separate screen, not mode |
| 10 | Condition report = structured (2 options) |
| 11 | Request → Wallet deep-link |
| 12 | Batch result = compressed |
| 13 | Action window = action/consequence only, max 10 |
| 14 | DEPLOYED excluded from action window |
| 15 | "ग्राहक के पास" not "एक्टिव" |
| 16 | Server orders, client caps at 10 |
| 17 | Quick-action links max 2 (batch + accept return) |
| 18 | Zero-actionable = calm state |

### New in v2.1

| # | Decision | Chosen | Rationale |
|---|---|---|---|
| 19 | Summary = magnitude only | "₹340/दिन कट रहा है" — no subset count | Adding count forces ratio thinking on execution surface |
| 20 | Carry fee strip is tappable | Tap → Carry Fee Detail surface | Every number must lead to action in one step |
| 21 | Carry Fee Detail = visibility + action | Shows cost breakdown + return CTA per device | Contextual acceleration. Same action, different entry. |
| 22 | No "+" in summary bar | "₹ bleed" + "add more" = contradictory | Single-direction behavior per surface element |
| 23 | Request New = secondary intent | Not in summary bar, not a primary CTA | Must not compete with primary action |
| 24 | Inventory = separate explore surface | Distribution, search, filter allowed in explore | Execute ≠ Explore |

### New in v2.2

| # | Decision | Chosen | Rationale |
|---|---|---|---|
| 25 | Parallel access channel | Header ⋮ icon → bottom sheet for user-initiated actions | System channel (cards) and user channel (sheet) don't compete. Both always accessible. |
| 26 | Bottom sheet, not links | 4 items in bottom sheet with icon + label + subtitle | Links looked like FAQ text. Bottom sheet pattern matches PhonePe/GPay muscle memory. |
| 27 | Links section removed | No text links in main flow | Buried at scroll depth. Looked non-interactive. |
| 28 | Header entry = icon + short label | Icon-only (⋮) too abstract for low-exploration persona. Label makes entry readable. Exact label from testing. | CSP must recognize and tap, not interpret and decide. |

---

## 0. Tokens

**Zero new tokens.** All from Home Spec v2.3 §1 + WiomTokens v1.2.

**New color usage (existing tokens):**

| Need | Token |
|---|---|
| Carry fee strip bg | `bg.urgent` (#FFF3E0) |
| Carry fee strip text | `state.warning` (#E65100) |
| Order banner | `state.info` (#1565C0) + `bg.info` (#E3F2FD) |

---

## 1. Surface 1 — NetBox Home (Action Window)

### 1.1 Full Layout

```
┌─────────────────────────────────────────────┐
│ ┌─ Header ──────────────── [⋮ और/विकल्प] ┐ │  ← icon+label, top-right (label from testing)
│ └─────────────────────────────────────────┘ │
│                                             │  ← 16dp top padding
│ ┌─ Order Banner (if active order) ────────┐ │
│ │  [icon] 5 NetBox भेज दिए — पुष्टि करें  │ │  ← SystemBanner, info (BLUE)
│ └─────────────────────────────────────────┘ │
│                                             │  ← 12dp gap
│ ┌─ Summary Bar ───────────────────────────┐ │
│ │  1000 NetBox                             │ │  ← fleet count
│ │  ┌─ Carry Fee Strip (tappable) ───────┐ │ │
│ │  │  ₹340/दिन कट रहा है             › │ │ │  ← bg.urgent, tap → §1c
│ │  └───────────────────────────────────┘ │ │
│ └─────────────────────────────────────────┘ │
│                                             │  ← 12dp gap (NOTHING between here and cards)
│ ┌─[▓] PRIMARY FOCUS ─────────────────────┐ │  ← brand.tint bg, orange accent
│ │  NB#201 · [खाली]                      › │ │
│ │  ₹20/दिन · ₹240 अब तक · 12 दिन        │ │
│ │                          [वापस करें]    │ │
│ └─────────────────────────────────────────┘ │
│                                             │  ← 8dp gap
│ ┌─[▓] ──────────────────────────────────┐ │
│ │  NB#305 · [खाली]                      › │ │
│ │  ₹20/दिन · ₹100 अब तक · 5 दिन        │ │
│ │                          [वापस करें]    │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│  ... (max 10 cards)                         │
│                                             │
│  [COPY_AGENT:device.overflow] →             │  ← "और 13 बाकी →"
│                                             │  ← 16dp bottom padding
└─────────────────────────────────────────────┘

[⋮] tap → Bottom Sheet (slides up from bottom):
┌─────────────────────────────────────────────┐
│          ─── (drag handle)                  │
│                                             │
│  ┌─ PRIMARY ─────────────────────────────┐ │
│  │  [↩]  NetBox वापसी दर्ज करें       › │ │  ← elevated: 72dp, tinted bg
│  │        ग्राहक से वापस आया             │ │
│  └───────────────────────────────────────┘ │
│  ─────────────────────────────────────────  │  ← divider
│  [+]  नया NetBox अनुरोध करें            ›  │  ← if eligible
│        और devices मंगवाएं                   │
│                                             │
│  [☑]  कई वापस करें                      ›  │  ← if returnable ≥ 2
│        एक साथ कई NetBox वापस               │
│                                             │
│  [☰]  सभी NetBox देखें                  ›  │  ← always
│        distribution · search                │
│                                             │
└─────────────────────────────────────────────┘
```

**Two channels, zero competition:**

| Channel | Contains | Access | Visual weight |
|---|---|---|---|
| System (main flow) | Summary → action cards → overflow | Scroll | Primary — dominates screen |
| User (header ⋮) | Bottom sheet: accept return (elevated) + request new + batch + inventory | Always 1 tap | Secondary — persistent, never competing |

**What is on the main screen:**
- Summary bar: total fleet count + tappable carry fee strip → drilldown
- Action window: max 10 devices needing action OR with active consequence
- Overflow link: if actionable count > 10

**What is in the bottom sheet (⋮):**
- Accept return (PRIMARY — elevated, first position, tinted bg)
- Request new NetBox (if eligible)
- Batch return (if returnable ≥ 2)
- View all NetBox (always)

**What is NOT on this screen:**
- DEPLOYED devices
- Distribution charts, filters, search
- Text links or navigation in the main flow
- Any navigation between summary and cards
- Floating buttons or third access channels

### 1.2 Order Banner

SystemBanner, `state.info` severity (BLUE — #1565C0 accent, #E3F2FD bg). Tappable → Order Detail (§8).

Only visible if CSP has an active order (REQUESTED / APPROVED / DISPATCHED). Max 1 banner.

### 1.3 Summary Bar

| Property | Value |
|---|---|
| Background | `bg.surface` |
| Border | 1dp `stroke.primary` |
| Radius | `radius.card` (12dp) |
| Horizontal margin | `space.lg` (16dp) |
| Internal padding | 14dp horizontal, 12dp vertical |

**Fleet count (top line):**

| Element | Spec |
|---|---|
| Text | `[COPY_AGENT:device.summary.total]` — "{n} NetBox" |
| Style | `type.batchCount` (16sp/700), `text.primary` |

**Carry fee strip (below fleet count):**

| Property | Value |
|---|---|
| Background | `bg.urgent` (#FFF3E0) |
| Radius | `radius.chip` (6dp) |
| Padding | 10dp horizontal, 8dp vertical |
| Margin top | 8dp below fleet count |
| Text | `[COPY_AGENT:device.summary.dailyBleed]` — "₹{n}/दिन कट रहा है" |
| Text style | `type.cardIdentity` (14sp/600), `state.warning` |
| Chevron | `chevron_right`, `state.warning`, 16dp, trailing |
| Tap | Opens Carry Fee Detail (§1c) |
| Visibility | Only if `total_daily_carry_fee > 0`. If ₹0 → strip hidden. Summary bar shows only fleet count. |

**No subset count ("17 NetBox पर").** Magnitude only. Breakdown in drilldown.

### 1.4 Action Window

Server sends ordered array of actionable devices. Client renders max 10.

**Inclusion rule:** A device appears here if:
- `allowed_actions` is non-empty, OR
- `consequence` field is present

**Cards:** Same DeviceCard spec from v1.2 (accent border, primary focus bg, variable height, chevron, cost line, CTA). No changes to card internals.

**Display cap:** 10. Server sends `actionable_count_total`. Client computes overflow as `total - 10`.

### 1.5 Overflow Link

Only visible when `actionable_count_total > 10`.

| Property | Value |
|---|---|
| Text | `[COPY_AGENT:device.overflow]` — "और {n} बाकी →" |
| Style | `type.body` (14sp/400), `brand.primary` |
| Chevron | `chevron_right`, `text.hint` |
| Tap | Opens inventory view filtered to actionable devices |

### 1.6 Header Action Entry + Bottom Sheet (Parallel Access Channel)

User-initiated actions live here. Always 1 tap from the header, regardless of scroll depth.

**Header Entry (icon + label):**

| Property | Value |
|---|---|
| Pattern | Icon + short label (≤ 4 chars) |
| Icon | Vertical dots (⋮) — `more_vert` Material Symbol, 18dp |
| Label | **TEST** — do not lock. See test set below. |
| Size | Height 32dp, width auto (icon + label + padding) |
| Color | `text.onBrand` (white, on header bg) |
| Position | Header bar, top-right, after screen title |
| Background | `rgba(255,255,255,0.15)`, 8dp radius |
| Label style | `type.bodySmall` (12sp/400), `text.onBrand` |
| Always visible | Yes — regardless of scroll position, card count, or screen state |

**Why icon + label, not icon-only:** CSP persona has low exploration behavior. ⋮ alone reads as "settings" or "extra." Adding a short label makes the entry readable, not just discoverable. CSP should recognize and tap — not interpret and decide.

**Label test set (pick ONE after testing):**

| Option | Label | Rationale |
|---|---|---|
| A | ⋮ और | PhonePe "More" pattern. Shortest. Risk: "more what?" |
| B | ⋮ विकल्प | "Options" — slightly more explicit. 6 chars. |
| C | ⋮ खोलें | "Open" — action-oriented. 5 chars. |

**Order test (test alongside label):** Does label-first ("और ⋮") or icon-first ("⋮ और") get tapped faster? Word-first may be faster for recognition. Icon-first matches standard mobile button pattern. Test both.

**Color:** `text.onBrand` (white) for both icon and label. Background: `rgba(255,255,255,0.15)`. NOT `brand.primary`. Header entry must be findable but subordinate to action cards.

**Test method:** Give CSP the device. Say nothing. Observe: do they tap it? How fast? Do they hesitate? Do NOT ask which "sounds better" — measure which gets tapped fastest without explanation.

**First-time hint (one-time only):** On first screen load, show a tooltip pointing to the header entry. Content TBD based on label chosen. Auto-dismiss after first tap or after 5 seconds. Never shown again.

**Bottom Sheet (opens on ⋮ tap):**

| Property | Value |
|---|---|
| Entry | Slides up from bottom, 200ms ease-out |
| Overlay | 40% black overlay on main content |
| Background | `bg.surface` |
| Top corners | 16dp radius |
| Drag handle | 36dp × 4dp, `stroke.secondary`, centered, 12dp from top |
| Dismiss | Tap overlay, swipe down, or back gesture |

**Bottom Sheet Items (4 items — accept return elevated as primary):**

The bottom sheet has TWO blocks. Primary block = real-time physical action (elevated). Secondary block = planned actions.

**Primary block (elevated):**

| # | Icon bg | Icon color | Label key | Subtitle key | Visible when | Opens |
|---|---|---|---|---|---|---|
| 1 | `bg.info` | `state.info` | `[COPY_AGENT:device.nav.acceptReturn]` | `[COPY_AGENT:sheet.acceptSub]` | `deployed_count > 0` | Accept return (§7) |

**Primary block visual elevation:**

| Property | Value |
|---|---|
| Row height | 72dp (vs 64dp for secondary) |
| Background | `bg.info` at 10% opacity (subtle tint) |
| Icon container | 44dp × 44dp (vs 40dp for secondary) |
| Bottom border | 1dp `stroke.primary` separating primary from secondary block |

**Secondary block:**

| # | Icon bg | Icon color | Label key | Subtitle key | Visible when | Opens |
|---|---|---|---|---|---|---|
| 2 | `bg.positive` | `state.positive` | `[COPY_AGENT:device.action.requestNew]` | `[COPY_AGENT:sheet.requestSub]` | `isOwner && !hasActiveOrder` | Request flow (§6) |
| 3 | `brand.tint` | `brand.primary` | `[COPY_AGENT:device.action.batchSelect]` | `[COPY_AGENT:sheet.batchSub]` | `returnable_count >= 2` | Batch selection (§4) |
| 4 | `bg.secondary` | `text.secondary` | `[COPY_AGENT:device.nav.inventory]` | `[COPY_AGENT:sheet.inventorySub]` | Always | Inventory view (§1b) |

**Item layout (per row):**

| Element | Spec |
|---|---|
| Icon container | 40dp × 40dp, 12dp radius, colored bg per table above |
| Icon | 20dp SVG, colored per table above |
| Label | `type.body` (14sp/400), `text.primary`, font-weight 500 |
| Subtitle | `type.bodySmall` (12sp/400), `text.secondary` |
| Chevron | `chevron_right`, `text.hint`, 16dp, trailing |
| Row height | 64dp |
| Row padding | 20dp horizontal |
| Row tap | Closes sheet, opens target flow |

**Rules:**
- Max 4 items. No additions without founder approval.
- Accept return is ALWAYS first item (primary block). Position is fixed, not conditional.
- Each item conditionally visible based on server-sent eligibility flags.
- Items that are not eligible are hidden (not disabled).
- Bottom sheet has NO title bar — the drag handle + items are sufficient context.
- **If future requirements push beyond 4 items:** move the lowest-frequency action to a secondary screen (e.g., inventory view). Do NOT expand the sheet past 4. Sheet density = instant decision. 5+ items = browsing.
- **Icon choice (⋮):** Acceptable for launch alongside label. If user testing shows a different icon performs better, change icon. The label is the primary recognition signal, not the icon.

**Why bottom sheet, not drawer/menu/FAB:**
- Bottom sheet matches PhonePe/GPay/Paytm action sheet pattern — CSP's daily muscle memory
- Slides from bottom = thumb-reachable on 5-inch phones
- Icon + label + subtitle looks tappable — not like FAQ text
- Dismisses cleanly — no mode to exit

### 1.7 Zero-Actionable State

When 0 actionable devices:

```
┌─────────────────────────────────────────────┐
│ ┌─ Header ──────────────── [⋮ और/विकल्प] ┐ │  ← bottom sheet still accessible
│ └─────────────────────────────────────────┘ │
│  ┌─ Summary Bar ──────────────────────────┐ │
│  │  1000 NetBox                            │ │  ← no carry fee strip (₹0)
│  └────────────────────────────────────────┘ │
│                                             │
│        [COPY_AGENT:device.allClear]         │  ← "सब ठीक है"
│        [COPY_AGENT:device.allClearSub]      │  ← "कोई कार्रवाई नहीं"
│                                             │
└─────────────────────────────────────────────┘
```

Calm state. No false work. Header ⋮ still available for accept return, request new, inventory.

### 1.8 Permission: Owner vs Admin

Same as v1.2. Admin: Request New hidden from bottom sheet.

---

## 1c. Surface 1c — Carry Fee Detail

**Entry:** Tap carry fee strip ("₹340/दिन कट रहा है ›") in summary bar.

**Purpose:** "कहाँ कट रहा है?" — show exactly which devices are bleeding + let CSP act immediately.

**This is BOTH a visibility surface AND an action surface.** The CSP identifies cost → decides to return → acts. No intermediate navigation.

### 1c.1 Full Layout

```
┌─────────────────────────────────────────────┐
│  ‹ वापस                                    │  ← back to action window
│                                             │
│  ┌─ Cost Header ──────────────────────────┐ │
│  │  कैरी शुल्क                             │ │  ← section label
│  │  ₹340/दिन                              │ │  ← hero number, state.warning
│  │  {n} NetBox पर लग रहा है               │ │  ← subset count HERE (not summary)
│  └────────────────────────────────────────┘ │
│                                             │  ← 12dp gap
│  ┌─ Device Row ───────────────────────────┐ │
│  │  NB#410 · इंस्टॉल बाकी · 30 दिन       │ │
│  │  ₹20/दिन    ₹600 अब तक   [वापस करें]  │ │  ← return CTA per device
│  ├─────────────────────────────────────────┤ │
│  │  NB#201 · खाली · 12 दिन               │ │
│  │  ₹20/दिन    ₹240 अब तक   [वापस करें]  │ │
│  ├─────────────────────────────────────────┤ │
│  │  NB#305 · खाली · 5 दिन                │ │
│  │  ₹20/दिन    ₹100 अब तक   [वापस करें]  │ │
│  ├─────────────────────────────────────────┤ │
│  │  ...                                    │ │
│  └────────────────────────────────────────┘ │
│                                             │
└─────────────────────────────────────────────┘
```

### 1c.2 Cost Header

| Property | Value |
|---|---|
| Background | `bg.urgent` (#FFF3E0) |
| Radius | `radius.card` (12dp) top corners |
| Padding | 16dp |

| Element | Spec |
|---|---|
| Section label | `[COPY_AGENT:device.costBlock.title]` — "कैरी शुल्क". `type.cardIdentity`, `state.warning`. |
| Hero rate | `type.chipValue` (20sp/700), `state.warning`. Server-sent `total_daily_carry_fee`. |
| Subtitle | `[COPY_AGENT:device.carryFee.detailSubtitle]` — "{n} NetBox पर लग रहा है". `type.bodySmall`, text in `#BF360C`. |

**Subset count lives HERE** — inside the drilldown, not the summary bar. This is where the CSP is in explore mode and can process the breakdown.

### 1c.3 Device Rows

Server-ordered list. Sorted by highest accumulated cost first (server decides).

| Property | Value |
|---|---|
| Row height | min 64dp (2-line content) |
| Padding | 14dp horizontal, 10dp vertical |
| Divider | 1dp `stroke.primary` |
| Left accent | 4dp, `state.warning` (all rows here have active carry fee) |

**Line 1:** NetBox ID · state badge · idle days

| Element | Spec |
|---|---|
| ID | `type.cardIdentity` (14sp/600), `text.primary` |
| State badge | Same pill pattern |
| Idle days | `type.bodySmall` (12sp/400), `text.secondary` |

**Line 2:** Daily rate · accumulated · return CTA

| Element | Spec |
|---|---|
| Daily rate | `type.bodySmall` (12sp/400), `state.warning` |
| Accumulated | `type.bodySmall`, `state.warning` |
| Return CTA | Secondary CTA style: `brand.primary` text, `brand.stroke` border, `brand.tint` bg. 32dp height. Right-aligned. |

**Return CTA visibility:** Only on rows where `INITIATE_RETURN` is in `allowed_actions`. Some carry-fee devices may not be returnable (e.g., pre-threshold CUSTODIED). Those rows show cost but no CTA.

**Tap row (outside CTA):** Opens Device Detail for that device.

### 1c.4 Cap Reached Devices

If any device has `cap_reached = true`:

| Element | Change |
|---|---|
| Accumulated | Replaced by `[COPY_AGENT:device.carryFee.capReached]` badge |
| Daily rate | Hidden (fee stopped) |
| CTA | Still visible if returnable |

---

## 1b. Surface 1b — Inventory View (Secondary)

**Entry:** Tap "सभी NetBox देखें" from bottom sheet, or tap overflow link.

**Purpose:** "मेरे पास क्या है?" — fleet distribution, search, audit. Explore surface, not execution surface.

### 1b.1 Full Layout

```
┌─────────────────────────────────────────────┐
│  ‹ वापस                                    │
│                                             │
│  [COPY_AGENT:inventory.title]                │  ← "सभी NetBox"
│                                             │
│ ┌─ Distribution Card ─────────────────────┐ │
│ │  ग्राहक के पास              870         │ │
│ │  मेरे पास                     45         │ │
│ │  ऑर्डर में                      5         │ │
│ │  वापसी में                     12         │ │
│ │  वापस हो गया                   60         │ │
│ │  खराब / गुम                     8         │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─ Filter Pills ──────────────────────────┐ │
│ │  [सभी] [ग्राहक के पास] [मेरे पास] ...  │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│  🔍 NetBox ID खोजें                        │  ← search
│                                             │
│  [Compact device rows — filtered]           │
└─────────────────────────────────────────────┘
```

### 1b.2 Distribution Card

Server sends bucket counts. App renders.

| Bucket | Label key | Color | System states |
|---|---|---|---|
| ग्राहक के पास | `[COPY_AGENT:inventory.bucket.deployed]` | `state.positive` | DEPLOYED |
| मेरे पास | `[COPY_AGENT:inventory.bucket.withMe]` | `state.warning` | CUSTODIED + IDLE |
| ऑर्डर में | `[COPY_AGENT:inventory.bucket.onOrder]` | `state.info` | REQUESTED + APPROVED + DISPATCHED |
| वापसी में | `[COPY_AGENT:inventory.bucket.returning]` | `state.info` | RETRIEVAL_PENDING |
| वापस हो गया | `[COPY_AGENT:inventory.bucket.returned]` | `text.secondary` | RETURNED |
| खराब / गुम | `[COPY_AGENT:inventory.bucket.problem]` | `state.negative` | DAMAGED + LOST + WRITTEN_OFF |

Tap bucket row → filters list below.

### 1b.3 Filter Pills

Same TogglePills pattern as Wallet. Horizontal scroll. Active: `brand.primary` + `text.onBrand`. Inactive: `bg.secondary` + `text.primary`.

### 1b.4 Search

| Property | Value |
|---|---|
| Placeholder | `[COPY_AGENT:inventory.search]` — "NetBox ID खोजें" |
| Behavior | Client-side filter on `netbox_id` |

### 1b.5 Compact Device Rows

| Property | Value |
|---|---|
| Row height | 48dp |
| Content | NetBox ID · state badge · carry fee (if any) |
| Left accent | Same severity mapping |
| Tap | Opens Device Detail |
| No CTA | Action lives in Device Detail. Inventory is for finding. |

---

## 2. Surface 2 — Device Detail

Unchanged from v1.2 LOCKED §2.1–§2.7 except:
- `device.state.deployed` = "ग्राहक के पास" (was "एक्टिव")

---

## 3–8. Action Flows

All unchanged from v1.2 LOCKED §3–§8:
- Surface 3: Return Flow (single)
- Surface 4: Batch Selection + Batch Return
- Surface 5: Condition Report
- Surface 6: Request New NetBox
- Surface 7: Accept Customer Return
- Surface 8: Order Detail

---

## 8a. Post-Action Refresh Rules (All Flows)

**Principle:** The proof of action is not animation. It's the numbers changing.

### 8a.1 Refresh Rule (Mandatory)

After any successful action (return, batch return, condition report, request, accept return, confirm receipt):

1. Navigate back to the originating surface (standard pop)
2. Trigger full server refresh for that surface
3. Re-render ALL dependent elements atomically:
   - Action window cards
   - Summary bar (₹/दिन)
   - Carry fee strip
   - Overflow count
   - Any drilldown headers (Carry Fee Detail) if user re-enters
4. No stale numbers. If ₹ changed, it reflects immediately.
5. No partial updates. Do not patch individual items locally.
6. No animation for card removal. Render the new server state as-is.

### 8a.2 In-Flight Indicator

Between success screen → back → refreshed data, there's a 300-600ms gap. During this gap:

| Property | Value |
|---|---|
| Indicator | Subtle inline text below summary bar: `[COPY_AGENT:device.refreshing]` — "अपडेट हो रहा है" |
| Style | `type.bodySmall` (12sp/400), `text.hint` |
| Duration | Visible until server response arrives |
| Blocking | No. UI is interactive. Indicator is informational only. |
| Disappears | Immediately on data arrival. No fade-out needed. |

### 8a.3 No-Change Guard

Edge case: server hasn't updated yet, or action resulted in no visible state change on this surface.

| Condition | Behavior |
|---|---|
| Refresh returns data identical to pre-action state | Show ephemeral message: `[COPY_AGENT:device.stateUpdated]` — "स्थिति अपडेट हो गई" |
| Duration | 2 seconds, then auto-dismiss |
| Style | Same as in-flight indicator. `text.hint`. Centered below summary bar. |
| Retry | No retry loops. No repeated server calls. One refresh, one render. |

### 8a.4 Carry Fee Detail Consistency

When action originates from Carry Fee Detail (§1c):

- On back: refresh Action Window (Surface 1)
- If user re-enters Carry Fee Detail: refresh header + device list
- Never cache old header. ₹340/दिन → ₹320/दिन and {17} → {16} must update.

### 8a.5 Batch Rule

| Property | Value |
|---|---|
| Server call | One call for entire batch |
| Refresh | One atomic refresh after batch completes |
| Aggregate update | All numbers recomputed in same frame |
| Per-item animation | None. No staggered removal. |

### 8a.6 What NOT to Do

- No local decrement of ₹ or counts (optimistic UI)
- No card removal without server confirmation
- No fade/slide animations for list changes
- No partial list patching
- No retry loops on no-change

---

## 9. Behavioral Invariants (Locked — 28)

| # | Invariant |
|---|---|
| 1 | **Action window = "क्या करना है?"** Carry Fee Detail = "कहाँ कट रहा है?" Inventory = "मेरे पास क्या है?" Three jobs, three surfaces. |
| 2 | **Action window cap = 10.** Server orders. Client caps. |
| 3 | **DEPLOYED excluded from action window.** No action = no attention. |
| 4 | **Server decides membership and order.** App renders. |
| 5 | **Server decides focus.** `is_primary_focus` on one card. |
| 6 | **Nothing between summary bar and first card.** No links. No labels. |
| 7 | **Two access channels only.** System = main flow cards. User-initiated = ⋮ bottom sheet. No third channel (no FAB, no floating buttons). |
| 8 | **Summary = magnitude only.** "₹340/दिन" — no subset count. Breakdown in drilldown. |
| 9 | **Carry fee strip is tappable.** Every number leads to action in one step. |
| 10 | **Carry Fee Detail has return CTAs.** Contextual action. Same component, different entry. |
| 11 | **Return CTA in cost detail only when INITIATE_RETURN in allowed_actions.** Not all bleeding devices are returnable. |
| 12 | **Bottom sheet max 4 items.** Accept return (elevated primary) + request + batch + inventory. No additions without founder approval. |
| 13 | **No "+" in summary bar.** "₹ bleed" + "add more" = contradictory signal. |
| 14 | **Accept return = elevated first item in sheet.** 72dp row, tinted bg, always first. Solves discoverability inside the framework, not outside it. |
| 15 | **Order banner = blue (state.info).** Not green. |
| 16 | **Every cost visible on card.** Carry fee inline, not hidden in drilldown. |
| 17 | **App never computes ₹.** Gateway pre-computes all money values. |
| 18 | **App never computes countdowns.** Server sends time-based values. |
| 19 | **Missing data = "—".** Never ₹0. Never blank. |
| 20 | **Consequence = server-driven.** App maps type to copy key. |
| 21 | **One primary action per device.** Max 1 primary + 1 secondary. |
| 22 | **Variable card height = information.** No normalization. |
| 23 | **Device-scoped outcomes only.** Not wallet total. |
| 24 | **No progress bars.** Cap as text + badge. |
| 25 | **Accent = decision-relevance.** Orange = cost. Red = act + consequence. Grey = none. |
| 26 | **"ग्राहक के पास" not "एक्टिव."** Custody = physical location. |
| 27 | **Batch = separate screen.** Not mode. |
| 28 | **Condition report = structured.** 2 options only. |

---

## 10. Hindi Label Keys — Full Module

### Changed from v2.0

| Key | Old | New | Why |
|---|---|---|---|
| `device.state.deployed` | एक्टिव | ग्राहक के पास | Custody ≠ connection |

### New in v2.1

| Key | Hindi | English | Chars |
|---|---|---|---|
| `device.carryFee.detailSubtitle` | {n} NetBox पर लग रहा है | Accruing on {n} NetBox | 18 |
| `device.carryFee.detailBack` | वापस | Back | 4 |

### New in v2.2 (Bottom sheet subtitles)

| Key | Hindi | English | Chars |
|---|---|---|---|
| `sheet.acceptSub` | ग्राहक से वापस आया | Customer returned | 14 |
| `sheet.requestSub` | और devices मंगवाएं | Order more devices | 15 |
| `sheet.batchSub` | एक साथ कई NetBox वापस | Return multiple at once | 18 |
| `sheet.inventorySub` | distribution · search | Distribution · search | 22 |
| `device.refreshing` | अपडेट हो रहा है | Updating | 14 |
| `device.stateUpdated` | स्थिति अपडेट हो गई | State updated | 16 |

### All v2.0 keys carried forward

87 keys from v2.0 + 2 (v2.1) + 6 (v2.2) = **95 keys total.**

---

## 11. Component Reuse Map

### From v1.2/v2.0 (unchanged)
All existing components carry forward.

### New in v2.1

| Component | Surface | New? |
|---|---|---|
| **CarryFeeStrip** | Summary bar (§1.3) | **Yes** — tappable strip inside summary |
| **CarryFeeDetail** | §1c | **Yes** — cost header + device rows with CTAs |

### New in v2.2

| Component | Surface | New? |
|---|---|---|
| **HeaderActionEntry** | Header bar (§1.6) | **Yes** — icon + label, 32dp height, persistent |
| **NetBoxBottomSheet** | Overlay (§1.6) | **Yes** — 4 items, elevated primary + 3 secondary |

---

## 12. Server Contract

| Field | Type | Used by |
|---|---|---|
| `total_device_count` | int | Summary bar |
| `total_daily_carry_fee` | string (₹) | Summary bar carry fee strip |
| `actionable_count_total` | int | Overflow count |
| `actionable_devices` | ordered array | Action window (client takes first 10) |
| `carry_fee_devices` | ordered array (by cost desc) | Carry Fee Detail (§1c) |
| `carry_fee_device_count` | int | Carry Fee Detail subtitle |
| `all_devices` | paginated array | Inventory view |
| `buckets` | object (6 counts) | Distribution card |
| `is_primary_focus` | boolean per device | Primary focus card |
| `returnable_count` | int | Bottom sheet: batch select visibility |
| `deployed_count` | int | Bottom sheet: accept return visibility |
| `has_active_order` | boolean | Order banner + bottom sheet: request visibility |

---

*NetBox Visual Spec v2.2 FROZEN | March 25, 2026*
*10 surfaces. 95 keys. 28 invariants. Two-channel access. Post-action refresh rules.*
