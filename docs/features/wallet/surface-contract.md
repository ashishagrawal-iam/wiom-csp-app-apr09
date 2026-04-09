# SURFACE CONTRACT — Wallet Home

**Module:** Wallet Home
**Upstream module-design.md:** v1.2 LOCKABLE (Template v1.5)
**Surface Contract Agent version:** v1.1
**Status:** v1.2 **LOCKED** — Amendment-mode run 2026-04-09 separated copy concerns from contract concerns. §2 Label Key Registry no longer holds language values. Hindi/English value columns removed and replaced with `semantic intent` + `placeholders` + `register hint` + `source trace`. Values now live in Copy Agent output files (to be produced by the Copy Agent — see `/agents/copy-agent/BUILD_INSTRUCTIONS.md`). This is a cross-cutting architectural change that enables scaling to N languages without touching locked SCs.
**Lock date:** 2026-04-09 (v1.2 amendment)
**Prior locks:**
- v1.1 LOCKED 2026-04-08 (Devanagari script amendment — PC-UX-06 fix, deprecated by v1.2 factoring)
- v1.0 LOCKED 2026-04-08 (initial fresh build with Roman Hinglish, deprecated)
**Date:** 2026-04-09

**Amendment note (v1.1 → v1.2):** The founder raised a scaling question: *"If tomorrow I add 10 more languages as my business expands regionally, should they each be added to the Surface Contract, or should everything downstream be handled by the Copy Agent?"* The answer is unambiguously the latter — **translations are values, keys are the contract, and they belong in different layers**. The current SC §2 design (Hindi column + English column) was a v0 pragmatic shortcut that conflated two different jobs inside one agent: schema contract and copy authority. This amendment properly factors them.

**What changed in this amendment:**
- §2 Label Key Registry tables no longer have Hindi or English value columns. Every table now holds: `Key | Semantic intent | Placeholders | Register hint | Source`.
- §2 still owns the key name, what the key means, which OS/state/enum it maps to, what placeholders it takes, and the language-agnostic tone guidance. These are the contract concerns that frontend and backend must both agree on.
- Actual production strings (Devanagari Hindi, English, Tamil, etc.) move to **Copy Agent output files** — one JSON file per language, produced by a dedicated Copy Agent run. The Copy Agent consumes this SC §2 as input and emits `copy/{lang}.json` as output.
- Language resolution is a cross-module concern at the API gateway level, not a per-module concern. See App Settings module-design for the `preferred_language` user preference.

**What did NOT change:**
- §1 Response JSON — all endpoints, enums, `_meta` fields, validation gates unchanged.
- §3 Invariants — all INV-* still hold. No business logic touched.
- §4 Behavioral Assertions — all BAs reference keys, not values. Already language-agnostic. No changes.
- §2.13 Display format annotations — these are format IDs (currency_inr_lakh, date_dd_mmm, etc.), language-agnostic; retained here. *(Note: the two format IDs that bake language into the name — `date_dd_mmm_hindi`, `day_name_hindi`, `relative_time_hindi`, `rate_per_day_hindi` — are renamed in this amendment to drop the "_hindi" suffix. The language resolution of month names, day names, relative words, and unit words is a Copy Agent concern, not a format concern.)*
- 22-check conformance — re-run confirmed no regression. All PASS (same 2 S2 informational flags from v1.0).

**Why this matters for the SC Agent's future:** Separation of "contract" from "values" is a principle that the SC Agent should enforce on every future module build from this point forward. See companion file `/agents/surface-contract-agent/TRAINING_NOTE_v1.2_key_vs_copy_split.md` for the agent training guidance.

**Inputs consumed:**
- `module-design.md` v1.2 (Template v1.5, §0–§9 + §0E filled)
- Payment & Settlement OS v3.3 LOCKED
- Compensation OS v2.3 LOCKED
- Asset Custody Lifecycle OS v1.9 LOCKED
- Exit OS v1.11 LOCKED
- Constitution v2.1 LOCKED (pre-loaded)
- ESR v2.26 LOCKED (referenced for event payloads)

**Output sections:**
1. Response JSON (annotated endpoints)
2. Label Key Registry (bilingual)
3. Invariants (one-line, testable, OS-cited)
4. Behavioral Assertions (per state, per §0E constraint, per event, per DIRECT action)

---

# SECTION 1 — Response JSON

## Endpoint inventory

| # | Method | Path | Serves CSP question (§0.A theme) | Owner |
|---|---|---|---|---|
| 1 | GET | `/wallet/home` | Themes 1, 4 + state for 2 — "kitne paise hain, kab mil raha, kahan jaayega" | Wallet card render |
| 2 | GET | `/wallet/ledger` | Theme 1 — "kis customer ka recharge se kitna mila, ab tak kitne kamaye" | Paginated wallet transactions |
| 3 | GET | `/wallet/deposit` | Theme 3 — "netbox security amount, wapas aya?" | Deposit ledger |
| 4 | GET | `/wallet/bank-account` | Theme 4 — "account ki detail" | Bank entity card |
| 5 | POST | `/wallet/withdraw` | Theme 2 + 5 — "paise nikalna" | Withdrawal action |
| 6 | POST | `/wallet/bank-account` | Theme 4 — "account add/change" | Owner-only bank mutation |
| 7 | POST | `/wallet/bank-account/deactivate` | Theme 4 — "account hatana" | Owner-only deactivation |
| 8 | POST | `/wallet/transfer-to-deposit` | Theme 3 — "deposit top-up" | Cross-ledger transfer |

Endpoints grouped by **CSP question / screen purpose**, not by OS, per Skill 1 R3.

---

## 1.1 — `GET /wallet/home`

**Purpose:** Single read powering the entire Wallet Home card surface. CSP opens screen → this returns everything visible above-the-fold.

```json
{
  "wallet": {
    "state": "ACTIVE",
    "_meta": {
      "enum_source": "[PS §4.1]",
      "enum_values": ["ACTIVE", "HOLD", "FROZEN", "SETTLING", "CLOSED"],
      "cardinality": "single",
      "refresh_strategy": "on_event",
      "refresh_events": ["COMP_POSTURE_CHANGED", "EXIT_TRIGGER_SETTLEMENT", "EXIT_COMPLETED"]
    },
    "state_since": "2026-04-06T14:30:00+05:30",
    "state_reason_key": "wallet.reason.full",
    "balance_display": "₹12,640",
    "balance_paise": 1264000,
    "_balance_meta": {
      "source": "[PS §4.4]",
      "display_format": "currency_inr_lakh",
      "cardinality": "single",
      "refresh_strategy": "realtime",
      "refresh_events": ["COMP_CONNECTION_CREDIT_ISSUED", "WITHDRAWAL_COMPLETED", "CUSTODY_CARRY_FEE_ACCRUED", "FPV_DEDUCTION", "FPV_RELEASED"]
    },
    "liability": {
      "balance_display": "-₹450",
      "balance_paise": 45000,
      "breakdown": [
        {
          "type": "CARRY_FEE_OVERFLOW",
          "amount_display": "-₹300",
          "amount_paise": 30000,
          "_meta": {
            "source": "[PS §5.2]",
            "type_enum_source": "[PS §5.2 Liability Parameters — types]",
            "type_enum_values": ["CARRY_FEE_OVERFLOW", "NETBOX_DAMAGE_LOSS_EXCESS", "FPV_DEBIT_OVERFLOW"]
          }
        },
        {
          "type": "FPV_DEBIT_OVERFLOW",
          "amount_display": "-₹150",
          "amount_paise": 15000
        }
      ],
      "_meta": {
        "source": "[PS §5.2 + INV-PAY-06]",
        "cardinality": "list_bounded_3",
        "refresh_strategy": "realtime"
      }
    },
    "withdrawal_eligibility": {
      "is_withdrawal_day": true,
      "today_date": "2026-04-08",
      "today_day_name_hindi": "मंगलवार",
      "next_withdrawal_day": "2026-04-12",
      "next_withdrawal_day_display": "12 अप्रैल · शनिवार",
      "withdrawals_today_used": 0,
      "withdrawals_today_max": 1,
      "withdrawals_today_remaining": 1,
      "can_withdraw": true,
      "blocked_reasons": [],
      "_meta": {
        "source": "[PS §4.5 + §5.1 + INV-PS-16 + INV-PS-23 + FM-PAY-06/07]",
        "param_source": {
          "withdrawal_days": "P_PA_WITHDRAWAL_DAYS / P175",
          "per_day_cap": "P_PA_MAX_WITHDRAWALS_PER_DAY / P176"
        },
        "cardinality": "single",
        "refresh_strategy": "on_event",
        "refresh_events": ["WITHDRAWAL_COMPLETED", "BANK_ACCOUNT_ADDED", "BANK_ACCOUNT_DEACTIVATED", "COMP_POSTURE_CHANGED", "date_rollover"],
        "depends_on": ["wallet.state", "bank_account_summary.has_active_account", "wallet.balance_paise"]
      }
    },
    "current_cycle_summary": {
      "cycle_label_hindi": "अप्रैल 2026",
      "cycle_start": "2026-04-01",
      "cycle_end": "2026-04-30",
      "base_payout_total_display": "₹9,000",
      "base_payout_count": 30,
      "bonus_total_display": "₹1,500",
      "bonus_status": "PROVISIONAL",
      "_bonus_status_meta": {
        "enum_source": "[CO §3 — derived from posture]",
        "enum_values": ["PROVISIONAL", "FINAL", "NOT_ELIGIBLE", "NOT_EVALUABLE"],
        "note": "PROVISIONAL = current cycle in progress; FINAL = cycle closed; NOT_ELIGIBLE = SLA gate failed at close; NOT_EVALUABLE = Quality state INSUFFICIENT_DATA"
      },
      "_meta": {
        "source": "[CO §6.1, §6.2 — C01 base, C02 cycle, C03-x bonus]",
        "cardinality": "single",
        "refresh_strategy": "on_event",
        "refresh_events": ["COMP_CONNECTION_CREDIT_ISSUED", "EVALUATION_CYCLE_CLOSED"]
      }
    },
    "last_credit": {
      "occurred_at": "2026-04-08T10:14:00+05:30",
      "relative_time_hindi": "2 घंटे पहले",
      "amount_display": "+₹300",
      "amount_paise": 30000,
      "entry_type": "BASE_PAYOUT",
      "source_event_ref": "comp_credit_2026040801014_xyz"
    }
  },
  "deposit_summary": {
    "balance_display": "₹15,000",
    "balance_paise": 1500000,
    "devices_under_custody": 75,
    "pending_settlement_credit_display": "+₹400",
    "pending_settlement_credit_note_key": "deposit.note.pendingExitSettlement",
    "_meta": {
      "source": "[PS §7.2 deposit ledger + INV-PS-08 + INV-PS-09]",
      "cardinality": "single",
      "refresh_strategy": "on_event",
      "refresh_events": ["DEPOSIT_BALANCE_UPDATED"]
    }
  },
  "bank_account_summary": {
    "has_active_account": true,
    "bank_account_id": "ba_a1b2c3",
    "bank_name": "HDFC Bank",
    "account_number_masked": "**** **** **** 6411",
    "account_holder_name": "Annu Kumar",
    "ifsc_code": "HDFC0001234",
    "verified": true,
    "state": "ACTIVE",
    "_meta": {
      "source": "[PS §4.8 — CSP_BANK_ACCOUNT entity]",
      "state_enum_source": "[PS §4.8]",
      "state_enum_values": ["ACTIVE", "INACTIVE"],
      "cardinality": "single",
      "refresh_strategy": "on_event",
      "refresh_events": ["BANK_ACCOUNT_ADDED", "BANK_ACCOUNT_DEACTIVATED"]
    }
  },
  "ctas": {
    "withdraw": {
      "available": true,
      "execution_mode": "DRILLDOWN_REQUIRED",
      "label_key": "wallet.cta.withdraw",
      "permission": {
        "owner_allowed": true,
        "admin_allowed": false,
        "source": "[Constitution §3 + PS INV-PS-24]"
      },
      "blocked_reasons": []
    },
    "add_bank_account": {
      "available": false,
      "execution_mode": "DRILLDOWN_REQUIRED",
      "label_key": "wallet.cta.bankAdd",
      "permission": {
        "owner_allowed": true,
        "admin_allowed": false,
        "source": "[Constitution §3 + PS INV-PS-24]"
      },
      "blocked_reasons": [
        {
          "code": "ACTIVE_ACCOUNT_EXISTS",
          "reason_display_key": "wallet.blocked.activeAccountExists",
          "source": "[PS INV-PS-22 — single ACTIVE bank account]"
        }
      ]
    },
    "replace_bank_account": {
      "available": true,
      "execution_mode": "DRILLDOWN_REQUIRED",
      "label_key": "wallet.cta.bankReplace",
      "permission": {
        "owner_allowed": true,
        "admin_allowed": false,
        "source": "[Constitution §3 + PS INV-PS-24]"
      },
      "blocked_reasons": []
    },
    "deactivate_bank_account": {
      "available": true,
      "execution_mode": "ACTION_SHEET",
      "label_key": "wallet.cta.bankDeactivate",
      "permission": {
        "owner_allowed": true,
        "admin_allowed": false,
        "source": "[Constitution §3 + PS INV-PS-24]"
      },
      "blocked_reasons": []
    },
    "transfer_to_deposit": {
      "available": true,
      "execution_mode": "DRILLDOWN_REQUIRED",
      "label_key": "wallet.cta.depositTopUp",
      "permission": {
        "owner_allowed": true,
        "admin_allowed": true,
        "source": "[Constitution §3 — Admin: Add money (NetBox deposits) — founder confirmed PC-3]"
      },
      "blocked_reasons": []
    }
  }
}
```

