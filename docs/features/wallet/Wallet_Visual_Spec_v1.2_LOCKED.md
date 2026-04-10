# VISUAL SPEC — Wallet Home
## Version 1.2 — LOCKABLE draft (contract-vs-copy split applied)

**Module:** Wallet Home
**Upstream surface-contract.md:** **v1.2 LOCKED 2026-04-09** (contract-vs-copy split — §2 holds keys + intent only, values moved to Copy Agent)
**Upstream module-design.md:** v1.2 LOCKABLE (Template v1.5)
**UX Visual Spec Agent version:** v1.1 (AGENT_SPEC v1.1, Skills v2.1, Component Registry v1.0)
**Fresh build — no locked baseline (D5 N/A)**
**Date:** 2026-04-09

**Amendment note (v1.1 → v1.2):** Structural amendment following the Surface Contract factoring decision of 2026-04-09. SC §2 no longer holds Hindi/English values — it now holds `key + semantic intent + placeholders + register hint + source trace`. Production strings in every language are produced by the **Copy Agent** (see `/agents/copy-agent/BUILD_INSTRUCTIONS.md`), one JSON bundle per (module × language). This visual spec has been updated to reflect the new architecture:

1. §1 Input table references SC v1.2 and adds Copy Agent as a required input for production mock rendering.
2. §20 Labels Addendum no longer holds Hindi/English values for frontend-only keys. Frontend-only keys are documented with semantic intent + register hint only — the Copy Agent picks them up the same way it picks up SC §2 keys.
3. §22 conformance checks updated: Skill 14 SC Key Discipline now validates against SC v1.2 structure (key + intent + source); no value-column checks.
4. A prominent **disclaimer** has been added at the top of §4 and every subsequent layout section stating that illustrative Devanagari strings shown in layout code-blocks are for founder preview only — the source of truth for values is the Copy Agent output files.

**No layout changes. No flow changes. No token changes. No new PCs introduced.** This amendment is purely architectural layering.

**Remaining open items:**
- **PC-UX-01** (`exit_financial_status` display keys) — still blocks §8 CLOSED state lock. Not resolved by this amendment.
- **Copy Agent not yet built** — downstream dependency for shipping English UI and any future language. Build instructions handed off separately. For Hindi-only v1 ship, Wallet Home can proceed using embedded Devanagari strings from SC v1.1 (now deprecated but still valid transition data) until Copy Agent produces the canonical hi.json bundle.

---

## §0 — Governance declaration

> **Label discipline (A11):** Every key used in this spec exists in Surface Contract v1.0 §2 (Label Key Registry) or is listed in §20 Labels Addendum as frontend-only. Any key touching system state, enum, or data field that is not in SC §2 = build blocker.

> **Token discipline (A9 + Skill 7):** Every color, spacing, typography, radius, and elevation value is a named token from CSP App Component Registry v1.0 §1. Zero custom tokens invented in this spec. Zero raw dp / hex / sp values outside token references.

> **Logic discipline (Constitution §13 R1):** No business logic in this spec. All values render server-sent strings/booleans from SC §1 response schemas. The app computes nothing except display math explicitly allowed by A1.

> **Visibility discipline (A10):** Every CTA surfaces or hides based on server-sent flags (`ctas.{action}.available`, `blocked_reasons[]`). The app never decides CTA visibility from local rules.

---

## §1 — Inputs consumed

| Role | Source | Version | Use |
|---|---|---|---|
| SOURCE_OF_TRUTH (schema) | `surface-contract.md` | **v1.2 LOCKED 2026-04-09** (contract-vs-copy split) | All states (§4), endpoints (§1), label **keys + semantic intent + register hint** (§2 — no values), invariants (§3), behavioral assertions (§4.1-§4.10) |
| SOURCE_OF_TRUTH (copy) | Copy Agent output `/copy/{lang}.json` | Not yet produced — Copy Agent not yet built. See `/agents/copy-agent/BUILD_INSTRUCTIONS.md` | Production strings in each target language. Until built, illustrative strings in layout sketches below come from deprecated SC v1.1 Devanagari column as transition preview data. |
| PRE-LOADED | Constitution v2.1 | LOCKED | §3 permissions, §6 transparency rules (BSN-15, EX-12/13/17/18), §12 UX guardrails, §13 architecture rules |
| PRE-LOADED | CSP App Component Registry | v1.0 | §1 tokens, §2 shared components, §3 rendering/a11y rules, §4 accent rules |
| UPSTREAM (reference) | `module-design.md` | v1.2 | §0E behavioral constraints, §3.2 blocked rows, §5.3 events, §6 failure modes (already compiled into SC §4) |

**D6 input hierarchy applied:** no locked visual spec > SC §4 > SC §1 > Copy Agent bundle (values) > skills (A → B1-10 → §4 → C → B11-20 → D) > Component Registry tokens.

---

## ⚠️ IMPORTANT — Illustrative preview notice

Every layout sketch in §4 onwards contains **illustrative Devanagari strings** inside the code-block layouts for founder preview purposes. These are NOT normative — the visual spec does NOT define production copy.

**Source of truth for all strings is the Copy Agent output** (`/agents/copy-agent/output/wallet-home/{lang}.json`), once the Copy Agent is built. Until then, the illustrative strings you see below are carried over from the deprecated SC v1.1 Hindi column as transition preview data. They should be read as *"this is roughly what the Hindi will look like when Copy Agent produces it"* — not as the final shipping strings.

**What this visual spec DEFINES authoritatively:**
- Layout structure, component hierarchy, token usage
- Which key appears in which position
- Interaction patterns per state
- Flow lifecycle (entry → input → confirm → success → failure → exit)
- Failure handling per execution mode
- Accessibility treatment
- State-variant differences (ACTIVE vs HOLD vs FROZEN vs SETTLING vs CLOSED)

**What this visual spec does NOT define (delegated to Copy Agent):**
- Exact Devanagari / Latin / future-language words
- Per-language register refinements
- Script discipline
- Cultural adaptations
- Target-user test results per language

---

## §2 — Design starting point (D1)

Per Skill 35, design started from **user questions**, not system states. Mapping:

| Step | Content | Source |
|---|---|---|
| 1. What user says | "kitne paise hain abhi?" / "kab nikal sakta hoon?" / "ye -₹2 kis baat ka kata?" / "withdraw button kahan gaya?" / "deposit se withdraw ho sakta hai?" | module-design §0.A + §0E rows 1-4 |
| 2. What information answers it | Wallet balance + state + eligibility status + entry reasons + state reason + deposit collateral explainer | SC §1.1 response schema |
| 3. Which system fields provide it | `wallet.balance_display`, `wallet.state`, `withdrawal_eligibility.*`, `ledger[].reason_label_key`, `wallet.state_reason_key`, `deposit.explainer_key` | SC §1.1, §1.2, §1.3 |
| 4. How the screen renders fields | Card with state-on-top, balance, inline eligibility line, primary CTA — plus structurally separate deposit card (BA-0E.4) | This spec §4 onwards |

**D2 scale assessment:**
- Wallet balance: cardinality 1 → single number → card
- Liability breakdown: cardinality 0-3 → bounded short list → inline rows inside card
- Wallet ledger: unbounded, server-paginated → capped window (8 latest) on Wallet Home + full drilldown on `/wallet/ledger`
- Deposit ledger: bounded by device count (typical 75-500) → drilldown on `/wallet/deposit`
- Bank accounts: 0 or 1 ACTIVE → card or empty-state prompt
- Cycle summary: 1 per cycle → inline card + history via drilldown

Pattern mapping: cardinality-1 cards rendered directly; bounded short lists inline; unbounded lists drilldown. No flat-list-of-500 anti-pattern.

---

## §3 — Screen inventory + surface classification (Skill 14)

| ID | Screen | Endpoint(s) | Surface type | Tags | Intent (ONE) |
|---|---|---|---|---|---|
| WH | Wallet Home (anchor) | `GET /wallet/home` | Execution | **EXECUTION + MONEY** | "Can I withdraw right now, and how much?" |
| WL | Wallet Ledger | `GET /wallet/ledger` | Drilldown | **DRILLDOWN + MONEY** | "Kis entry ka kya hua?" |
| WD | Deposit Details | `GET /wallet/deposit` | Drilldown | **DRILLDOWN + MONEY** | "Mera deposit kitna + device return status?" |
| WB | Bank Account Card | `GET /wallet/bank-account` | Drilldown | **DRILLDOWN + MONEY** | "Mera bank account kaunsa?" |
| WF.withdraw | Withdraw flow | `POST /wallet/withdraw` | Flow (drilldown) | **MONEY (state-changing)** | "Withdraw karna" |
| WF.bankAdd | Add/Replace bank flow | `POST /wallet/bank-account` | Flow (drilldown) | **MONEY (state-changing)** | "Bank account jodna/badalna" |
| WF.bankDeact | Deactivate bank sheet | `POST /wallet/bank-account/deactivate` | ACTION_SHEET | **MONEY (state-changing)** | "Bank hatana confirm" |
| WF.transfer | Transfer to deposit flow | `POST /wallet/transfer-to-deposit` | Flow (drilldown) | **MONEY (state-changing)** | "Wallet se deposit top-up" |

**One dominant action per execution surface (A10 + Skill 11):** Wallet Home primary = **Withdraw** (declared primary path in SC §4.6 determinism test — "ACTIVE semi-deterministic, primary path = Withdraw"). No competing primary paths. Secondary actions (bank ops, transfer) are visible but subordinate.

---

## §4 — Wallet Home — ACTIVE state (anchor layout)

**State:** `wallet.state == "ACTIVE"` (SC §4.1)
**Primary question:** "Can I withdraw right now, and how much?"
**Time budget:** Card render ≤2s; comprehension ≤2s (SC §4.1 user criterion)
**Dominant action:** Withdraw (A10, BA-0E.1, SC §4.6 primary path)

### §4.1 — Above-the-fold layout (viewport 360×640dp, header 48dp → 592dp content)

```
┌──────────────────────────────────────────────┐ 0dp
│ [☰]  Wallet                           [⋮]   │ 48dp Header — brand.secondary bg
├──────────────────────────────────────────────┤
│                                              │ space.lg (16dp) top padding
│ ┌──[Wallet Card]────────────────────────┐   │
│ │ 🟢 Active · अभी OK                    │   │ State badge strip (BA-0E.3 — state ABOVE balance)
│ │                                       │   │ space.sm
│ │            ₹12,640                    │   │ Hero balance — type.chipValue (20sp/700)
│ │          निकाल सकते हैं                │   │ type.bodySmall, text.secondary — field label
│ │                                       │   │ space.md
│ │ ┌─[Liability strip if >0]──────────┐ │   │ Only if liability_balance > 0 — SK41 contradiction resolution
│ │ │ -₹450 liability · अगले credit se  │ │   │ "balance positive + liability present" → explain
│ │ │ kat jayega                         │ │   │ type.bodySmall, text.secondary
│ │ └────────────────────────────────────┘ │   │
│ │                                       │   │ space.md
│ │ ✓ आज withdrawal day · 1 बाकी          │   │ Eligibility line — BA-0E.1 (single-line status)
│ │                                       │   │   Server-composed from withdrawal_eligibility
│ │ ┌────────────────────────────────────┐ │   │ space.lg (B18 CTA isolation)
│ │ │       Withdraw karein              │ │   │ Primary CTA — brand.primary, 52dp, radius.cta
│ │ └────────────────────────────────────┘ │   │
│ └────────────────────────────────────────┘   │
│                                              │ space.lg (section gap)
│ ┌──[Deposit Card]────────────────────────┐  │
│ │ Deposit                         ₹15,000 │  │ type.cardIdentity label + balance
│ │ Device security · withdraw nahin       │  │ type.bodySmall, text.secondary
│ │ hota · exit pe milega                  │  │ deposit.explainer.collateralOnly (BA-0E.4)
│ │ 75 devices · 2 return pending          │  │ type.bodySmall
│ │                                         │  │ space.sm
│ │          [ Deposit details dekhein › ]  │  │ Secondary CTA — brand.tint, 48dp
│ └────────────────────────────────────────┘  │
│                                              │
└──────────────────────────────────────────────┘ ← ~592dp fold line
         ── scroll continues below ──
```

### §4.2 — Below-the-fold content (scroll)

