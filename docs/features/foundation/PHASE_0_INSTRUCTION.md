# Phase 0: Project Setup + Tokens + Theme

## Read first
1. `skills/ARCHITECTURE_CONTEXT.md` — understand 3 tiers
2. `skills/android-setting-up-project/SKILL.md` — follow project structure exactly
3. `docs/phase-0/CSP_App_Component_Registry_v1_0.md` §1 (Token Sheet) — ALL tokens, §2 (Shared Components), §3 (Rendering & Accessibility)
4. `docs/phase-0/Brand_Guardrails_v1.1.md` — visual rules
5. `skills/android-designing-architecture/SKILL.md` — architecture rules

## Build
1. Project scaffold per setting-up-project skill
2. WiomTokens — extract EVERY value from Component Registry §1:
   - All colors (light theme) from §1.1 → named color tokens
   - All typography styles from §1.2 → WiomTextStyle constants
   - All spacing values from §1.3 → WiomSpacing constants
   - All radii from §1.4 → WiomRadius constants
   - Devanagari +4dp line height headroom (§3.2)
   - Letter-spacing 0.3-0.4sp on ≤12sp text (§3.3)
3. Base theme composable using the tokens
4. Hilt, Navigation Compose, Room, Retrofit configured
5. Debug signing config for APK generation
6. Empty MainActivity with theme applied

## Do NOT build
- Any screens, renderers, or UI beyond theme preview

## Final step
```bash
./gradlew assembleDebug
```
Install APK on device. App launches with themed empty screen. Confirms tokens compile correctly.

## Acceptance
- [ ] Project compiles with all modules
- [ ] Every color from §1 is a named token (zero raw hex)
- [ ] Every typography style is a named constant (zero raw sp)
- [ ] Every spacing value is a named constant (zero raw dp)
- [ ] Hilt, Room, Retrofit, Navigation Compose configured
- [ ] Debug APK installs and launches on device