### Enum exhaustiveness verification

| Enum | OS source | All values listed? |
|---|---|---|
| `wallet.state` | PS §4.1 | ✅ ACTIVE, HOLD, FROZEN, SETTLING, CLOSED (5/5) |
| `liability.breakdown[].type` | PS §5.2 Liability Parameters | ✅ CARRY_FEE_OVERFLOW, NETBOX_DAMAGE_LOSS_EXCESS, FPV_DEBIT_OVERFLOW (3/3) |
| `bank_account_summary.state` | PS §4.8 | ✅ ACTIVE, INACTIVE (2/2) |
| `current_cycle_summary.bonus_status` | Derived from CO §3 posture | ⚠️ **PENDING_CONFIRMATION** — Compensation OS does not define a single canonical "bonus_status" enum; the 4 values listed (PROVISIONAL, FINAL, NOT_ELIGIBLE, NOT_EVALUABLE) are derived from CO §3 posture states + §6.2 eligibility gate + Quality OS INSUFFICIENT_DATA. Founder confirmation needed before lock. |

### Placement check

Every field on `/wallet/home` was validated against module-design.md §2.2 (truth types), §2.3 (non-scope), §2.5 (data dependencies), §3.6 (cardinality), §3.7 (volatility), §3.8 (temporal signals), §3.9 (display format). Excluded per §7 non-scope: tax/TDS fields (PC-1), bonus formula breakdown, customer-side payment data, multi-bank-account list, available_balance/reserved_for_settlement (deprecated by PS v3.0).

---

## 1.2 — `GET /wallet/ledger`

**Purpose:** Paginated wallet transaction history. CSP drills down from Wallet Home to see "kahan se aaya, kahan gaya, kab kya hua".

**Query params:** `?cursor={entry_sequence}&limit=20&filter={entry_type|all}`

```json
{
  "ledger": [
    {
      "entry_sequence": 91234,
      "entry_type": "BASE_PAYOUT",
      "direction": "credit",
      "amount_display": "+₹300",
      "amount_paise": 30000,
      "occurred_at": "2026-04-08T10:14:00+05:30",
      "occurred_at_display": "8 अप्रैल · 10:14",
      "relative_time_display": "2 घंटे पहले",
      "source_event_ref": "comp_credit_2026040801014_xyz",
      "source_event_type": "COMP_CONNECTION_CREDIT_ISSUED",
      "reason_label_key": "txn.type.basePayout",
      "wallet_balance_after_display": "₹12,640",
      "wallet_balance_after_paise": 1264000
    },
    {
      "entry_sequence": 91233,
      "entry_type": "CARRY_FEE",
      "direction": "debit",
      "amount_display": "-₹2",
      "amount_paise": 200,
      "occurred_at": "2026-04-08T02:00:00+05:30",
      "source_event_ref": "acs_carryfee_2026040800001",
      "source_event_type": "CUSTODY_CARRY_FEE_ACCRUED",
      "netbox_id": "nb_xyz1234",
      "reason_label_key": "txn.type.carryFee",
      "wallet_balance_after_display": "₹12,340",
      "wallet_balance_after_paise": 1234000
    },
    {
      "entry_sequence": 91232,
      "entry_type": "WITHDRAWAL",
      "direction": "debit",
      "amount_display": "-₹5,000",
      "amount_paise": 500000,
      "occurred_at": "2026-04-05T11:23:00+05:30",
      "withdrawal_id": "wd_2026040501",
      "withdrawal_outcome": "COMPLETED",
      "_outcome_meta": {
        "enum_source": "[PS §4.5]",
        "enum_values": ["COMPLETED", "FAILED"]
      },
      "bank_account_id": "ba_a1b2c3",
      "bank_account_display": "HDFC **** 6411",
      "reason_label_key": "txn.type.withdrawal",
      "wallet_balance_after_display": "₹12,342"
    }
  ],
  "next_cursor": "91219",
  "has_more": true,
  "_meta": {
    "source": "[PS §4.4 ledger entry types + APPENDIX A Level 2 Transaction History]",
    "entry_type_enum_source": "[PS §4.4 Wallet Ledger Entry Types v3.0]",
    "entry_type_enum_values": [
      "BASE_PAYOUT",
      "BONUS_CREDIT",
      "CARRY_FEE",
      "LIABILITY_AUTO_ADJUST",
      "NETBOX_SECURITY_DEDUCTION",
      "FPV_DEDUCTION",
      "FPV_RELEASED",
      "INTERVENTION_CREDIT",
      "WITHDRAWAL"
    ],
    "ordering": "entry_sequence DESC (server-paginated, never local sort per Constitution §13 Rule 5)",
    "cardinality": "paginated_unbounded",
    "refresh_strategy": "on_event",
    "refresh_events": ["COMP_CONNECTION_CREDIT_ISSUED", "WITHDRAWAL_COMPLETED", "CUSTODY_CARRY_FEE_ACCRUED", "FPV_DEDUCTION", "FPV_RELEASED", "DEPOSIT_BALANCE_UPDATED (correlated cross-ledger)"],
    "page_size_default": 20,
    "page_size_max": 100
  }
}
```

### Enum exhaustiveness verification

| Enum | OS source | All values listed? |
|---|---|---|
| `entry_type` | PS §4.4 (v3.0 canonical) | ✅ All 9: BASE_PAYOUT, BONUS_CREDIT, CARRY_FEE, LIABILITY_AUTO_ADJUST, NETBOX_SECURITY_DEDUCTION, FPV_DEDUCTION, FPV_RELEASED, INTERVENTION_CREDIT, WITHDRAWAL |
| `withdrawal_outcome` | PS §4.5 | ✅ COMPLETED, FAILED (2/2) |
| `source_event_type` | PS §7.1 + ACS §7 + CO §5 | (subset displayed in example — full enum is union of consumed + emitted events listed in §1.3) |

---

## 1.3 — `GET /wallet/deposit`

**Purpose:** Per-device deposit ledger. CSP needs to see "device wapas kiya, security wapas aya ki nahin", per-device traceability per Constitution §6 EX-18.

```json
{
  "deposit": {
    "balance_display": "₹15,000",
    "balance_paise": 1500000,
    "_meta": {
      "source": "[PS §7.2 deposit ledger]",
      "cardinality": "single",
      "refresh_strategy": "on_event",
      "refresh_events": ["DEPOSIT_BALANCE_UPDATED"]
    },
    "explainer_key": "deposit.explainer.collateralOnly"
  },
  "device_summary": {
    "devices_issued": 75,
    "devices_returned_pending_settlement": 2,
    "_meta": {
      "source": "[PS §7.2 DEPOSIT_BALANCE_UPDATED payload — devices_issued, devices_returned, devices_pending]"
    }
  },
  "ledger": [
    {
      "entry_sequence": 4521,
      "entry_type": "DEVICE_RETURN_CREDIT",
      "direction": "credit",
      "amount_display": "+₹200",
      "amount_paise": 20000,
      "cash_status": "PENDING_SETTLEMENT",
      "cash_status_label_key": "deposit.cashStatus.pendingSettlement",
      "netbox_id": "nb_def4567",
      "occurred_at": "2026-04-07T16:45:00+05:30",
      "source_event_type": "CUSTODY_STATE_CHANGED",
      "source_condition": "RETURNED+FUNCTIONAL",
      "reason_label_key": "deposit.type.returnCredit",
      "current_ledger_balance_display": "₹15,000"
    },
    {
      "entry_sequence": 4520,
      "entry_type": "DAMAGE_CLAIM",
      "direction": "debit",
      "amount_display": "-₹350",
      "amount_paise": 35000,
      "cash_status": "PENDING_SETTLEMENT",
      "netbox_id": "nb_xyz9999",
      "source_event_type": "CUSTODY_CONDITION_CLASSIFIED",
      "source_condition": "DAMAGED",
      "reason_label_key": "deposit.type.damageClaim",
      "current_ledger_balance_display": "₹14,800"
    },
    {
      "entry_sequence": 1,
      "entry_type": "INITIAL_DEPOSIT",
      "direction": "credit",
      "amount_display": "+₹15,000",
      "amount_paise": 1500000,
      "cash_status": "SETTLED",
      "occurred_at": "2026-01-15T09:00:00+05:30",
      "reason_label_key": "deposit.type.initial",
      "current_ledger_balance_display": "₹15,000"
    }
  ],
  "next_cursor": null,
  "has_more": false,
  "_meta": {
    "source": "[PS §7.2 deposit ledger entry types]",
    "entry_type_enum_source": "[PS §7.2 deposit ledger entry types]",
    "entry_type_enum_values": [
      "INITIAL_DEPOSIT",
      "DEVICE_ISSUED",
      "DEVICE_RETURN_CREDIT",
      "DAMAGE_CLAIM",
      "LOSS_RECOVERY",
      "SECURITY_PAID",
      "SECURITY_FROM_WALLET",
      "DEPOSIT_FORFEITURE",
      "SETTLEMENT_RELEASE"
    ],
    "cash_status_enum_source": "[PS INV-PS-09]",
    "cash_status_enum_values": ["PENDING_SETTLEMENT", "SETTLED"],
    "cardinality": "list_per_device_bounded",
    "refresh_strategy": "on_event",
    "refresh_events": ["DEPOSIT_BALANCE_UPDATED"]
  }
}
```

### Enum exhaustiveness verification

| Enum | OS source | All values listed? |
|---|---|---|
| `entry_type` (deposit) | PS §7.2 | ✅ All 9 |
| `cash_status` | PS INV-PS-09 | ✅ PENDING_SETTLEMENT, SETTLED (2/2) |

---

## 1.4 — `GET /wallet/bank-account`

**Purpose:** Bank account detail card. Read-only for both Owner and Admin.

```json
{
  "bank_account": {
    "exists": true,
    "bank_account_id": "ba_a1b2c3",
    "bank_name": "HDFC Bank",
    "account_number_masked": "**** **** **** 6411",
    "account_holder_name": "Annu Kumar",
    "ifsc_code": "HDFC0001234",
    "state": "ACTIVE",
    "verified": true,
    "created_at": "2026-01-15T09:30:00+05:30",
    "created_at_display": "15 जनवरी 2026",
    "updated_at": "2026-01-15T09:35:00+05:30",
    "_meta": {
      "source": "[PS §4.8 — CSP_BANK_ACCOUNT entity, fields]",
      "state_enum_source": "[PS §4.8]",
      "state_enum_values": ["ACTIVE", "INACTIVE"],
      "cardinality": "single_or_zero",
      "max_active_per_csp": 1,
      "max_active_source": "[PS INV-PS-22]",
      "refresh_strategy": "on_event",
      "refresh_events": ["BANK_ACCOUNT_ADDED", "BANK_ACCOUNT_DEACTIVATED"]
    }
  },
  "permission_for_viewer": {
    "can_modify": true,
    "_note": "true if viewer is Owner. false if viewer is Admin (read-only).",
    "source": "[Constitution §3 + PS INV-PS-24]"
  }
}
```

### Empty state (no bank account configured)

```json
{
  "bank_account": {
    "exists": false,
    "_meta": {
      "source": "[PS §4.8]",
      "max_active_per_csp": 1
    }
  },
  "permission_for_viewer": {
    "can_modify": true
  }
}
```

---

## 1.5 — `POST /wallet/withdraw`

**Purpose:** Atomic withdrawal per Payment OS §4.5 + ASM-PAY-06.

**Permission gate (server-enforced, not app-side hiding):** Owner only. Admin → 403 with `error_code: PERMISSION_DENIED`.

### Request

```json
{
  "amount_paise": 500000,
  "idempotency_key": "wd_req_ulid_abc123"
}
```

**Note: amount in paise (int64), per Constitution §13 Rule 1 + Skill 1 R4 (POST = paise).**

### Success response (200 OK)

