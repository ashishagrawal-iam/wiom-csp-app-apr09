# CSP App — Architecture Context

> **Read this BEFORE starting any CSP App work.** This document is the decision framework — it determines which skill you use, not how you write code. If you skip this and jump to a skill, you will likely build the wrong thing.

---

## The Core Architecture Decision

The CSP App is a **state-driven renderer**, not a workflow engine.

The app never decides what comes after a state. It never owns business logic. It reads cached schema + data from local SQLite, resolves `schema[task_type][current_state]` into labels, colors, actions, and renders them. That's it.

**Why:** Wiom has 12 Operating Systems (OSes) that govern CSP behavior. These OSes are amended frequently — new states, new thresholds, new wallet line items, new enforcement consequences. If the app hardcodes any of this logic, every amendment requires an app release → Play Store review (2-7 days) → budget Android adoption (weeks). With a state-driven renderer, most amendments are backend-only deploys — live in hours.

**The payoff:** 6 out of 7 amendment types require NO app release.

---

## Three Tiers of Change

Every change to the system falls into one of three tiers. The tier determines the speed of change and whether an app release is needed.

### Tier 1 — Parameter calibration (Hours)

SPR hot-config. Rule engine picks up new values immediately. No deploy. No app release.

**Examples:** SLA thresholds, timer durations, bonus rates, carry-fee rates, penalty amounts.

**App implication:** App has nothing to build for Tier 1 changes. Parameters are consumed server-side. If you find yourself building UI to display a threshold value, that value must come from the API — never hardcoded.

### Tier 2 — Structural amendment (Days)

OS amendment → manifest recompile → backend deploy. No app release needed.

**Examples:** New task states added to a task type, new wallet line item types, new assurance chip, new enforcement consequence type, new complaint status.

**App implication:** The app renders these automatically because it reads from schema. A new state in INSTALL → schema updated → `TaskCard` renders the new state with its label, color, and actions. No code change.

**This is the architectural payoff.** If building a surface correctly, Tier 2 changes are invisible to the app.

### Tier 3 — New surface or interaction (Weeks)

Entirely new screen or UX pattern that the app's existing renderers cannot produce from schema. Full pipeline: OS → backend → API → design → app release.

**Examples:** Capability Intervention recovery flow (guided multi-step), onboarding, authentication, settings.

**App implication:** This is the ONLY tier that justifies building a new dedicated screen with its own UiState/ViewModel/Content. Should be rare — target 2-3 app releases per year.

**Critical rule:** When building a Tier 3 surface, build it as a generic renderer where possible — so future amendments to that surface become Tier 2, not another Tier 3.

---

## Tier Classification Decision Tree

**Before writing any code for a CSP App surface, answer this:**

```
Is this surface rendering tasks, assurance chips, wallet, or queue?
  YES → Use android-schema-driven-rendering skill. Do NOT create per-type screens.
  NO  ↓

Does this surface display data that comes from an OS or could be amended?
  YES → It's likely Tier 2. Build it as a generic renderer using the schema-driven pattern.
        Use android-schema-driven-rendering skill.
  NO  ↓

Is this a genuinely new interaction pattern that cannot be described as
schema[type][state] → render?
  YES → It's Tier 3. Use android-creating-screens skill.
        BUT: build the screen's dynamic parts as renderers where possible
        so future amendments are Tier 2.
  NO  ↓

Is this a static utility screen (settings, about, profile)?
  YES → Use android-creating-screens skill. Standard per-screen artifacts are fine.
```

### Surface → Skill routing table

| Surface | Tier | Skill | Why |
|---------|------|-------|-----|
| Task queue | 2 | `android-schema-driven-rendering` | Tasks differ by schema, not by screen |
| Task detail / action | 2 | `android-schema-driven-rendering` | Actions, labels, timer from schema |
| Assurance strip | 2 | `android-schema-driven-rendering` | Chip count and content from API |
| Wallet | 2 | `android-schema-driven-rendering` | Line items from schema |
| Any new task type | 2 | `android-schema-driven-rendering` | Appears automatically via schema |
| New state in existing type | 2 | No code needed | Schema handles it |
| New wallet line item type | 2 | No code needed | API returns it, wallet renders it |
| New assurance chip | 2 | No code needed | API returns it, strip renders it |
| Capability Intervention recovery | 3 | `android-creating-screens` | Genuinely new multi-step UX |
| Onboarding flow | 3 | `android-creating-screens` | One-time flow, not schema-driven |
| Auth / login | 3 | `android-creating-screens` | Static interaction pattern |
| Settings | 3 | `android-creating-screens` | Static utility screen |

---

## 5 Non-Negotiable Build Rules

These protect the amendment architecture. If any one is violated, the app drifts toward hardcoded workflows and every OS amendment becomes an app release.

