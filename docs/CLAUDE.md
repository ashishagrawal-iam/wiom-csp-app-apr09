# CSP App — Claude Code Project Instructions

## What This App Is
A state-driven renderer for Wiom's Channel Service Partners (CSPs). The app never decides what comes next — it reads schema + data from the server, resolves `schema[task_type][current_state]` into labels, colors, actions, and renders them.

## Feature-Based Development

This app is built feature-by-feature, not phase-by-phase. Each feature is a vertical slice (spec → code → test) that can be deepened over iterations (v1, v2, v3...).

**Start any session by reading:** `docs/features/<feature>/FEATURE_STATUS.md` — it tells you current version, what's built, what's next, and where the code lives.

**Feature classification:**
- Feature = a group of UI that shares ONE data source AND ONE interaction pattern
- NOT a feature: individual chip, individual card type, individual wallet screen
- IS a feature: the strip (4 chips + drilldowns), a task flow (drilldown + sheets), a drawer module

**Feature versions:**
- v1: Core render — minimum viable with mock data
- v2: Deepen — add interactions, sheets, flows
- v3: Complete — wire everything, state machine
- v4: API integration — swap mock repository for real

## Project Structure
```
skills/          ← READ THESE FIRST. Architecture + rendering + UI + testing governance.
docs/features/   ← Per-feature: FEATURE_STATUS.md + visual-spec + labels. One folder per feature.
app/             ← Main app module
core/common/     ← Theme, shared composables, routes, utils
core/model/      ← Pure Kotlin DTOs and domain models
core/data/       ← Repositories, SessionManager, DataStores, DI
core/network/    ← Retrofit services, interceptors
feature/<name>/  ← Feature UI + ViewModel (one per independent screen entry point)
```

**Feature module rule:** A feature module is only created for screens with an independent navigation entry point (drawer item, tab, deep link). Drilldowns, action sheets, and bottom sheet content that are invoked from within a feature screen belong to that feature's module — they are sub-packages, not separate modules.

| Has own entry point? | Example | Where it lives |
|---|---|---|
| Yes — drawer item | Wallet, NetBox | `feature/wallet/`, `feature/netbox/` |
| Yes — tab/route | Home | `feature/home/` |
| No — drilldown from Home | Install drilldown, Restore drilldown | `feature/home/ui/drilldowns/install/`, `feature/home/ui/drilldowns/restore/` |
| No — action sheet from Home | Slot Proposal, Exit Reason | `feature/home/ui/sheets/install/`, `feature/home/ui/sheets/restore/` |

## Read Order for Any Task
1. `docs/features/<feature>/FEATURE_STATUS.md` — current state, what's next
2. `docs/skills/ARCHITECTURE_CONTEXT.md` — understand 3 tiers before writing any code
3. The relevant skill in `docs/skills/` for what you're building
4. The feature's visual spec in `docs/features/<feature>/`
5. `docs/features/foundation/CSP_App_Component_Registry_v1_1.md` — shared patterns (tokens, components, drilldowns, blocks, ▸/▾, exception links, progressive disclosure)

## Pre-Build Extraction Gate (MANDATORY — every feature version)

Before writing ANY code for a feature version:

1. Read the feature's FEATURE_STATUS.md AND every spec file it references — every § section, not just the summary
2. List EVERY § section that defines a renderable component, surface, card type, or data model
3. Post this list to the user as a numbered checklist BEFORE starting code
4. User confirms or corrects the list
5. Build everything on the confirmed list — feature version is NOT done until every item is checked off
6. After building, verify: for every § section on the list, grep codebase for the corresponding composable/model. If missing → build it before declaring done.

**Why this exists:** Agent read §4 (Batch Block Card) and §5 (Incident Block Card) from Home Visual Spec but only built §3 (Task Card). Three distinct card types were in the spec — only one was built. This gate makes scope visible to the user before code starts, so missing sections are caught in 5 seconds instead of after APK install.

---

## Post-Build Verification Gate (MANDATORY — every build)

After every `./gradlew assembleDebug` + install, BEFORE declaring a task/feature version done:

1. **List every user-facing interaction** this build adds or changes (tap CTA, tap card body, tap drawer item, tap chip, swipe sheet, expand block)
2. **For each interaction, trace the full chain:** tap → click handler → ViewModel method → state change → UI response
3. **Flag placeholders:** If any handler contains a toast placeholder, no-op comment, empty lambda `{}`, or TODO → it is NOT done. Replace with real behavior.
4. **Verify ViewModels are instantiated:** If drilldown content has its own ViewModel, confirm it is actually created and used by the composable that renders it. Files existing ≠ files connected.
5. **Compilation ≠ completion.** Build succeeding means syntax is correct. It does NOT mean tapping a button does the right thing. Behavior must be traced, not assumed.

```bash
# Quick placeholder scan — run before declaring done
grep -rn 'TODO\|no-op\|placeholder\|Connected in later\|will be wired' feature/ --include="*.kt" && echo "PLACEHOLDERS FOUND — not done" || echo "No placeholders"
grep -rn 'onCtaClick.*toast\|toastMessage.*action sent' feature/ --include="*.kt" && echo "CTA STILL PLACEHOLDER" || echo "CTAs wired"
```

**Why this exists:** Agent repeatedly declared tasks done based on "build succeeds" while click handlers were still Phase 1 placeholders. Moved files during restructure but never connected ViewModels or replaced placeholder logic. Pattern: verify compilation, not behavior.

---

## Pre-Build Label Verification (MANDATORY)

After writing code and before running `./gradlew assembleDebug`, run this check:
```bash
grep -roh 'WiomLabels\.\(get\|format\)("[^"]*"' feature/ app/src/main/ | \
  sed 's/WiomLabels\.\(get\|format\)("//;s/"//' | sort -u | \
  while read key; do
    grep -q "\"$key\"" app/src/main/assets/*.json || echo "MISSING: $key"
  done
```
If any key is MISSING → add it to the correct JSON with Hindi + English values, or use the correct existing key. Zero tolerance for raw keys in production.

## Agent Spawn Checklist (MANDATORY — include in every agent prompt)

When spawning sub-agents, the prompt MUST include these verification commands for the agent to run before declaring done. "Read the skills" is not enforceable. "Run this command and fix if it fails" is.