```json
{
  "withdrawal": {
    "withdrawal_id": "wd_2026040502",
    "outcome": "COMPLETED",
    "_outcome_meta": {
      "enum_source": "[PS §4.5]",
      "enum_values": ["COMPLETED", "FAILED"]
    },
    "amount_display": "₹5,000",
    "amount_paise": 500000,
    "wallet_balance_after_display": "₹7,640",
    "wallet_balance_after_paise": 764000,
    "bank_account_id": "ba_a1b2c3",
    "bank_account_display": "HDFC **** 6411",
    "completed_at": "2026-04-08T12:30:14+05:30",
    "completed_at_display": "8 अप्रैल · 12:30",
    "ledger_entry_sequence": 91235,
    "source_event": "WITHDRAWAL_COMPLETED",
    "_event_source": "[PS §7.2 — Authoritative emitter: PS]"
  }
}
```

**Note:** `amount_display` is a server-formatted string (display per Constitution §13 R1 GET=display rule), while `amount_paise` is also returned for client computations / receipts. Both are emitted by the server — the app never computes either.

### Failure response (422 Unprocessable Entity)

```json
{
  "error": {
    "code": "WITHDRAWAL_WINDOW_CLOSED",
    "_code_enum_source": "[PS §4.5 + FM-PAY-06/07 + INV-PS-23 + INV-PS-22]",
    "_code_enum_values": [
      "WITHDRAWAL_WINDOW_CLOSED",
      "WITHDRAWAL_DAILY_LIMIT_REACHED",
      "NO_BANK_ACCOUNT",
      "WALLET_NOT_ACTIVE",
      "INSUFFICIENT_BALANCE",
      "INVALID_AMOUNT",
      "PERMISSION_DENIED",
      "BANK_REJECTED",
      "IDEMPOTENCY_REPLAY_MISMATCH"
    ],
    "message_label_key": "wallet.error.withdrawalWindowClosed",
    "context": {
      "next_withdrawal_day": "2026-04-12",
      "next_withdrawal_day_display": "12 अप्रैल · शनिवार",
      "remaining_count_today": 0,
      "amount_requested_paise": 500000
    }
  }
}
```

**Note: error context amounts in paise (Skill 1 R4 — Error = paise).**

### Bank failure response (200 OK with FAILED outcome — not 4xx, because the request was valid; bank rejected post-validation)

```json
{
  "withdrawal": {
    "withdrawal_id": "wd_2026040503",
    "outcome": "FAILED",
    "amount_display": "₹5,000",
    "amount_paise": 500000,
    "wallet_balance_after_display": "₹12,640",
    "wallet_balance_after_paise": 1264000,
    "failure_reason": "BANK_UNAVAILABLE",
    "_failure_reason_enum_source": "[PS §4.5 + FM-PAY-03]",
    "_failure_reason_enum_values": ["BANK_REJECTED", "BANK_UNAVAILABLE", "BANK_TIMEOUT", "BANK_INVALID_ACCOUNT"],
    "failed_at": "2026-04-08T12:30:14+05:30",
    "source_event": "WITHDRAWAL_FAILED",
    "_event_source": "[PS §7.2]",
    "retry_guidance_key": "wallet.error.withdrawalFailedRetryManually"
  }
}
```

**Note:** `wallet_balance_after_paise` equals the pre-request balance because Payment OS §4.5 + INV-PS-17 mandates rollback (atomic debit-execute-or-rollback). No money leaves wallet on bank failure.

### Validation rules (server-side gate)

| Gate | Rule | OS source | Failure code |
|---|---|---|---|
| **G1 — Permission** | Caller actor MUST be Owner | Constitution §3 + PS INV-PS-24 | `PERMISSION_DENIED` |
| **G2 — Wallet state** | `wallet.state == ACTIVE` | PS §4.5 + §4.1 | `WALLET_NOT_ACTIVE` |
| **G3 — Bank account** | Exactly 1 ACTIVE `CSP_BANK_ACCOUNT` exists | PS INV-PS-22 + INV-PS-23 + §4.5 step 1 | `NO_BANK_ACCOUNT` |
| **G4 — Withdrawal day** | `today (Asia/Kolkata) ∈ P_PA_WITHDRAWAL_DAYS` | PS INV-PS-16 + FM-PAY-06 | `WITHDRAWAL_WINDOW_CLOSED` |
| **G5 — Daily cap** | `count(WITHDRAWAL events for csp_id today) < P_PA_MAX_WITHDRAWALS_PER_DAY` | PS §5.1 + FM-PAY-07 | `WITHDRAWAL_DAILY_LIMIT_REACHED` |
| **G6 — Amount > 0** | `amount_paise > 0` | PS §5.1 (no minimum, but must be positive) | `INVALID_AMOUNT` |
| **G7 — Sufficient balance** | `amount_paise <= WALLET_BALANCE` (post priority resolution per §4.4) | PS §4.5 step 2 + §4.4 withdrawal gate timing v3.0 | `INSUFFICIENT_BALANCE` |
| **G8 — Idempotency** | If `idempotency_key` seen before, return prior outcome (do not double-debit) | Standard idempotency contract | `IDEMPOTENCY_REPLAY_MISMATCH` (only if same key + different amount) |
| **G9 — Atomic execution** | Steps 3 (debit) → 4 (bank call) → 5 (commit) OR 6 (rollback) execute in single atomic transaction. No INITIATED state. | PS §4.5 + ASM-PAY-06 + INV-PS-17 | `BANK_REJECTED` / `BANK_UNAVAILABLE` / `BANK_TIMEOUT` (rollback applied) |

**Gate evaluation order:** G1 → G2 → G3 → G4 → G5 → G6 → G7 → G8 → G9. First failure short-circuits with the corresponding error code. The order is canonical and the same for any future endpoint that touches withdrawals (Skill 6 cross-endpoint consistency check).

---

## 1.6 — `POST /wallet/bank-account`

**Purpose:** Add new bank account (NONE → ACTIVE) or replace existing (INACTIVE-via-SUPERSEDED → new ACTIVE).

**Permission gate:** Owner only. Admin → `PERMISSION_DENIED`.

### Request

```json
{
  "bank_name": "HDFC Bank",
  "account_number": "12345678906411",
  "ifsc_code": "HDFC0001234",
  "account_holder_name": "Annu Kumar"
}
```

**Note:** No amounts in this request. Account number is verbatim string, not paise.

### Success response (200 OK)

```json
{
  "bank_account": {
    "bank_account_id": "ba_d4e5f6",
    "bank_name": "HDFC Bank",
    "account_number_masked": "**** **** **** 6411",
    "account_holder_name": "Annu Kumar",
    "ifsc_code": "HDFC0001234",
    "state": "ACTIVE",
    "verified": true,
    "source_event": "BANK_ACCOUNT_ADDED",
    "_event_source": "[PS §7.2]"
  },
  "previous_account_action": {
    "occurred": false,
    "previous_bank_account_id": null,
    "deactivation_reason": null
  }
}
```

### Success response with replacement (previous account auto-deactivated per INV-PS-22)

```json
{
  "bank_account": {
    "bank_account_id": "ba_d4e5f6",
    "state": "ACTIVE",
    "verified": true,
    "source_event": "BANK_ACCOUNT_ADDED"
  },
  "previous_account_action": {
    "occurred": true,
    "previous_bank_account_id": "ba_a1b2c3",
    "deactivation_reason": "SUPERSEDED",
    "_deactivation_reason_enum_source": "[PS §4.8 + §7.2 + S1-PA-29 fix v3.3]",
    "_deactivation_reason_enum_values": ["OWNER_DEACTIVATED", "VERIFICATION_FAILED", "SUPERSEDED"],
    "source_event": "BANK_ACCOUNT_DEACTIVATED"
  }
}
```

### Failure response (422)

```json
{
  "error": {
    "code": "VERIFICATION_FAILED",
    "_code_enum_source": "[PS §4.8 transition rules]",
    "_code_enum_values": [
      "PERMISSION_DENIED",
      "VERIFICATION_FAILED",
      "INVALID_IFSC",
      "INVALID_ACCOUNT_NUMBER",
      "ACCOUNT_HOLDER_NAME_MISMATCH",
      "WALLET_IN_SETTLING_OR_CLOSED"
    ],
    "message_label_key": "wallet.error.bankVerificationFailed"
  }
}
```

### Validation rules

| Gate | Rule | OS source | Failure code |
|---|---|---|---|
| **G1 — Permission** | Caller MUST be Owner | Constitution §3 + INV-PS-24 | `PERMISSION_DENIED` |
| **G2 — Wallet not in SETTLING/CLOSED** | `wallet.state ∉ {SETTLING, CLOSED}` | module-design.md §3.2 (PC-2 founder-confirmed) | `WALLET_IN_SETTLING_OR_CLOSED` |
| **G3 — Verification** | Server runs bank verification (penny drop or equivalent). Must pass before ACTIVE. | PS §4.8 — "Verification must pass before ACTIVE" | `VERIFICATION_FAILED` / `INVALID_IFSC` / `INVALID_ACCOUNT_NUMBER` / `ACCOUNT_HOLDER_NAME_MISMATCH` |
| **G4 — Single-active rule** | If existing ACTIVE account, auto-deactivate it as `SUPERSEDED` in same atomic transaction | PS INV-PS-22 | (not a failure; transaction handles it) |

---

## 1.7 — `POST /wallet/bank-account/deactivate`

**Purpose:** Owner deactivates ACTIVE bank account (ACTIVE → INACTIVE with `OWNER_DEACTIVATED` reason).

**Permission gate:** Owner only.

### Request

```json
{
  "bank_account_id": "ba_a1b2c3"
}
```

### Success response (200)

```json
{
  "bank_account": {
    "bank_account_id": "ba_a1b2c3",
    "state": "INACTIVE",
    "deactivation_reason": "OWNER_DEACTIVATED",
    "_deactivation_reason_enum_values": ["OWNER_DEACTIVATED", "VERIFICATION_FAILED", "SUPERSEDED"],
    "source_event": "BANK_ACCOUNT_DEACTIVATED",
    "_event_source": "[PS §7.2]"
  },
  "wallet_impact": {
    "withdrawals_blocked": true,
    "blocked_reason_key": "wallet.blocked.noBankAccount",
    "_note": "After deactivation, withdrawal gate fails with NO_BANK_ACCOUNT until a new account is added."
  }
}
```

### Validation rules

| Gate | Rule | OS source | Failure code |
|---|---|---|---|
| **G1 — Permission** | Caller MUST be Owner | Constitution §3 + INV-PS-24 | `PERMISSION_DENIED` |
| **G2 — Wallet not in SETTLING/CLOSED** | `wallet.state ∉ {SETTLING, CLOSED}` | module-design.md §3.2 (PC-2) | `WALLET_IN_SETTLING_OR_CLOSED` |
| **G3 — Account exists and ACTIVE** | `bank_account_id` resolves to existing ACTIVE account for caller's `csp_id` | PS §4.8 | `BANK_ACCOUNT_NOT_FOUND` |

---

## 1.8 — `POST /wallet/transfer-to-deposit`

**Purpose:** Cross-ledger atomic transfer wallet → deposit per Payment OS §4.6. Used to top up deposit pool (e.g., to issue devices beyond initial 75).

**Permission gate:** Owner ✅, Admin ✅ (PC-3 founder-confirmed — "money IN to deposit pool").

### Request

```json
{
  "amount_paise": 20000,
  "idempotency_key": "txfr_req_ulid_def456"
}
```

### Success response (200)

```json
{
  "transfer": {
    "correlation_id": "txfr_corr_ulid_xyz789",
    "amount_display": "₹200",
    "amount_paise": 20000,
    "wallet_entry": {
      "entry_sequence": 91236,
      "entry_type": "NETBOX_SECURITY_DEDUCTION",
      "direction": "debit",
      "wallet_balance_after_display": "₹12,440",
      "wallet_balance_after_paise": 1244000
    },
    "deposit_entry": {
      "entry_sequence": 4522,
      "entry_type": "SECURITY_FROM_WALLET",
      "direction": "credit",
      "deposit_balance_after_display": "₹15,200",
      "deposit_balance_after_paise": 1520000
    },
    "occurred_at": "2026-04-08T13:00:00+05:30",
    "source_events": ["DEPOSIT_BALANCE_UPDATED"],
    "_event_source": "[PS §7.2 + §4.6 atomic cross-ledger]"
  }
}
```

### Failure response (422)

```json
{
  "error": {
    "code": "WALLET_NOT_ACTIVE",
    "_code_enum_source": "[PS §4.6 + INV-PS-19 + INV-PS-20]",
    "_code_enum_values": [
      "PERMISSION_DENIED",
      "WALLET_NOT_ACTIVE",
      "INSUFFICIENT_BALANCE",
      "INVALID_AMOUNT"
    ],
    "message_label_key": "wallet.error.transferWalletNotActive",
    "context": {
      "amount_requested_paise": 20000,
      "wallet_state": "HOLD"
    }
  }
}
```

### Validation rules