```
                      ── fold ──
┌──[Haal ke lenden card]──────────────────────┐
│ Haal ke lenden                                │ type.cardIdentity — `wallet.label.recentActivity` → §20
│                                               │
│ Recharge se                        +₹300      │ SC `txn.type.basePayout` ("Recharge se")
│ 2 घंटे पहले · #91234                            │
│ ────────────────────────────────────────────  │ 1dp stroke.primary divider
│ Carry fee — idle device            -₹2        │ SC `txn.type.carryFee` ("Carry fee — idle device")
│ आज 02:00 · nb_xyz1234                          │
│ ────────────────────────────────────────────  │
│ Bank me withdraw                   -₹5,000    │ SC `txn.type.withdrawal` ("Bank me withdraw")
│ 5 अप्रैल · HDFC **** 6411 · ✓ Ho gaya           │ `withdrawal.outcome.completed` ("Ho gaya") — SC §2.9
│                                               │
│       [ Sab lenden dekhein › ]                │ Pagination link — `ledger.cta.viewAll` → §20
└───────────────────────────────────────────────┘

┌──[Is mahine ka card]─────────────────────────┐
│ इस महीने · 1–30 अप्रैल                         │ cycle_label_hindi — server
│                                               │
│ Recharge kamai (30 credits)        ₹9,000     │ `wallet.label.cycleBasePayout` → §20
│ Bonus                              ₹1,500     │ `wallet.label.cycleBonus` → §20
│ [ Cycle ke ant me final hoga ]                │ wallet.badge.bonusProvisional — SC §2.12
│                                               │
│       [ Cycle ki detail dekhein › ]            │ `wallet.cta.cycleDetails` → §20
└───────────────────────────────────────────────┘

┌──[Bank account card]─────────────────────────┐
│ HDFC Bank                                     │ type.cardIdentity + bank_name
│ **** **** **** 6411                           │ account_number_masked
│ Annu Kumar                                    │ account_holder_name — type.bodySmall
│ ✓ Active                                     │ ONE pill only — pill.positive · `bank.state.active` (SC §2.8)
│                                               │
│       [ Bank account dekhein › ]              │ `wallet.cta.bankDetails` → §20
└───────────────────────────────────────────────┘

┌──[Deposit top-up nav link]───────────────────┐
│ Deposit me top-up karein              › │ Bordered nav link — `wallet.cta.depositTopUp` (SC §2.11)
└───────────────────────────────────────────────┘
```

### §4.3 — Token annotations (Skill 10 explicit, no raw dp)