Include verbatim in every agent prompt:
```
Before declaring done, run ALL of these checks:

# 1. No hardcoded Hindi in UI code (Rule 2)
grep -rn 'Text(".*[अ-ह]' feature/ --include="*.kt" && echo "FAIL: Hardcoded Hindi found" || echo "PASS"

# 2. No empty action lambdas
grep -rn '= {}' feature/ --include="*.kt" | grep -i 'onClick\|onCta\|onCall\|onExit\|onDiagnose\|onAssign\|onSubmit' && echo "FAIL: Empty action lambdas" || echo "PASS"

# 3. All label keys exist in JSON
grep -roh 'WiomLabels\.get("[^"]*")' feature/ | sed 's/WiomLabels\.get("//;s/")//' | sort -u | while read key; do
  grep -q "\"$key\"" app/src/main/assets/*.json || echo "MISSING: $key"
done

# 4. No raw hex colors in screen files
grep -rn 'Color(0x' feature/ --include="*Screen.kt" --include="*Content.kt" && echo "FAIL: Raw colors" || echo "PASS"

# 5. ASCII layout row count verification
For every component with an ASCII diagram in the spec: count rows in diagram, count Row/composable children in code. Report mismatches.

# 6. No bare getBackStackEntry inside composable lambdas (must be wrapped in remember)
grep -rn 'getBackStackEntry' feature/ --include="*.kt" | grep -v 'remember' && echo "FAIL: getBackStackEntry without remember — crashes on exit-animation recomposition" || echo "PASS"

# 7. Bottom-anchored content in non-Scaffold screens must have navigationBarsPadding()
grep -rn 'BottomCenter\|Arrangement.Bottom' feature/ --include="*.kt" -l | while read f; do
  grep -q 'Scaffold' "$f" || grep -q 'navigationBarsPadding\|WindowInsets.navigationBars' "$f" || echo "FAIL: $f has bottom-anchored content but no navigationBarsPadding"
done

# 8. No hidden object construction inside @Provides methods (must be injected as parameters)
grep -rn 'getSharedPreferences\|getSystemService\|context\.get' core/ --include="*.kt" | grep -v '@Provides' | grep -v 'fun provide' && echo "WARN: review — possible hidden construction inside provider" || true
grep -A5 'fun provide' core/ -rn --include="*.kt" | grep 'getSharedPreferences\|getSystemService\|File(context' && echo "FAIL: object constructed inside @Provides — extract to its own provider" || echo "PASS"

# 9. No direct analytics/logging SDK imports in feature modules (must use AnalyticsTracker + Timber)
grep -rn 'import com.clevertap\|import com.google.firebase.analytics\|import com.google.firebase.crashlytics\|import android.util.Log' feature/ --include="*.kt" && echo "FAIL: direct SDK import in feature — use AnalyticsTracker or Timber" || echo "PASS"

# 10. Repository flows must have flowOn(Dispatchers.IO) — no main-thread I/O
for f in $(grep -rl 'fun.*Flow<' core/data/ --include="*.kt" 2>/dev/null); do
    grep -q 'fun.*Flow<' "$f" && ! grep -q 'flowOn' "$f" && echo "FAIL: $f has Flow functions without flowOn(Dispatchers.IO)"
done
echo "CHECK 10 DONE"

# 11. No Column + verticalScroll in screen files (use LazyColumn)
grep -rl 'verticalScroll' feature/ --include="*Screen.kt" --include="*Content.kt" 2>/dev/null && echo "FAIL: verticalScroll in screen file — use LazyColumn" || echo "PASS"

# 12. No animateContentSize on list/row items
grep -rn 'animateContentSize' feature/ --include="*.kt" | grep -i 'Row\|Item\|Entry\|Card' && echo "FAIL: animateContentSize on list item — causes layout thrashing" || echo "PASS"
```

**Why this exists:** Agent prompts said "follow rules" and "read skills" but agents didn't run verification. Hardcoded Hindi, empty lambdas, and layout mismatches went undetected because checks were described in skills but never executed.

---

## Parallel Agent Rules

1. Before spawning parallel agents, ensure ALL shared component patterns are committed to Component Registry and skills. Agents cannot read patterns added after their launch.
2. When merging parallel agent output, verify every drawer module uses the shared ModuleHeader (§2.1.2). If an agent built its own header, replace it with the shared one.

## Design Decision Rule

Never add design choices (colors, layout patterns, new component styles) to specs without user confirmation. If a pattern doesn't exist in the spec, ask the user — don't invent. Spec additions that involve visual choices require explicit approval.

---

## Source of Truth

The Visual Spec is the source of truth for every component's layout, colors, dimensions, and behavior. If the spec says it, build it exactly — don't second-guess. If the spec doesn't say it, don't add it. When in doubt, re-read the spec section, not your assumptions.

---

## Non-Negotiable Rules
1. No hardcoded labels, colors, state strings, or thresholds in UI code
2. No per-task-type screens (Rule 3 of `skills/android-rendering/SKILL.md`)
3. No local sorting of task lists (server owns order)
4. No client-side business logic computation
5. All tokens via named constants from WiomTokens (never raw hex/sp/dp)
6. Every feature version must produce a working debug APK

## Build Pattern
Each feature has a `docs/features/<feature>/FEATURE_STATUS.md`. Read it → read the visual spec → build the next version → run pre-flight + acceptance checks → build debug APK → install on device → update FEATURE_STATUS.md.

## APK Output
After each feature version: `./gradlew assembleDebug`
APK at: `app/build/outputs/apk/debug/app-debug.apk`

## Context Window Recovery
If context window fills up — this is normal. The codebase is already on disk. Agent reads code from the project directory, not from memory. Just say: "Re-read docs/CLAUDE.md and docs/features/<feature>/FEATURE_STATUS.md, then continue building." Agent will pick up from the codebase state, not from conversation history.