| Gate | Rule | OS source | Failure code |
|---|---|---|---|
| **G1 — Permission** | Caller MUST be Owner OR Admin | Constitution §3 + PC-3 founder-confirmed | `PERMISSION_DENIED` |
| **G2 — Wallet ACTIVE only** | `wallet.state == ACTIVE` (blocked in HOLD, FROZEN, SETTLING, CLOSED) | PS §4.6 + INV-PS-20 | `WALLET_NOT_ACTIVE` |
| **G3 — Sufficient wallet balance** | `amount_paise <= WALLET_BALANCE` | PS §4.6 transfer gate v3.0 | `INSUFFICIENT_BALANCE` |
| **G4 — Amount > 0** | `amount_paise > 0` | PS §4.6 invariant ("Transfer amount must be positive") | `INVALID_AMOUNT` |
| **G5 — Atomic execution** | Wallet debit + deposit credit in single atomic transaction; same `correlation_id` | PS §4.6 + INV-PS-19 | (failure rolls back both legs) |

---

# SECTION 2 — Label Key Registry (Contract Layer — Language-Agnostic)

**Scope shift (v1.2):** This section now holds the **contract** for labels — keys, semantics, placeholders, source traces, register hints — but **not the actual strings in any language**. Strings are produced by the **Copy Agent** (one JSON bundle per supported language, see `/agents/copy-agent/BUILD_INSTRUCTIONS.md`). This separation is deliberate: it allows Wiom to add new languages without re-opening locked Surface Contracts.

**Column definitions:**

| Column | Meaning |
|---|---|
| **Key** | Stable identifier, `[surface].[category].[specific]` convention. Never renamed. Additions only — removals only via major version bump. |
| **Semantic intent** | One-sentence description of what the key means. Language-agnostic — describes concept not words. Copy Agent uses this as the primary translation brief. |
| **Placeholders** | List of `{variable}` tokens that server must interpolate before display. Empty "—" if none. Placeholders are part of the schema contract — both backend and frontend must know about them. |
| **Register hint** | Language-agnostic tone guidance: `structural` (state name only), `warm` (reassuring), `neutral` (factual), `spoken` (casual), `explainer` (educational), `confirmation` (post-action), `failure` (error reason). Copy Agent maps this hint to per-language register conventions. |
| **Source** | What OS enum, state, event, or module-design row this key traces back to. Audit trail — never changes. |

**Source rule:** Every key traces to an OS state, event, parameter, OR Module Template §3.2 blocked condition. No orphans.

**Where the actual strings live:** `/copy/hi.json`, `/copy/en.json`, and (future) `/copy/{lang}.json` — each produced by the Copy Agent reading this SC §2 + per-language style guide. The app loads the right bundle based on `preferred_language` from the App Settings module.

---

## 2.1 — Wallet state labels (PS §4.1)

| Key | Semantic intent | Placeholders | Register hint | Source |
|---|---|---|---|---|
| `wallet.state.active` | Name of the ACTIVE wallet state (credits flow, withdrawals open) | — | structural | PS §4.1 |
| `wallet.state.hold` | Name of the HOLD wallet state (credits flow but withdrawals blocked, non-severe) | — | structural | PS §4.1 |
| `wallet.state.frozen` | Name of the FROZEN wallet state (most severe non-terminal posture) | — | structural | PS §4.1 |
| `wallet.state.settling` | Name of the SETTLING wallet state (final settlement in progress, exit triggered) | — | structural | PS §4.1 |
| `wallet.state.closed` | Name of the CLOSED wallet state (terminal, read-only) | — | structural | PS §4.1 |

## 2.2 — Wallet state reason labels (one per state, content from §3.2)

| Key | Semantic intent | Placeholders | Register hint | Source |
|---|---|---|---|---|
| `wallet.reason.full` | Reason for ACTIVE — "everything is fine" reassurance | — | warm | PS §4.1 ACTIVE row + Compensation §3 COMP_STATE_FULL |
| `wallet.reason.financialHold` | Reason for HOLD — quality review in progress (category-level, not track-level) | — | warm + explainer | PS §4.1 HOLD row + Compensation §3 COMP_STATE_FINANCIAL_HOLD |
| `wallet.reason.payoutFrozen` | Reason for FROZEN — withdrawal blocked but credits continue; must include the "credits aate rahenge" reassurance per BA-0E.3 | — | warm + explainer + reassurance | PS §4.1 FROZEN + §4.3 + Compensation §3 COMP_STATE_PAYOUT_FROZEN |
| `wallet.reason.settling` | Reason for SETTLING — final settlement running | — | neutral + explainer | PS §4.1 SETTLING + Exit OS §7.2 EXIT_TRIGGER_SETTLEMENT |
| `wallet.reason.closed` | Reason for CLOSED — account closed, read-only history available | — | neutral + explainer | PS §4.1 CLOSED + Exit OS §7.2 EXIT_COMPLETED |

## 2.3 — Withdrawal blocked reason labels (one per §3.2 blocked row, per C29)

| Key | Semantic intent | Placeholders | Register hint | Source (§3.2 row + OS) |
|---|---|---|---|---|
| `wallet.blocked.noBalance` | Blocked reason: wallet balance is zero | — | neutral + structural | module-design §3.2 ACTIVE row + PS §4.5 step 2 |
| `wallet.blocked.noBankAccount` | Blocked reason: no active bank account; must prompt to add one | — | explainer + actionable | module-design §3.2 ACTIVE row + PS INV-PS-23 |
| `wallet.blocked.notWithdrawalDay` | Blocked reason: today is not a withdrawal day; must surface next withdrawal date | `{next_day}` | structural + timing | module-design §3.2 ACTIVE row + PS INV-PS-16 / FM-PAY-06 |
| `wallet.blocked.dailyLimitReached` | Blocked reason: today's withdrawal count hit cap; reset tomorrow | — | structural + timing | module-design §3.2 ACTIVE row + PS FM-PAY-07 |
| `wallet.blocked.holdState` | Blocked reason: wallet is in HOLD state; must name the state + give the category-level reason | — | warm + explainer | module-design §3.2 HOLD row + PS §4.1 |
| `wallet.blocked.frozenState` | Blocked reason: wallet is FROZEN; credits continue reassurance required | — | warm + explainer + reassurance | module-design §3.2 FROZEN row + PS §4.3 |
| `wallet.blocked.settlingState` | Blocked reason: final settlement is in progress | — | neutral + explainer | module-design §3.2 SETTLING row + PS §4.7 |
| `wallet.blocked.activeAccountExists` | Blocked reason: another active bank account exists; must prompt to use Replace instead of Add | — | structural + actionable | module-design §4.1 + PS INV-PS-22 |

## 2.4 — Cross-ledger transfer blocked reasons (§3.2 transfer rows)

| Key | Semantic intent | Placeholders | Register hint | Source |
|---|---|---|---|---|
| `wallet.blocked.transferInsufficientBalance` | Transfer blocked: wallet balance below transfer amount | — | structural | module-design §3.2 ACTIVE transfer row + PS §4.6 |
| `wallet.blocked.transferWalletNotActive` | Transfer blocked: wallet is HOLD or FROZEN | — | warm + explainer | module-design §3.2 HOLD/FROZEN transfer rows + PS INV-PS-20 |
| `wallet.blocked.transferSettlingState` | Transfer blocked: final settlement running | — | neutral + explainer | module-design §3.2 SETTLING transfer row + PS §4.7 |

## 2.5 — Bank account blocked reasons (§3.2 SETTLING row — PC-2 founder-confirmed)

| Key | Semantic intent | Placeholders | Register hint | Source |
|---|---|---|---|---|
| `wallet.blocked.bankOpsInSettling` | Bank ops blocked: final settlement locks bank changes | — | neutral + explainer | module-design §3.2 SETTLING bank row + PC-2 founder-confirmed |
| `wallet.blocked.bankOpsInClosed` | Bank ops blocked: account is terminal | — | structural | module-design §3.2 CLOSED row + PS §4.1 |

## 2.6 — Wallet ledger entry type labels (PS §4.4 — all 9, per C3 enum exhaustiveness)

| Key | Semantic intent | Placeholders | Register hint | OS source |
|---|---|---|---|---|
| `txn.type.basePayout` | Label for BASE_PAYOUT ledger entry (per-recharge credit) | — | structural + spoken | PS §4.4 BASE_PAYOUT |
| `txn.type.bonusCredit` | Label for BONUS_CREDIT ledger entry (monthly bonus at cycle close) | — | structural + spoken | PS §4.4 BONUS_CREDIT |
| `txn.type.carryFee` | Label for CARRY_FEE ledger entry (idle NetBox daily accrual); must convey "idle device" concept | — | structural + explainer | PS §4.4 CARRY_FEE |
| `txn.type.liabilityAutoAdjust` | Label for LIABILITY_AUTO_ADJUST ledger entry (dues deduction from incoming credit) | — | structural | PS §4.4 LIABILITY_AUTO_ADJUST |
| `txn.type.netboxSecurityDeduction` | Label for NETBOX_SECURITY_DEDUCTION (wallet leg of cross-ledger transfer to deposit) | — | structural | PS §4.4 NETBOX_SECURITY_DEDUCTION + §4.6 |
| `txn.type.fpvDeduction` | Label for FPV_DEDUCTION ledger entry (integrity penalty debit) | — | structural | PS §4.4 FPV_DEDUCTION |
| `txn.type.fpvReleased` | Label for FPV_RELEASED ledger entry (penalty reversed on exoneration); must convey "cleared" relief | — | warm + confirmation | PS §4.4 FPV_RELEASED |
| `txn.type.interventionCredit` | Label for INTERVENTION_CREDIT ledger entry (support / correction credit) | — | neutral | PS §4.4 INTERVENTION_CREDIT |
| `txn.type.withdrawal` | Label for WITHDRAWAL ledger entry (transfer to bank) | — | structural | PS §4.4 WITHDRAWAL |

## 2.7 — Deposit ledger entry type labels (PS §7.2 — all 9 + cash status + notes + explainer)

| Key | Semantic intent | Placeholders | Register hint | OS source |
|---|---|---|---|---|
| `deposit.type.initial` | Label for INITIAL_DEPOSIT (one-time onboarding deposit) | — | structural | PS §7.2 INITIAL_DEPOSIT |
| `deposit.type.deviceIssued` | Label for DEVICE_ISSUED (security added when NetBox beyond initial 75 issued) | — | structural + spoken | PS §7.2 DEVICE_ISSUED |
| `deposit.type.returnCredit` | Label for DEVICE_RETURN_CREDIT (security credit when device returned functional) | — | structural + spoken | PS §7.2 DEVICE_RETURN_CREDIT |
| `deposit.type.damageClaim` | Label for DAMAGE_CLAIM (debit on damaged device classification) | — | structural | PS §7.2 DAMAGE_CLAIM |
| `deposit.type.lossRecovery` | Label for LOSS_RECOVERY (full-cost debit on lost device) | — | structural | PS §7.2 LOSS_RECOVERY |
| `deposit.type.securityPaid` | Label for SECURITY_PAID (direct cash security payment) | — | structural | PS §7.2 SECURITY_PAID |
| `deposit.type.securityFromWallet` | Label for SECURITY_FROM_WALLET (credit leg of cross-ledger transfer from wallet) | — | structural | PS §7.2 SECURITY_FROM_WALLET |
| `deposit.type.forfeiture` | Label for DEPOSIT_FORFEITURE (write-off cut from deposit on device loss) | — | structural | PS §7.2 DEPOSIT_FORFEITURE |
| `deposit.type.settlementRelease` | Label for SETTLEMENT_RELEASE (final exit Tranche 2 payout) | — | structural + confirmation | PS §7.2 SETTLEMENT_RELEASE |
| `deposit.cashStatus.pendingSettlement` | Status tag for entries that will settle at exit; must convey "locked until exit" | — | structural + explainer | PS INV-PS-09 |
| `deposit.cashStatus.settled` | Status tag for entries whose cash has moved | — | confirmation | PS INV-PS-09 |
| `deposit.note.pendingExitSettlement` | Inline note for a specific entry indicating exit-time payout | — | explainer | PS INV-PS-09 + APPENDIX A |
| `deposit.explainer.collateralOnly` | Permanent card-level explainer: deposit is collateral, not withdrawable, settles at exit. **Critical for BA-0E.4 (wrong mental model) — must be clear, non-negotiable.** | — | structural + explainer | PS ASM-PAY-05 + INV-PS-11 + module-design §0E.4 |

## 2.8 — Bank account labels (PS §4.8)

| Key | Semantic intent | Placeholders | Register hint | OS source |
|---|---|---|---|---|
| `bank.state.active` | Name of ACTIVE bank account state | — | structural | PS §4.8 |
| `bank.state.inactive` | Name of INACTIVE bank account state | — | structural | PS §4.8 |
| `bank.deactivationReason.ownerDeactivated` | Reason tag: Owner manually removed the account | — | structural + confirmation | PS §7.2 BANK_ACCOUNT_DEACTIVATED |
| `bank.deactivationReason.verificationFailed` | Reason tag: verification failed post-submission | — | structural + failure | PS §7.2 BANK_ACCOUNT_DEACTIVATED |
| `bank.deactivationReason.superseded` | Reason tag: auto-deactivated because a new account was added (SUPERSEDED) | — | structural + explainer | PS §7.2 + INV-PS-22 (S1-PA-29 fix v3.3) |