| # | Rule | Why it matters |
|---|------|---------------|
| 1 | **No business logic in the app** | App never decides "what comes after SCHEDULED." Every hardcoded state machine = future app release for every amendment that touches that flow. |
| 2 | **No hardcoded labels, thresholds, or display rules** | Hindi labels, colors, timer values, threshold numbers — all from API/schema. If a label is hardcoded, changing it requires an app release. With 12 OSes and frequent amendments, this becomes release hell. |
| 3 | **Generic task renderer, not per-type task screens** | `TaskCard` renders ANY task type from schema. Don't build `InstallScreen`, `RestoreScreen`, `NetboxScreen`. Each per-type screen is a Tier 3 cost for what should be Tier 2. |
| 4 | **Assurance strip is data-driven** | Renders array of chips from API. Currently 4. If API returns 5, renders 5. Labels, values, drill-downs — all from API. Hardcoding chip count or layout = app release when a new metric is added. |
| 5 | **Queue ordering is never local** | API returns system-determined order. App renders in received order. No `sort()`, `sortBy()`, `Comparator`. Queue ordering logic is server-side — governed by multiple OSes (D&A, Quality, Enforcement). Moving it client-side means the app must understand those OS rules. |

**Enforcement:** The `android-schema-driven-rendering` skill contains automated grep checks and test patterns for these rules. Run them on every PR.

---

## Payload Size Constraints

These are architectural constraints for budget Android on intermittent connectivity, not suggestions.

| Payload | Target size | Frequency |
|---------|-------------|-----------|
| Schema (full) | 50–100 KB | On version bump only (monthly) |
| Data — delta sync | 2–5 KB | Every 30-60 seconds + push-triggered |
| Data — full refresh | 20–50 KB | On app open |

**For reference:** A single WhatsApp image is 100–300 KB. The entire delta sync should be smaller than a compressed thumbnail.

**Backend responsibility:** API responses must stay within these limits. If a response is growing beyond target, it's a signal to paginate or restructure — not to accept bloat.

**App responsibility:** Never request more data than needed. Delta sync sends `since={timestamp}`, not full snapshot. Schema sync checks version before downloading.

---

## Performance Targets

Survival rules for Tier-3 India on 2GB RAM devices.

| Metric | Target | How it's achieved |
|--------|--------|-------------------|
| App open → content visible | < 500ms | Render from SQLite cache, no network blocking |
| Screen navigation | < 200ms | All data already in Room, ViewModel reads Flow |
| Action tap → UI response | < 100ms | Optimistic UI — update locally, sync later |
| Offline read availability | 100% | SQLite persists across process kills |
| Data freshness | < 60 seconds | Push + 30s periodic pull |

**Rules derived from these targets:**
- No network call blocks any screen render — ever
- No heavy client-side computation (sorting, SLA calculation, scoring) — that's server-side
- No spring/physics animations — `tween(200)` max on budget hardware
- Schema + data in SQLite, not in-memory — budget Android kills background apps aggressively

---

## OS Coverage — What's Locked

10 OSes are locked and define the surfaces the CSP App must render.

| # | OS | Status | App surface implication |
|---|---|---|---|
| 1 | Connection Lifecycle | Locked v1.1 | Task states for connection lifecycle |
| 2 | Demand & Allocation | Locked v1.2 | Offer/claim/assignment task flow |
| 3 | Quality | Locked v1.7 | Quality score chip, quality detail drill-down |
| 4 | Enforcement | Locked v1.5 | Enforcement flags on tasks, consequence notifications |
| 5 | Compensation | Locked v1.7 | Wallet line items (commission, bonus, penalty) |
| 6 | Payment & Settlement | Locked v1.5 | Wallet balance, settlement date |
| 7 | Exit | Locked v1.6 | Exit-related task states |
| 8 | Asset Custody | Locked v1.4 | NetBox task states, ordering pre-states |
| 9 | Capacity & Coverage | Locked v1.1 | Coverage-related constraints |
| 10 | Visibility | Locked v1.2 | CSP visibility/ranking signals |
| 11 | Support & Resolution | To draft | Will add complaint/support task type — Tier 2 if schema-driven |
| 12 | Capability Intervention | To draft | May need Tier 3 screen for recovery flow |

**Key implication:** OSes 11 and 12 are not yet drafted. When they are, the app should handle OS 11 (Support) as Tier 2 (new task type via schema — no app release) and evaluate OS 12 (Capability Intervention) for whether its recovery flow is truly Tier 3.

---

## Amendment Pipeline

When an OS is amended, this is the path to production:

```
OS amendment → Consultant review → Lock + SPR update → Manifest recompile → Backend deploy → Live
```

For Tier 1 and Tier 2, the app is not in this pipeline. The app only enters the pipeline for Tier 3 (new surface).

This is the architectural goal: **governance iterates at backend deploy speed. App releases are rare events, not the bottleneck.**
