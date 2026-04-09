# Wiom CSP App — Brand Guardrails v1.1

**Date:** March 22, 2026
**Status:** LOCKED — applies to all app surfaces.
**Scope:** CSP App + Technician App. Does NOT govern marketing, website, or customer app (separate brand docs).
**Precedence:** For Home screen, the Visual Spec v2.3 is the authoritative source for color tokens, typography, radius, and elevation values. This document governs icon rules, visual don'ts, and style principles that the spec doesn't explicitly cover. Where they conflict, Visual Spec wins.

---

## Brand Colors (from Home Spec v2.3 — Wiom Figma aligned)

| Usage | Token | Value | Rule |
|---|---|---|---|
| Primary brand / CTA bg | `brand.primary` | `#D9008D` | Primary action surfaces only. Not for decoration. |
| Header / dark surfaces | `brand.secondary` | `#443152` | Header bg. Never used for text on white. |
| Brand tint / secondary CTA bg | `brand.tint` | `#FFE5F6` | Light brand tinted areas. Secondary CTA background. |
| Brand strokes | `brand.stroke` | `#FFB2E4` | Low emphasis brand borders. Secondary CTA border. |
| Selection / card borders | `brand.selection` | `#FFCCED` | Selected item bg, plan card borders. |
| Screen background | `bg.screen` | `#F5F6F7` | Never pure white (#FFFFFF is card surface only). |

**No additional brand colors without founder approval.** The system is intentional. Adding "just one more accent" breaks the system.

---

## Icon Rules

| Rule | What it means |
|---|---|
| **Flat only. No 3D. No gradients. No shadows on icons.** | Icons are functional, not decorative. They guide — they don't impress. |
| **Single-weight outline style** | Use one icon family consistently. Recommended: Material Symbols Outlined (400 weight) — pre-installed on Android, Hindi-friendly, well-maintained. |
| **Sizes: 24dp standard, 20dp compact, 18dp inline, 48dp header** | 24dp for task feed icons. 48dp for header icons (hamburger, bell) per Wiom Figma. No other sizes. |
| **Color: `text.primary` or `text.secondary` only** | Icons never use brand color, state color, or accent color. Exception: notification bell badge uses `state.negative` (#C62828). |
| **No emoji as icons** | The JSX prototype uses emoji (☰, 🔔, ⚠️) as placeholders. Production uses icon font glyphs. |
| **No custom-designed icons for v1** | Use the chosen icon set. If a needed icon doesn't exist in the set, use the closest match. Custom icon design is a v2 luxury. |

**Recommended icon set:** Material Symbols Outlined, 400 weight, rounded terminals. Available as Android font. Zero APK size cost. Covers every icon this app needs (menu, notifications, chevron, expand, collapse, check, warning, error, install, restore, device, wallet, team, support, profile, policies).

---

## Typography Rules

| Rule | What it means |
|---|---|
| **Noto Sans Devanagari only** | Pre-installed on Android. No web fonts. No custom fonts. No APK bloat. |
| **Hindi is always primary** | Every label renders Hindi first. English is fallback only — shown if Hindi string is missing from schema (infrastructure error, not design choice). |
| **No ALL CAPS in Hindi** | Devanagari doesn't have uppercase. ALL CAPS in English CTAs (e.g., "CLAIM") looks aggressive. Use sentence case: "Claim" / "स्वीकार करें". |
| **No decorative typography** | No italic. No underline (except links). No strikethrough. No letter-spacing beyond spec's tracking rules. |
| **3 weights only** | 400 (Regular), 600 (SemiBold), 700 (Bold). No 300 (light). No 500 (medium). No 800/900 (black). |

---

## Illustration & Visual Style

| Rule | What it means |
|---|---|
| **Minimal to none** | Budget devices = small APK. Illustrations add weight. Every KB matters on 16GB devices. |
| **Empty states: text only, no illustration** | Home Spec v2.2 §8 already defines: neutral text + subtitle. No sad robot. No "nothing here" cartoon. |
| **Onboarding: text + form only** | No onboarding carousel with illustrations. Registration form is the onboarding. |
| **Error states: text + retry button** | No broken-pipe illustration. "Could not update. Showing last data." + retry. |
| **If an illustration is ever added:** flat, single-color (`brand.primary`), vector (SVG/VectorDrawable), max 48dp height. No multi-color scenes. |

---

## Visual Don'ts (Non-Negotiable)

| Don't | Why |
|---|---|
| No 3D icons or elements | Looks dated. Inconsistent with flat system. GPU cost on budget devices. |
| No gradients on surfaces | Cards, header, strips — solid colors only. Gradients are visual noise on 5-inch screens. |
| No drop shadows (except menu drawer) | Tonal elevation. Budget GPU constraint. Material 3 aligned. |
| No pill-shaped buttons | CTA radius is 16dp (Wiom Figma standard). Not 24dp. Not pill. Cards = 12dp. Chips = 6dp. |
| No skeleton screens with brand color | Shimmer loading uses neutral grey. Not brand blue shimmer. |
| No animated transitions beyond fade | No slide-in cards. No bounce. No parallax. Budget CPU can't handle it smoothly. |
| No decorative dividers | Use spacing to separate. If a divider is needed, 1dp `rgba(0,0,0,0.08)`. No colored dividers. No thick dividers. |
| No badge stacking | One badge/indicator per element. Constitution non-additive rule. |
| No gamification visuals | No stars, trophies, streaks, progress bars, leaderboards. Constitution §11: app is not a gamification tool. |

---

## Logo Usage

| Context | Treatment |
|---|---|
| Splash screen | Wiom logo centered, `brand.header` background, white logo. No tagline. |
| Header | No logo in header — CSP name takes that space. Brand color on header bg carries identity. |
| Login screen | Wiom logo above phone input field. Centered. No tagline. |
| Play Store | Standard Wiom icon. Follows Play Store asset guidelines. |

---

## Dark Mode (Reserved)

All color tokens have dark variants defined in Home Spec v2.2 §1.1. Dark mode is a Tier 1 parameter change (swap light→dark resolution). No brand guidelines change needed — the dark tokens are already defined.

---

## Who Decides What

| Decision | Authority |
|---|---|
| New color token | Founder approval required |
| Icon set change | Founder approval required |
| New illustration added | Founder approval required |
| Font weight added | Founder approval required |
| Typography size/spacing adjustment | UX agent (within spec §1.2 bounds) |
| Component layout adjustment | UX agent (within spec §2-§8 bounds) |
| Hindi copy | Copy agent |
| Any visual that appears on the card surface | UX agent + founder sign-off |

---

*Wiom CSP App Brand Guardrails v1 | March 22, 2026*