## 2.9 — Withdrawal lifecycle labels (PS §4.5)

| Key | Semantic intent | Placeholders | Register hint | OS source |
|---|---|---|---|---|
| `withdrawal.outcome.completed` | Outcome pill for a completed withdrawal; must convey "money reached bank" | — | confirmation | PS §4.5 |
| `withdrawal.outcome.failed` | Outcome pill for a failed withdrawal | — | failure | PS §4.5 |
| `withdrawal.failureReason.bankRejected` | Failure reason: bank rejected the transaction | — | failure + structural | PS FM-PAY-03 |
| `withdrawal.failureReason.bankUnavailable` | Failure reason: bank service unavailable | — | failure + structural | PS FM-PAY-03 |
| `withdrawal.failureReason.bankTimeout` | Failure reason: bank timeout | — | failure + structural | PS FM-PAY-03 |
| `withdrawal.failureReason.bankInvalidAccount` | Failure reason: bank account invalid | — | failure + structural | PS FM-PAY-03 |

## 2.10 — Error labels (POST endpoints)

| Key | Semantic intent | Placeholders | Register hint | Source |
|---|---|---|---|---|
| `wallet.error.permissionDenied` | Error: action is Owner-only; the caller is not Owner | — | failure + structural | Constitution §3 + INV-PS-24 |
| `wallet.error.withdrawalWindowClosed` | Error: attempted withdrawal on non-withdrawal day | — | failure + structural | PS INV-PS-16 + FM-PAY-06 |
| `wallet.error.withdrawalDailyLimit` | Error: daily withdrawal cap reached | — | failure + structural | PS FM-PAY-07 |
| `wallet.error.noBankAccount` | Error: no active bank account; prompt to add | — | failure + actionable | PS INV-PS-23 |
| `wallet.error.walletNotActive` | Error: wallet state != ACTIVE at submission time | — | failure + structural | PS §4.5 + §4.1 |
| `wallet.error.insufficientBalance` | Error: amount requested exceeds wallet balance | — | failure + structural | PS §4.5 step 2 |
| `wallet.error.invalidAmount` | Error: amount is zero, negative, or malformed | — | failure + structural | PS §5.1 |
| `wallet.error.bankRejected` | Error: bank rejected the withdrawal (general) | — | failure + actionable | PS FM-PAY-03 |
| `wallet.error.withdrawalFailedRetryManually` | Error: generic withdrawal failure with manual retry instruction | — | failure + actionable | PS FM-PAY-03 + §4.5 "no automatic retry" |
| `wallet.error.bankVerificationFailed` | Error: bank account verification failed | — | failure + structural | PS §4.8 |
| `wallet.error.invalidIfsc` | Error: IFSC code format/value invalid | — | failure + structural | PS §4.8 verification |
| `wallet.error.invalidAccountNumber` | Error: account number format/value invalid | — | failure + structural | PS §4.8 verification |
| `wallet.error.holderNameMismatch` | Error: account holder name does not match bank records | — | failure + structural | PS §4.8 verification |
| `wallet.error.transferWalletNotActive` | Error: cross-ledger transfer blocked because wallet not ACTIVE | — | failure + structural | PS INV-PS-20 |
| `wallet.error.bankOpsBlockedInSettling` | Error: bank change attempted during SETTLING state | — | failure + explainer | module-design §3.2 + PC-2 |
| `wallet.error.bankAccountNotFound` | Error: referenced bank account does not exist | — | failure + structural | PS §4.8 |

## 2.11 — CTA labels

| Key | Semantic intent | Placeholders | Register hint | Surface |
|---|---|---|---|---|
| `wallet.cta.withdraw` | Primary CTA: initiate withdrawal flow | — | actionable + spoken | Wallet Home + Action sheet |
| `wallet.cta.bankAdd` | Primary CTA: add a new bank account (when none exists) | — | actionable + spoken | Empty state + Wallet Home |
| `wallet.cta.bankReplace` | Secondary CTA: replace current active bank account | — | actionable + spoken | Bank account card |
| `wallet.cta.bankDeactivate` | Secondary CTA (destructive): remove current bank account | — | actionable + destructive-edge | Bank account card (Owner only) |
| `wallet.cta.depositTopUp` | Secondary CTA: top up deposit from wallet (cross-ledger transfer) | — | actionable + spoken | Deposit card + Wallet Home nav link |
| `wallet.cta.viewLedger` | Navigation CTA: drill into full wallet ledger | — | navigation | Wallet Home |
| `wallet.cta.viewDeposit` | Navigation CTA: drill into deposit details | — | navigation | Wallet Home |

## 2.12 — Badges

| Key | Semantic intent | Placeholders | Register hint | Surface |
|---|---|---|---|---|
| `wallet.badge.cycleCurrent` | Badge: current earnings cycle label (resolves to the running month name) | — | structural | Cycle summary card |
| `wallet.badge.cyclePrev` | Badge: previous earnings cycle label | — | structural | Cycle history |
| `wallet.badge.bonusProvisional` | Badge: bonus amount is provisional until cycle closes | — | explainer + timing | Bonus chip |
| `wallet.badge.bonusFinal` | Badge: bonus amount is final (cycle closed) | — | confirmation | Bonus chip |
| `wallet.badge.bonusNotEligible` | Badge: SLA gate failed at cycle close; no bonus earned | — | structural + failure | Bonus chip |
| `wallet.badge.bonusNotEvaluable` | Badge: Quality state was INSUFFICIENT_DATA; measurement incomplete (per Constitution §6 EX-17) | — | structural + explainer | Bonus chip |

## 2.13 — Display format annotations (per §3.9)

These are not separate label keys; they are format IDs that tell the Copy Agent and frontend how to render value-bearing fields. **Format IDs are language-agnostic.** Per-language concrete rendering (month names, day names, unit words, relative time phrases) is produced by the Copy Agent using per-language CLDR/ICU data.

| Format ID | Rule | Used by |
|---|---|---|
| `currency_inr_lakh` | `₹` + Indian comma grouping; ≥₹1,00,000 → optional `₹X.XL` | balance_display, ledger amounts, withdrawal amounts |
| `currency_inr_signed` | `+₹X` (credit) / `-₹X` (debit) prefix; color + prefix per A3 | ledger entries |
| `rate_per_day` | `₹X` + "per day" unit marker — Copy Agent supplies the localized unit word ("/दिन" in Hindi, "/day" in English) | carry fee display |
| `date_dd_mmm` | `DD MMM` — Copy Agent supplies the localized month names | created_at, occurred_at |
| `relative_time` | `X <unit> ago` — Copy Agent supplies the localized unit + "ago" structure (e.g., "2 घंटे पहले" in Hindi, "2 hours ago" in English) | last_credit, last_withdrawal |
| `bank_account_masked` | `**** **** **** XXXX` (last 4 only — PS §4.8 `account_number_last_four`) | bank account display |
| `day_name` | Localized day name — Copy Agent supplies the per-language day-name table | next_withdrawal_day_display |

## Coverage cross-check (Skill 2 R1 / C19)

| Section 1 enum / field needing key | Key in Section 2? |
|---|---|
| `wallet.state` (5 values) | ✅ §2.1 |
| `bank_account_summary.state` | ✅ §2.8 |
| Wallet ledger `entry_type` (9 values) | ✅ §2.6 |
| Deposit ledger `entry_type` (9 values) | ✅ §2.7 |
| Deposit `cash_status` (2 values) | ✅ §2.7 |
| `withdrawal.outcome` (2) | ✅ §2.9 |
| `failure_reason` (4) | ✅ §2.9 |
| `deactivation_reason` (3) | ✅ §2.8 |
| Withdrawal error codes (9) | ✅ §2.10 |
| Bank-add error codes (6) | ✅ §2.10 |
| Transfer error codes (4) | ✅ §2.10 |
| Liability `type` (3) | ⚠️ Not yet — adding here: |
| `liability.type.carryFeeOverflow` | Label for carry fee overflow liability type | — | structural | PS §5.2 |
| `liability.type.netboxDamageLossExcess` | Label for NetBox damage/loss excess liability type | — | structural | PS §5.2 |
| `liability.type.fpvDebitOverflow` | Label for FPV debit overflow liability type | — | structural | PS §5.2 |
| Bonus status (4 values, derived enum) | ⚠️ §2.12 partial — adding remaining: |
| `wallet.badge.bonusProvisional` | (already in §2.12) |
| `wallet.badge.bonusFinal` | (already in §2.12) |
| `wallet.badge.bonusNotEligible` | (already in §2.12) |
| `wallet.badge.bonusNotEvaluable` | (already in §2.12) |
| All §3.2 blocked conditions | ✅ §2.3, §2.4, §2.5 |
| All CTAs | ✅ §2.11 |

**Liability type keys added inline above to satisfy C19. No orphans.**

---

# SECTION 3 — Invariants

One-line, testable, binary, OS-cited.

## 3.1 — State invariants (PS §4.1, §4.2, §4.8)

| ID | Invariant | OS source |
|---|---|---|
| **INV-S1** | `wallet.state ∈ {ACTIVE, HOLD, FROZEN, SETTLING, CLOSED}` at all times — no other value possible | PS §4.1 |
| **INV-S2** | `wallet.state` transitions only follow PS §4.2 transition rules; no client-initiated state change | PS §4.2 + INV-PAY-11 |
| **INV-S3** | `wallet.state` is a deterministic projection of `COMP_POSTURE_CHANGED` (for ACTIVE/HOLD/FROZEN) or `EXIT_TRIGGER_SETTLEMENT`/`EXIT_COMPLETED` (for SETTLING/CLOSED); no other writer | PS INV-PAY-11 |
| **INV-S4** | `wallet.state == SETTLING` is irreversible — only `EXIT_COMPLETED` transitions out (to CLOSED) | PS §4.2 |
| **INV-S5** | `wallet.state == CLOSED` is terminal — no further transitions | PS §4.1 |
| **INV-S6** | `bank_account_summary.state ∈ {ACTIVE, INACTIVE}` at all times | PS §4.8 |
| **INV-S7** | At most 1 `CSP_BANK_ACCOUNT` with `state == ACTIVE` per `csp_id` | PS INV-PS-22 |
| **INV-S8** | Adding a new bank account auto-deactivates the previous ACTIVE account with `deactivation_reason == SUPERSEDED`, atomically | PS INV-PS-22 + S1-PA-29 (v3.3) |

## 3.2 — Balance & ledger invariants (PS §4.4, §5.2, §8 INV-PAY)

| ID | Invariant | OS source |
|---|---|---|
| **INV-B1** | `wallet_balance >= 0` at all times | PS INV-PAY-02 |
| **INV-B2** | `wallet_balance` equals sum of all wallet ledger entries (signed) for `csp_id` | PS INV-PAY-01 |
| **INV-B3** | Entitlement total − wallet total − liability total = 0 (zero-divergence reconciliation) | PS INV-PAY-01 + P_PA_RECONCILIATION_SCHEDULE |
| **INV-B4** | Every wallet ledger entry references a source signal — no manual or discretionary entries | PS INV-PAY-05 |
| **INV-B5** | Credited wallet entries are immutable — never reversed, modified, or clawed back | PS INV-PAY-04 |
| **INV-B6** | Liability balance is a separate ledger — does not reduce wallet_balance unless auto-adjusted by an incoming credit | PS §5.2 + INV-PS-11 |
| **INV-B7** | Liability auto-adjust consumes 100% of incoming credit until liability = 0; priority 1 in mutation order | PS §4.4 priority table + §5.2 |
| **INV-B8** | Liability has no interest, no penalty multiplier, no compounding | PS INV-PAY-07 |
| **INV-B9** | `liability.breakdown[].type ∈ {CARRY_FEE_OVERFLOW, NETBOX_DAMAGE_LOSS_EXCESS, FPV_DEBIT_OVERFLOW}` exhaustively | PS §5.2 Liability Parameters |
| **INV-B10** | Wallet ledger and deposit ledger are two distinct stores — no aggregated combined-balance store may exist | PS INV-PS-11 |

## 3.3 — Withdrawal invariants (PS §4.5, §5.1, INV-PS-16/17/21/23)

