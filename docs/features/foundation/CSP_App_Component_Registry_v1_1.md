# CSP App — Component Registry & Design System
## Version 1.1

**Extracted from:** Home Visual Spec v2.3 (LOCKED) + Addendum v2.3.1
**Amended by:** Spec Amendment v1 — Card Structure, Delegation Lifecycle, Task Closure (April 9, 2026)
**Status:** Draft — pending freeze
**Scope:** App-level. Shared by all screens. No screen-specific content.

### What changed v1.0 → v1.1

| # | Change | Source |
|---|---|---|
| 1 | Card = 2 lines (identity + context/urgency). CTA line removed. | Amendment v1 §1 |
| 2 | "देखें ›" removed from cards — tappable affordance is visual | Amendment v1 §2 |
| 3 | Update badge (brand circle ●N) on Line 2 right, timestamp on Line 1 right | Amendment v1 §3, refined April 10 |
| 4 | Passive/active card distinction removed — all cards behave identically | Amendment v1 §4 |
| 5 | Auto-dismiss removed — terminal cards stay until CSP acknowledges | Amendment v1 §5 |
| 6 | New §5: CSP Accountability Model (roles, delegation, closure) | Amendment v1 §6-10 |
| 7 | New §2.12: Update Badge Atom (brand circle, WhatsApp pattern) | April 10 |
| 8 | New §2.13: Timeline Highlight Pattern (bg.brandTint for new items) | April 10 |
| 9 | Timeline positioning: above CTA when updates, below when caught up. Capped at 5. | April 10 |

---

## §1 — Token Sheet (Wiom Figma Aligned)

Source: Wiom CA_Design System Figma. All hex values are Wiom actuals + sunlight-safe defaults.

### §1.1 — Color Tokens

**Token naming convention:** Every token has `light` and `dark` variant. v1.0 implements light only. Dark mode = Tier 1 parameter change.

**Brand**

| Token | Light | Figma Source | Usage |
|---|---|---|---|
| `brand.primary` | `#D9008D` | brand/600 | Primary CTA bg, brand accent |
| `brand.secondary` | `#443152` | brand/secondary | Header bg, dark brand surfaces |
| `brand.tint` | `#FFE5F6` | brand/100 | Brand tinted bg, secondary CTA bg |
| `brand.stroke` | `#FFB2E4` | brand/300 | Low emphasis brand strokes |
| `brand.selection` | `#FFCCED` | brand/200 | Selected item bg, card borders |

**Text**

| Token | Light | Figma Source | Sunlight (×0.7) | Usage |
|---|---|---|---|---|
| `text.primary` | `#161021` | neutral/900 | 13.0:1 PASS | Primary content |
| `text.secondary` | `#5C5469` | neutral/700 darkened | 5.0:1 PASS | Labels, hints, secondary info |
| `text.hint` | `#A7A1B2` | neutral/500 | 1.8:1 (decorative only) | Placeholder, disabled. Never for critical info. |
| `text.inverse` | `#FFFFFF` | neutral/white | — | Text on dark/brand backgrounds |
| `text.onBrand` | `#FFFFFF` | pri_cta_fg | 3.4:1 PASS (large) | Text on brand/600 CTA |