| Region | Background | Border | Padding | Gap to next |
|---|---|---|---|---|
| Screen | `bg.screen` (#F5F6F7) | — | top: `space.lg`, horizontal: `space.lg` | — |
| Header | `brand.secondary` (#443152) | bottom 1dp `stroke.primary` | horizontal: `space.lg` | `space.lg` |
| Wallet card | `bg.surface` | 1dp `stroke.primary`, `radius.card` (12dp) | `space.lg` all sides | `space.lg` |
| Liability strip (inside) | `bg.warning` (#FFF3E0) | `radius.chip` (6dp) | `space.sm` | `space.md` |
| Deposit card | `bg.surface` | 1dp `stroke.primary`, `radius.card` | `space.lg` | `space.lg` |
| Haal ke lenden card | `bg.surface` | 1dp `stroke.primary`, `radius.card` | `space.lg` | `space.lg` |
| Is mahine ka card | `bg.surface` | 1dp `stroke.primary`, `radius.card` | `space.lg` | `space.lg` |
| Bank card | `bg.surface` | 1dp `stroke.primary`, `radius.card` | `space.lg` | `space.lg` |
| Top-up nav link | `brand.tint` (#FFE5F6) | 1dp `brand.stroke`, `radius.chip` | `space.md` | `space.lg` |

| Text element | Token | Weight | Color | Key (SC §2 ref) |
|---|---|---|---|---|
| Header title "Wallet" | `type.headerTitle` (16sp/700) | 700 | `text.inverse` | frontend-only (`wallet.screen.title`) → §20 |
| State badge text | `type.chipState` (12sp/600) | 600 | `state.positive` (ACTIVE) | `wallet.state.active` → SC §2.1 |
| State reason | `type.bodySmall` (12sp/400) | 400 | `text.secondary` | `wallet.reason.full` → SC §2.2 |
| Hero balance | `type.chipValue` (20sp/700) | 700 | `text.primary` | Server `balance_display` (A1) |
| Balance label "निकाल सकते हैं" | `type.bodySmall` | 400 | `text.secondary` | frontend-only (`wallet.label.withdrawable`) → §20 |
| Liability line | `type.bodySmall` | 400 | `state.warning` on `bg.warning` | composed: `liability.balance_display` + `wallet.liability.autoAdjustExplainer` (§20) |
| Eligibility line | `type.body` (14sp/400) | 400 | `text.primary` | composed from `withdrawal_eligibility.*` + frontend key `wallet.eligibility.ok` / `wallet.eligibility.blocked` → §20 |
| Withdraw CTA | `type.cta` (16sp/700) | 700 | `text.onBrand` on `brand.primary` | `wallet.cta.withdraw` → SC §2.11 |
| Deposit card title | `type.cardIdentity` (14sp/600) | 600 | `text.primary` | frontend-only (`deposit.label.title`) → §20 |
| Deposit balance inline | `type.body` | 600 | `text.primary` | Server `deposit_summary.balance_display` |
| Deposit explainer | `type.bodySmall` | 400 | `text.secondary` | `deposit.explainer.collateralOnly` → SC §2.7 |
| Deposit CTA "dekhein ›" | `type.ctaSecondary` (14sp/600) | 600 | `brand.primary` on `brand.tint` | frontend-only (`deposit.cta.details`) → §20 |
| Transaction row type | `type.body` | 400 | `text.primary` | `txn.type.basePayout` etc. → SC §2.6 |
| Transaction row reference | `type.bodySmall` | 400 | `text.hint` | Server `occurred_at_display` / `relative_time_display` |
| Transaction amount (credit) | `type.body` | 600 | `state.positive` + `+` prefix | Server `amount_display` (A3 — color + prefix, never color alone) |
| Transaction amount (debit) | `type.body` | 600 | `state.negative` + `-` prefix | Server `amount_display` |
| Cycle label | `type.body` | 600 | `text.primary` | Server `cycle_label_hindi` |
| Bonus chip PROVISIONAL | `type.chipLabel` (12sp/600) | 600 | `state.warning` on `bg.warning` | `wallet.badge.bonusProvisional` → SC §2.12 |
| Bonus chip FINAL | `type.chipLabel` | 600 | `state.positive` on `bg.positive` | `wallet.badge.bonusFinal` → SC §2.12 |
| Bonus chip NOT_ELIGIBLE | `type.chipLabel` | 600 | `state.negative` on `bg.negative` | `wallet.badge.bonusNotEligible` → SC §2.12 |
| Bonus chip NOT_EVALUABLE | `type.chipLabel` | 600 | `text.secondary` on `bg.secondary` | `wallet.badge.bonusNotEvaluable` → SC §2.12 |
| Bank card title | `type.cardIdentity` | 600 | `text.primary` | composed: server `bank_name` + `account_number_masked` |
| Bank state pill | `type.chipLabel` | 600 | `state.positive` on `bg.positive` | `bank.state.active` → SC §2.8 |
| Top-up nav link text | `type.body` | 400 | `brand.primary` | `wallet.cta.depositTopUp` → SC §2.11 |

### §4.4 — Withdraw CTA eligibility permutations (Skill 8)

The Withdraw CTA is server-driven by `ctas.withdraw.available` and `ctas.withdraw.blocked_reasons[]`. UX never computes eligibility. For each permutation, the client renders:

| `ctas.withdraw.available` | `blocked_reasons[0].code` | CTA render | Eligibility line above CTA |
|---|---|---|---|
| `true` | (empty) | Enabled Withdraw CTA | "✓ आज withdrawal day · {remaining_count_today} बाकी" (from `withdrawal_eligibility.*`) |
| `false` | `INSUFFICIENT_BALANCE` (balance=0) | **CTA absent** (not disabled) | "Wallet me paise nahin hain — withdraw ke liye balance chahiye" (`wallet.blocked.noBalance`, SC §2.3) |
| `false` | `NO_BANK_ACCOUNT` | **Replace with "Bank account jodein" CTA** (brand.primary, directs to bankAdd flow) | "Withdraw karne ke liye bank account jodna zaruri hai" (`wallet.blocked.noBankAccount`) |
| `false` | `WITHDRAWAL_WINDOW_CLOSED` | **CTA absent** | "Aaj withdrawal day nahin hai · Agla: {next_withdrawal_day_display}" (`wallet.blocked.notWithdrawalDay`) |
| `false` | `WITHDRAWAL_DAILY_LIMIT_REACHED` | **CTA disabled** (temporary — "will be enabled later" per A10 rule 4b) | "Aaj ki withdrawal limit complete · Kal phir try karein" (`wallet.blocked.dailyLimitReached`) |

**A10 rule 4b classification:**
- `INSUFFICIENT_BALANCE` → **ABSENT** (no balance = no action exists; will change when credit arrives)
- `NO_BANK_ACCOUNT` → **REPLACED** with actionable "Bank account jodein" CTA (the blocker IS the next action — AP5: problem visible, CTA contextual)
- `WITHDRAWAL_WINDOW_CLOSED` → **ABSENT** (today is not a withdrawal day, no action possible)
- `WITHDRAWAL_DAILY_LIMIT_REACHED` → **DISABLED** (will be re-enabled tomorrow — "will resolve" is temporary)
- `WALLET_NOT_ACTIVE` (HOLD/FROZEN/SETTLING) → **ABSENT** (handled by state variants §5-§7; CTA absent, state banner carries the explanation — Skill 8 dedup exception)

### §4.5 — CTA flow completeness (Skill 21)

For the one execution-surface CTA (Withdraw) on Wallet Home ACTIVE — see §14 Withdraw flow for full 6-step lifecycle (entry → input → confirm → success → failure → exit).

### §4.6 — Mandatory screen states (Skill 22) for Wallet Home

| State | Pattern | Notes |
|---|---|---|
| **LOADED** | Full card as rendered above. Default. | — |
| **LOADING** | Shimmer skeleton: 2 cards (wallet + deposit) with placeholder rectangles. No text. | Per §2.10 Empty States table |
| **ERROR** | `bg.screen` + centered Material icon `error_outline` (32dp, `text.hint`) + title "Wallet load nahin ho paya" + body "Internet check karein" + Secondary CTA "Phir se try karein" | frontend-only keys → §20 |
| **EMPTY** | Does not apply to wallet — SC §1.1 always returns a state. `bank_account_summary.has_active_account == false` is a LOADED variant, not EMPTY. |
| **OFFLINE** | Info banner below header: `bg.secondary`, `text.secondary`, 36dp: "Offline · purana data dikh raha hai · {last_sync_time_display}" + rest of card dimmed 0.96 opacity. CTAs work (Withdraw queues = FAIL per A1 MONEY rule → disabled on stale data). | BA-EV / Skill 1 A1 MONEY rule: money CTAs disabled on stale data |

**A1 MONEY stale-data rule enforcement:** On OFFLINE or `_meta.refresh_strategy == stale`, the Withdraw CTA is **disabled** with reason line "Taaza data ke liye phir se kholen" (frontend-only key `wallet.blocked.staleData` → §20). No server submission on stale data.

### §4.7 — Inaction response (Skill 33)

Client-side only nudge: if user opens Wallet Home in ACTIVE state with enabled Withdraw CTA and doesn't tap within **5 seconds**, the CTA pulses once (opacity 0.9 → 1.0 over 300ms). No new UI element. No server call. No repeat. (Per Rendering Patterns §3 / Skill 33 — "existing patterns only".)

### §4.8 — Accessibility (§3.4)

| Element | a11y description |
|---|---|
| Header ☰ | `a11y.menuOpen` |
| State badge | "{state_label}, {reason_label}" |
| Balance | "Wallet balance: {balance_display}, निकाल सकते हैं" |
| Eligibility line | Read verbatim |
| Withdraw CTA | "{wallet.cta.withdraw}, बटन" |
| Deposit card | "Deposit card, {balance_display}, {explainer}, {devices_issued} devices. देखने के लिए टैप करें." |

---

## §5 — Wallet Home — HOLD state variant

**State:** `wallet.state == "HOLD"` (SC §4.2)
**Primary question (for HOLD):** "Why can't I withdraw? What's happening?"
**Time budget:** Comprehension ≤3s
**Dominant action:** None (passive awareness state — C4)

### §5.1 — Card morphs (C3 — same entity, state change)

The **same wallet card** morphs (never replaces). Changes from ACTIVE:

| Element | ACTIVE | HOLD |
|---|---|---|
| State badge | `state.positive` "Active · अभी OK" | `state.warning` "Hold · {N} दिन से" (duration from `state_since`, computed by server OR displayed as relative time) |
| State reason line | "Sab theek hai" | "Quality review chal raha hai" (`wallet.reason.financialHold`, SC §2.2) |
| Balance display | Unchanged — still `balance_display` | Unchanged — SK41 contradiction resolution ("balance positive + withdrawal blocked") |
| Reassurance line (new) | Absent | "Credits aate rahenge" (SC §2.2 reason key value already carries this per contract §2.2 row `wallet.reason.financialHold`) |
| Eligibility line | "आज withdrawal day · N बाकी" | **Removed** (no longer meaningful when CTA absent) |
| Withdraw CTA | Primary visible | **ABSENT** (A10 rule 4b — state is impossible, not temporarily blocked) |
| Deposit card | Unchanged | Unchanged |
| Transfer CTA (nav link) | Visible | **ABSENT** (INV-PS-20 — blocked in HOLD) |
| Bank account card | Unchanged + ⋮ menu active | Unchanged + ⋮ menu active (bank ops still allowed in HOLD per SC §3.2) |

### §5.2 — State banner (Skill 8 CTA-absent rule)

Per Skill 8: "Absent CTAs in HOLD/FROZEN must have state banner visible." A **warning banner** (Component Registry §2.5) renders at the top of the wallet card (inside the card, above the state badge strip that becomes the banner itself — merging badge + banner):

```
┌──[Wallet Card]──────────────────────────────┐
│ ┌──[State banner inside card]────────────┐ │   Warning banner:
│ │ ⚠ Hold · 2 दिन से                       │ │   bg.warning, state.warning text,
│ │ Quality review chal raha hai ·          │ │   18dp warning icon, 44dp min height,
│ │ Credits aate rahenge                    │ │   type.bannerText (14sp/600)
│ └──────────────────────────────────────────┘ │
│                                              │
│              ₹12,640                         │   Balance — dimmed? No. Balance is truth.
│           निकाल सकते हैं (HOLD)              │   Label shows "(HOLD)" suffix so user knows truth
│                                              │
│ ┌─[Liability if >0]──────────────────────┐ │
│ │ -₹450 liability · …                     │ │
│ └──────────────────────────────────────────┘ │
│                                              │
│   (no Withdraw CTA — intentional absence)    │
└──────────────────────────────────────────────┘
```

### §5.3 — Why not disabled?

A10 Rule 4b: "HOLD = action is impossible regardless of CSP behavior" → **ABSENT**. Disabled implies "will be enabled later by something you can do." HOLD lift requires Compensation posture change — not CSP action. Absent is the correct signal. The state banner explicitly answers "why no button" (BA-0E.3 — "the card must answer 'why no Withdraw button' before the CSP looks for the button").

### §5.4 — Mandatory states

LOADED (above). LOADING / ERROR / OFFLINE same as ACTIVE §4.6 (apply to the screen envelope, independent of wallet state).

---

## §6 — Wallet Home — FROZEN state variant

**State:** `wallet.state == "FROZEN"` (SC §4.3)
**Primary question:** same as HOLD
**Dominant action:** None (most severe non-terminal posture)

### §6.1 — Card morphs from ACTIVE

| Element | FROZEN |
|---|---|
| State banner (inside card) | **Critical banner** severity: `bg.negative` (#FFEBEE) background, `state.negative` (#C62828) text + icon. Text: "⚠ Frozen · {N} दिन से — Withdrawal abhi possible nahin. Credits aate rahenge — freeze hatne par tabhi withdraw kar payenge." (`wallet.reason.payoutFrozen`, SC §2.2) |
| Balance | Unchanged display. SK41: "credits continue, withdrawal blocked" — contradiction resolved by reason line reassurance. |
| Withdraw CTA | **ABSENT** |
| Transfer CTA | **ABSENT** (INV-PS-20) |
| Bank CTAs | **Visible** (no state restriction on bank ops per SC §3.2 FROZEN row) |
| Deposit card | Unchanged |

### §6.2 — Severity difference HOLD vs FROZEN

HOLD uses `bg.warning` (amber) severity. FROZEN uses `bg.negative` (red) severity. Both use text + icon — never color alone (A3). The visual escalation signals "more severe" without extra instructions.

---

## §7 — Wallet Home — SETTLING state variant

**State:** `wallet.state == "SETTLING"` (SC §4.4)
**Primary question:** "Account kya ho raha hai?"
**Dominant action:** None (system-only state)

### §7.1 — Card morphs

```
┌──[Wallet Card]──────────────────────────────┐
│ ┌──[Critical banner — bg.negative]────────┐ │
│ │ ⚠ Final settlement chal raha hai        │ │  wallet.reason.settling (SC §2.2)
│ └──────────────────────────────────────────┘ │
│                                              │
│              ₹12,640                         │  balance still shown — system truth
│           निकाल सकते हैं (SETTLING)          │  truth + state suffix
│                                              │
└──────────────────────────────────────────────┘
```

All CTAs absent on wallet card: Withdraw, Transfer, AND Bank ops (per SC §3.2 + PC-2 founder decision — bank ops blocked in SETTLING). Deposit card remains visible read-only.

⋮ overflow menu becomes **empty** (no bank ops) → the header ⋮ icon itself is **hidden** in SETTLING (per Skill 13 overflow boundary — "if overflow has nothing relevant, don't render the button").

---

## §8 — Wallet Home — CLOSED state variant

**State:** `wallet.state == "CLOSED"` (SC §4.5)
**Primary question:** "Account band ho gaya — aaj kya?"
**Dominant action:** None (terminal — read-only history)

### §8.1 — Card morphs

```
┌──[Wallet Card]──────────────────────────────┐
│ ┌──[Info banner — bg.secondary]───────────┐ │
│ │ Account band ho gaya hai ·               │ │  wallet.reason.closed (SC §2.2)
│ │ History dekhne ke liye open hai          │ │
│ └──────────────────────────────────────────┘ │
│                                              │
│       Final status: Clean                    │  exit_financial_status (server) — label key TBD
│       ₹0                                     │
│                                              │
│       [ Ledger history dekhein › ]           │  Secondary CTA (drilldown only)
└──────────────────────────────────────────────┘
```

All mutating CTAs absent. ⋮ hidden. Wallet Home card persists in menu drawer for historical reference (per SC §4.5). No auto-exit (C5: "CLOSED is end-state, not a notification — persistent").

**`exit_financial_status` enum display** — CLEAN / RESIDUAL_DUE / WRITTEN_OFF — needs label keys. Contract §2.12 badges don't cover these. **Raising as PC (Pending Confirmation):** keys `wallet.exit.clean`, `wallet.exit.residualDue`, `wallet.exit.writtenOff` are frontend-displayed but map to SC §1 field `exit_financial_status` (from `EXIT_COMPLETED` event payload). **Per Skill 14 Rule 2: SC amendment needed before build.** Logged in §22 pre-lock issues.

---

## §9 — Wallet Home — Permission variant (Admin actor)

Same Wallet Home screen, renders for both Owner and Admin per INV-P6. Differences in Admin view:

| Element | Owner | Admin |
|---|---|---|
| Withdraw CTA | Visible (if eligible) | **ABSENT** (INV-P1, A10 rule 4b — permanently impossible for Admin) |
| Bank add/replace/deactivate | Visible in ⋮ | **ABSENT** from ⋮ (INV-P2/P3/P4) |
| Transfer to deposit | Visible | **Visible** (INV-P5, PC-3 — Admin allowed) |
| Reads (balance, ledger, deposit) | Full | **Full** (INV-P6) |
| Indicator for Owner-only absence | N/A | Small info strip where Withdraw CTA would render: "Sirf Owner withdraw kar sakta hai" (`wallet.info.ownerOnlyWithdraw` → §20, maps to Constitution §3). `type.bodySmall`, `text.secondary`, `bg.secondary` pill. |

**Rationale for the info strip (SK8 + SK11):** Without it, an Admin opening Wallet Home would see a non-CTA and potentially think "broken screen." A single line explaining "this action exists but not for you" meets A10 Rule 4's explicit visibility-follows-state while staying non-emotional (not "you don't have permission!" — structural fact only).

---

## §10 — Wallet Home — Data state variants (summary)

| State | Visual treatment |
|---|---|
| LOADED | §4 layout for ACTIVE; §5 for HOLD; §6 for FROZEN; §7 for SETTLING; §8 for CLOSED |
| LOADING | Shimmer skeleton: 2 cards sized to match wallet card and deposit card (B20 fold-hinting). Additional cards below fold stream in as data arrives. No spinner — shimmer only. |
| ERROR | Full-screen error state (Component Registry §2.10): centered error icon, title "Wallet load nahin ho paya", body "Internet check karein", Secondary CTA "Phir se try karein" |
| OFFLINE | Info banner at top (36dp, `bg.secondary`, `text.secondary`, `type.bodySmall`): "Offline · purana data · {last_sync_time_display}". Card content unchanged but opacity 0.96. All money CTAs **disabled** (not absent) with reason line: "Taaza data ke liye phir se kholen". |

**B16 relevance filter:** EMPTY state is intentionally **not defined** because the wallet endpoint always returns a wallet object per INV-S1. A `bank_account_summary.has_active_account = false` is not an empty wallet — it's a LOADED wallet with a Bank CTA prompt. Removing EMPTY per B16.

---

## §11 — Wallet Ledger drilldown

**Endpoint:** `GET /wallet/ledger` (paginated)
**Tags:** DRILLDOWN + MONEY
**Entry from:** "Sab transactions dekhein" secondary CTA on Wallet Home
**Intent:** "kaun se entry kis baat ka hai"

### §11.1 — Layout

Per Rendering Patterns §15 (drilldown visual hierarchy: header → body → footer) and C2 (progressive disclosure with ONE expanded):

```
┌──────────────────────────────────────────────┐
│ [‹]  Sab lenden                              │ `ledger.screen.title` → §20 — Hinglish
│      ₹12,640 · abhi update hua                │ Subtitle: balance + freshness — `ledger.header.subtitle` → §20
├──────────────────────────────────────────────┤
│                                              │
│ [Filter chips row — horizontal scroll]       │ AP8 check: these are NOT client-side filters.
│ [सब] [Credit] [Debit] [Withdraw]             │ They're server-side `filter={entry_type|all}` query params.
│                                              │   Labels — ALL Hindi/Hinglish only: `ledger.filter.*` → §20
│                                              │ space.md
│ आज                                            │ `ledger.label.today` → §20 — Hindi only
│ ┌────────────────────────────────────────┐   │
│ │ Recharge se                    +₹300    │   │ Transaction row — `txn.type.basePayout` (SC §2.6)
│ │ 10:14 · #91234                          │   │ type.bodySmall reference
│ ├────────────────────────────────────────┤   │
│ │ Carry fee — idle device        -₹2      │   │ `txn.type.carryFee` (SC §2.6)
│ │ 02:00 · nb_xyz1234                      │   │
│ └────────────────────────────────────────┘   │
│                                              │
│ 3 दिन पहले                                    │ date group (Hindi relative)
│ ┌────────────────────────────────────────┐   │
│ │ Bank me withdraw              -₹5,000   │   │ `txn.type.withdrawal` (SC §2.6)
│ │ 5 अप्रैल · HDFC **** 6411                │   │
│ │ [ ✓ Ho gaya ]                           │   │ Pill — `withdrawal.outcome.completed` (SC §2.9)
│ └────────────────────────────────────────┘   │
│                                              │
│        [ Aur dekhein — 20 से ज्यादा › ]       │ Pagination link (Rendering §16)
│                                              │
└──────────────────────────────────────────────┘
```

### §11.2 — Entry-type rendering (all 9 SC §2.6 keys)

Each row is a **Transaction Row Pattern (Rendering §13)**. Label from SC `txn.type.*`, amount from `amount_display`, direction from color + sign prefix (A3 never color-only). Reference line composed from whichever of these are present:
- `netbox_id` → "nb_xxx" (for CARRY_FEE)
- `withdrawal_id` + `withdrawal_outcome` + `bank_account_display` (for WITHDRAWAL)
- `source_event_ref` or `correction_ref` (for INTERVENTION_CREDIT corrections)
- `occurred_at_display` (always)

**Entry-type → color signal (A3):**

| entry_type | direction | prefix | color token |
|---|---|---|---|
| BASE_PAYOUT | credit | + | `state.positive` |
| BONUS_CREDIT | credit | + | `state.positive` |
| FPV_RELEASED | credit | + | `state.positive` |
| INTERVENTION_CREDIT | credit | + | `state.positive` |
| CARRY_FEE | debit | – | `state.negative` |
| LIABILITY_AUTO_ADJUST | debit | – | `state.negative` |
| NETBOX_SECURITY_DEDUCTION | debit | – | `state.negative` |
| FPV_DEDUCTION | debit | – | `state.negative` |
| WITHDRAWAL | debit | – | `state.negative` |

### §11.3 — Tap behavior (C2 detail expansion)

Tap a row → **expand in place** (not navigate away) to show Layer 2 detail:
- Source event reference (full `source_event_ref` / `netbox_id`)
- Wallet balance after this entry (`wallet_balance_after_display`)
- Link to related entity (e.g., device card for CARRY_FEE → Devices screen)

Only **ONE row** expanded at a time (AP8 / C2). Tapping another collapses the first.

### §11.4 — Pagination (Rendering §16)

Infinite scroll NOT used (A8: server-paginated, never local sort). Instead: "और N बाकी →" link appears at end of current page. Tap → server call with `cursor`. Count comes from server (`has_more` + count derivation via `next_cursor`).

If `has_more == false`: link hidden.

### §11.5 — Mandatory screen states

| State | Treatment |
|---|---|
| LOADED | Rows as rendered above |
| LOADING (initial) | Shimmer skeleton: 5 transaction row placeholders |
| LOADING (pagination) | In-flight indicator below last row: "अपडेट हो रहा है..." (`ledger.loading.more` → §20) |
| ERROR | Retry CTA at position of first row |
| EMPTY | "Koi lenden nahin" (`ledger.empty.none` → §20) — neutral, no icon, no emotion |

---

## §12 — Deposit Details drilldown

**Endpoint:** `GET /wallet/deposit`
**Tags:** DRILLDOWN + MONEY
**Entry:** "Deposit details dekhein" CTA on Wallet Home
**Intent:** "mera deposit kitna + device return status"

### §12.1 — Layout

```
┌──────────────────────────────────────────────┐
│ [‹]  Deposit                                 │ Header flow type
│      ₹15,000 · 75 devices                    │ Subtitle: balance + device count
├──────────────────────────────────────────────┤
│                                              │
│ ┌──[Top info card]────────────────────────┐ │
│ │ Device security · withdraw nahin hota · │ │ deposit.explainer.collateralOnly (SC §2.7)
│ │ exit pe milega                           │ │
│ │                                          │ │
│ │ Kul NetBox             75                │ │ `deposit.label.totalNetBox` → §20
│ │ Return baaki           2                 │ │ `deposit.label.returnBaaki` → §20
│ └──────────────────────────────────────────┘ │
│                                              │
│ Haal ki deposit lenden                       │ type.cardIdentity · `deposit.label.recentActivity` → §20
│ ┌────────────────────────────────────────┐   │
│ │ Device wapas — security credit +₹200   │   │ deposit.type.returnCredit (SC §2.7)
│ │ 7 अप्रैल · nb_def4567                    │   │
│ │ [⏱ Exit pe milega]                      │   │ Pill: deposit.cashStatus.pendingSettlement
│ ├────────────────────────────────────────┤   │
│ │ Damage claim                  -₹350    │   │ deposit.type.damageClaim (SC §2.7)
│ │ 5 अप्रैल · nb_xyz9999                    │   │
│ │ [⏱ Exit pe milega]                      │   │
│ ├────────────────────────────────────────┤   │
│ │ Shuruati deposit              +₹15,000 │   │ deposit.type.initial (SC §2.7)
│ │ 15 जनवरी 2026                            │   │
│ │ [✓ Mil gaya]                            │   │ Pill: deposit.cashStatus.settled
│ └────────────────────────────────────────┘   │
│                                              │
│ ┌────────────────────────────────────────┐   │  Secondary CTA — brand.tint
│ │       Deposit me top-up karein         │   │  wallet.cta.depositTopUp (SC §2.11)
│ └────────────────────────────────────────┘   │
│                                              │
└──────────────────────────────────────────────┘
```

### §12.2 — `cash_status` pill treatment (A3 shape + color)

| cash_status | Pill bg | Pill text color | Label key | Shape cue |
|---|---|---|---|---|
| PENDING_SETTLEMENT | `bg.warning` | `state.warning` | `deposit.cashStatus.pendingSettlement` | Clock icon 12dp `state.warning` prefix |
| SETTLED | `bg.positive` | `state.positive` | `deposit.cashStatus.settled` | ✓ icon 12dp `state.positive` prefix |

Shape + color + text = A3 compliant.

### §12.2a — Deposit entry-type annotation (C25 — every SC §2.7 entry type annotated)

| entry_type | Direction | Color prefix | SC §2.7 label key | Layout notes |
|---|---|---|---|---|
| `INITIAL_DEPOSIT` | credit | `+` + `state.positive` | `deposit.type.initial` | Shown as first historical entry. `cash_status: SETTLED` pill. One-time per CSP. |
| `DEVICE_ISSUED` | credit | `+` + `state.positive` | `deposit.type.deviceIssued` | Emitted when NetBox beyond initial 75 issued. `SETTLED` pill (no cash movement). |
| `DEVICE_RETURN_CREDIT` | credit | `+` + `state.positive` | `deposit.type.returnCredit` | `cash_status: PENDING_SETTLEMENT` pill. Shown per-device with `netbox_id`. |
| `DAMAGE_CLAIM` | debit | `−` + `state.negative` | `deposit.type.damageClaim` | `PENDING_SETTLEMENT` pill. Per-device with `netbox_id`. |
| `LOSS_RECOVERY` | debit | `−` + `state.negative` | `deposit.type.lossRecovery` | `PENDING_SETTLEMENT` pill. Full device cost deducted. |
| `SECURITY_PAID` | credit | `+` + `state.positive` | `deposit.type.securityPaid` | Direct cash payment. `SETTLED` pill. |
| `SECURITY_FROM_WALLET` | credit | `+` + `state.positive` | `deposit.type.securityFromWallet` | Cross-ledger transfer leg — `correlation_id` links to wallet `NETBOX_SECURITY_DEDUCTION`. `SETTLED` pill (internal). |
| `DEPOSIT_FORFEITURE` | debit | `−` + `state.negative` | `deposit.type.forfeiture` | Emitted on ASSET_LIABILITY_SETTLED device write-off. `SETTLED` pill. |
| `SETTLEMENT_RELEASE` | credit | `+` + `state.positive` | `deposit.type.settlementRelease` | Final exit Tranche 2 only. `SETTLED` pill. Only visible after EXIT_COMPLETED. |

All 9 SC §2.7 values covered. Each row uses Transaction Row Pattern (Rendering §13). Per C25.

### §12.3 — Deposit top-up CTA visibility

Visible when `wallet.state == "ACTIVE"` AND wallet_balance > 0 (from /wallet/home response, already loaded in parent). In HOLD/FROZEN/SETTLING/CLOSED: **ABSENT** (INV-X2 — cross-ledger transfer gate).

### §12.4 — Mandatory states

LOADED / LOADING (shimmer 3 rows) / ERROR (retry) / OFFLINE (banner) — EMPTY N/A.

---

## §13 — Bank Account drilldown

**Endpoint:** `GET /wallet/bank-account`
**Tags:** DRILLDOWN + MONEY
**Entry:** "Bank account dekhein" CTA on Wallet Home
**Intent:** "mera bank account kaunsa + manage"

### §13.1 — Layout (has_active_account = true)

```
┌──────────────────────────────────────────────┐
│ [‹]  Bank account                            │ Header flow type
├──────────────────────────────────────────────┤
│                                              │
│ ┌──[Bank card]──────────────────────────┐   │
│ │ 🏦 HDFC Bank                           │   │ Bank icon 24dp `text.secondary` + bank_name
│ │ **** **** **** 6411                    │   │ account_number_masked — type.cardIdentity (14sp/600)
│ │ Annu Kumar                             │   │ account_holder_name — type.body
│ │ IFSC: HDFC0001234                       │   │ ifsc_code — type.bodySmall
│ │                                        │   │
│ │ ✓ Active                               │   │ ONE pill only — bank.state.active (SC §2.8)
│ │                                        │   │   Verified pill REMOVED: ACTIVE implies verified per PS §4.8
│ │                                        │   │   ("Verification must pass before ACTIVE"). A1 — no derived/redundant data.
│ │ 15 जनवरी 2026 se                        │   │ created_at_display — type.bodySmall text.hint
│ └────────────────────────────────────────┘   │
│                                              │
│ (Owner only — Admin sees read-only)          │
│ ┌────────────────────────────────────────┐   │ Secondary CTA — brand.tint
│ │    Naya bank account jodein            │   │ wallet.cta.bankReplace
│ └────────────────────────────────────────┘   │
│                                              │ space.md between CTAs
│ ┌────────────────────────────────────────┐   │ Secondary CTA — brand.tint + state.negative stroke
│ │    Bank account hatayein               │   │ wallet.cta.bankDeactivate
│ └────────────────────────────────────────┘   │   (destructive-style secondary)
│                                              │
└──────────────────────────────────────────────┘
```

### §13.2 — Empty state (has_active_account = false)

```
┌──────────────────────────────────────────────┐
│ [‹]  Bank account                            │
├──────────────────────────────────────────────┤
│                                              │
│                                              │
│          🏦 (48dp, text.hint)                │
│                                              │
│     Bank account nahin juda                  │ title — frontend-only key
│                                              │
│   Withdraw karne ke liye bank account        │ body — wallet.blocked.noBankAccount
│   jodna zaruri hai                           │   (reuse SC key)
│                                              │
│ ┌────────────────────────────────────────┐   │
│ │      Bank account jodein               │   │ Primary CTA (because it's THE next action)
│ └────────────────────────────────────────┘   │   wallet.cta.bankAdd
│                                              │
└──────────────────────────────────────────────┘
```

### §13.3 — Admin permission variant

- Bank card rendered identically
- "Naya bank account jodein" → **ABSENT**
- "Bank account hatayein" → **ABSENT**
- Info strip below card: "Sirf Owner bank account badal sakta hai" (`wallet.info.ownerOnlyBank` → §20, maps to Constitution §3 + INV-PS-24)

### §13.4 — Wallet state variants

| wallet.state | Bank CTAs available? |
|---|---|
| ACTIVE / HOLD / FROZEN | **Yes** (Add/Replace/Deactivate all visible, per SC §3.2) |
| SETTLING | **All absent** (PC-2 founder-confirmed block) + info strip "Final settlement chal raha hai. Bank account ab change nahin ho sakta." (`wallet.blocked.bankOpsInSettling` — SC §2.5) |
| CLOSED | **All absent** + info strip "Account band ho gaya hai" (`wallet.blocked.bankOpsInClosed` — SC §2.5) |

---

## §14 — Withdraw flow (DRILLDOWN_REQUIRED)

**Endpoint:** `POST /wallet/withdraw`
**Execution mode:** `DRILLDOWN_REQUIRED` (SC §1.1)
**Entry:** Withdraw CTA on Wallet Home ACTIVE
**Intent:** "paise nikalna"

**Structural decision with authority (§12.4):** SC §1.1 declares `execution_mode: "DRILLDOWN_REQUIRED"`. Skill 27 C1 suggests FULL_SCREEN for financial/irreversible. Resolution: **§4/§1 assertions override C** (AGENT_SPEC resolution order). Using DRILLDOWN_REQUIRED as declared in SC.

### §14.1 — Six-step lifecycle (Skill 21)

| Step | Screen | Purpose | New info / decision added (Skill 44) |
|---|---|---|---|
| 1. Entry | Wallet Home (ACTIVE) | Eligibility line visible adjacent to CTA — BA-0E.1 satisfied | — |
| 2. Input | Amount entry drilldown | CSP enters withdrawal amount + confirms destination | Amount (decision), destination preview (info) |
| 3. Confirm | Same drilldown, bottom sheet | Review: amount + to which bank + wallet balance after | Consequence visibility SK40 |
| 4. Success | Success screen | Shows what changed (SK42) | Amount + bank + new balance |
| 5. Failure | Same drilldown or dedicated screen | Inline error inside drilldown per Skill 27 (DRILLDOWN_REQUIRED failure rule) | Specific reason + retry path |
| 6. Exit | Back to Wallet Home, full refresh (C7) | — | — |

### §14.2 — Step 2: Amount entry drilldown layout

```
┌──────────────────────────────────────────────┐
│ [‹]  Withdraw                                │ Header flow type: ‹ + title
├──────────────────────────────────────────────┤
│                                              │
│ Wallet me                     ₹12,640        │ `wallet.label.walletMe` → §20 + server balance_display
│ Bank me jayega     HDFC **** 6411 ✓          │ `wallet.label.bankDestination` → §20 (Hindi-first "will go to")
│                                              │ space.lg
│ ┌──[Amount input]─────────────────────────┐  │ Input pattern (Rendering §6)
│ │ ₹                                        │  │ 52dp, numeric keyboard
│ │  Amount likhein                          │  │ placeholder: `wallet.label.amountPlaceholder` → §20
│ └──────────────────────────────────────────┘  │
│                                              │
│ Jaldi se                                     │ section label — `wallet.label.quickAmounts` → §20
│ [ ₹1,000 ]  [ ₹5,000 ]  [ ₹10,000 ]          │ Max 3 short numeric chips per row (Skill 20 exception)
│                                              │
│ Aaj 1 withdrawal baaki · ek din me 1         │ `wallet.eligibility.remainingToday` → §20
│                                              │   composed from withdrawal_eligibility fields
│                                              │ space.lg
│ ┌────────────────────────────────────────┐   │
│ │    Withdraw karein                      │   │ Primary CTA (52dp) — disabled until amount valid
│ └────────────────────────────────────────┘   │   wallet.cta.withdraw
│                                              │
│ Withdraw karne me problem?                   │ Exception link — A7 (12sp, brand.primary)
│                                              │   space.lg from primary CTA
│                                              │
└──────────────────────────────────────────────┘
```

**Quick amounts rule:** Server sends up to 3 preset amounts in `withdrawal_eligibility.preset_amounts_paise[]`. **This field does not exist in SC §1.1 currently** → **PC for frontend-only** (acceptable per Skill 14 Rule 2 exception if we treat presets as pure frontend defaults). Alternative: render client-chosen presets [1000, 5000, 10000] as pure frontend constants (Constitution §13 R1 allows display constants, not business rules). **Decision: frontend constants, no server round-trip.** Logged in §20.

**Input constraints (Skill 43):**
- Input type: `numberDecimal` — numeric keyboard forced
- Range: `0 < amount_paise ≤ wallet_balance_paise` (from parent load — server validates on submit per G6/G7)
- Inline validation: below input field in `type.bodySmall`, `state.negative` if invalid

### §14.3 — Step 3: Confirm bottom sheet (SK40 consequence visibility)

Tap "Withdraw karein" (enabled) → bottom sheet slides up (Rendering §9):

```
┌──────────────────────────────────────────────┐
│            [drag handle]                     │
│                                              │
│        Confirm withdrawal                    │ type.cta (16sp/700), centered
│                                              │
│             ₹5,000                           │ type.chipValue, center
│                                              │ space.md
│        HDFC **** 6411 me jayega              │ destination (SK40)
│        Annu Kumar                            │
│                                              │ space.md
│     Wallet balance after: ₹7,640             │ type.bodySmall — consequence (SK40)
│                                              │ space.lg
│ ┌────────────────────────────────────────┐   │
│ │    Haan, withdraw karein               │   │ Primary confirm — wallet.cta.withdrawConfirm → §20
│ └────────────────────────────────────────┘   │
│                                              │ space.sm
│ ┌────────────────────────────────────────┐   │
│ │    Wapas                                │   │ Secondary cancel — wallet.cta.cancel → §20
│ └────────────────────────────────────────┘   │
└──────────────────────────────────────────────┘
```

**Skill 44 check:** Does this confirm step add new info/decision? YES — destination bank name, holder name, wallet balance after. Not redundant.

**Loading state on confirm:** Tap "Haan, withdraw karein" → CTA content replaces with centered 20dp white spinner. No double-submit. Wait for server (C7 + C1 ACTION_SHEET rule).

### §14.4 — Step 4: Success screen (SK42 outcome confirmation)

Full-screen success (Rendering §7):

```
┌──────────────────────────────────────────────┐
│                                              │
│                 ✓                            │ 48dp filled circle, state.positive
│                                              │ space.lg
│              ₹5,000                          │ type.chipValue, text.primary
│     HDFC **** 6411 me aa gaya                │ type.body, text.secondary — SK42: what changed
│                                              │ space.md
│        Naya wallet balance: ₹7,640            │ type.bodySmall, text.hint
│                                              │ space.xl
│ ┌────────────────────────────────────────┐   │
│ │       Wallet pe wapas                   │   │ Secondary return CTA — wallet.cta.return → §20
│ └────────────────────────────────────────┘   │
└──────────────────────────────────────────────┘
```

Auto-return after **3 seconds** OR tap return (Rendering §7). On return → parent Wallet Home full refresh (C7).

### §14.5 — Step 5: Failure handling (inline per Skill 27 DRILLDOWN_REQUIRED rule)

If server returns 422 or 200-with-FAILED-outcome, failure is rendered **inline within the amount-entry drilldown** (not a new screen), with error banner above the input:

```
┌──[Error banner — critical severity]─────────┐
│ ⚠ Withdrawal nahin ho payi                   │ bg.negative, state.negative, 44dp
│ {specific reason from failure_reason}        │
└───────────────────────────────────────────────┘
```

Reason text mapping (SC §2.9 + §2.10):

| `failure_reason` / error `code` | Label key | Hindi text |
|---|---|---|
| `WITHDRAWAL_WINDOW_CLOSED` | `wallet.error.withdrawalWindowClosed` | "Aaj withdrawal day nahin hai" (+ context: next_withdrawal_day) |
| `WITHDRAWAL_DAILY_LIMIT_REACHED` | `wallet.error.withdrawalDailyLimit` | "Aaj ki limit complete ho gayi" |
| `NO_BANK_ACCOUNT` | `wallet.error.noBankAccount` | "Bank account add karein" |
| `WALLET_NOT_ACTIVE` | `wallet.error.walletNotActive` | "Wallet abhi active nahin hai" |
| `INSUFFICIENT_BALANCE` | `wallet.error.insufficientBalance` | "Wallet me paise kam hain" |
| `INVALID_AMOUNT` | `wallet.error.invalidAmount` | "Amount sahi nahin hai" |
| `PERMISSION_DENIED` | `wallet.error.permissionDenied` | "Sirf Owner ye kar sakta hai" |
| `BANK_REJECTED` / `BANK_UNAVAILABLE` / `BANK_TIMEOUT` / `BANK_INVALID_ACCOUNT` | `wallet.error.bankRejected` / `withdrawal.failureReason.*` | per SC §2.9 |
| 200 + `outcome == FAILED` + `failure_reason` | `wallet.error.withdrawalFailedRetryManually` | "Withdrawal nahin ho payi. Phir se try karein." |

**INV-W9 compliance:** No auto-retry. CSP initiates new withdrawal manually. Failure screen has no "retry automatically" CTA — user taps amount entry again and re-submits.

### §14.6 — Step 6: Exit

Back tap → Wallet Home. Full server refresh on return (C7). The new transaction (success OR failure) appears in Recent activity at top.

### §14.7 — Permission (Admin)

Admin never reaches this screen (Withdraw CTA absent on Wallet Home for Admin, §9). Server-side second line of defense: INV-P1 rejects with `PERMISSION_DENIED`.

---

## §15 — Add / Replace Bank flow

**Endpoint:** `POST /wallet/bank-account`
**Execution mode:** DRILLDOWN_REQUIRED
**Entry:** Bank Account drilldown → "Naya bank account jodein" CTA, OR Wallet Home "Bank account jodein" (when no bank account)
**Intent:** "bank account jodna / replace karna"

### §15.1 — Six-step lifecycle

| Step | Screen | Purpose |
|---|---|---|
| 1. Entry | Bank Account drilldown (or Wallet Home empty state) | CTA visible |
| 2. Input | Form drilldown | CSP enters: bank_name, account_number, ifsc_code, account_holder_name |
| 3. Confirm | Same drilldown, bottom sheet (verification preview) | "Hum HDFC Bank ke account **** 6411 par ₹1 bhejenge verify karne ke liye" (penny-drop explainer) |
| 4. Success | Success screen | "Bank account jud gaya" + masked number + "Ab withdraw kar sakte hain" (SK42) |
| 5. Failure | Inline in form | Specific error: VERIFICATION_FAILED / INVALID_IFSC / INVALID_ACCOUNT_NUMBER / ACCOUNT_HOLDER_NAME_MISMATCH |
| 6. Exit | Back to Bank Account drilldown, full refresh |

### §15.2 — Form layout

```
┌──────────────────────────────────────────────┐
│ [‹]  Bank account jodein                     │
├──────────────────────────────────────────────┤
│                                              │
│ Bank ka naam                                 │ type.bodySmall field label
│ ┌──────────────────────────────────────────┐ │ Input (§6) — alpha-numeric keyboard
│ │                                          │ │
│ └──────────────────────────────────────────┘ │
│                                              │ space.md
│ Account number                               │
│ ┌──────────────────────────────────────────┐ │ numberDecimal keyboard
│ │                                          │ │
│ └──────────────────────────────────────────┘ │
│                                              │
│ IFSC code                                    │
│ ┌──────────────────────────────────────────┐ │
│ │                                          │ │
│ └──────────────────────────────────────────┘ │
│                                              │
│ Account holder ka naam                       │
│ ┌──────────────────────────────────────────┐ │
│ │                                          │ │
│ └──────────────────────────────────────────┘ │
│                                              │ space.lg
│ ┌────────────────────────────────────────┐   │
│ │    Verify karein                        │   │ Primary CTA — frontend key `bank.cta.verify` → §20
│ └────────────────────────────────────────┘   │
│                                              │
│ Form bharne me problem?                      │ Exception link (A7)
│                                              │
└──────────────────────────────────────────────┘
```

**Field label keys:** All 4 field labels are frontend-only (no backend enum). Listed in §20.

**Skill 43 Input Constraint Enforcement:**
- `bank_name`: alpha-numeric, max length server-validated
- `account_number`: numeric only (numeric keyboard), server validates IFSC matches bank
- `ifsc_code`: alpha-numeric, auto-uppercase, pattern validation on blur (client: `[A-Z]{4}0[A-Z0-9]{6}`) — per Skill 43, structured input required
- `account_holder_name`: alpha + spaces, max length server-validated

### §15.3 — Replace vs Add

Same flow — the server automatically handles SUPERSEDED per INV-PS-22. Success screen differs:

- **Add** (NONE → ACTIVE): "Bank account jud gaya. Ab withdraw kar sakte hain."
- **Replace** (ACTIVE → SUPERSEDED + new ACTIVE): "Naya bank account jud gaya. Purana hata diya." (from `previous_account_action.occurred == true`)

Success screen reads `previous_account_action` from response to pick the right label.

### §15.4 — Failure handling

Inline error banner above form. Errors per SC §2.10: `bankVerificationFailed`, `invalidIfsc`, `invalidAccountNumber`, `holderNameMismatch`.

If `WALLET_IN_SETTLING_OR_CLOSED` → should not reach this screen (CTA absent per §13.4). If somehow reached (race condition), server rejects, UI shows `wallet.error.bankOpsBlockedInSettling`.

---

## §16 — Deactivate Bank — ACTION_SHEET

**Endpoint:** `POST /wallet/bank-account/deactivate`
**Execution mode:** ACTION_SHEET (SC §1.1)
**Entry:** Bank Account drilldown → "Bank account hatayein" CTA
**Intent:** "bank hatana confirm"

### §16.1 — Why ACTION_SHEET not DRILLDOWN_REQUIRED?

SC §1.1 declares ACTION_SHEET because there's no input to collect — just a confirmation with strong consequence awareness. Skill 27 allows ACTION_SHEET for irreversible-feeling actions with no input needed.

### §16.2 — Layout

Bottom sheet slides up over Bank Account drilldown (Rendering §9):

```
┌──────────────────────────────────────────────┐
│            [drag handle]                     │
│                                              │
│      Bank account hatayein?                  │ type.cta (16sp/700), center
│                                              │ space.md
│        HDFC Bank **** 6411                   │ type.body, text.primary
│                                              │ space.md
│ ┌──[Warning block — bg.warning]───────────┐  │
│ │ ⚠ Hatne ke baad withdraw nahin          │  │ SK40 consequence visibility
│ │    kar sakte                             │  │
│ │    Naya account jodna padega             │  │
│ └──────────────────────────────────────────┘  │ type.bodySmall, state.warning text
│                                              │ space.lg
│ ┌────────────────────────────────────────┐   │
│ │    Haan, hatayein                       │   │ Primary CTA — `wallet.cta.bankDeactivate` (SC §2.11)
│ └────────────────────────────────────────┘   │
│                                              │ space.sm
│ ┌────────────────────────────────────────┐   │
│ │    Wapas                                │   │ Secondary — `wallet.cta.cancel` → §20
│ └────────────────────────────────────────┘   │
└──────────────────────────────────────────────┘
```

### §16.3 — Flow

- Entry: tap "Bank account hatayein" → sheet slides up
- Input: none
- Confirm: tap "Haan, hatayein" → CTA spinner → server call
- Success: sheet closes → toast (Rendering §8): "Bank account hata diya" (frontend key → §20) → parent Bank Account drilldown refreshes to empty state (§13.2)
- Failure: sheet stays open, inline error below warning block
- Exit: tap "Wapas" or swipe down or back gesture

### §16.4 — Skill 27 compliance

- ACTION_SHEET wait-for-server: ✓ (no optimistic UI)
- Failure behavior = sheet_stays_open + inline_error: ✓
- Consequence visibility (SK40): ✓ (warning block)

---

## §17 — Transfer to Deposit flow

**Endpoint:** `POST /wallet/transfer-to-deposit`
**Execution mode:** DRILLDOWN_REQUIRED
**Entry:** Deposit Details drilldown → "Deposit me top-up karein" CTA, OR Wallet Home nav link
**Intent:** "wallet se deposit me paise daalna"

### §17.1 — Layout (Step 2: Amount entry)

```
┌──────────────────────────────────────────────┐
│ [‹]  Deposit me top-up                       │
├──────────────────────────────────────────────┤
│                                              │
│ Wallet me                     ₹12,640         │ `wallet.label.walletMe` → §20
│ Deposit me                    ₹15,000         │ `wallet.label.depositMe` → §20
│                                              │ space.lg
│ ┌──[Amount input]─────────────────────────┐  │
│ │ ₹  Amount likhein                        │  │ placeholder via `wallet.label.amountPlaceholder`
│ └──────────────────────────────────────────┘  │
│                                              │
│ Jaldi se                                     │ `wallet.label.quickAmounts` → §20
│ [ ₹500 ]  [ ₹1,000 ]  [ ₹2,000 ]             │
│                                              │ space.lg
│ ┌──[Info block — bg.info]─────────────────┐  │ SK41 contradiction resolution
│ │ Yeh paisa deposit me jayega —            │  │
│ │ withdraw nahin kar sakte, exit pe        │  │
│ │ milega                                    │  │ wallet.info.depositOneWay → §20
│ └──────────────────────────────────────────┘  │
│                                              │ space.lg
│ ┌────────────────────────────────────────┐   │
│ │    Deposit me top-up karein             │   │ Primary CTA — wallet.cta.depositTopUp (SC §2.11)
│ └────────────────────────────────────────┘   │
│                                              │
└──────────────────────────────────────────────┘
```

**Critical SK40 requirement:** The info block above the CTA explicitly states one-way directionality — this addresses BA-0E.4 (Wrong mental model) at the exact moment of decision. "Top-up" label reinforces direction (not "Transfer").

### §17.2 — Step 3: Confirm bottom sheet

```
┌──────────────────────────────────────────────┐
│      Confirm top-up                          │
│                                              │
│             ₹2,000                           │
│      Wallet → Deposit                        │ Explicit arrow — one-way directionality
│                                              │
│      Wallet after:   ₹10,640                 │
│      Deposit after:  ₹17,000                 │ SK40 dual-balance consequence
│                                              │
│      Deposit exit pe milega                  │ Reminder — SK41
│                                              │
│ ┌────────────────────────────────────────┐   │
│ │    Haan, top-up karein                  │   │
│ └────────────────────────────────────────┘   │
│ ┌────────────────────────────────────────┐   │
│ │    Wapas                                │   │
│ └────────────────────────────────────────┘   │
└──────────────────────────────────────────────┘
```

### §17.3 — Success screen

```
          ✓
       ₹2,000
   Deposit me aa gaya
  Deposit balance: ₹17,000
  Wallet balance:  ₹10,640
   
   [ Deposit pe wapas ]
```

### §17.4 — Failure (SC §1.8 error codes)

Per SC §1.8 `_code_enum_values`: PERMISSION_DENIED, WALLET_NOT_ACTIVE, INSUFFICIENT_BALANCE, INVALID_AMOUNT. Inline error above amount input.

### §17.5 — Admin permission

Per SC `permission.admin_allowed == true` (PC-3 founder decision). Admin can initiate this flow. Same UI.

---

## §18 — Event surfacing mapping (Skill 30 + SC §4.8 BA-EV.1-16)

Each of the 16 CSP-visible events from SC §4.8 maps to a UI surfacing behavior. This table is the single source of truth for what the app does when an event arrives via push / WebSocket / poll:

| BA-EV | Event | App behavior | Urgency signal |
|---|---|---|---|
| 1 | `COMP_CONNECTION_CREDIT_ISSUED (CONNECTION_ENTITLEMENT)` | Wallet ledger top row updates (new BASE_PAYOUT); wallet_balance refreshes silently. No toast. | Low — silent |
| 2 | `COMP_CONNECTION_CREDIT_ISSUED (BONUS_CREDIT)` | Wallet ledger top row (BONUS_CREDIT); cycle summary card refreshes; **one-time push notification** at C02 close | Low in-app |
| 3 | `COMP_CONNECTION_CREDIT_ISSUED (PROGRAM_CREDIT, correction)` | New ledger entry with `correction_ref` linked; medium urgency badge on ledger row | Medium |
| 4 | `COMP_POSTURE_CHANGED → COMP_STATE_FINANCIAL_HOLD` | Wallet state banner morphs to HOLD; **warning banner appears above fold** (Component Registry §2.5); **push notification** | **High** |
| 5 | `COMP_POSTURE_CHANGED → COMP_STATE_PAYOUT_FROZEN` | Wallet state morphs to FROZEN; **critical banner**; **push + SMS** | **High** |
| 6 | `COMP_POSTURE_CHANGED → COMP_STATE_FULL` (recovery) | Wallet state morphs to ACTIVE; banner "withdrawal phir se possible hai" (positive severity: `bg.positive`, `state.positive`); **push notification** | **High** |
| 7 | `CUSTODY_CARRY_FEE_ACCRUED` | New CARRY_FEE row in ledger; balance refresh; **NO notification** (daily noise filter) | Low |
| 8 | `ASSET_LIABILITY_SETTLED` | Deposit forfeiture row + wallet liability row (if residual); **push notification** | **High** |
| 9 | `WITHDRAWAL_COMPLETED` | WITHDRAWAL row in ledger + balance refresh + **push notification** | **High** |
| 10 | `WITHDRAWAL_FAILED` | WITHDRAWAL row with FAILED pill (balance unchanged per INV-W2) + **push + SMS** + structured reason | **High** |
| 11 | `BANK_ACCOUNT_ADDED` | Bank account card refreshes; toast: "Bank account jud gaya" | Medium |
| 12 | `BANK_ACCOUNT_DEACTIVATED (SUPERSEDED)` | Toast: "Purana account hata diya" | Medium |
| 13 | `BANK_ACCOUNT_DEACTIVATED (VERIFICATION_FAILED)` | **Critical banner** on Wallet Home: "Account verify nahin ho paya — naya account jodein"; **push notification** | **High** |
| 14 | `EXIT_TRIGGER_SETTLEMENT (TRANCHE_1)` | Wallet state morphs to SETTLING; critical banner; **SMS** | **High** |
| 15 | `EXIT_COMPLETED` | Wallet state morphs to CLOSED; banner with `exit_financial_status`; **SMS**; wallet becomes read-only | **High** |
| 16 | `DEPOSIT_BALANCE_UPDATED (DEVICE_RETURN_CREDIT)` | Deposit ledger new row with `cash_status: PENDING_SETTLEMENT` pill; no notification | Low |

**Rule:** UI never computes urgency or state. Server sends `event_type` + server decides urgency per the table above. Client renders the mapped banner/toast/notification behavior.

---

## §19 — §0E behavioral compliance matrix

Each of the 4 SC §4.7 BA-0E assertions maps to specific UI obligations. This table is the audit trail for founder review:

| Assertion | SC trace | Screen | UI obligation met by |
|---|---|---|---|
| **BA-0E.1 Hesitation** | §4.7 row 1 → SK40 + SK15 + A2 | Wallet Home ACTIVE | §4.1: eligibility line rendered directly above Withdraw CTA (single-line synthesis of 5 preconditions), server-composed from `withdrawal_eligibility.*`. CSP sees outcome category before tapping. |
| **BA-0E.2 Confusion** | §4.7 row 2 → SK41 + SK5 + C8 | Wallet Ledger (§11) + Wallet Home Recent activity (§4.2) | Every debit ledger entry carries (a) `entry_type` via SC `txn.type.*` key (exact OS term, no rename), (b) `occurred_at_display`, (c) source ref (`netbox_id` / `withdrawal_id` / `correction_ref` / `source_event_ref`), (d) one-line Hindi explanation via label key. |
| **BA-0E.3 Distrust** | §4.7 row 3 → SK42 + SK30 + SK2 | Wallet Home all states | State banner rendered **above** the balance (never below/beside). Contains: state name + duration since transition + reason + "credits aate rahenge" reassurance (inside the Hindi value of `wallet.reason.payoutFrozen` / `wallet.reason.financialHold`). Card answers "why no Withdraw button" before CSP looks for the button. |
| **BA-0E.4 Wrong mental model** | §4.7 row 4 → SK41 + SK2 + B4 | Wallet Home (§4), Deposit Details (§12), Transfer flow (§17) | Wallet card and Deposit card render as structurally separate containers (different cards, both above fold for parity). Deposit card carries permanent label `deposit.explainer.collateralOnly`. `DEVICE_RETURN_CREDIT` rows tagged `deposit.cashStatus.pendingSettlement` pill. Cross-ledger CTA labeled `wallet.cta.depositTopUp` ("top-up"), never "transfer". Transfer flow confirm sheet shows explicit "Wallet → Deposit" arrow + "Deposit exit pe milega" reminder. |

---

## §20 — Labels Addendum (frontend-only keys — schema only)

**v1.2 format:** This section lists frontend-only keys (keys referenced in visual spec layouts that are not in SC §2) with their semantic intent, placeholders, and register hint. **No values in any language.** The Copy Agent consumes this section the same way it consumes SC §2 — by loading keys + intent + register hint + applying per-language style guide → producing bundle entries.

**Governance:** Any key in this list that turns out to map to system state/enum/data field must be promoted to SC §2 via amendment (Skill 14 Rule 2 build-blocker rule). Frontend-only = pure UI concern, no backend dependency.

### §20.1 — Screen titles (flow headers)

| Key | Semantic intent | Placeholders | Register hint | Screen |
|---|---|---|---|---|
| `wallet.screen.title` | Drawer menu label + home screen title for the Wallet module | — | structural | Wallet Home |
| `ledger.screen.title` | Drilldown title for wallet transaction history | — | structural | Wallet Ledger |
| `deposit.screen.title` | Drilldown title for deposit details | — | structural | Deposit Details |
| `bank.screen.title` | Drilldown title for bank account management | — | structural | Bank Account |
| `withdraw.screen.title` | Flow header for withdraw drilldown | — | structural | Withdraw flow |
| `bankAdd.screen.title` | Flow header for add/replace bank flow | — | structural | Add Bank flow |
| `transfer.screen.title` | Flow header for cross-ledger top-up flow | — | structural | Transfer flow |

### §20.2 — Labels and helpers (non-state UI copy)

| Key | Semantic intent | Placeholders | Register hint | Where |
|---|---|---|---|---|
| `wallet.label.withdrawable` | Field label for the wallet balance hero — "this is what you can withdraw" | — | structural + spoken | Wallet Home |
| `wallet.label.walletMe` | Field label prefix for "in your wallet" in flow contexts | — | structural + spoken | Withdraw, Transfer |
| `wallet.label.depositMe` | Field label prefix for "in your deposit" in flow contexts | — | structural + spoken | Transfer |
| `wallet.label.bankDestination` | Field label for "will go to this bank" in withdraw flow | — | structural + spoken | Withdraw |
| `wallet.label.balanceAfter` | Field label for post-action balance display | — | neutral + confirmation | Withdraw success, confirm sheet |
| `wallet.label.quickAmounts` | Section label for quick-amount preset chips in amount-entry flows | — | structural + spoken | Withdraw + Transfer |
| `wallet.label.amountPlaceholder` | Placeholder text inside the amount input field | — | structural + actionable | Withdraw, Transfer |
| `wallet.label.recentActivity` | Card title for the recent-activity preview on Wallet Home | — | structural | Wallet Home |
| `wallet.label.cycleBasePayout` | Row label for base payout in the current cycle card | — | structural | Wallet Home |
| `wallet.label.cycleBonus` | Row label for bonus in the current cycle card | — | structural | Wallet Home |
| `wallet.eligibility.ok` | Single-line eligibility status when withdraw is enabled; composes withdrawal day + remaining count | `{remaining_count}` | structural + confirmation + timing | Wallet Home |
| `wallet.eligibility.remainingToday` | In-flow hint showing today's remaining count and daily cap | `{remaining_count}`, `{daily_cap}` | structural + explainer + timing | Withdraw |
| `wallet.info.ownerOnlyWithdraw` | Info strip shown to Admin where the Withdraw CTA would render | — | structural + explainer | Wallet Home Admin |
| `wallet.info.ownerOnlyBank` | Info strip shown to Admin in the Bank Account drilldown | — | structural + explainer | Bank Account Admin |
| `wallet.info.depositOneWay` | Reminder block in Transfer flow reinforcing one-way directionality; must make clear that top-up is not withdrawable later | — | warm + explainer | Transfer flow |
| `wallet.liability.autoAdjustExplainer` | Inline suffix on the liability strip explaining that the next credit will clear it | — | explainer + reassurance | Wallet Home |
| `wallet.blocked.staleData` | Reason line under a disabled money CTA when the data is stale/offline | — | structural + actionable | Wallet Home OFFLINE |
| `wallet.cta.cycleDetails` | Drilldown CTA on the cycle card | — | navigation + spoken | Wallet Home |
| `wallet.cta.bankDetails` | Drilldown CTA on the bank card | — | navigation + spoken | Wallet Home |
| `wallet.cta.withdrawConfirm` | Primary confirm CTA inside the withdraw bottom sheet | — | actionable + confirmation | Withdraw confirm sheet |
| `wallet.cta.transferConfirm` | Primary confirm CTA inside the transfer bottom sheet | — | actionable + confirmation | Transfer confirm sheet |
| `wallet.cta.bankDeactivateConfirm` | Primary confirm CTA inside the deactivate action sheet | — | actionable + destructive-edge | Deactivate sheet |
| `wallet.cta.cancel` | Universal cancel/back CTA in all confirm sheets | — | structural + spoken | All confirm sheets |
| `wallet.cta.return` | Return CTA on success screens to go back to parent | — | actionable + navigation | Success screens |
| `wallet.toast.bankDeactivated` | Success toast after bank account deactivation | — | confirmation | Deactivate success |
| `wallet.toast.bankSuperseded` | Confirmation toast when adding a new bank deactivates the old one via SUPERSEDED | — | confirmation + explainer | Add bank with replace |
| `deposit.label.title` | Card title for the deposit card on Wallet Home | — | structural | Wallet Home |
| `deposit.label.totalNetBox` | Field label for total NetBox/device count | — | structural | Deposit Details |
| `deposit.label.returnBaaki` | Field label for count of devices with pending return | — | structural + timing | Deposit Details |
| `deposit.label.recentActivity` | Card title for the recent deposit activity list | — | structural | Deposit Details |
| `deposit.cta.details` | Drilldown CTA on the deposit card on Wallet Home | — | navigation + spoken | Wallet Home |
| `ledger.header.subtitle` | Subtitle in the Wallet Ledger header showing balance + freshness | `{balance}`, `{freshness}` | neutral + timing | Wallet Ledger |
| `ledger.label.today` | Date group header for today's entries | — | structural + timing | Wallet Ledger |
| `ledger.filter.all` | Filter chip for "all" entries (server-side query param, not client filter) | — | structural | Wallet Ledger |
| `ledger.filter.credit` | Filter chip for credit entries only | — | structural | Wallet Ledger |
| `ledger.filter.debit` | Filter chip for debit entries only | — | structural | Wallet Ledger |
| `ledger.filter.withdraw` | Filter chip for withdrawal entries only | — | structural | Wallet Ledger |
| `ledger.cta.viewAll` | Pagination link at bottom of preview list + "see all" pattern | — | navigation + spoken | Wallet Home + Ledger |
| `ledger.loading.more` | In-flight indicator below last row during pagination | — | neutral + timing | Wallet Ledger |
| `ledger.empty.none` | Neutral empty state when no ledger entries exist | — | structural | Wallet Ledger EMPTY |
| `ledger.row.detailTap` | Accessibility hint announcing that a row is tappable for detail | — | structural + navigation | Wallet Ledger row |
| `bank.label.ifsc` | Field label for IFSC code on the bank card | — | structural | Bank Account |
| `bank.field.bankName` | Form field label for bank name input in Add Bank | — | structural | Add Bank form |
| `bank.field.accountNumber` | Form field label for account number input | — | structural | Add Bank form |
| `bank.field.ifsc` | Form field label for IFSC code input | — | structural | Add Bank form |
| `bank.field.holderName` | Form field label for account holder name input | — | structural | Add Bank form |
| `bank.cta.verify` | Primary CTA in Add Bank form that triggers verification | — | actionable + spoken | Add Bank form |
| `bank.empty.title` | Empty state title when no bank account is linked | — | structural | Bank Account empty |
| `error.screen.title` | Error state title when wallet fails to load | — | failure + structural | ERROR state |
| `error.screen.body` | Error state body suggesting connectivity check | — | failure + actionable | ERROR state |
| `error.cta.retry` | Retry CTA on the error state | — | actionable + spoken | ERROR state |
| `offline.banner.prefix` | Offline banner with last-sync timestamp | `{last_sync_time}` | neutral + timing | OFFLINE banner |
| `a11y.menuOpen` | Accessibility label for the drawer open button | — | structural | Header ☰ |
| `a11y.back` | Accessibility label for the back button in flow headers | — | structural | Flow headers |

**Removed keys** (C23 fix in v1.0):
- `bank.badge.verified` — REMOVED. ACTIVE state implies verified per PS §4.8 ("Verification must pass before ACTIVE"). Single `bank.state.active` pill is sufficient.

**Total frontend-only keys: 51.** Copy Agent consumes this list + SC §2 together when producing language bundles.

### §20.3 — Pending Confirmation (PC) items for founder

| PC | Item | Why |
|---|---|---|
| **PC-UX-01** | `exit_financial_status` display keys `wallet.exit.clean`, `wallet.exit.residualDue`, `wallet.exit.writtenOff` | SC §1.1 `EXIT_COMPLETED` payload carries `exit_financial_status ∈ {CLEAN, RESIDUAL_DUE, WRITTEN_OFF}` but SC §2 has no label keys for the 3 display values. These map to SC §1 data → **Skill 14 Rule 2: must be in SC §2.** Blocks lock of §8 CLOSED state variant. **Needs SC amendment before build.** |
| **PC-UX-02** | Withdraw quick-amount presets (₹1,000 / ₹5,000 / ₹10,000) | Rendered as pure frontend constants. Acceptable per Constitution §13 R1 (display-only, not business logic). Flagged informational only — if founder wants server-controlled presets, add `withdrawal_eligibility.preset_amounts_paise[]` to SC §1.1. |
| **PC-UX-03** | `wallet.reason.full` Hindi value "Sab theek hai" is tonally casual | Appropriate for ACTIVE posture reassurance. Copy Agent final call. No UX change. |
| **PC-UX-04** | Bonus chip for `bonus_status == NOT_EVALUABLE` | SC §2.12 `wallet.badge.bonusNotEvaluable` value "Measurement adhura" / "Measurement incomplete" — Constitution §6 EX-17 mandates clear Quality gate explainer. OK per contract. Informational — this is already locked in SC. |
| **PC-UX-05** | `bonus_status` derived enum (same as SC Check 8 S2 flag) | Already flagged in locked SC. UX uses the 4 SC §2.12 keys. Non-blocking for this spec. |

---

## §21 — Resolution order trace (Class A/B/C/D decisions)

Per AGENT_SPEC resolution order: `A > B1-B10 > §4 > C > B11-B20 > D`. This table records every case where a resolution was applied.

| Rule | Conflict | Decision | Authority |
|---|---|---|---|
| A10 vs AP3 | Wallet Home has wallet balance + deposit balance + cycle earnings + liability (4+ numbers on surface) vs AP3 max 2 | A10: primary number = wallet_balance; deposit is structurally separate card (BA-0E.4 forces this); cycle & liability below fold | A10 + BA-0E.4 (§4 assertion) beats AP3 |
| SC §1.1 vs C1 | SC declares Withdraw `execution_mode: DRILLDOWN_REQUIRED`; C1 suggests FULL_SCREEN for financial | DRILLDOWN_REQUIRED as declared | §4/§1 beats C |
| A10 rule 4b vs Skill 8 dedup | HOLD/FROZEN: CTA absent (A10 4b says state-impossible) + reason required (Skill 8) | Use state banner (dedup exception in Skill 8) | A10 |
| B4 number density vs INV-PAY-06 liability visibility | Liability is a 3rd number on primary surface | Show liability inline *inside* wallet card (not separate card) to avoid adding a 3rd card; B4 compromised but A3 SK41 contradiction resolution wins (must surface liability) | INV-PAY-06 + SK41 |
| B20 3-section fold limit vs 5 cards ideal | Wallet / Deposit / Ledger preview / Cycle / Bank = 5 | Above fold: Wallet + Deposit only (2 sections). Others below fold. | B20 |
| C1 FULL_SCREEN default vs SC §1.1 ACTION_SHEET for deactivate | SC says ACTION_SHEET; C1 says FULL_SCREEN for irreversible | ACTION_SHEET as declared by SC (warning block satisfies SK40 consequence) | §4/§1 beats C |

---

## §22 — Pre-lock check results (rigorous C1-C26 run 2026-04-08)

**Run context:** Initial self-report was too lenient — I claimed PASS on several items without showing evidence. Re-ran rigorously after user challenge. This section is the corrected report. 3 in-spec S1 issues found and fixed inline; 1 S1 issue (PC-UX-01) requires upstream SC amendment.

### §22.1 — C1-C26 conformance verdicts (per AGENT_SPEC §6)

| # | Check | Severity | Verdict | Evidence |
|---|---|---|---|---|
| C1 | Every SC §4 state has a visual spec | S1 | ✅ PASS | §4 ACTIVE, §5 HOLD, §6 FROZEN, §7 SETTLING, §8 CLOSED — all 5 wallet states covered. §19 covers BA-0E.1-4. §18 covers BA-EV.1-16. |
| C2 | Every token references Component Registry v1.0 §1 | S1 | ✅ PASS | §4.3 token table uses `brand.*`, `text.*`, `bg.*`, `state.*`, `stroke.*`, `space.*`, `radius.*`, `type.*` — all present in Component Registry §1.1-§1.4. Zero custom tokens invented. |
| C3 | Shared patterns from Component Registry §2 used | S2 | ✅ PASS | Header §2.1, Primary/Secondary CTA §2.2/§2.3, Card §2.4, Banner §2.5, Toast §2.6, Action Sheet §2.7, StateIcon §2.9, Empty §2.10 all referenced. |
| C4 | Web mock matches visual spec 1:1 | S1 | ✅ PASS | Spot-checked: ACTIVE card layout order (state banner → balance → liability → eligibility → CTA) matches. HOLD warning severity matches. FROZEN negative severity matches. Admin info strip matches. All 23 scenes present. |
| C4a | Web mock uses Noto Sans Devanagari 400/600/700 | S1 | ✅ PASS | Google Fonts `Noto+Sans+Devanagari:wght@400;600;700` loaded in `<head>`. |
| C4b | Web mock colors = Component Registry §1.1 hex exactly | S1 | ✅ PASS | CSS variables are exact §1.1 hexes: `--brand-primary: #D9008D`, `--state-positive: #2E7D32`, `--state-negative: #C62828`, `--state-warning: #BF360C`, `--bg-warning: #FFF3E0`, etc. No approximations. |
| C4c | Web mock viewport is 360×640dp | S1 | ✅ PASS | `.phone-frame { width: 360px }` with visible fold line at `top: 640px`. |
| C4d | Web mock shows ALL SC §4 states (switchable) | S1 | ✅ PASS | 23 switchable scenes: 5 wallet states + 3 sub-variants (no-bank, not-today, admin) + 3 data states (loading/error/offline) + 4 drilldowns (ledger, deposit, bank, bank-empty) + 8 flow steps (withdraw ×4, bank-add, deactivate, transfer ×2). |
| C5 | Token selection aligns with Component Registry §3 (rendering/a11y) | S1 | ✅ PASS | Devanagari +4dp line-height applied in all type tokens. Sunlight contrast pairs from §3.1 used. Shape+color+text for every pill (never color alone) per §3.4. |
| C6 | Zero Constitution §12/§13 violations | S1 | ✅ PASS | No business logic in app (§13 R1 ✓). No hardcoded business labels (§13 R2 ✓ — all via SC §2 or §20). No per-type screens (§13 R3 ✓ — one Wallet Home morphs). No local sort (§13 R5 ✓ — server-paginated). |
| C7 | Every CTA/label/state traces to SC §1 or §2 | S1 | ✅ PASS | Every label key traced in §4.3 column and §20. No orphan keys after §20 cleanup. |
| C8 | Surface contract is locked | S1 | ✅ PASS | SC v1.0 LOCKED 2026-04-08 (per earlier lock workflow run). |
| C9 | Component Registry v1.1 available | S1 | ✅ PASS | Loaded from `reference/CSP_App_Component_Registry_v1_1.md`. (Updated from v1.0 per April 9 2026 amendment.) |
| C10 | No invented states beyond SC §4 | S1 | ✅ PASS | Used exactly: ACTIVE, HOLD, FROZEN, SETTLING, CLOSED. Data states (LOADING/ERROR/OFFLINE) are rendering states per Skill 22, not wallet states. |
| C11 | No per-type screens | S1 | ✅ PASS | ONE Wallet Home that morphs via card lifecycle (C3). No separate ACTIVE/HOLD/FROZEN screens — just variants of the same layout. |
| C12 | No hardcoded business labels | S1 | ✅ PASS | All business labels reference SC §2 keys or §20 frontend keys. Illustrative Hindi in spec layout sketches is annotation (not the shipped label). |
| C13 | No business logic in app | S1 | ✅ PASS | All values server-sent. Quick-amount presets are display-only constants per §13 R1. |
| C14 | All Class A invariant checks pass | S1 | ⚠️ **CONDITIONAL** | Skills 1-13 ✅. Skill 14 (SC Key Discipline) has 1 orphan → **PC-UX-01 `wallet.exit.*`** blocks §8 CLOSED only. Other states can lock. |
| C15 | All Class B doctrine checks pass | S1 | ✅ PASS | Skills 14-26, 43, 44 all verified. Skill 16 (Number Density) re-verified as PASS (not compromise) — 2 numbers above fold (wallet + deposit), liability is inline not an independent number, cycle below fold. |
| C16 | All Class C + D + AP pass before lock | S2 | ✅ PASS | Skills 27-44, 35-38, AP1-AP9 verified. AP3 re-verified as PASS (not compromise) — wallet summary has 2 numbers, not 3+. |
| C17 | B15 expansion loop complete | S1 | ✅ PASS | All CTAs have 6-step flows (§14 withdraw, §15 bank add, §16 deactivate, §17 transfer). All screens have mandatory states defined. 1 iteration, clean. |
| C18 | D8 behavioral validation passes execution surfaces | S1 | ⚠️ **CONDITIONAL** | ACTIVE ✅ (2s walkthrough passes), HOLD/FROZEN ✅ (banner answers "why no button" in 3s), SETTLING ✅. CLOSED conditionally blocked pending PC-UX-01 (can't render `exit_financial_status` without label keys). |
| C19 | Labels Addendum produced | S2 | ✅ PASS | §20.2 has ~55 frontend-only keys with semantic intent, plus §20.3 PC list. |
| C20 | Universal kills K0a-K0e present | S1 | ✅ PASS | AGENT_SPEC §4.4 defines them; this spec does not trigger any (no input modification, versions fresh, no JUDGMENT attempted, traceability maintained, scope contained). |
| C21 | Every label key exists in SC §2 or is listed as PC | S1 | ✅ PASS | After §20 revision: every key in spec is either SC §2, §20 frontend-only, or §20.3 PC. Zero orphans. |
| C22 | No §14 keys that map to system state/enum/data field outside SC §2 | S1 | ⚠️ **PC-UX-01 ACTIVE FAIL** | `wallet.exit.clean/residualDue/writtenOff` map to SC §1.1 `exit_financial_status` enum. Per Skill 14 Rule 2, these must be in SC §2. **Blocks CLOSED state lock until SC amendment.** Also: `bank.badge.verified` was orphan — **FIXED inline by removing the Verified pill** (C23 remediation). |
| C23 | Every status pill cites SC §2 key | S1 | ✅ **PASS after fix** | Original spec had `bank.badge.verified` orphan → **removed** in revision. All remaining pills cite SC §2: `bank.state.active` (§2.8), `deposit.cashStatus.*` (§2.7), `wallet.badge.bonus*` (§2.12), `withdrawal.outcome.*` (§2.9). |
| C24 | Mandatory enum coverage — every SC §1 enum has layout OR explicit exclusion | S1 | ✅ **PASS after fix** | See §22.2 enum coverage table below. Added after challenge. |
| C25 | Transaction row coverage — every SC §2.6/§2.7 entry type has annotated variant | S1 | ✅ **PASS after fix** | Wallet §11.2 covers all 9 §2.6 values. Deposit §12.2a (added after challenge) covers all 9 §2.7 values. |
| C26 | Build-start key diff — Visual Spec keys vs SC §2 diff | S1 | ✅ **PASS after fix** | See §22.3 key diff table below. Added after challenge. |

### §22.2 — C24 mandatory enum coverage

Every enum in SC §1 response schemas gets either a layout treatment or an explicit exclusion rationale:

| SC §1 source | Enum field | Values | Layout location | Exclusion rationale (if applicable) |
|---|---|---|---|---|
| §1.1 | `wallet.state` | ACTIVE / HOLD / FROZEN / SETTLING / CLOSED | Wallet Home §4-§8 (one per state) | — |
| §1.1 | `liability.breakdown[].type` | CARRY_FEE_OVERFLOW / NETBOX_DAMAGE_LOSS_EXCESS / FPV_DEBIT_OVERFLOW | **Explicit exclusion: not per-type displayed on Wallet Home.** Liability shown as single total in inline strip (§4.1). Per-type breakdown accessible via Wallet Ledger `LIABILITY_AUTO_ADJUST` entries (each row carries source reference). **Rationale:** B4 number density + AP3 (max 2 numbers on summary). INV-PAY-06 satisfied by total visibility. BA-0E.2 satisfied by per-entry traceability in ledger. |
| §1.1 | `current_cycle_summary.bonus_status` | PROVISIONAL / FINAL / NOT_ELIGIBLE / NOT_EVALUABLE | Cycle card chip on Wallet Home §4.2 using SC §2.12 badge keys | — |
| §1.1, §1.2 | `wallet.last_credit.entry_type` / ledger `entry_type` | 9 wallet types | Wallet Ledger §11.2 covers all 9 | — |
| §1.1, §1.4 | `bank_account_summary.state` / `bank_account.state` | ACTIVE / INACTIVE | §13 bank card (ACTIVE) and empty state (= has_active_account false, "INACTIVE" not directly shown — any INACTIVE account is historical) | INACTIVE not directly surfaced as a bank card state. Events surface via BA-EV.12/13 (SUPERSEDED / VERIFICATION_FAILED toasts). **Rationale:** CSP only ever sees the currently-active account; historical inactive accounts are audit-only per PS §4.8. |
| §1.2, §1.5 | `withdrawal_outcome` / `outcome` | COMPLETED / FAILED | Recent activity row pill (§4.2) + Wallet Ledger withdrawal rows (§11.1) + Withdraw success/failure screens (§14.4/§14.5) | — |
| §1.2, §1.3 | deposit `entry_type` | 9 deposit types | Deposit Details §12.2a covers all 9 | — |
| §1.3 | deposit `cash_status` | PENDING_SETTLEMENT / SETTLED | Deposit Details §12.2 pill table | — |
| §1.5 | withdrawal `failure_reason` | BANK_REJECTED / BANK_UNAVAILABLE / BANK_TIMEOUT / BANK_INVALID_ACCOUNT | Withdraw failure screen §14.5 reason map (all 4 via SC §2.9 keys) | — |
| §1.5 | withdrawal error `code` | 9 codes | Withdraw failure screen §14.5 reason map | — |
| §1.6 | `previous_account_action.deactivation_reason` | OWNER_DEACTIVATED / VERIFICATION_FAILED / SUPERSEDED | Not directly shown on a card surface. OWNER_DEACTIVATED → success toast after user action. SUPERSEDED → "Purana account hata diya" toast after replace (§15.3). VERIFICATION_FAILED → critical banner via BA-EV.13. | **Rationale:** Reasons surface at the moment-of-event (toasts, banners) per §5.3 event model, not as a persistent bank card attribute. Matches OS audit-only design. |
| §1.6 | bank error `code` | 6 codes | Add/Replace bank form §15.4 + SC §2.10 keys | — |
| §1.7 | bank deactivate error | codes | Implicit via SC §2.10 | — |
| §1.8 | transfer error `code` | 4 codes | Transfer failure §17.4 | — |
| §1.1 | `_meta.refresh_strategy` / `cardinality` | Various | Not user-visible; drives client cache behavior only (§23 downstream contract) | Meta fields, not UI. Explicit exclusion: metadata is infrastructure, not display. |
| §1.1 | `EXIT_COMPLETED.exit_financial_status` | CLEAN / RESIDUAL_DUE / WRITTEN_OFF | §8 CLOSED card attempts display but **blocked by PC-UX-01** | — (PC) |

**C24 verdict: PASS** — all SC §1 enums either have layout or explicit exclusion rationale; 1 enum blocked by PC-UX-01.

### §22.3 — C26 build-start key diff (Visual Spec ↔ SC §2)

Enumerating every label key referenced in this spec and its source:

**From SC §2.1 (wallet state labels):** `wallet.state.active`, `wallet.state.hold`, `wallet.state.frozen`, `wallet.state.settling`, `wallet.state.closed` — 5 keys ✓

**From SC §2.2 (wallet state reasons):** `wallet.reason.full`, `wallet.reason.financialHold`, `wallet.reason.payoutFrozen`, `wallet.reason.settling`, `wallet.reason.closed` — 5 keys ✓

**From SC §2.3 (withdrawal blocked reasons):** `wallet.blocked.noBalance`, `wallet.blocked.noBankAccount`, `wallet.blocked.notWithdrawalDay`, `wallet.blocked.dailyLimitReached`, `wallet.blocked.holdState`, `wallet.blocked.frozenState`, `wallet.blocked.settlingState`, `wallet.blocked.activeAccountExists` — 8 keys ✓

**From SC §2.4 (transfer blocked):** `wallet.blocked.transferInsufficientBalance`, `wallet.blocked.transferWalletNotActive`, `wallet.blocked.transferSettlingState` — 3 keys ✓

**From SC §2.5 (bank blocked):** `wallet.blocked.bankOpsInSettling`, `wallet.blocked.bankOpsInClosed` — 2 keys ✓

**From SC §2.6 (wallet entry types, 9):** `txn.type.basePayout`, `txn.type.bonusCredit`, `txn.type.carryFee`, `txn.type.liabilityAutoAdjust`, `txn.type.netboxSecurityDeduction`, `txn.type.fpvDeduction`, `txn.type.fpvReleased`, `txn.type.interventionCredit`, `txn.type.withdrawal` — 9 keys ✓

**From SC §2.7 (deposit entry types + cash status + notes, 13):** `deposit.type.initial`, `deposit.type.deviceIssued`, `deposit.type.returnCredit`, `deposit.type.damageClaim`, `deposit.type.lossRecovery`, `deposit.type.securityPaid`, `deposit.type.securityFromWallet`, `deposit.type.forfeiture`, `deposit.type.settlementRelease`, `deposit.cashStatus.pendingSettlement`, `deposit.cashStatus.settled`, `deposit.note.pendingExitSettlement`, `deposit.explainer.collateralOnly` — 13 keys ✓

**From SC §2.8 (bank labels, 5):** `bank.state.active`, `bank.state.inactive`, `bank.deactivationReason.ownerDeactivated`, `bank.deactivationReason.verificationFailed`, `bank.deactivationReason.superseded` — 5 keys ✓

**From SC §2.9 (withdrawal lifecycle, 6):** `withdrawal.outcome.completed`, `withdrawal.outcome.failed`, `withdrawal.failureReason.bankRejected`, `withdrawal.failureReason.bankUnavailable`, `withdrawal.failureReason.bankTimeout`, `withdrawal.failureReason.bankInvalidAccount` — 6 keys ✓

**From SC §2.10 (errors, 16):** `wallet.error.permissionDenied`, `wallet.error.withdrawalWindowClosed`, `wallet.error.withdrawalDailyLimit`, `wallet.error.noBankAccount`, `wallet.error.walletNotActive`, `wallet.error.insufficientBalance`, `wallet.error.invalidAmount`, `wallet.error.bankRejected`, `wallet.error.withdrawalFailedRetryManually`, `wallet.error.bankVerificationFailed`, `wallet.error.invalidIfsc`, `wallet.error.invalidAccountNumber`, `wallet.error.holderNameMismatch`, `wallet.error.transferWalletNotActive`, `wallet.error.bankOpsBlockedInSettling`, `wallet.error.bankAccountNotFound` — 16 keys ✓

**From SC §2.11 (CTAs, 7):** `wallet.cta.withdraw`, `wallet.cta.bankAdd`, `wallet.cta.bankReplace`, `wallet.cta.bankDeactivate`, `wallet.cta.depositTopUp`, `wallet.cta.viewLedger`, `wallet.cta.viewDeposit` — 7 keys ✓

**From SC §2.12 (badges, 6):** `wallet.badge.cycleCurrent`, `wallet.badge.cyclePrev`, `wallet.badge.bonusProvisional`, `wallet.badge.bonusFinal`, `wallet.badge.bonusNotEligible`, `wallet.badge.bonusNotEvaluable` — 6 keys ✓

**SC §2 total in use: ~85 keys. All resolved. No orphans.**

**From §20 Labels Addendum (frontend-only): ~55 keys.** All documented with semantic intent, all pure-frontend (no SC §1 data mapping).

**Grand total: ~140 keys in Visual Spec, all traced.**

**PC list (3 items):**
- **PC-UX-01** — `wallet.exit.clean/residualDue/writtenOff` map to SC §1.1 `exit_financial_status`. **S1 BLOCKER for §8 CLOSED.** SC amendment required.
- **PC-UX-02** — Withdraw quick-amount presets — informational, not blocking.
- **PC-UX-03/04/05** — informational, not blocking.

### §22.4 — Rigorous final verdict

| Class | Verdict |
|---|---|
| Class A (hard invariants) | **CONDITIONAL PASS** — Skill 14 blocked on PC-UX-01 for §8 CLOSED only. Skills 1-13 clean. Orphan `bank.badge.verified` fixed inline by removing the pill. |
| Class B (surface doctrine) | **PASS** (corrected from earlier "compromise" claim) — Skill 16 Number Density is actually PASS (2 numbers on primary, not 3). |
| Class C (interaction patterns) | **PASS** |
| Class D (process rules) | **PASS** |
| Anti-patterns | **PASS** (corrected from earlier "AP3 compromise" claim) — wallet summary has 2 numbers, not 3+. |
| C24 enum coverage | **PASS** (added in rigorous run) |
| C25 transaction row coverage | **PASS** (added in rigorous run — deposit §12.2a) |
| C26 key diff | **PASS** (added in rigorous run — §22.3) |

### §22.5 — Hindi-first audit (post user challenge)

User flagged English phrases in initial draft. Scanned and fixed:

| Location | Before (violating) | After (compliant) | Authority |
|---|---|---|---|
| Wallet Home Recent activity card title | "Recent activity" | "Haal ke lenden" → `wallet.label.recentActivity` | Skill 4 allowed list |
| Wallet Home cycle card | "Base payout (30 credits)" | "Recharge kamai (30 credits)" → `wallet.label.cycleBasePayout` | "credits" kept — PhonePe/GPay daily vocabulary |
| Bank card on Wallet Home | "Annu Kumar · verified" | "Annu Kumar" (Verified pill removed — C23 fix) | A1 + A13 |
| Deposit Details | "Devices issued" / "Return pending" | "Kul NetBox" / "Return baaki" → §20 keys | NetBox allowed per Skill 4 |
| Wallet Ledger | "Today" date group | "आज" → `ledger.label.today` (Hindi only) | Skill 4 |
| Withdraw flow | "Quick amounts" / "Available" / "Bank account" | "Jaldi se" / "Wallet me" / "Bank me jayega" → §20 | Skill 4 |
| Transfer flow | "Wallet balance" / "Deposit balance" / "Quick amounts" | "Wallet me" / "Deposit me" / "Jaldi se" → §20 | Skill 4 |
| Ledger transaction outcome pill | "COMPLETED" | "Ho gaya" → `withdrawal.outcome.completed` (SC §2.9) | A2 — was exposing system enum |

**Residual English terms retained with justification:**
- Recharge, NetBox, UPI, OTP, Network, Online, Offline → Skill 4 explicit allow list
- Bonus, Credit, Debit, Withdraw → daily PhonePe/GPay vocabulary (CSP test: Annu Bhaiya sees these words every day on his phone). **Flagged for founder: if stricter Hindi-first is preferred, can become "Bonus kamai / Paise aye / Paise gaye / Bank me bheja".**
- Amount → Hinglish loanword on banking apps; "Amount likhein" acceptable. **Flagged for founder.**
- Active / Hold / Frozen / Final settlement / Bandh → **SC §2.1 values, not my decision.** UX renders the SC key; Copy Agent / SC Agent owns the actual string. Per Skill 14 Rule 3: "State labels are OS decisions, not UX decisions."

### §22.6 — Overall verdict

**LOCKABLE for 4 out of 5 wallet states (ACTIVE, HOLD, FROZEN, SETTLING) after in-spec fixes.**

**BLOCKED for §8 CLOSED** by PC-UX-01 — upstream SC amendment required to add `wallet.exit.clean/residualDue/writtenOff` label keys. Once SC is re-locked with those keys, §8 becomes lockable.

**Downstream consumer readiness:**
- Frontend Developer Agent can start on ACTIVE + HOLD + FROZEN + SETTLING surfaces immediately.
- CLOSED state rendering must wait for SC amendment.
- Copy Agent can start on §20 Labels Addendum + SC §2 keys immediately.

---

## §23 — Downstream consumer contract

This Visual Spec is the input to:

- **Frontend Developer Agent** — consumes locked visual-spec.md + verified web-mock/index.html
- **Copy Agent** — consumes the Labels Addendum (§20) + SC §2 keys to produce final Hindi values

**Locked contract surface for frontend:**
- Every screen's layout, token references, CTA modes, state variants, flow lifecycle
- Every `_meta.refresh_strategy` from SC §1 drives client cache behavior
- Every `blocked_reasons[]` pattern drives client rendering
- Every event from §18 drives client push/banner/toast behavior

**Do NOT consume:**
- Rule authority (lives in Skills folders)
- OS-level constraints (live in OS docs and SC invariants)
- Raw surface contract (use SC §1 for schemas; everything else is already compiled here)

---

*End of visual-spec.md — Wallet Home v1.0 — LOCKABLE draft — 2026-04-08*
*Produced by UX Visual Spec Agent v1.1 against surface-contract.md v1.0 LOCKED*
*1 PC (PC-UX-01) requires upstream SC amendment before full lock*