| ID | Invariant | OS source |
|---|---|---|
| **INV-W1** | Withdrawal is atomic: debit + bank execution + commit OR rollback occur in single transaction; no INITIATED state | PS §4.5 + INV-PS-17 + ASM-PAY-06 |
| **INV-W2** | On bank failure, `wallet_balance` is unchanged from pre-request state | PS §4.5 + INV-PS-17 |
| **INV-W3** | Withdrawals are permitted only when `today (Asia/Kolkata) ∈ P_PA_WITHDRAWAL_DAYS` | PS INV-PS-16 |
| **INV-W4** | At most `P_PA_MAX_WITHDRAWALS_PER_DAY` withdrawals per `csp_id` per withdrawal day | PS §5.1 + FM-PAY-07 |
| **INV-W5** | Withdrawal requires exactly 1 ACTIVE bank account at request time | PS INV-PS-23 |
| **INV-W6** | Withdrawal request rejects if `wallet.state != ACTIVE` | PS §4.5 + §4.1 |
| **INV-W7** | Withdrawal `amount_paise > 0` AND `<= wallet_balance` (post priority resolution) | PS §4.5 step 2 + §4.4 v3.0 |
| **INV-W8** | Every withdrawal outcome emits exactly one event: `WITHDRAWAL_COMPLETED` OR `WITHDRAWAL_FAILED` | PS INV-PS-21 |
| **INV-W9** | No automatic retry on bank failure — CSP must initiate a new withdrawal | PS §4.5 |
| **INV-W10** | No queued / pending withdrawal state visible to CSP — outcome is COMPLETED or FAILED only | PS §4.5 + INV-PS-17 |
| **INV-W11** | Withdrawal request is idempotent on `idempotency_key` (replay returns prior outcome) | Standard idempotency contract |
| **INV-W12** | Wallet `state == FROZEN` continues credit accrual; only withdrawal is blocked | PS §4.3 + INV-PAY-03 |

## 3.4 — Deposit invariants (PS §7.2, INV-PS-08/09/10/11)

| ID | Invariant | OS source |
|---|---|---|
| **INV-D1** | Every deposit ledger mutation emits `DEPOSIT_BALANCE_UPDATED` within the same event-handling transaction | PS INV-PS-08 |
| **INV-D2** | `DEVICE_RETURN_CREDIT` entries during active tenure carry `cash_status == PENDING_SETTLEMENT`; only become `SETTLED` at exit Tranche 2 | PS INV-PS-09 |
| **INV-D3** | Initial deposit (`INITIAL_DEPOSIT`) and subsequent device additions (`DEVICE_ISSUED`) establish the deposit pool with no cash movement triggered | PS INV-PS-10 |
| **INV-D4** | Deposit balance is collateral — never withdrawable except via exit settlement (Tranche 2) | PS ASM-PAY-05 |
| **INV-D5** | Deposit `entry_type ∈ {INITIAL_DEPOSIT, DEVICE_ISSUED, DEVICE_RETURN_CREDIT, DAMAGE_CLAIM, LOSS_RECOVERY, SECURITY_PAID, SECURITY_FROM_WALLET, DEPOSIT_FORFEITURE, SETTLEMENT_RELEASE}` exhaustively | PS §7.2 |

## 3.5 — Cross-ledger transfer invariants (PS §4.6, INV-PS-19/20)

| ID | Invariant | OS source |
|---|---|---|
| **INV-X1** | Cross-ledger transfer (wallet → deposit) is atomic — wallet debit + deposit credit in single transaction; both entries share `correlation_id` | PS §4.6 + INV-PS-19 |
| **INV-X2** | Cross-ledger transfer permitted only when `wallet.state == ACTIVE`; blocked in HOLD, FROZEN, SETTLING, CLOSED | PS INV-PS-20 |
| **INV-X3** | Transfer `amount_paise > 0` AND `<= wallet_balance` | PS §4.6 |
| **INV-X4** | Wallet leg produces `NETBOX_SECURITY_DEDUCTION` entry; deposit leg produces `SECURITY_FROM_WALLET` entry | PS §4.4 + §4.6 + §7.2 |

## 3.6 — Permission invariants (Constitution §3 + PS INV-PS-24)

| ID | Invariant | Source |
|---|---|---|
| **INV-P1** | Withdraw action is server-rejected with `PERMISSION_DENIED` if caller is not Owner | Constitution §3 + PS INV-PS-24 |
| **INV-P2** | Add bank account is server-rejected with `PERMISSION_DENIED` if caller is not Owner | Constitution §3 + PS INV-PS-24 |
| **INV-P3** | Replace bank account is server-rejected with `PERMISSION_DENIED` if caller is not Owner | Constitution §3 + PS INV-PS-24 |
| **INV-P4** | Deactivate bank account is server-rejected with `PERMISSION_DENIED` if caller is not Owner | Constitution §3 + PS INV-PS-24 |
| **INV-P5** | Cross-ledger transfer (wallet → deposit) is allowed for Owner OR Admin | Constitution §3 + PC-3 founder-confirmed 2026-04-08 |
| **INV-P6** | All financial endpoint reads (`/wallet/home`, `/wallet/ledger`, `/wallet/deposit`, `/wallet/bank-account`) are allowed for Owner AND Admin | Constitution §3 — "Admin: View all financial data" |
| **INV-P7** | Permission gates are enforced server-side; the app may also hide CTAs for UX clarity but must not rely on hiding for security | Constitution §3 + INV-PS-24 |

## 3.7 — Architecture invariants (Constitution §13)

| ID | Invariant | Source |
|---|---|---|
| **INV-A1** | The app contains zero business logic — no balance computation, no withdrawal eligibility computation, no deadline computation | Constitution §13 Rule 1 |
| **INV-A2** | All amounts in GET responses are server-formatted display strings (`amount_display`) accompanied by raw `amount_paise` (int64) for client-side persistence; the app never re-formats | Constitution §13 Rule 1 + Skill 1 R4 |
| **INV-A3** | All amounts in POST request bodies are int64 paise — the app never sends formatted strings | Constitution §13 Rule 1 + Skill 1 R4 |
| **INV-A4** | All amounts in error response context are int64 paise | Constitution §13 Rule 1 + Skill 1 R4 |
| **INV-A5** | The Wallet Home queue/ledger order is server-determined; the app never sorts or filters locally | Constitution §13 Rule 5 |
| **INV-A6** | Hindi labels and reason strings are loaded from server-provided label keys; no hardcoded business strings in the app source | Constitution §13 Rule 2 |

## 3.8 — Failure mode invariants (one per §6 row, per Skill 3 R7)

| ID | Invariant | Module Template §6 source |
|---|---|---|
| **INV-F1** | Every `CARRY_FEE` ledger entry is visible in the wallet ledger within `≤30s` of `CUSTODY_CARRY_FEE_ACCRUED` event ingestion (server-side latency budget) | §6 Invisible — carry fee row |
| **INV-F2** | Every `COMP_POSTURE_CHANGED` event causes wallet state badge update within `≤60s` (Constitution §6 BSN-15 outcome card) | §6 Invisible — FPV hold row |
| **INV-F3** | Every `DEVICE_RETURN_CREDIT` deposit entry is visible in deposit ledger within `≤30s` of `CUSTODY_STATE_CHANGED → RETURNED+FUNCTIONAL` ingestion | §6 Delayed — security return row |
| **INV-F4** | The "next withdrawal day" temporal signal is server-emitted; the app never derives it from a local schedule | §6 Delayed — next withdrawal row + Constitution §13 R1 |
| **INV-F5** | Bank account state (ACTIVE/INACTIVE) shown in withdrawal flow is fetched within the request; never cached older than `≤10s` | §6 Incorrect — outdated bank row |
| **INV-F6** | Withdraw / Add bank / Replace bank / Deactivate bank CTAs are **absent** (not disabled) for Admin in client rendering, AND server-rejected if invoked | §6 Incorrect — Admin attempt row + Constitution §3 |
| **INV-F7** | No "pending withdrawal" indicator is ever rendered; withdrawal lifecycle has only COMPLETED and FAILED outcomes | §6 Stuck row + PS §4.5 + INV-PS-17 |
| **INV-F8** | Wallet Home does not render any UI element labeled "request new device" or that implies device-request approval is gated by wallet/deposit balance | §6 Misrouted — new device request row |
| **INV-F9** | Bonus loss within a cycle is shown via the cycle summary card linking to SLA Standing chip drilldown via deep-link; the wallet never shows the bonus formula | §6 Misrouted — bonus loss row + Constitution §6 BSN-15 |

## 3.9 — Data integrity & metadata invariants

| ID | Invariant | Source |
|---|---|---|
| **INV-I1** | `entry_sequence` is monotonically increasing per `csp_id` for both wallet and deposit ledgers | PS §7.2 ledger entry envelope |
| **INV-I2** | `idempotency_key` (recharge_event_ref / correction_ref / withdrawal idempotency_key) enforces exactly-once application of credits and withdrawals | PS §7.1 + CO-J1 + INV-CS-08 |
| **INV-I3** | `correlation_id` on a cross-ledger transfer is identical on the wallet leg and deposit leg | PS §4.6 + INV-PS-19 |
| **INV-I4** | All timestamps are in `Asia/Kolkata` timezone | PS v2.0 IST→Asia/Kolkata change |
| **INV-I5** | Every endpoint response includes `_meta.refresh_strategy` and (where applicable) `cardinality` per Module Template §3.6 / §3.7 | Skill 1 metadata rules |

## 3.10 — Loading order invariants (per §2.5 + Skill 3 R9)

| ID | Invariant | §2.5 row |
|---|---|---|
| **INV-L1** | The Withdraw button enabled state must not render until ALL of: wallet state, bank_account_summary, withdrawal_eligibility, wallet_balance are loaded | §2.5 row "Withdraw button enabled state" |
| **INV-L2** | The Wallet card must show a skeleton state while wallet state + balance are loading; never show a partial card | §2.5 row "Wallet balance + state badge" + Constitution §12 |
| **INV-L3** | The deposit card and the wallet card load independently — neither blocks the other | §2.5 + INV-PS-11 (separate ledgers) |
| **INV-L4** | The cycle summary card depends on Compensation OS C02 cycle boundary metadata being present in the response — app never derives the cycle | §2.5 row "This cycle earnings" + Constitution §13 R1 |

## 3.11 — Execution mode invariants (per §4.1 + Skill 3 R10, per C26)

| ID | Invariant | §4.1 source |
|---|---|---|
| **INV-E1** | `wallet.cta.withdraw` execution mode = `DRILLDOWN_REQUIRED` (amount entry + confirm) | module-design §4.1 |
| **INV-E2** | `wallet.cta.bankAdd` and `wallet.cta.bankReplace` execution mode = `DRILLDOWN_REQUIRED` (form + verification) | module-design §4.1 |
| **INV-E3** | `wallet.cta.bankDeactivate` execution mode = `ACTION_SHEET` (confirm) | module-design §4.1 |
| **INV-E4** | `wallet.cta.depositTopUp` execution mode = `DRILLDOWN_REQUIRED` (amount entry + confirm) | module-design §4.1 |
| **INV-E5** | Wallet Home has zero `DIRECT`-mode CTAs — no rollback assertions are required (per Skill 3 R8) | module-design §6.2 |

## Coverage cross-check (Skill 3 R5/R6/R7 / C20)

| Coverage requirement | Status |
|---|---|
| Every wallet state has ≥1 invariant | ✅ INV-S1 through INV-S5 cover all 5 states |
| Every bank account state has ≥1 invariant | ✅ INV-S6, INV-S7, INV-S8 |
| Every permission gate has ≥1 invariant | ✅ INV-P1 through INV-P7 |
| Every §6 failure mode has ≥1 invariant | ✅ INV-F1 through INV-F9 |
| Every §2.5 dependency has loading invariant | ✅ INV-L1 through INV-L4 |
| Every §4.1 CTA has execution mode invariant | ✅ INV-E1 through INV-E5 |
| Every DIRECT action has rollback invariant | ✅ N/A — no DIRECT actions (INV-E5) |

---

# SECTION 4 — Behavioral Assertions

Compiled from Module Template only (§0E, §1, §3.2-§3.5, §4.1, §5.3, §6, §6.2, §8). No invented logic.

## 4.1 — Active state assertion: `ACTIVE`

```
State: ACTIVE

System intent:
  Owner can see wallet balance, deposit balance, liability, transaction history, withdrawal
  eligibility, and bank account state, and take system-recognized actions (Withdraw / bank
  account management / cross-ledger transfer) — eliminating invisible money movement and
  the anxiety of unexplained deductions.
  [module-design §1.2]

Expected behavior:
  CSP opens Wallet Home → in ≤2 seconds, knows wallet_balance, withdrawal_eligibility,
  bank_account_summary, and current_cycle_summary. Owner-only CTAs (Withdraw, bank ops)
  visible if eligible; absent (not disabled) if blocked by §3.2 conditions.
  [module-design §3.2 ACTIVE rows + §8 user criteria]

Time constraint:
  Card render ≤2s after navigation. Withdraw eligibility refresh ≤500ms after relevant event.
  [module-design §8 user criterion: "answer their daily question within 2 seconds"]

Allowed deviations:
  - If today ∉ P175 → Withdraw CTA absent (not disabled) per Template §3.5 rule, 
    next_withdrawal_day shown inline. [§3.2 + §3.5]
  - If no ACTIVE bank account → Withdraw CTA absent, "Add bank account" prompt rendered
    instead. [§3.2 + §3.5]
  - If wallet_balance == 0 → Withdraw CTA absent, "Wallet me paise nahin hain" reason line. [§3.2]
  None other.

Failure signals:
  - CSP cannot find their balance within 2 seconds → CONFUSION [§6 row "Invisible: carry fee accrues daily but CSP never sees it"]
  - CSP taps Withdraw and is rejected for an invisible reason → CONFUSION [§6 row "Delayed: Withdrawal request bounces because P175 doesn't include today"]
  - CSP doesn't act despite eligibility (balance + window open) → INACTION [§8 user criterion "knows what to do next"]
  - CSP works around the system (parallel notebook, calls support for "kitna mila") → AVOIDANCE [§0.C "For behavior" perspective]

Structural consequence:
  None — ACTIVE allows credit flow and (if all gates open) withdrawal. If CSP doesn't 
  withdraw, balance accumulates indefinitely; no auto-withdrawal exists.
  [module-design §3.3 ACTIVE row + PS §4.3 manual-trigger]

Acceptance test:
  Given Owner opens Wallet Home in ACTIVE state with balance > 0, an ACTIVE bank account,
  and today ∈ P175 with remaining count > 0,
  Then the Withdraw CTA is visible AND tap → Withdrawal drilldown opens AND the 
  withdrawal completes atomically per INV-W1.
  Binary: yes / no.
  [module-design §8 system + user criteria]
```