Sunlight fix: Wiom neutral/700 (#665E75) scores 4.3:1 in sunlight — fails WCAG AA. Darkened to #5C5469 → 5.0:1. Use #665E75 only in dark mode or on tinted backgrounds.

**Backgrounds**

| Token | Light | Source | Usage |
|---|---|---|---|
| `bg.screen` | `#F5F6F7` | Grayscale/100 | Screen background |
| `bg.surface` | `#FFFFFF` | neutral/white | Card surfaces |
| `bg.secondary` | `#E8E4F0` | neutral/200 | Tertiary backgrounds |
| `bg.disabled` | `#D7D3E0` | neutral/300 | Disabled state backgrounds |
| `bg.brandTint` | `#FFE5F6` | brand/100 | Brand tinted areas |
| `bg.overdue` | `#FFEBEE` | negative tint | Overdue timer strip |
| `bg.urgent` | `#FFF3E0` | warning tint | Urgent timer strip |
| `bg.positive` | `#E8F5E9` | positive/100 | Success backgrounds |
| `bg.negative` | `#FFEBEE` | negative/100 | Error backgrounds |
| `bg.warning` | `#FFF3E0` | warning/200 | Warning backgrounds |
| `bg.caution` | `#FFF8E1` | caution/200 | Caution backgrounds |
| `bg.info` | `#E3F2FD` | info/100 | Info backgrounds |

**State / Semantic Colors**

| Token | Light | Source | Sunlight on white (×0.7) | Usage |
|---|---|---|---|---|
| `state.positive` | `#2E7D32` | positive/600 | 3.6:1 PASS (large) | Success, compliant |
| `state.negative` | `#C62828` | negative/600 | 4.0:1 PASS (large) | Error, overdue |
| `state.warning` | `#BF360C` | sunlight-safe replacement | 3.9:1 PASS (large) | Urgent |
| `state.caution` | `#E65100` | caution/600 | 2.7:1 (on tinted bg only) | Always on `bg.caution`, never on white |
| `state.info` | `#0D47A1` | info/600 | 6.0:1 PASS | Informational |

All state colors used for text must appear at ≥14sp (large text threshold).

**Strokes & Dividers**

| Token | Light | Source | Usage |
|---|---|---|---|
| `stroke.primary` | `#E8E4F0` | neutral/200 | Card borders, dividers |
| `stroke.secondary` | `#D7D3E0` | neutral/300 | Alternative borders, disabled |
| `stroke.focus` | `#352D42` | neutral/800 | Focused state borders |
| `stroke.brand` | `#FFB2E4` | brand/300 | Brand accent strokes |

### §1.2 — Typography Scale

Font: Noto Sans Devanagari / System default (Material 3). Pre-installed on Android.

Devanagari headroom: All line heights include +4dp for matras.
Tracking: All text ≤12sp uses 0.3-0.4sp letter-spacing.
Scale: 12 / 14 / 16 / 20 / 24 / 32 / 40 / 48. No sizes outside this scale.
Weights: 400 (Regular), 600 (SemiBold), 700 (Bold). No weight 500.

**Stacked text rule:** When two text elements stack vertically within a fixed-height component (e.g., 48dp drawer row), use `space.xxs` (2dp) gap between them. The +4dp Devanagari headroom applies to the outer container, not compounded between stacked elements. Note: Brand Guardrails says English is fallback only, but §2.1 specifies Hindi label + English subtitle for drawer rows. Visual Spec is source of truth for layout — show both.

| Token | Size | Weight | Line Height | Tracking | Figma Style | Usage |
|---|---|---|---|---|---|---|
| `type.chipValue` | 20sp | 700 | 32dp (+4) | 0.0sp | T3_20_Bold | Large chip values |
| `type.chipLabel` | 12sp | 600 | 20dp (+4) | 0.3sp | L3_12_Semibold | Chip labels |
| `type.chipState` | 12sp | 600 | 20dp (+4) | 0.3sp | L3_12_Semibold | State labels on chips |
| `type.cardIdentity` | 14sp | 600 | 24dp (+4) | 0.0sp | L2_14_Semibold | Type · #ID · Locality |
| `type.reasonTimer` | 14sp | 600 | 24dp (+4) | 0.0sp | L2_14_Semibold | Merged reason+timer |
| `type.reasonTimerOverdue` | 14sp | 700 | 24dp (+4) | 0.0sp | B2_14→Bold | Overdue merged line |
| `type.cta` | 16sp | 700 | 28dp (+4) | 0.0sp | L1_16_Bold | CTA button labels |
| `type.ctaSecondary` | 14sp | 600 | 24dp (+4) | 0.0sp | L2_14_Semibold | Secondary CTA text |
| `type.body` | 14sp | 400 | 24dp (+4) | 0.0sp | B2_14_Regular | General body text |
| `type.bodySmall` | 12sp | 400 | 20dp (+4) | 0.4sp | B3_12_Regular | Secondary info |
| `type.bannerText` | 14sp | 600 | 24dp (+4) | 0.0sp | L2_14_Semibold | Banner messages |
| `type.batchCount` | 16sp | 700 | 28dp (+4) | 0.0sp | T4_16_Bold | Batch headline |
| `type.batchRow` | 14sp | 400 | 24dp (+4) | 0.0sp | B2_14_Regular | Batch expanded row |
| `type.menuItem` | 16sp | 400 | 28dp (+4) | 0.0sp | L1_16_Regular | Menu drawer items |
| `type.headerTitle` | 16sp | 700 | 28dp (+4) | 0.0sp | T4_16_Bold | Header CSP name |

### §1.3 — Spacing (4dp Grid)

| Token | Value | Usage |
|---|---|---|
| `space.xxs` | 2dp | Dot-to-label gap |
| `space.xs` | 4dp | Icon-to-text, tight inline |
| `space.sm` | 8dp | Between cards, chip internal |
| `space.md` | 12dp | Card content padding |
| `space.lg` | 16dp | Screen horizontal margin |
| `space.xl` | 20dp | Strip horizontal padding |

### §1.4 — Elevation & Borders

Tonal elevation (budget GPU constraint). No shadows except menu drawer and modals.

| Level | Usage | Treatment |
|---|---|---|
| 0 | Screen bg | `bg.screen` |
| 1 | Cards, chips | `bg.surface`, 1dp border `stroke.primary` |
| 2 | Banners, header | `brand.secondary` for header. Banners use severity bg. |
| 4 | Menu drawer | Shadow: `0dp 4dp 12dp rgba(22,16,33,0.25)` (purple-tinted) |

| Token | Value | Usage |
|---|---|---|
| `radius.card` | 12dp | All cards |
| `radius.chip` | 6dp | Assurance chips |
| `radius.cta` | 16dp | CTA buttons |
| `radius.dialog` | 24dp | Bottom sheets, action sheets (top corners only) |
| `border.accentWidth` | 4dp | Left accent border on cards |

### §1.5 — Figma Component Notes

| Component | Figma Value | Note |
|---|---|---|
| Header icon size | 48dp | Wiom standard. Not 24dp icon + 48dp tap target. |
| Input field bg | `#FAF8FC` | Warm purple-tinted. For action sheet fields. |
| Input field border | `#D7D3E0` | Normal. Focused = brand/600. Error = negative/600. |
| Dialog bg | `#F7F5FA` | Warm surface. For bottom sheets / action sheets. |
| Dialog radius | 24dp | Rounder than cards (12dp). |
| Dialog shadow | `0px 2px 10px rgba(0,0,0,1)` | Dialogs use real shadows (modal exception). |

---

## §2 — Shared Components

### §2.1 — Header

```
┌──────────────────────────────────────────┐  48dp, #443152 bg, NO shadow
│ [☰]  CSP Name · Admin          [🔔 2]   │
└──────────────────────────────────────────┘
```

| Element | Spec |
|---|---|
| Height | 48dp |
| Background | `brand.secondary` — no shadow, 1dp bottom border `stroke.primary` |
| Hamburger | Left, 16dp from edge, 48dp icon, 48×48dp tap target |
| CSP name | `type.headerTitle`, `text.inverse`, max 180dp truncated |
| Permission | `· [role_label]`, rgba(255,255,255,0.6), 12sp/600 |
| Bell | Right, 16dp from edge, 48dp icon, 48×48dp tap target |
| Unread badge | 14×14dp circle, `state.negative` bg, 10sp white bold, max "9+" |

**Menu Drawer:** Left-side, 260dp wide, overlay with scrim. CSP name + ID + permission in header. 48dp rows, 24dp icon + Hindi label + English subtitle. Support fixed at bottom, separated by divider + 8dp gap.

### §2.1.2 — Drawer Module Header

For screens navigated to from the drawer (Wallet, NetBox, etc.). Distinct from the Home header (§2.1) which has hamburger + bell.

```
┌──────────────────────────────────────────┐  48dp, #443152 bg (brand.secondary)
│ [←]  Module Title                        │
└──────────────────────────────────────────┘
```

| Element | Spec |
|---|---|
| Height | 48dp |
| Background | `brand.secondary` (#443152) — consistent with Home header |
| Bottom border | 1dp `stroke.primary` |
| Back arrow | Left, 16dp from edge, 24dp icon, 48×48dp tap target, `text.inverse` |
| Title | `type.headerTitle`, `text.inverse`, left of center |

Back arrow navigates to previous screen (Home). Every drawer module screen must include this header. Sub-screens within a module (e.g., Wallet → Transaction History) also use this header with the sub-screen title.

---

### §2.2 — Primary CTA Atom

| Property | Value |
|---|---|
| Background | `brand.primary` (#D9008D) |
| Text | `type.cta` (16sp/700), `text.onBrand` (#FFFFFF) |
| Border radius | `radius.cta` (16dp) |
| Padding | 12dp vertical, 16dp horizontal |
| Height | ~52dp (content-hugging: 12+28+12) |
| Disabled bg | `text.hint` (#A7A1B2) |

### §2.3 — Secondary CTA Atom (filled, NOT text-only)

| Property | Value |
|---|---|
| Background | `brand.tint` (#FFE5F6) |
| Text | `type.ctaSecondary` (14sp/600), `brand.primary` (#D9008D) |
| Border | 1dp `brand.stroke` (#FFB2E4) |
| Border radius | `radius.cta` (16dp) |
| Padding | 12dp vertical, 16dp horizontal |

### §2.4 — Card Container

| Property | Value |
|---|---|
| Background | `bg.surface` |
| Border radius | `radius.card` (12dp) |
| Border | 1dp `stroke.primary` |
| Elevation | Level 1 (tonal) |
| Horizontal margin | `space.lg` (16dp) |
| Internal padding | 12dp |
| Inter-card gap | 10dp |
| Left accent | 4dp width — color driven by `timer_state` (§4) |
| Tap | Entire card is tappable → opens drilldown. Ripple effect on press. |

**Card structure — 2 lines only:**

```
┌─[4dp accent]────────────────────────────────────────┐
│  [icon] Type · #ID · Locality              2:30 PM  │  ← Line 1: Identity + timestamp
│  context · urgency                              ●3  │  ← Line 2: Reason+timer + badge
└─────────────────────────────────────────────────────┘
```

**Line 1 — Identity + Timestamp:**
- Type icon (per §2.8), 18dp, `text.secondary`
- `typeLabelHi · #taskId · locality` in `type.cardIdentity`
- Locality truncates first if width constrained. Icon and ID never truncate.
- Timestamp right-aligned: `lastUpdateTime`, `type.bodySmall`, `text.secondary`. Shown only when `update_count > 0`.

**Line 2 — Context + Urgency + Badge:**
- Single line from server-sent `reason_display_template`. Formula depends on who holds the ball:

| Ball with | Formula | Example |
|---|---|---|
| CSP | `[action] · [time context]` | व्यक्ति चुनें · कल 3-5 PM |
| Executor | `[who] · [deadline]` | राजेश कर रहा है · 2 घंटे बाकी |
| Customer | `[who's blocking]` (no timer) | ग्राहक चुन रहा है |
| System | `[system status]` (no timer) | जाँच हो रही है |
| Done | `[outcome]` | ✓ ठीक हो गया |

**Rule: when CSP must act, action comes first, time context second.** CSP reads left to right — "what do I do" before "when."
- Update badge right-aligned: brand-colored circle (per §2.12). Shown only when `update_count > 0`.
- When `update_count = 0`: no timestamp, no badge. Clean card.
- Badge resets to 0 when CSP opens drilldown (acknowledgement).
- 3 visual treatments by `timer_state`:

| State | Style | Background |
|---|---|---|
| `normal` | `type.reasonTimer`, `text.primary` | None |
| `urgent` | `type.reasonTimer`, `state.warning` | `bg.urgent` full-width strip |
| `overdue` | `type.reasonTimerOverdue`, `state.negative` | `bg.overdue` full-width strip |

**No CTA on card. No "देखें ›". No passive/active distinction. No auto-dismiss.**

All cards behave identically: display 2 lines, tap anywhere opens drilldown. Every action requires context available only in the drilldown — no task action in this app is deterministic (single-tap, no decision needed).

**Terminal state transition (RESOLVED, RECLASSIFIED):**
- Card stays on feed with badge until CSP opens drilldown (acknowledgement = opening)
- On exiting drilldown → card is removed from feed immediately
- Two paths to acknowledgement:
  - **CSP was outside (executor completed):** Card shows on feed with `✓ ठीक हो गया ●N`. CSP taps → sees details → goes back → card gone.
  - **CSP was inside (self-completed):** Work module completes → drilldown shows confirmation → CSP goes back → card gone. No extra step — being inside during resolution IS the acknowledgement.

### §2.5 — Banner Component

Single generic component. Renders from schema: `{ type, severity, text_hi, text_en, color, dismissible }`.

Max 1 visible. Server resolves conflicts — client never chooses which banner to show.

| Property | Value |
|---|---|
| Height | 44dp min |
| Margin | 12dp horizontal, 4dp top |
| Left accent stripe | 3dp, color from severity map |
| Icon | 18dp, severity-dependent |
| Text | `type.bannerText`, severity text color |
| Dismiss | 24dp tap, only if `dismissible: true` |

**Severity map:**

| Severity | bg | text | icon |
|---|---|---|---|
| `warning` | `bg.warning` | `state.warning` | `state.warning` |
| `info` | `bg.info` | `state.info` | `state.info` |
| `critical` | `bg.negative` | `state.negative` | `state.negative` |

### §2.6 — Toast Component

| Property | Value |
|---|---|
| Position | Bottom of screen, above safe area |
| Duration | 2 seconds, auto-dismiss |
| Background | `bg.secondary` (#E8E4F0) |
| Text | `type.body` (14sp/400), `text.primary` |
| Max | 1 toast. New replaces previous. |

### §2.7 — ACTION_SHEET Container

| Property | Value |
|---|---|
| Background | `#F7F5FA` (dialog bg) |
| Radius | `radius.dialog` (24dp, top corners only) |
| Drag handle | 36dp × 4dp, `stroke.secondary`, centered, 12dp from top |
| Overlay | 40% black on content behind |
| Dismiss | Tap overlay, swipe down, or back gesture |
| Confirm CTA | Primary CTA atom. Disabled until required input provided. |

Reusable across all modules. Module specs define the content inside it.

### §2.8 — Type Icons (Task Identity)

| Task Type | Icon | Size | Color |
|---|---|---|---|
| Install | `home` (filled) | 18dp | `text.secondary` |
| Restore | `build` (filled wrench) | 18dp | `text.secondary` |
| NetBox | `router` (filled) | 18dp | `text.secondary` |
| Renewal | `autorenew` (filled) | 18dp | `text.secondary` |

All type icons use `text.secondary`. Urgency is carried by the accent border (timer-driven per §4), not the icon color.

### §2.9 — StateIcon Component (for state chips)

| State | Icon | Size | Color |
|---|---|---|---|
| COMPLIANT | ✓ (check) | 24dp | `state.positive` |
| AT_RISK | ⚠ (warning triangle) | 24dp | `state.warning` |
| NON_COMPLIANT | ✗ (cross) | 24dp | `state.negative` |
| RECOVERY | ↑ (arrow up) | 24dp | `state.info` |

Shape carries meaning without color (colorblind safe, sunlight safe).

### §2.10 — Empty States

| State | Treatment |
|---|---|
| No tasks | Title + subtitle. Neutral, no emotion, no icon. |
| First time | Welcome title + subtitle. |
| Loading | Shimmer skeleton, 3 cards. No text. |
| Error | Title + subtitle + retry button. |
| Offline | Opacity 0.96 on screen + offline banner. Content visible, CTAs work (queued). |

### §2.11 — Drilldown Types

Two distinct drilldown patterns. The deciding factor: **does the drilldown have any CTA, action sheet, or interactive flow?**

| Type | Trigger | Content | Navigation | Example |
|---|---|---|---|---|
| **Read-only drilldown** | Chip tap | Data display, ▸/▾ blocks, zero CTAs | Bottom sheet ~85% height | Assurance chip drilldowns (connections, earnings, quality, exposure) |
| **Action drilldown** | Card body tap | Has CTAs, action sheets, proof flows, exit links | Full screen with ModuleHeader (§2.1.2) + back arrow | Install drilldown, Restore drilldown |

**Rule:** If a drilldown contains ANY CTA, action sheet, or interactive flow → full screen navigation, not a bottom sheet. Bottom sheets are strictly read-only. This is mechanical — check for CTAs, decide navigation type. No judgment needed.

**Why:** Bottom sheets are dismissible by swipe/tap overlay. Action surfaces with CTAs (dispatch, slot proposal, guided proof) cannot be accidentally dismissed mid-flow. Full screen with explicit back arrow prevents data loss.

**Post-action behavior in action drilldown:**
- After any action (submit slots, assign executor, resolve, diagnose), **CSP stays inside the drilldown.** Action sheet closes → drilldown re-renders with updated state → CSP presses back when ready.
- **No auto-navigation back to feed.** Exception: Exit action removes the card, so drilldown navigates back (nothing to stay in).
- **Drilldown observes live task state** — not a snapshot. After morph, drilldown re-renders immediately.
- This matches WhatsApp pattern: act inside → see result inside → leave when you choose.

### §2.12 — Update Badge Atom

WhatsApp-style unread count circle. Used on task card Line 2 right-aligned.

| Property | Value |
|---|---|
| Shape | Circle (`CircleShape`) |
| Min width | 22dp |
| Height | 22dp |
| Background | `brand.primary` (#D9008D) |
| Text | White (#FFFFFF), 11sp, Bold, centered |
| Horizontal padding | 4dp (accommodates "9+") |
| Max display | "9+" (values > 9 show "9+") |
| Position | Right-aligned on Line 2 of task card |
| Visibility | Shown only when `update_count > 0` |

### §2.13 — Timeline Highlight Pattern

Signals "this is new information" inside drilldown timeline. NOT urgency, NOT action.

| Property | Value |
|---|---|
| New item background | `bg.brandTint` (#FFE5F6) — full row |
| Old item background | None (transparent) |
| Highlight count | First N items (N = `update_count`) in reversed (latest-first) timeline |
| Disappears | After CSP opens drilldown — badge resets, next open shows no highlights |

**Color hierarchy (no overlap):**

| Layer | Color | Signal |
|---|---|---|
| Urgency (card border + Line 2) | Red / Amber | "How urgent" |
| CTA (drilldown button) | Brand pink | "Do this" |
| Timeline highlight | `bg.brandTint` (soft tint) | "This is new" |

**Timeline positioning in drilldown:**

| Condition | Position | State | Header |
|---|---|---|---|
| `update_count > 0` | **Above CTA** (top of drilldown) | Expanded | "इतिहास (N नए)" |
| `update_count = 0` | **Below CTA** (bottom of drilldown) | Collapsed | "इतिहास" |

**Timeline always present** if entries exist — never removed. When caught up, it collapses to bottom.

**Cap:** Max 5 items visible. If more exist, show "और देखें (N और)" link in `brand.primary`, `type.bodySmall`. Tap expands inline. New (highlighted) items always shown regardless of cap.

**Order:** Latest event first (reversed chronological).

### §2.14 — Navigate Chevron Atom

Navigation disclosure — "tap this row to go to a new screen/sheet."

| Property | Value |
|---|---|
| Icon | `Icons.Filled.ChevronRight` |
| Size | **20dp** (Material 3 dense density) |
| Default color | `text.hint` |
| Urgent color | `state.warning` (when tapping reveals urgent/delayed action) |
| Branded color | `brand.primary` (only in wallet/branded feature row headers) |
| Position | Trailing end of row (right side in LTR) |
| State layer | Material 3 ripple (automatic with `.clickable()` on parent row) |

**Hard rule: chevron shown = row MUST have `.clickable()` modifier.**
- Chevron without click handler is a visual lie.
- If the destination is ambiguous (no single deterministic target), do NOT show a chevron. Use a text-only link or no affordance at all.
- If `hasActiveTask` or equivalent condition is false → hide the chevron entirely (don't show it disabled).

**Material 3 context:** This follows Material 3's list trailing icon pattern for navigation. 20dp is the "dense" size — chosen for Wiom's tight row layouts on budget phones. Not 24dp (standard) which crowds the 14sp row content.

### §2.15 — Expand Disclosure Atom

Expand-in-place disclosure — "tap to reveal more content in the same sheet/drilldown." Used in `DrilldownBlock` for collapsible sections.

| Property | Value |
|---|---|
| Container | Circle (`FilledTonalIconButton`) |
| Container size | **40dp** (Material 3 standard tap target) |
| Container color | `bg.secondary` (`#E8E4F0`) — WhatsApp video call pattern |
| Icon | `Icons.Filled.ExpandMore` (rotated 180° when expanded) |
| Icon size | 20dp |
| Icon color | `text.secondary` |
| Rotation animation | 180° over 200ms ease-in-out when toggling |
| State layer | Material 3 ripple (automatic on `FilledTonalIconButton`) |
| Position | Trailing end of collapsible section header |

**Why a circle instead of plain chevron:** WhatsApp uses a circular chevron button in its video call participant list expand/collapse. This is a familiar pattern for Indian semi-urban users who heavily use WhatsApp. The circle also makes the tap target obvious and distinct from navigation chevrons.

**Why not Unicode `▸`/`▾` (previous implementation):**
- Unicode glyphs don't scale with system font settings
- Inconsistent rendering across Android versions / font fallbacks
- Screen readers read literal Unicode names (e.g., "small triangle right"), not "expand"
- No ripple/state layer — tap feedback is missing
- No rotation animation — abrupt swap from one character to another

**Distinction from §2.14 Navigate Chevron:**

| | §2.14 Navigate | §2.15 Expand |
|---|---|---|
| Purpose | Go to new screen/sheet | Reveal content in same sheet |
| Shape | Plain icon (no container) | Circular button |
| Size | 20dp icon | 40dp container, 20dp icon |
| Material 3 icon | `ChevronRight` | `ExpandMore` (rotated for expanded state) |
| Animation | None (on tap, screen transitions) | 180° rotation on toggle |

### §2.16 — Ripple and State Layers

All tappable elements MUST show Material 3 ripple on press. This is automatic behavior — no code needed beyond using the correct Compose primitives.

**Automatic ripple sources:**
- Any composable with `.clickable { ... }` modifier
- `Button`, `IconButton`, `FilledTonalIconButton`, `TextButton`, `OutlinedButton`
- `Card { ... }` with `onClick` parameter
- `ListItem` with `modifier = Modifier.clickable { ... }`

**Hard rule: if it looks tappable, it MUST have one of the above.** Pink text (`brand.primary`) without a `.clickable()` ancestor is a bug.

**Ripple color:** Uses Material 3 default (`onSurface` at 12% alpha). No custom override at this time. Future enhancement: branded pink ripple via `LocalRippleConfiguration` — requires design approval.

**Sunlight visibility:** Default Material ripple can be weak on budget phones in direct sunlight. Mitigation: rely on state-layer + row elevation change on press, not just ripple alone. Branded ripple can be considered if field testing shows feedback is insufficient.

### §2.17 — SectionHeader Atom

Shared, non-collapsible section label used to delineate groupings of content within drilldowns. Composable: `core/common/composables/SectionHeader.kt`.

**Visual:**

```
━━━ [icon] Title ━━━━━━━━━━━━━━━━━━━━━━━━
```

12dp horizontal line on the left, optional leading icon, title text, long horizontal line extending to the right edge. Below: 8dp spacer.

| Property | Value |
|---|---|
| Left line width | 12dp |
| Right line | `weight(1f)` — extends to end |
| Line color | `stroke.primary` (#E8E4F0) |
| Line thickness | 1dp |
| Title typography | `type.batchCount` (16sp/700) |
| Default title color | `text.primary` (override via `titleColor` param) |
| Leading icon | Optional composable passed via `leadingIcon` parameter |
| Gap icon → title | 4dp (xs) |
| Gap title → right line | 8dp (sm) |
| Bottom spacer | 8dp (sm) |

**API:**

```kotlin
@Composable
fun SectionHeader(
    title: String,
    titleColor: Color = WiomColors.textPrimary,
    leadingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
)
```

**When to use:**

- Non-collapsible content that needs a labelled group boundary
- An umbrella label above multiple `DrilldownBlock`s that share a theme (e.g. "पूरी जानकारी" above Quality's 4 domain blocks)
- Custom non-collapsible groupings in drilldowns

**When NOT to use:**

- Content already wrapped in a `DrilldownBlock` (which has its own built-in header with title, state icon, and expand affordance)
- Single-group content where no grouping label adds value

**Distinction from DrilldownBlock:**

| | `SectionHeader` | `DrilldownBlock` |
|---|---|---|
| Collapsible | No | Yes |
| Header affordance | Decorative (lines + label) | Interactive (expand chevron) |
| State icon | Optional (via `leadingIcon`) | Built-in (`stateIcon` param) |
| Use for | Group label above multiple items | Single collapsible content block |
| Pattern signal | "This is a section" | "This is a collapsible block" |

**Rule — don't double-label:** A `DrilldownBlock` already has its own header. Do not wrap it with a `SectionHeader` unless multiple `DrilldownBlock`s share an umbrella theme.

**Current usage:**
- Install drilldown — `drilldown.location_section`, `drilldown.schedule_section`, `drilldown.executor_section`, `drilldown.contact_section`
- Restore drilldown — same section labels + `drilldown.proof_section`, `drilldown.status_section`
- Quality drilldown — `quality.primary.sectionHeader` (with Warning icon), `quality.domains.sectionHeader` ("पूरी जानकारी" — umbrella above 4 domain blocks), `quality.recovery.sectionHeader` (with RECOVERY state icon)

**Not used in:** Connections, Earnings, Exposure drilldowns — each of their top-level sections is already a `DrilldownBlock`.

### §2.17.1 — DrilldownBlock title style override

`DrilldownBlock` accepts optional `titleStyle` and `titleColor` parameters (defaults: `batchCount` + `textPrimary`). This allows a caller to subordinate the block title when the block itself is context rather than the primary payload.

**Current usage:**

- **Default (all drilldowns except Quality domains):** `titleStyle = batchCount` (16sp/700), `titleColor = textPrimary`. Block is the primary content.
- **Quality domain blocks (II/SS/SR/CE):** `titleStyle = cardIdentity` (14sp/600), `titleColor = textSecondary`. Block is context; metrics inside it are the primary payload.

**Typography hierarchy (Quality drilldown):**

| Element | Size | Weight | Color | Purpose |
|---|---|---|---|---|
| Section header ("ध्यान देने वाली चीज़ें") | 16sp | 700 | `text.primary` | Anchor — highest |
| Metric label ("Uptime") | 14sp | 600 | `text.primary` | Decision layer — what to fix |
| Domain header ("Service Stability ⚠ 1/2") | 14sp | 600 | `text.secondary` | Context — same size/weight as metric, lighter color creates subordination |
| Metric detail ("93.1% (लक्ष्य ≥95%)") | 12sp | 400 | `text.secondary` | Supporting info |
| Duration label ("लंबे समय से खराब") | 12sp | 400 | `state.warning` (SUSTAINED) / `text.hint` (RECENT) | Urgency signal |

**Key principle:** Same size + weight + differing color = visual subordination without adding a third font size. Metric label (`text.primary`) and domain header (`text.secondary`) are the same 14sp/600 — color alone creates the hierarchy.

**Rule — don't override by default:** Only override `titleStyle`/`titleColor` when the block is context rather than payload. In Earnings/Exposure/Connections/Install/Restore, blocks ARE the payload — leave defaults unchanged.

### §2.18 — Text Link Convention (clickable Text outside button containers)

Text that is clickable but NOT inside a button container (no filled/outlined button surface, just `Text` with `.clickable`) uses **`brand.primary`** (#D9008D) as its color. This is the Wiom pink — the convention for "this word is tappable" across the app.

**Applies to:**
- Cross-links between drilldowns (e.g., "देखें क्या सुधारना है →", "Quality ठीक करो → देखें")
- Eligibility "See more" style links ("Bonus के लिए eligible हो — Earnings देखें")
- In-drilldown navigation text (e.g., "सब लेन देन" link in wallet)
- Support contact text links ("Wiom team से बात करें") when they become tappable
- Any `Text` with a `.clickable { }` modifier and no button chrome

**Does NOT apply to:**
- Buttons (already have their own brand-colored backgrounds via `WiomPrimaryCta` / `WiomSecondaryCta`)
- Semantic state text (e.g., "0 metrics अभी खराब नहीं हैं" in green = `statePositive`) — color conveys state, not interactivity
- Section header colors that match a state icon (e.g., Recovery block header colored `stateInfo` to match the RECOVERY state semantic)
- Informational strips (e.g., "Deposit सिर्फ़ NetBox collateral है..." uses `stateInfo` because it's describing info, not inviting a tap)

**Rule — if `.clickable { }`, use `brand.primary`. If no `.clickable { }`, semantic color.**

**Token:** `WiomColors.brandPrimary` (#D9008D)
**Typography:** Preserve the base typography of surrounding text (`body` / `bodySmall` as appropriate). Do NOT underline — color alone signals interactivity.

**Sunlight visibility:** Brand pink on white bg = 4.6:1 contrast — passes WCAG AA for large text. Body (14sp) borderline, acceptable.

**Validation check (add to drilldown build gate):** All `Text(..., modifier = Modifier.clickable { ... })` composables outside button wrappers must use `color = WiomColors.brandPrimary`. Run via grep:
```bash
grep -rn 'Modifier\.clickable' feature/ --include="*.kt" -A 3 | grep -B 2 'color = WiomColors\.state' && echo "FAIL: state color on clickable text — use brandPrimary" || echo "PASS"
```

**Why not underline:** Underlining on Android Compose text is visually heavy and competes with the color signal. Brand pink on its own is a distinctive cue in the Wiom palette (no other element uses this exact color at small text size).

**Why not `state.info` (blue):** Blue is the Material Design default for links. But this app uses brand color consistently across all CTAs (primary buttons, secondary CTAs, section accents). Using blue for text links only would introduce a second "interactive" color system — visually fragmenting the app's affordance language. One color for "tap me" = less cognitive load.

---

## §3 — Rendering & Accessibility

### §3.1 — Sunlight Contrast

Budget Android screens lose ~30% perceived contrast in direct sunlight. All color pairs must pass after ×0.7 degradation.

`effective_contrast = lab_contrast × 0.7 ≥ WCAG_AA_threshold`

| Pair | Sunlight (×0.7) | Threshold | Verdict |
|---|---|---|---|
| `text.primary` on `bg.surface` | 12.7:1 | 4.5:1 | PASS |
| `text.secondary` on `bg.surface` | 5.0:1 | 4.5:1 | PASS |
| `state.negative` on `bg.surface` | 4.0:1 | 3.0:1 (large) | PASS |
| `state.warning` on `bg.surface` | 3.9:1 | 3.0:1 (large) | PASS |
| `text.onBrand` on `brand.primary` | 3.4:1 | 3.0:1 (large) | PASS |
| `brand.primary` on `brand.tint` | 2.9:1 | 3.0:1 (large) | **BORDERLINE** (border compensates) |

### §3.2 — Devanagari Rendering

All line heights include +4dp headroom for Devanagari matras. Prevents clipping on budget device text renderers.

### §3.3 — Letter-Spacing for Small Text

All text ≤12sp uses 0.3-0.4sp tracking. Improves scan speed on low-DPI, legibility in motion, character discrimination in Devanagari conjuncts.

### §3.4 — Screen Reader

| Element | Description Pattern |
|---|---|
| Hamburger | `[a11y.menuOpen]` |
| Bell | `[a11y.notifications]` with dynamic count |
| Chip | `{label}: {value}. [a11y.chipTapHint]` |
| Task card | 2-stop focus: (1) Identity line with update count, (2) Context+urgency line. Tap opens drilldown. |

**"Never color alone" rule:** Every status indicator pairs color + text label. No information conveyed by color alone.

### §3.5 — Tonal Elevation

Budget GPUs handle surface tint faster than shadow blur. All elevation uses tonal overlay. Exceptions: menu drawer shadow, dialog/bottom sheet shadows.

### §3.6 — Dark Mode Architecture (Reserved)

Every token has dark variant defined but not active. v1.0 = light only. Activation = Tier 1 parameter change (swap resolution target).

---

## §4 — Accent Border Rules

Accent border color is driven by `timer_state` (urgency), not task type. Task type identity is carried by the icon (§2.8).

| Timer State | Accent Color |
|---|---|
| `overdue` | `state.negative` (#C62828) |
| `urgent` | `state.warning` (#BF360C) |
| `normal` | `accent.default` = `#D7D3E0` (neutral/300) |

**Rationale:** Accent communicates urgency (what needs attention NOW). Icon communicates task type (what kind of task). A RESOLVED Restore card gets grey accent because urgency is over, even though the Restore icon stays red (§2.8 — Restore is inherently urgent by definition). This was changed from type-based accent because a red accent on "ठीक हो गया" contradicted the content.

---

## §5 — CSP Accountability Model

Foundation-level reference. All task flows (Install, Restore, NetBox) follow this model.

### 5.1 Roles

| Actor | Responsibility |
|---|---|
| **Executor** | Does the physical work (install, restore). Can be CSP (self) or a team member. |
| **System** | Monitors progress, sends reminders to executor, verifies completion, closes tasks. |
| **CSP** | Assigns executor, intervenes on failure (change executor), acknowledges completion. |

### 5.2 Key principles

1. **CSP is the accountable agent.** Delegating work to an executor does not reduce urgency or accountability. Timer pressure stays on CSP regardless of who is executing.

2. **System monitors, not CSP.** Reminding the executor is the system's job (auto-nudges, notifications). CSP does not micromanage.

3. **CSP's only intervention is structural** — change the person doing the work. This exists because silent failures (executor abandoned job, phone off, no-show) are not detectable by the system. Change executor is available in drilldown at all times during delegation — not gated by time or escalation.

4. **CSP does not close tasks.** Task closure is determined by:
   - **Install:** Customer gives OTP → system confirms → task closed
   - **Restore:** System runs proof checks (device event, system check, customer confirm) → pass → task closed

5. **CSP acknowledges, not approves.** Completed tasks stay on feed until CSP opens drilldown. This is awareness, not a gate. Card is removed immediately when CSP exits the drilldown. Two paths: (a) CSP was outside → taps card → sees details → back → gone. (b) CSP was inside during completion → back → gone.

### 5.3 Delegation lifecycle (card states)

When CSP assigns a non-self executor, the card enters delegation states. These apply to both Install and Restore.

| State | Line 2 (context · urgency) | timerState |
|---|---|---|
| DELEGATED_NOT_STARTED | `[executor_name] को दिया · [timer]` | NORMAL → escalates with time |
| DELEGATED_IN_PROGRESS | `[executor_name] कर रहा है · [timer]` | NORMAL → escalates with time |
| DELEGATED_OVERDUE | `[executor_name] से नहीं हुआ · [delay]` | OVERDUE |

Executor sub-states collapse for CSP view:

| Executor reality | CSP sees on card |
|---|---|
| Not started yet | `[name] को दिया · timer` |
| Started / working | `[name] कर रहा है · timer` |
| Stuck / overdue | `[name] से नहीं हुआ · delay` |
| Completed | Transitions to VERIFICATION_PENDING |

Visual urgency during delegation is identical to self-execution: left border, Line 2 text color, Line 2 background — all driven by `timerState`.

### 5.4 Unified end transition

Install and Restore have different work processes but the same end transition:

```
Work completed (by self or executor)
    │
    ▼
VERIFICATION_PENDING    Line 2: "जाँच हो रही है"
    │                   timerState: NORMAL
    │                   Card: tappable → drilldown shows verification status
    │
    ├──→ Verified       Line 2: "✓ ठीक हो गया" — stays until CSP acknowledges
    │
    └──→ Failed         Card gets new context, bounces back to CSP
```

The work module itself (Install steps vs Restore proof flow) is a black box to the feed. Card just tracks: assigned → in progress → done → verified → acknowledged.

### 5.5 Card schema fields

**Removed from card schema (v1.0 → v1.1):**

| Field | Reason |
|---|---|
| `ctaLabelKey` | No CTAs on card |
| `execution_mode` | Everything is drilldown |
| `isPassive` | No active/passive distinction |
| `autoDismiss` | Nothing auto-dismisses |
| `dismissAfterSeconds` | Nothing auto-dismisses |
| `view_hint` ("देखें ›") | Redundant — all cards tappable |

**Added to card schema (v1.1):**

| Field | Type | Source | Purpose |
|---|---|---|---|
| `update_count` | int | Server-sent | Drives badge circle (§2.12) on Line 2 right. **Server manages this — app never increments or resets locally.** App sends `is_acknowledged` → server decides whether to reset. |
| `last_update_time` | string | Server-sent | Timestamp on Line 1 right (e.g. "2:30 PM"). Shown only when `update_count > 0`. |
| `executor_name` | string (nullable) | Server-sent | Executor name for Line 2 delegation context |
| `is_acknowledged` | boolean | Client-sent on drilldown open | Tells server CSP has seen this card. Server resets `update_count` for this card. If CSP is inside when a state change happens, server knows (ack was sent) → does not increment count for that change. |

**Added to timeline schema (v1.1):**

| Field | Type | Source | Purpose |
|---|---|---|---|
| `timeline[].is_new` | boolean | Server-sent | Marks which timeline events are new (highlighted with `bg.brandTint`) |

---

*CSP App — Component Registry & Design System v1.1*
*App-level. Shared by all screens. Extracted from Home Visual Spec v2.3 + Addendum v2.3.1.*
*Amended: April 9, 2026 — Card structure, delegation lifecycle, task closure.*