## 4.2 — No-action state assertion: `HOLD`

```
State: HOLD

System intent:
  Awareness. CSP should know wallet is on hold (Compensation FINANCIAL_HOLD posture) 
  but cannot act on the hold from the wallet — root cause is upstream Quality / Enforcement.

Expected behavior:
  Glance at wallet card, see state badge "Hold" with reason "Quality review chal raha hai",
  duration since transition ("2 दिन से"), reassurance "credits aate rahenge", move on.
  Withdraw CTA absent (not disabled). Bank account CTAs remain available.
  [module-design §3.5 HOLD row + §3.2 HOLD bank row]

Time constraint:
  Comprehension ≤3 seconds.

Failure signals:
  - CSP taps where Withdraw CTA would be → CONFUSION [§6 row "Misrouted: CSP thinks wallet 'lost' the money"]
  - CSP contacts support to ask why withdraw is missing → reason line unclear [§6 + Constitution §6 BSN-15]
  - CSP interprets HOLD as theft → AVOIDANCE / DISTRUST [§0E row 0E.3]

Structural consequence:
  Credits continue to flow. Liability auto-adjusts. Withdrawals blocked until Compensation
  posture lifts. No CSP action accelerates the lift.
  [module-design §3.3 HOLD row + PS §4.3 + §4.1]
```

## 4.3 — No-action state assertion: `FROZEN`

```
State: FROZEN

System intent:
  Awareness. CSP should know wallet is frozen (Compensation PAYOUT_FROZEN posture)
  but cannot act on the freeze. This is the most severe non-terminal posture.

Expected behavior:
  Glance, see state badge "Frozen" + reason "Withdrawal abhi possible nahin. Credits aate
  rahenge — freeze hatne par tabhi withdraw kar payenge.", duration shown, move on.
  Withdraw CTA absent. Cross-ledger transfer CTA absent. Bank account CTAs remain available.
  [module-design §3.5 FROZEN row + §3.2 FROZEN rows]

Time constraint:
  Comprehension ≤3 seconds.

Failure signals:
  - CSP taps where Withdraw would be → CONFUSION [§6 row "Misrouted: CSP thinks wallet 'lost' money"]
  - CSP doesn't realize accumulated balance is preserved → DISTRUST [§0E row 0E.3]
  - CSP interprets FROZEN as account closure → AVOIDANCE [§0E row 0E.3]

Structural consequence:
  Credits continue to flow and accumulate (wallet keeps growing). Withdrawals remain
  blocked until posture lifts. When freeze lifts, accumulated balance becomes immediately
  withdrawable.
  [module-design §3.3 FROZEN row + PS §4.3]
```

## 4.4 — No-action state assertion: `SETTLING`

```
State: SETTLING

System intent:
  Awareness. CSP exit is in progress. Tranche 1 payout executes against final balance.
  System-only state — no CSP action possible from the wallet.

Expected behavior:
  Glance, see state badge "Final settlement" + reason "Final settlement chal raha hai",
  Wallet Home becomes mostly read-only. All CTAs (Withdraw, bank ops, transfer) absent.
  [module-design §3.5 SETTLING row + §3.2 + PC-2 founder-confirmed]

Time constraint:
  Comprehension ≤5 seconds (rare state — CSP needs to read more).

Failure signals:
  - CSP tries to add/change bank account → CONFUSION [§3.2 PC-2 row]
  - CSP doesn't understand exit progress → CONFUSION [§3.5 SETTLING row]

Structural consequence:
  Tranche 1 payout executes against final balance per Exit OS. P36 absolute cap applies
  (Payment OS INV-PS-15). No CSP action accelerates this.
  [module-design §3.3 SETTLING row]
```

## 4.5 — Terminal state assertion: `CLOSED`

```
State: CLOSED

System intent:
  Confirmation. Account closed. Final exit_financial_status surfaced (CLEAN / RESIDUAL_DUE / 
  WRITTEN_OFF). Wallet Home becomes read-only history surface.

Expected behavior:
  CSP opens Wallet Home → sees "Account band ho gaya hai" badge + final 
  exit_financial_status + read-only ledger access. Card does not exit; Wallet Home remains
  in the menu drawer for historical reference.

Time constraint:
  Display duration: persistent (no auto-dismiss; CLOSED is the end-state, not a 
  notification).
  [module-design §3.3 CLOSED row]

Failure signals:
  - CSP tries to perform any action → CONFUSION [§3.5 CLOSED row]

Structural consequence:
  Terminal. No further consequences. exit_financial_status is final. If RESIDUAL_DUE, the
  residual sits in POST_EXIT_RECOVERABLE_DUE outside the wallet.
  [module-design §3.3 CLOSED row + PS §4.7]
```

## 4.6 — Determinism test results

| State | Active? | Determinism | Note |
|---|---|---|---|
| `ACTIVE` | Yes (5 actions) | ⚠️ **Semi-deterministic** | One intent (CSP transacts), multiple valid paths (Withdraw / Add bank / Replace bank / Deactivate / Transfer / no-action). Primary path = Withdraw (most frequent). UX must prioritize Withdraw above-the-fold. Allowed deviations from §3.2/§3.5 only. |
| `HOLD` | No | ✅ Deterministic (passive) | Single intent: glance + understand. Single failure mode: tap-where-CTA-would-be. |
| `FROZEN` | No | ✅ Deterministic (passive) | Same as HOLD. |
| `SETTLING` | No | ✅ Deterministic (passive) | Single intent: read final settlement progress. |
| `CLOSED` | No | ✅ Deterministic (terminal) | Persistent read-only end state. |

**No `❌` non-deterministic state. K7 not triggered.**

## 4.7 — §0E behavioral constraint assertions (per Skill 4 Step 5 + C24)

Each §0E row from module-design.md v1.2 is converted to one §4 assertion per the Template v1.5 conversion rule.

### BA-0E.1 — Hesitation (from §0E row 1)

```
Assertion BA-0E.1 (Hesitation):
  On Wallet Home, the 5 withdrawal preconditions (today ∈ P175, today's count < P176, 
  ACTIVE bank account exists, wallet_state == ACTIVE, wallet_balance > 0) MUST be visible 
  adjacent to the Withdraw CTA before the CSP taps, surfaced as a single-line eligibility 
  status synthesized from `withdrawal_eligibility` in GET /wallet/home.

  Primary check: SK40 (Consequence Visibility)
  Also verify: SK15 (2-Second Scan), A2 (Label Reality)

  Trace: module-design §0E row 1 (Hesitation: "Aaj withdraw ho payega ya error aayega?")
  Backed by invariants: INV-W3, INV-W4, INV-W5, INV-W6, INV-W7, INV-L1
  Backed by JSON fields: GET /wallet/home → wallet.withdrawal_eligibility.{is_withdrawal_day, 
                          can_withdraw, blocked_reasons[], withdrawals_today_remaining}
```

### BA-0E.2 — Confusion (from §0E row 2)

```
Assertion BA-0E.2 (Confusion):
  On Wallet Home and on Wallet Ledger, every debit ledger entry (CARRY_FEE, FPV_DEDUCTION, 
  LIABILITY_AUTO_ADJUST, NETBOX_SECURITY_DEDUCTION, WITHDRAWAL) MUST land with: (a) exact 
  OS trigger term reflected in `entry_type` (no friendly rename), (b) `occurred_at` 
  timestamp, (c) source-event reference (`source_event_ref`, `netbox_id`, 
  `correction_ref`, or `withdrawal_id`), (d) one-line plain-Hindi explanation rendered 
  via the corresponding `txn.type.*` label key.

  Primary check: SK41 (Contradiction Resolution)
  Also verify: SK5 (Signal Coherence), C8 (Timing)

  Trace: module-design §0E row 2 (Confusion: "Yeh -₹2 / -₹450 kis baat ka kata?")
  Backed by invariants: INV-B4 (every entry references source signal), INV-F1 (carry fee 
                        visible ≤30s), INV-A6 (server-provided labels)
  Backed by JSON fields: GET /wallet/ledger → ledger[].{entry_type, source_event_type, 
                          source_event_ref, netbox_id, occurred_at, reason_label_key}
```

### BA-0E.3 — Distrust (from §0E row 3)

```
Assertion BA-0E.3 (Distrust):
  On Wallet Home, the wallet state badge MUST be rendered above the wallet balance (not 
  below, not beside) with: (a) state name in Hindi from `wallet.state.*` label key, 
  (b) duration since transition ("2 दिन से") computed from `state_since`, (c) one-line 
  reason from `wallet.reason.*` label key, (d) explicit "credits aate rahenge" 
  reassurance text inside `wallet.reason.payoutFrozen` and `wallet.reason.financialHold` 
  label values. The card MUST answer "why no Withdraw button" before the CSP looks for 
  the button.

  Primary check: SK42 (Outcome Confirmation)
  Also verify: SK30 (Post-Action Refresh), SK2 (Label Reality)

  Trace: module-design §0E row 3 (Distrust: "Wallet me ₹5,000 dikh raha hai par Withdraw 
         button gaya kahan?")
  Backed by invariants: INV-S3 (state is projection), INV-W12 (FROZEN allows accrual), 
                        INV-F2 (state badge updates ≤60s)
  Backed by JSON fields: GET /wallet/home → wallet.{state, state_since, state_reason_key}
```

### BA-0E.4 — Wrong mental model (from §0E row 4)

```
Assertion BA-0E.4 (Wrong mental model):
  On Wallet Home, the wallet pool and the deposit pool MUST render as structurally 
  separate cards with different visual containers (not as adjacent rows in one ledger 
  list). The deposit card MUST carry the permanent label `deposit.explainer.collateralOnly` 
  ("Device security · withdraw nahin hota · exit pe milega"). `DEVICE_RETURN_CREDIT` 
  entries inside the deposit card MUST display the `cash_status == PENDING_SETTLEMENT` 
  tag explicitly via `deposit.cashStatus.pendingSettlement` label. The cross-ledger 
  transfer CTA from wallet → deposit MUST use the `wallet.cta.depositTopUp` label 
  ("Top up deposit"), never "Transfer", to reinforce one-way directionality.

  Primary check: SK41 (Contradiction Resolution)
  Also verify: SK2 (Label Reality), B4 (structural separation per Number Density rule)

  Trace: module-design §0E row 4 (Wrong mental model: "Wallet aur deposit dono mere paise hain")
  Backed by invariants: INV-D4 (deposit is collateral, not withdrawable), 
                        INV-B10 (no combined wallet+deposit store), 
                        INV-D2 (PENDING_SETTLEMENT until exit)
  Backed by JSON fields: GET /wallet/home → wallet.* AND deposit_summary.* (separate keys);
                          GET /wallet/deposit → deposit.explainer_key, ledger[].cash_status
```

**§0E coverage check (C24):** 4 §0E rows → 4 §4 assertions (BA-0E.1 through BA-0E.4). ✅ Complete.

## 4.8 — Event surfacing assertions (per §5.3 + Skill 4 Step 7 + C28)

For each `csp_visible == true` row in module-design §5.3, an event surfacing assertion.

| Assertion ID | Event | Surface | Urgency | Trace |
|---|---|---|---|---|
| **BA-EV.1** | `COMP_CONNECTION_CREDIT_ISSUED (CONNECTION_ENTITLEMENT)` | New `BASE_PAYOUT` ledger entry pushed to top of wallet ledger; wallet_balance refreshed silently | Low | §5.3 row 1 |
| **BA-EV.2** | `COMP_CONNECTION_CREDIT_ISSUED (BONUS_CREDIT)` | New `BONUS_CREDIT` ledger entry; cycle summary card refreshes; one-time push notification at C02 cycle close | Low | §5.3 row 2 |
| **BA-EV.3** | `COMP_CONNECTION_CREDIT_ISSUED (PROGRAM_CREDIT, correction)` | New ledger entry with `correction_ref` link to original entry; medium urgency badge | Medium | §5.3 row 3 |
| **BA-EV.4** | `COMP_POSTURE_CHANGED → COMP_STATE_FINANCIAL_HOLD` | Wallet state badge changes to "Hold"; banner on Wallet Home; push notification | High | §5.3 row 4 |
| **BA-EV.5** | `COMP_POSTURE_CHANGED → COMP_STATE_PAYOUT_FROZEN` | Wallet state badge changes to "Frozen"; banner; push notification + SMS (Constitution §5 critical) | High | §5.3 row 5 |
| **BA-EV.6** | `COMP_POSTURE_CHANGED → COMP_STATE_FULL` (recovery from HOLD/FROZEN) | Wallet state badge changes to "Active"; banner "withdrawal phir se possible hai"; push notification | High | §5.3 row 6 |
| **BA-EV.7** | `CUSTODY_CARRY_FEE_ACCRUED` | New `CARRY_FEE` ledger entry; balance refreshed; **no notification** (daily noise filter) | Low | §5.3 row 7 |
| **BA-EV.8** | `ASSET_LIABILITY_SETTLED` | Deposit `DEPOSIT_FORFEITURE` entry + wallet liability entry (if residual) + push notification | High | §5.3 row 8 |
| **BA-EV.9** | `WITHDRAWAL_COMPLETED` | Push notification + new `WITHDRAWAL` ledger entry + wallet_balance refresh | High | §5.3 row 9 |
| **BA-EV.10** | `WITHDRAWAL_FAILED` | Push notification + SMS + ledger entry (no wallet_balance change per INV-W2) + structured failure reason | High | §5.3 row 10 |
| **BA-EV.11** | `BANK_ACCOUNT_ADDED` | In-app confirmation toast + bank account card refresh | Medium | §5.3 row 11 |
| **BA-EV.12** | `BANK_ACCOUNT_DEACTIVATED (SUPERSEDED)` | In-app confirmation toast | Medium | §5.3 row 12 |
| **BA-EV.13** | `BANK_ACCOUNT_DEACTIVATED (VERIFICATION_FAILED)` | Banner on Wallet Home + push notification | High | §5.3 row 13 |
| **BA-EV.14** | `EXIT_TRIGGER_SETTLEMENT (TRANCHE_1)` → wallet `SETTLING` | Banner on Wallet Home + SMS (Constitution §5 critical) | High | §5.3 row 14 |
| **BA-EV.15** | `EXIT_COMPLETED` → wallet `CLOSED` | Banner with `exit_financial_status` + SMS; wallet becomes read-only | High | §5.3 row 15 |
| **BA-EV.16** | `DEPOSIT_BALANCE_UPDATED (DEVICE_RETURN_CREDIT)` | New deposit ledger entry tagged `cash_status: PENDING_SETTLEMENT`; no notification | Low | §5.3 row 16 |

**§5.3 coverage check (C28):** 16 csp-visible event rows → 16 surfacing assertions. ✅ Complete.

## 4.9 — Optimistic UI rollback assertions (per §6.2 + Skill 4 Step 8 + C27)

```
Wallet Home has zero DIRECT-mode CTAs. All money-mutating actions (Withdraw, bank ops, 
transfer) are DRILLDOWN_REQUIRED or ACTION_SHEET. Per Skill 4 Step 8 + C27, rollback 
assertions are only required for DIRECT actions. None apply to this module.

Universal assertion (still applicable):
  UI success is NEVER authoritative over server rejection. If a withdrawal completes in 
  the drilldown but the server rolls back (per INV-W1 / INV-W2), the success animation 
  must reconcile with the next /wallet/home read and revert to the pre-request balance 
  display, with an error toast carrying the structured failure_reason.

Trace: module-design §6.2 (no DIRECT actions declared)
Backed by invariants: INV-W1, INV-W2, INV-A1
```

## 4.10 — Terminology consistency check (Skill 4 Step 10 + C22)

| Module Template term | Locked Section 1-3 contract term | Used in Section 4? |
|---|---|---|
| "wallet ACTIVE state" | `wallet.state == ACTIVE` | ✅ Section 4 uses contract enum |
| "Compensation FINANCIAL_HOLD posture" | `COMP_STATE_FINANCIAL_HOLD` | ✅ Used exactly |
| "PS §4.3 freeze blocks withdrawal not accrual" | INV-W12 | ✅ Referenced |
| "INV-PS-22 single ACTIVE bank account" | INV-S7 | ✅ Used exactly |
| "Exit `EXIT_TRIGGER_SETTLEMENT (TRANCHE_1)`" | `EXIT_TRIGGER_SETTLEMENT (settlement_type=TRANCHE_1)` | ✅ Per PS v3.3 §7.1 line 396 (canonical ESR form) |

No terminology drift between Module Template (v1.2) and locked contract Sections 1-3.

---

# CONFORMANCE SELF-CHECK (22 checks per Skill 6 v1.1)

| # | Check | Result | Owning skill (if FAIL) |
|---|---|---|---|
| 1 | Enum exhaustiveness — every enum lists ALL OS values | ✅ PASS — wallet.state (5/5), entry_type wallet (9/9), entry_type deposit (9/9), cash_status (2/2), bank.state (2/2), withdrawal.outcome (2/2), liability.type (3/3), error codes (canonical lists), deactivation_reason (3/3) | — |
| 2 | Reason term fidelity — every reason field uses exact OS trigger term | ✅ PASS — `COMP_POSTURE_CHANGED`, `EXIT_TRIGGER_SETTLEMENT`, `ASSET_LIABILITY_SETTLED`, `WITHDRAWAL_WINDOW_CLOSED`, `BANK_ACCOUNT_DEACTIVATED`, etc. all carried verbatim | — |
| 3 | Amount formatting — GET=display, POST=paise, Error=paise | ✅ PASS — every amount field has `*_display` (string) + `*_paise` (int64) on GET; POST bodies use `amount_paise`; error context uses `amount_requested_paise` | — |
| 4 | Placement — every field serves the endpoint's purpose, §7 non-scope honored | ✅ PASS — no tax fields, no bonus formula breakdown, no customer-side payment, no available_balance/reserved_for_settlement | — |
| 5 | Permission — Owner vs Admin gates match Constitution §3 | ✅ PASS — Withdraw, Add/Replace/Deactivate Bank = Owner-only (INV-P1/2/3/4); Cross-ledger = Owner+Admin per PC-3 (INV-P5); reads = Owner+Admin (INV-P6); server-enforced (INV-P7) | — |
| 6 | Label key coverage — every Section 1 enum has Section 2 key | ✅ PASS — see Section 2 cross-check table | — |
| 7 | Invariant coverage — every state, gate, permission has ≥1 invariant | ✅ PASS — see Section 3 coverage table | — |
| 8 | Missing enum detection — types absent from OS → PENDING_CONFIRMATION | ⚠️ **S2 FLAG** — `current_cycle_summary.bonus_status` (PROVISIONAL/FINAL/NOT_ELIGIBLE/NOT_EVALUABLE) is derived from CO §3 + §6.2 + Quality OS but is not a single canonical CO enum. Marked PENDING_CONFIRMATION in §1.1. | — |
| 9 | Constitution completeness — all sections scanned, not just §3 | ✅ PASS — §3 (permissions), §6 (transparency BSN-15, EX-12/13/17/18), §11 (non-scope), §12 (UX guardrails), §13 (architecture rules) all referenced | — |
| 10 | §4 source traceability — every assertion traces to specific Module Template section | ✅ PASS — every BA-* and 4.x block carries a `[module-design §X]` trace | — |
| 11 | §4 terminology — language matches locked Sections 1-3 | ✅ PASS — see §4.10 terminology table | — |
| 12 | §4 citation accuracy — failure signals reference correct state's §6 row | ✅ PASS — each failure signal explicitly cites `[§6 row …]` | — |
| 13 | §4 determinism — every active state has exactly one correct outcome | ⚠️ **S2 NOTE** — `ACTIVE` state is semi-deterministic (one intent, multiple valid paths). Primary path = Withdraw. Allowed deviations from §3.2/§3.5 only. Per Skill 4 Step 9, semi-deterministic flagged with primary path specified. **Not S1**. K7 not triggered. | — |
| 14 | Cross-endpoint consistency — shared enums use one canonical order | ✅ PASS — `entry_type` ordering (BASE_PAYOUT → … → WITHDRAWAL) consistent on `/wallet/home.last_credit`, `/wallet/ledger`, withdrawal events; gate evaluation order (G1→G9) canonical on `/wallet/withdraw` | — |
| **15** | **§0E → §4 conversion completeness (v1.5)** | ✅ **PASS** — 4 §0E rows → 4 §4 assertions (BA-0E.1 through BA-0E.4); each cites SK40/SK41/SK42 + supporting checks; row 4 ("Wrong mental model") references both SK41 AND B4 per Skill 4 R9 | — |
| **16** | **Temporal signal coverage (v1.4)** | ✅ PASS — every §3.8 temporal signal has a JSON field: today_date, today_day_name_hindi, next_withdrawal_day, next_withdrawal_day_display, withdrawals_today_remaining, last_credit.occurred_at, last_credit.relative_time_hindi, last_withdrawal (in /wallet/ledger), state_since, current_cycle_summary.cycle_start/end | — |
| **17** | **Execution mode completeness (v1.4)** | ✅ PASS — every CTA in `ctas` carries `execution_mode` from §4.1: Withdraw/AddBank/ReplaceBank/Transfer = DRILLDOWN_REQUIRED, Deactivate = ACTION_SHEET. Zero DIRECT → no rollback assertions required (INV-E5). | — |
| **18** | **Data metadata completeness (v1.4)** | ✅ PASS — every truth type has `_meta.cardinality` (single / single_or_zero / list / paginated_unbounded / list_per_device_bounded / list_bounded_3); every field has `_meta.refresh_strategy` (realtime / on_event / static); withdrawal_eligibility carries `_meta.depends_on` per INV-L1 | — |
| **19** | **Permission matrix coverage (v1.4)** | ✅ PASS — every CTA in Section 1 has `permission.owner_allowed` + `permission.admin_allowed` + source citation; INV-P1 through INV-P7 in Section 3 cover all gates | — |
| **20** | **Blocked reason coverage (v1.4)** | ✅ PASS — every §3.2 blocked condition has a label key in §2.3, §2.4, §2.5 (8 wallet blocks + 3 transfer blocks + 2 bank blocks = 13 keys); each carries Hindi reason text | — |
| **21** | **Event surfacing coverage (v1.4)** | ✅ PASS — 16 §5.3 csp-visible events → 16 BA-EV.* assertions; each specifies surface method + urgency level | — |
| **22** | **Display format consistency (v1.4)** | ✅ PASS — currency uses `currency_inr_lakh` consistently; dates use `date_dd_mmm_hindi`; relative time uses `relative_time_hindi`; bank account masking uses `bank_account_masked`. No conflicts between endpoints. | — |

## Conformance result

| Severity | Count |
|---|---|
| S1 failures | **0** |
| S2 flags | **2** |
| - Check 8: bonus_status derived enum needs founder confirmation | (informational) |
| - Check 13: ACTIVE state is semi-deterministic, primary path Withdraw declared | (informational) |

**Conformance: CONDITIONAL PASS** (zero S1, 2 S2 — S2 are informational acknowledgments, not blocking)

**Universal kills (K0a–K0e):** None triggered.
**Agent-specific kills (K1–K7):** None triggered.
- K1: Module Template is locked (v1.2 LOCKABLE per upstream agent) ✅
- K2: All 4 OS docs LOCKED ✅
- K3: Zero invented states/enums ✅
- K4: Zero invented behavioral assertions — every BA traces to a §X reference ✅
- K5: DQ pre-check ran (see LOG.md DQ log) ✅
- K6: Conformance self-check ran (this section) ✅
- K7: Zero ❌ non-deterministic active states; ACTIVE flagged as ⚠️ semi-deterministic with primary path ✅

**Output is LOCKABLE.** Downstream UX Agent (Visual Spec) can consume `surface-contract.md v1.0` as input.

---

*End of surface-contract.md — Wallet Home — v1.2 **LOCKED** 2026-04-09*
*Generated by Surface Contract Agent v1.1 against module-design.md v1.2 (Template v1.5)*
*v1.0 locked 2026-04-08 (fresh build, Roman Hinglish — deprecated)*
*v1.1 amended 2026-04-08 (Devanagari script amendment — deprecated by v1.2 factoring)*
*v1.2 amended 2026-04-09 (contract-vs-copy split — §2 values extracted to Copy Agent; §2 now holds key + intent + placeholders + register hint + source only)*
*No §1/§3/§4 changes in v1.2. 22-check re-verification confirmed zero regression.*
*Production copy (Hindi, English, future languages) lives in `/copy/{lang}.json` — produced by the Copy Agent (see `/agents/copy-agent/BUILD_INSTRUCTIONS.md`).*
