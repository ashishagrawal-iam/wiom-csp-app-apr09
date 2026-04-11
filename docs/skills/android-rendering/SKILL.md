---
name: android-schema-driven-rendering
description: Builds generic, schema-driven UI renderers that display tasks, assurance strips, wallet, and queue surfaces entirely from API-returned schema + data — no hardcoded states, labels, colors, or sort orders. Use when building any CSP App surface, task renderer, card, chip strip, wallet view, queue list, or when the user says 'render tasks', 'build task card', 'assurance strip', 'wallet screen', 'queue screen', or any surface that must support OS amendments without app releases. ALSO USE to review any PR or screen code — reject if it violates the 5 build rules.
allowed-tools: Read, Write, Edit, Bash, Glob, Grep
---

# Schema-Driven Rendering

The CSP App is a **state-driven renderer**, not a workflow engine. The app never decides what comes next — it asks the schema. Every surface renders from local SQLite cache using display-ready packages returned by the API.

**Why this matters:** 12 OSes × multiple amendments/year. If app hardcodes logic, every amendment = app release + Play Store review + budget Android adoption lag. With schema-driven rendering, most amendments = backend deploy only. App release target: 2-3/year (Tier 3 only).

---

## 6 Non-Negotiable Build Rules

**Every code review, every PR, every generated file must pass all 6. Violation = reject.**

| # | Rule | Violation example | Check |
|---|------|-------------------|-------|
| 1 | **No business logic in the app** | `if (state == "SCHEDULED") navigateTo(InstallScreen)` | Grep for hardcoded state string comparisons |
| 2 | **No hardcoded labels, thresholds, or display rules** | `Text("इंस्टॉल बाकी")`, `Color(0xFFE53935)` in screen files | Grep for Hindi literals, raw hex in screen/renderer files |
| 3 | **Generic task renderer, not per-type screens** | `InstallScreen.kt`, `RestoreScreen.kt`, `NetboxScreen.kt` | Reject any `<TaskType>Screen.kt` file |
| 4 | **Assurance strip is data-driven** | `if (chips.size == 4)` or hardcoded chip layout | Grep for hardcoded chip counts or chip-type switches |
| 5 | **Queue ordering is never local** | `.sortedBy { it.priority }`, `.sortBy`, any `Comparator` on task lists | Grep for `sort`, `sortBy`, `sortedBy`, `Comparator` on task/queue collections |
| 6 | **No heavy client-side computation** | `calculateSlaScore(task)`, `tasks.filter { isEligible(it) }`, any scoring/ranking/eligibility logic | Grep for `calculate`, `compute`, `score`, `rank`, `eligible` in feature/ files |

```bash
# Automated build-rule check — run on every PR touching feature/ or core/
# Rule 1: No hardcoded state strings in UI/ViewModel layers
grep -rn '"SCHEDULED"\|"INSTALLED"\|"CLAIMED"\|"ACCEPTED"\|"RESOLVED"' feature/ && echo "RULE 1 VIOLATION" || echo "Rule 1: OK"

# Rule 2: No Hindi literals or raw hex colors in screen files
grep -rn 'Text(".*[अ-ह]' feature/ && echo "RULE 2 VIOLATION (Hindi literal)" || echo "Rule 2 labels: OK"
grep -rn 'Color(0x' feature/ --include="*Screen.kt" --include="*Content.kt" --include="*Renderer.kt" && echo "RULE 2 VIOLATION (raw color)" || echo "Rule 2 colors: OK"

# Rule 3: No per-type task screens
find feature/ -name "*InstallScreen*" -o -name "*RestoreScreen*" -o -name "*NetboxScreen*" -o -name "*ReturnScreen*" | grep . && echo "RULE 3 VIOLATION" || echo "Rule 3: OK"

# Rule 5: No local sorting of task/queue lists
grep -rn '\.sortBy\|\.sortedBy\|\.sortWith\|Collections.sort' feature/ --include="*.kt" | grep -i 'task\|queue' && echo "RULE 5 VIOLATION" || echo "Rule 5: OK"

# Rule 6: No client-side business computation in feature layer
grep -rn 'calculateSla\|computeScore\|isEligible\|rankTasks\|calculateBonus\|computePenalty' feature/ --include="*.kt" && echo "RULE 6 VIOLATION" || echo "Rule 6: OK"
```

---

## Label Rendering Rules (Parameterized Labels)

**Every label key that contains `{...}` placeholders MUST be rendered with `WiomLabels.format()`, not `WiomLabels.get()`.** Using `get()` on a parameterized label leaves raw `{n}`, `{id}`, `{tier}` visible to the CSP — this is a bug.

### Rule 7: `get()` vs `format()` — check before calling

| Label contains | Use | Example |
|---|---|---|
| No `{...}` placeholders | `WiomLabels.get("key")` | `"निकालें"` → `get("wallet.cta.withdraw")` |
| Has `{...}` placeholders | `WiomLabels.format("key", params)` | `"जमा: ₹{n}"` → `format("txn.cycle.credited", mapOf("n" to amount))` |

### Rule 8: Verify placeholder ↔ data source mapping

When wiring a parameterized label to a data model, verify every `{...}` placeholder in the label has a matching key in the params map:

| Label key | Placeholders | Data source | Correct call |
|---|---|---|---|
| `txn.type.rechargeEarning` | `{id}` | `TransactionItem.details["id"]` | `format(item.labelKey, item.details ?: emptyMap())` |
| `txn.type.bonus` | `{tier}` | `TransactionItem.details["tier"]` | `format(item.labelKey, item.details ?: emptyMap())` |
| `txn.cycle.credited` | `{n}` | `SettlementCycle.credited` | `format("txn.cycle.credited", mapOf("n" to cycle.credited))` |
| `wallet.schedule.nextDay` | `{day}` | `WithdrawalSchedule.nextWithdrawalDay` | `format("wallet.schedule.nextDay", mapOf("day" to schedule.nextWithdrawalDay))` |

If a placeholder has no data source → **flag it as a gap**. Don't silently leave `{id}` in the UI.

### Rule 9: Unresolved placeholders must be stripped at render time

`WiomLabels.format()` must strip any `{...}` tokens that remain after substitution. This is a safety net — the real fix is Rule 8 (verify mapping), but the safety net prevents raw placeholders from reaching the CSP's screen.

### Rule 10: Verify key exists in JSON before using it in code

**The JSON file is the source of truth for key names.** Not the spec. Not the labels addendum. Not the agent's intuition.

Before writing `WiomLabels.get("wallet.screen.home")`, open the loaded JSON file and search for `"wallet.screen.home"`. If it doesn't exist:
1. Check if a similar key exists (e.g., `wallet.header.home`) → use that one
2. If no equivalent exists → add it to the JSON with Hindi + English values
3. Never invent a key name and assume it will work

**Why this matters:** Labels are authored by 3 separate systems (Surface Contract, Labels Addendum, Copy Agent). Each may use different naming conventions. The JSON is the compiled output that the app actually loads. If the key isn't in the JSON, the user sees the raw key string.

**Verification step (mandatory before every build):**
```bash
# Extract all WiomLabels keys from code, check against JSON
grep -roh 'WiomLabels\.\(get\|format\)("[^"]*"' feature/MODULE/ | \
  sed 's/WiomLabels\.\(get\|format\)("//;s/"//' | sort -u | \
  while read key; do
    grep -q "\"$key\"" app/src/main/assets/*.json || echo "MISSING: $key"
  done
```

If any key is MISSING → fix before building. Zero tolerance for raw keys in production.

### Rule 11: Run label violation scan BEFORE every build — not after user reports a bug

**The agent must run the automated check below before every `./gradlew assembleDebug`.** This is a pre-build gate, not a post-mortem tool. If any violation is found, fix it before building. Never ship an APK with unverified labels.

**Why:** Rules 7 and 10 exist but the agent kept violating them because it only checked after a user reported broken UI. The user should never see `{remaining}` or `wallet.screen.home` on their phone. The scan catches these before the APK reaches the device.

**Pre-build scan (mandatory — run before EVERY build):**

```python
# Save as check_labels.py or run inline before ./gradlew assembleDebug
import json, re, glob

# Load all label JSON files
labels = {}
for f in glob.glob('app/src/main/assets/*_labels_*.json') + glob.glob('app/src/main/assets/*_labels_*.json'):
    labels.update(json.load(open(f)))

# Find parameterized keys
param_keys = {k for k, v in labels.items() if '{' in v.get('hi', '') or '{' in v.get('en', '')}

violations = []
for f in sorted(glob.glob('feature/*/src/main/java/**/*.kt', recursive=True)):
    content = open(f).read()
    fname = f.split('/')[-1]

    # Rule 7: get() on parameterized label
    for m in re.finditer(r'WiomLabels\.get\("([^"]+)"\)', content):
        key = m.group(1)
        if key in param_keys:
            line = content[:m.start()].count('\n') + 1
            violations.append(f'RULE 7: {fname}:{line} — get("{key}") but label has placeholders. Use format().')

    # Rule 10: key not in any JSON
    for m in re.finditer(r'WiomLabels\.(?:get|format)\("([^"]+)"', content):
        key = m.group(1)
        if key not in labels:
            line = content[:m.start()].count('\n') + 1
            violations.append(f'RULE 10: {fname}:{line} — "{key}" not found in any JSON file.')

if violations:
    print(f'BLOCKED — {len(violations)} label violations:')
    for v in violations: print(f'  {v}')
    print('Fix all violations before building.')
else:
    print('Label check passed. OK to build.')
```

**Agent workflow:**
1. Write/modify code
2. Run the scan above
3. Fix any violations
4. Re-run scan — must show "OK to build"
5. Only then run `./gradlew assembleDebug`

**Never skip this step.** Every violation that reaches the user's phone is a governance failure, not a code bug.

---

## Architecture: Schema vs Data

Schema and data change at fundamentally different rates. They are separate Room entities, separate DAOs, separate sync cadences.

| | Schema | Data |
|---|---|---|
| **What** | State definitions, labels (hi/en), colors, allowed actions, chip configs, wallet line item types | This CSP's current tasks, wallet balance, SLA values, queue order |
| **Change rate** | Monthly (OS amendments) | Every second (task state changes) |
| **Payload** | 50–100 KB, cached on device | 2–50 KB per sync |
| **Sync trigger** | Schema version bump (background) | Push + periodic pull + app open |

**Render equation (both reads are local SQLite — no network):**
```
schema[task_type][current_state] → label_hi, label_en, color, allowed_actions, timer_config
```

---

## Schema JSON Contract — REQUIRES BACKEND VALIDATION

> **STATUS: DRAFT — Marut/Devender must validate before this becomes the build reference.**
> This is the contract between backend and frontend. Backend returns these structures; the app caches and renders from them. Any field added, renamed, or removed here changes both sides.

### API: `GET /v1/schema` — Full schema payload (50–100 KB, fetched on version bump)

```json
{
  "schema_version": 14,
  "task_type_schemas": [
    {
      "task_type": "INSTALL",
      "states": [
        {
          "state_id": "OFFER_RECEIVED",
          "label_hi": "ऑफर मिला",
          "label_en": "Offer Received",
          "color_token": "warning",
          "display_priority": 1,
          "escalation_flags": [],
          "timer_config": {
            "show_timer": true,
            "sla_field": "sla_deadline",
            "urgency_threshold_minutes": 60
          },
          "allowed_actions": [
            {
              "action_id": "CLAIM",
              "label_hi": "स्वीकार करें",
              "label_en": "Accept",
              "action_type": "primary",
              "requires_confirmation": false,
              "confirmation_message_hi": null
            },
            {
              "action_id": "DECLINE",
              "label_hi": "अस्वीकार",
              "label_en": "Decline",
              "action_type": "destructive",
              "requires_confirmation": true,
              "confirmation_message_hi": "क्या आप इस ऑफर को अस्वीकार करना चाहते हैं?"
            }
          ]
        },
        {
          "state_id": "SCHEDULED",
          "label_hi": "शेड्यूल हुआ",
          "label_en": "Scheduled",
          "color_token": "neutral",
          "display_priority": 2,
          "escalation_flags": [],
          "timer_config": {
            "show_timer": true,
            "sla_field": "sla_deadline",
            "urgency_threshold_minutes": 120
          },
          "allowed_actions": [
            {
              "action_id": "START_WORK",
              "label_hi": "काम शुरू करें",
              "label_en": "Start Work",
              "action_type": "primary",
              "requires_confirmation": false,
              "confirmation_message_hi": null
            }
          ]
        }
      ]
    },
    {
      "task_type": "RESTORE",
      "states": [
        {
          "state_id": "RETURN_REQUESTED",
          "label_hi": "वापसी का अनुरोध",
          "label_en": "Return Requested",
          "color_token": "negative",
          "display_priority": 1,
          "escalation_flags": ["URGENT"],
          "timer_config": {
            "show_timer": true,
            "sla_field": "sla_deadline",
            "urgency_threshold_minutes": 30
          },
          "allowed_actions": [
            {
              "action_id": "ACCEPT_RETURN",
              "label_hi": "वापसी स्वीकार करें",
              "label_en": "Accept Return",
              "action_type": "primary",
              "requires_confirmation": true,
              "confirmation_message_hi": "क्या आप वापसी स्वीकार करते हैं?"
            }
          ]
        }
      ]
    }
  ],
  "assurance_chip_schemas": [
    {
      "chip_id": "quality_score",
      "label_hi": "क्वालिटी स्कोर",
      "label_en": "Quality Score",
      "drill_down_route": "quality_detail",
      "display_order": 1
    },
    {
      "chip_id": "sla_standing",
      "label_hi": "SLA स्थिति",
      "label_en": "SLA Standing",
      "drill_down_route": "sla_detail",
      "display_order": 2
    },
    {
      "chip_id": "active_connections",
      "label_hi": "एक्टिव कनेक्शन",
      "label_en": "Active Connections",
      "drill_down_route": null,
      "display_order": 3
    },
    {
      "chip_id": "earnings_mtd",
      "label_hi": "इस महीने की कमाई",
      "label_en": "Earnings MTD",
      "drill_down_route": "wallet",
      "display_order": 4
    }
  ],
  "wallet_line_item_schemas": [
    {
      "line_item_type": "install_commission",
      "label_hi": "इंस्टॉल कमीशन",
      "label_en": "Install Commission",
      "sign_behavior": "credit",
      "display_order": 1
    },
    {
      "line_item_type": "carry_fee",
      "label_hi": "कैरी फीस",
      "label_en": "Carry Fee",
      "sign_behavior": "debit",
      "display_order": 2
    },
    {
      "line_item_type": "quality_bonus",
      "label_hi": "क्वालिटी बोनस",
      "label_en": "Quality Bonus",
      "sign_behavior": "credit",
      "display_order": 3
    },
    {
      "line_item_type": "penalty",
      "label_hi": "पेनल्टी",
      "label_en": "Penalty",
      "sign_behavior": "debit",
      "display_order": 4
    }
  ]
}
```

### API: `GET /v1/sync/full` — Full data snapshot (20–50 KB, on app open)

```json
{
  "server_timestamp": 1711900800000,
  "tasks": [
    {
      "task_id": "t-abc-123",
      "task_type": "INSTALL",
      "current_state": "OFFER_RECEIVED",
      "queue_position": 1,
      "customer_name": "राजेश कुमार",
      "customer_address": "42, सेक्टर 15, गुरुग्राम",
      "sla_deadline": 1711904400000,
      "extra_data": {
        "plan_name": "Super Hit",
        "plan_amount": 690
      },
      "updated_at": 1711900500000
    },
    {
      "task_id": "t-def-456",
      "task_type": "RESTORE",
      "current_state": "RETURN_REQUESTED",
      "queue_position": 2,
      "customer_name": "सुनीता देवी",
      "customer_address": "12, न्यू कॉलोनी, फरीदाबाद",
      "sla_deadline": 1711902600000,
      "extra_data": {},
      "updated_at": 1711900200000
    }
  ],
  "assurance_chips": [
    { "chip_id": "quality_score", "value": "4.2", "state_color": "positive", "updated_at": 1711900000000 },
    { "chip_id": "sla_standing", "value": "98%", "state_color": "positive", "updated_at": 1711900000000 },
    { "chip_id": "active_connections", "value": "47", "state_color": "neutral", "updated_at": 1711900000000 },
    { "chip_id": "earnings_mtd", "value": "₹12,450", "state_color": "positive", "updated_at": 1711900000000 }
  ],
  "wallet": {
    "current_balance": 1245000,
    "next_settlement_date": 1712505600000,
    "line_items": [
      { "line_item_type": "install_commission", "amount": 250000, "label_hi": "इंस्टॉल कमीशन", "timestamp": 1711900000000 },
      { "line_item_type": "carry_fee", "amount": -5000, "label_hi": "कैरी फीस", "timestamp": 1711886400000 },
      { "line_item_type": "quality_bonus", "amount": 50000, "label_hi": "क्वालिटी बोनस", "timestamp": 1711800000000 }
    ]
  }
}
```

### API: `GET /v1/sync/delta?since={timestamp}` — Delta sync (2–5 KB, periodic + push-triggered)

```json
{
  "server_timestamp": 1711901100000,
  "tasks": [
    {
      "task_id": "t-abc-123",
      "task_type": "INSTALL",
      "current_state": "SCHEDULED",
      "queue_position": 1,
      "customer_name": "राजेश कुमार",
      "customer_address": "42, सेक्टर 15, गुरुग्राम",
      "sla_deadline": 1711918800000,
      "extra_data": {
        "plan_name": "Super Hit",
        "plan_amount": 690,
        "scheduled_date": "2026-04-02",
        "scheduled_slot": "10:00-12:00"
      },
      "updated_at": 1711901000000
    }
  ],
  "assurance_chips": [],
  "wallet": null
}
```

### API: `POST /v1/task/{task_id}/action` — Action execution

**Request:**
```json
{
  "action_id": "CLAIM",
  "csp_id": "csp-789"
}
```

**Response:**
```json
{
  "success": true,
  "task_id": "t-abc-123",
  "new_state": "CLAIMED",
  "server_timestamp": 1711901200000
}
```

### Validation questions for Marut/Devender

1. **Schema endpoint**: Single `GET /v1/schema` returning everything, or split into `/v1/schema/tasks`, `/v1/schema/chips`, `/v1/schema/wallet`? Single is simpler but means 50–100 KB even if only chip schema changed.
2. **Schema versioning**: Single `schema_version` for all schemas, or per-type versioning (`task_schema_version`, `chip_schema_version`)? Per-type allows granular cache invalidation.
3. **`extra_data` field**: Opaque JSON blob per task for type-specific fields (plan name, scheduled slot, etc). Is this the right approach, or should type-specific fields be explicitly defined per task type in schema?
4. **Delta sync shape**: Delta returns full task objects for changed tasks (replace strategy), or only changed fields (patch strategy)? Full-object replace is simpler for the client — recommended.
5. **Wallet `line_items`**: Paginated or full? If a CSP has 200+ line items over a month, returning all on every sync is wasteful. Suggest: last 20 in sync, paginated endpoint for full history.
6. **Action response**: Does the response return only `new_state`, or a full refreshed task object? Full object avoids a follow-up sync.
7. **Color tokens**: Fixed enum (`positive`, `negative`, `warning`, `neutral`, `brand`) or extensible? If extensible, app needs the `else` fallback pattern (already implemented in skill).
8. **`sla_field` in timer_config**: Points to a field name in the task object (`sla_deadline`). Is this indirection necessary, or will all timers always read from `sla_deadline`? If always the same field, simplify.

---

## Schema Entities

### TaskTypeSchema — one row per task type

```kotlin
@Entity(tableName = "task_type_schema")
data class TaskTypeSchemaEntity(
    @PrimaryKey val taskType: String,          // "INSTALL", "RESTORE", "NETBOX_SWAP", etc.
    val schemaVersion: Int,
    val statesJson: String,                     // JSON array of TaskStateDefinition
    val updatedAt: Long,
)
```

### TaskStateDefinition — deserialized from statesJson

```kotlin
@Serializable
data class TaskStateDefinition(
    @SerialName("state_id") val stateId: String,           // "OFFER_RECEIVED", "SCHEDULED", etc.
    @SerialName("label_hi") val labelHi: String,           // "ऑफर मिला"
    @SerialName("label_en") val labelEn: String,           // "Offer Received"
    @SerialName("color_token") val colorToken: String,     // "warning", "success", "neutral", "negative"
    @SerialName("allowed_actions") val allowedActions: List<ActionDefinition>,
    @SerialName("timer_config") val timerConfig: TimerConfig? = null,
    @SerialName("escalation_flags") val escalationFlags: List<String> = emptyList(),
    @SerialName("display_priority") val displayPriority: Int = 0,
)

@Serializable
data class ActionDefinition(
    @SerialName("action_id") val actionId: String,         // "CLAIM", "SCHEDULE", "COMPLETE"
    @SerialName("label_hi") val labelHi: String,           // "स्वीकार करें"
    @SerialName("label_en") val labelEn: String,           // "Accept"
    @SerialName("action_type") val actionType: String,     // "primary", "secondary", "destructive"
    @SerialName("requires_confirmation") val requiresConfirmation: Boolean = false,
    @SerialName("confirmation_message_hi") val confirmationMessageHi: String? = null,
)

@Serializable
data class TimerConfig(
    @SerialName("show_timer") val showTimer: Boolean,
    @SerialName("sla_field") val slaField: String? = null,  // field name in task data to read deadline from
    @SerialName("urgency_threshold_minutes") val urgencyThresholdMinutes: Int = 60,
)
```

### AssuranceChipSchema — one row per chip type

```kotlin
@Entity(tableName = "assurance_chip_schema")
data class AssuranceChipSchemaEntity(
    @PrimaryKey val chipId: String,             // "quality_score", "sla_standing", etc.
    val labelHi: String,
    val labelEn: String,
    val drillDownRoute: String? = null,         // deep link route for tap action
    val displayOrder: Int,
    val schemaVersion: Int,
)
```

### WalletLineItemSchema — one row per line item type

```kotlin
@Entity(tableName = "wallet_line_item_schema")
data class WalletLineItemSchemaEntity(
    @PrimaryKey val lineItemType: String,       // "install_commission", "carry_fee", "bonus"
    val labelHi: String,
    val labelEn: String,
    val signBehavior: String,                   // "credit", "debit"
    val displayOrder: Int,
    val schemaVersion: Int,
)
```

---

## Data Entities

### TaskEntity — one row per task assigned to this CSP

```kotlin
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val taskId: String,
    val taskType: String,                       // FK-like reference to TaskTypeSchema
    val currentState: String,                   // FK-like reference to stateId in schema
    val queuePosition: Int,                     // server-determined — NEVER sort locally
    val customerName: String? = null,
    val customerAddress: String? = null,
    val slaDeadline: Long? = null,              // epoch millis — timer reads this
    val extraDataJson: String? = null,          // task-type-specific fields, opaque to renderer
    val updatedAt: Long,
)
```

### AssuranceChipData — one row per chip for this CSP

```kotlin
@Entity(tableName = "assurance_chips")
data class AssuranceChipDataEntity(
    @PrimaryKey val chipId: String,             // matches AssuranceChipSchemaEntity.chipId
    val value: String,                          // "4.2", "98%", "3/5"
    val stateColor: String,                     // "positive", "warning", "negative"
    val updatedAt: Long,
)
```

### WalletData

```kotlin
@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = 1,                // singleton row
    val currentBalance: Long,                   // in paise
    val nextSettlementDate: Long,               // epoch millis
    val lineItemsJson: String,                  // JSON array of WalletLineItem
    val updatedAt: Long,
)

@Serializable
data class WalletLineItem(
    @SerialName("line_item_type") val lineItemType: String,   // matches WalletLineItemSchemaEntity
    @SerialName("amount") val amount: Long,                    // in paise
    @SerialName("label_hi") val labelHi: String,               // display-ready from API
    @SerialName("timestamp") val timestamp: Long,
)
```

---

## Schema DAO

```kotlin
@Dao
interface SchemaDao {

    // --- Task type schema ---
    @Query("SELECT * FROM task_type_schema WHERE taskType = :taskType")
    suspend fun getSchemaForTaskType(taskType: String): TaskTypeSchemaEntity?

    @Query("SELECT * FROM task_type_schema")
    fun observeAllTaskSchemas(): Flow<List<TaskTypeSchemaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTaskSchemas(schemas: List<TaskTypeSchemaEntity>)

    // --- Assurance chip schema ---
    @Query("SELECT * FROM assurance_chip_schema ORDER BY displayOrder ASC")
    fun observeChipSchemas(): Flow<List<AssuranceChipSchemaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChipSchemas(schemas: List<AssuranceChipSchemaEntity>)

    // --- Wallet line item schema ---
    @Query("SELECT * FROM wallet_line_item_schema ORDER BY displayOrder ASC")
    fun observeWalletSchemas(): Flow<List<WalletLineItemSchemaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWalletSchemas(schemas: List<WalletLineItemSchemaEntity>)

    // --- Schema versioning ---
    @Query("SELECT MAX(schemaVersion) FROM task_type_schema")
    suspend fun getCurrentSchemaVersion(): Int?
}
```

---

## Generic Task Renderer

**This is the core composable. It replaces ALL per-type task screens.**

The renderer takes a resolved `TaskUiModel` (task data + its schema-defined state) and renders it. It never knows or cares what task type it is.

### Domain Model (resolved at repository boundary)

```kotlin
data class TaskUiModel(
    val taskId: String,
    val taskType: String,
    val labelHi: String,                        // from schema[task_type][current_state].label_hi
    val labelEn: String,
    val colorToken: String,                     // "warning", "success", "neutral", "negative"
    val actions: List<ActionUiModel>,           // from schema[task_type][current_state].allowed_actions
    val timerConfig: TimerConfig?,
    val slaDeadline: Long?,                     // from task data — timer reads this
    val escalationFlags: List<String>,
    val customerName: String?,
    val customerAddress: String?,
    val queuePosition: Int,                     // for display only — list order comes from query
)

data class ActionUiModel(
    val actionId: String,
    val labelHi: String,
    val labelEn: String,
    val actionType: String,                     // "primary", "secondary", "destructive"
    val requiresConfirmation: Boolean,
    val confirmationMessageHi: String?,
)
```

### Resolution — Repository maps schema + data → TaskUiModel

```kotlin
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val schemaDao: SchemaDao,
    private val jsonParser: Json,
) {
    fun observeResolvedTasks(): Flow<List<TaskUiModel>> =
        combine(
            taskDao.observeTasksInQueueOrder(),     // ORDER BY queue_position ASC — NEVER re-sort
            schemaDao.observeAllTaskSchemas(),
        ) { tasks, schemas ->
            val schemaMap = schemas.associateBy { it.taskType }
            tasks.mapNotNull { task -> resolveTask(task, schemaMap) }
        }

    private fun resolveTask(
        task: TaskEntity,
        schemaMap: Map<String, TaskTypeSchemaEntity>,
    ): TaskUiModel? {
        val schema = schemaMap[task.taskType] ?: run {
            Timber.w("No schema for taskType=${task.taskType}, skipping render")
            return null
        }
        val states: List<TaskStateDefinition> = jsonParser.decodeFromString(schema.statesJson)
        val stateDef = states.firstOrNull { it.stateId == task.currentState } ?: run {
            Timber.w("No state definition for ${task.taskType}/${task.currentState}, skipping")
            return null
        }
        return TaskUiModel(
            taskId = task.taskId,
            taskType = task.taskType,
            labelHi = stateDef.labelHi,
            labelEn = stateDef.labelEn,
            colorToken = stateDef.colorToken,
            actions = stateDef.allowedActions.map { it.toUiModel() },
            timerConfig = stateDef.timerConfig,
            slaDeadline = task.slaDeadline,
            escalationFlags = stateDef.escalationFlags,
            customerName = task.customerName,
            customerAddress = task.customerAddress,
            queuePosition = task.queuePosition,
        )
    }
}

private fun ActionDefinition.toUiModel() = ActionUiModel(
    actionId = actionId,
    labelHi = labelHi,
    labelEn = labelEn,
    actionType = actionType,
    requiresConfirmation = requiresConfirmation,
    confirmationMessageHi = confirmationMessageHi,
)
```

### TaskCard composable — renders ANY task type

```kotlin
@Composable
fun TaskCard(
    task: TaskUiModel,
    onActionClick: (TaskUiModel, ActionUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BgNeutralPri),
        border = BorderStroke(1.dp, StrokeNeutralPri),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.spacing16)) {

            // State label — color resolved from token, NEVER hardcoded
            Row(verticalAlignment = Alignment.CenterVertically) {
                StateChip(labelHi = task.labelHi, colorToken = task.colorToken)
                if (task.escalationFlags.isNotEmpty()) {
                    Spacer(Modifier.width(WiomSpacing.spacing8))
                    EscalationIndicator(flags = task.escalationFlags)
                }
            }

            Spacer(Modifier.height(WiomSpacing.spacing8))

            // Customer info — nullable, renders only if present
            task.customerName?.let {
                Text(text = it, style = WiomTextStyle.L1_16_Bold, color = PriText)
            }
            task.customerAddress?.let {
                Text(text = it, style = WiomTextStyle.B2_14_Regular, color = SecText)
            }

            // Timer — only if schema says show_timer = true AND task has sla_deadline
            if (task.timerConfig?.showTimer == true && task.slaDeadline != null) {
                Spacer(Modifier.height(WiomSpacing.spacing8))
                SlaTimer(
                    deadline = task.slaDeadline,
                    urgencyThresholdMinutes = task.timerConfig.urgencyThresholdMinutes,
                )
            }

            // Actions — rendered from schema, not hardcoded
            if (task.actions.isNotEmpty()) {
                Spacer(Modifier.height(WiomSpacing.spacing12))
                TaskActionRow(
                    actions = task.actions,
                    onActionClick = { action -> onActionClick(task, action) },
                )
            }
        }
    }
}
```

### StateChip — resolves color token to design system color

```kotlin
@Composable
fun StateChip(labelHi: String, colorToken: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = resolveColorToken(colorToken)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
    ) {
        Text(
            text = labelHi,
            style = WiomTextStyle.L3_12_SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = WiomSpacing.spacing8, vertical = WiomSpacing.spacing4),
        )
    }
}

// Maps schema color tokens → design system colors. Extend here, NOT in screen files.
@Composable
fun resolveColorToken(token: String): Pair<Color, Color> = when (token) {
    "positive" -> BgPositivePri to PositiveText
    "negative" -> BgNegativePri to NegativeText
    "warning"  -> BgWarningPri to WarningText
    "neutral"  -> BgNeutralSec to SecText
    "brand"    -> BgBrandFocus to OnDarkText
    else       -> BgNeutralSec to SecText   // safe fallback — NEVER crash on unknown token
}
```

### TaskActionRow — renders 1-N actions from schema

```kotlin
@Composable
fun TaskActionRow(
    actions: List<ActionUiModel>,
    onActionClick: (ActionUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.spacing8),
    ) {
        actions.forEach { action ->
            when (action.actionType) {
                "primary" -> WiomButton(
                    text = action.labelHi,
                    onClick = { onActionClick(action) },
                    modifier = Modifier.weight(1f),
                )
                "secondary" -> WiomOutlinedButton(
                    text = action.labelHi,
                    onClick = { onActionClick(action) },
                    modifier = Modifier.weight(1f),
                )
                "destructive" -> WiomDestructiveButton(
                    text = action.labelHi,
                    onClick = { onActionClick(action) },
                    modifier = Modifier.weight(1f),
                )
                else -> WiomOutlinedButton(
                    text = action.labelHi,
                    onClick = { onActionClick(action) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
```

### SlaTimer — reads deadline from task data, urgency threshold from schema

```kotlin
@Composable
fun SlaTimer(
    deadline: Long,
    urgencyThresholdMinutes: Int,
    modifier: Modifier = Modifier,
) {
    val remainingMillis by produceState(initialValue = deadline - System.currentTimeMillis()) {
        while (true) {
            value = deadline - System.currentTimeMillis()
            delay(1_000)    // tick every second — no heavier computation
        }
    }

    val isUrgent = remainingMillis in 1..(urgencyThresholdMinutes * 60_000L)
    val isExpired = remainingMillis <= 0

    val displayText = when {
        isExpired -> "समय समाप्त"        // from a string resource in production
        else -> formatDuration(remainingMillis)
    }

    val textColor = when {
        isExpired -> NegativeText
        isUrgent  -> WarningText
        else      -> SecText
    }

    Text(text = displayText, style = WiomTextStyle.L2_14_SemiBold, color = textColor, modifier = modifier)
}
```

---

## Queue Screen — Generic, Order-Preserving

```kotlin
@HiltViewModel
class QueueViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val syncOrchestrator: SyncOrchestrator,
    val analytics: AnalyticsTracker,
    val screenContext: ScreenContextHolder,
) : ViewModel() {

    val uiState: StateFlow<QueueUiState> = combine(
        taskRepository.observeResolvedTasks(),      // already in queue_position order
        connectivityMonitor.observeConnectivity(),
    ) { tasks, isOnline ->
        if (isOnline) QueueUiState.Success(tasks)
        else QueueUiState.Offline(tasks)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QueueUiState.Loading)

    val isRefreshing = MutableStateFlow(false)

    init { refreshOnOpen() }

    private fun refreshOnOpen() {
        viewModelScope.launch {
            isRefreshing.value = true
            try { syncOrchestrator.onAppOpen() }
            catch (e: Exception) {
                if (e is CancellationException) throw e
                Timber.e(e, "Background refresh failed — showing cached data")
            } finally { isRefreshing.value = false }
        }
    }

    fun onTaskAction(task: TaskUiModel, action: ActionUiModel) {
        viewModelScope.launch {
            if (action.requiresConfirmation) {
                _effect.send(QueueEffect.ShowConfirmation(task, action))
            } else {
                executeAction(task, action)
            }
        }
    }

    fun executeAction(task: TaskUiModel, action: ActionUiModel) {
        viewModelScope.launch {
            analytics.track(
                Events.TASK_ACTION_TAPPED,
                properties = mapOf("task_type" to task.taskType, "action_id" to action.actionId),
            )
            // Delegates to TaskActionUseCase — optimistic UI + offline queue
            // See android-offline-sync skill for full pattern
        }
    }

    private val _effect = Channel<QueueEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()
}

sealed interface QueueUiState {
    data object Loading : QueueUiState
    data class Success(val tasks: List<TaskUiModel>) : QueueUiState
    data class Offline(val tasks: List<TaskUiModel>) : QueueUiState
    data class Error(val message: String) : QueueUiState
}

sealed interface QueueEffect {
    data class ShowConfirmation(val task: TaskUiModel, val action: ActionUiModel) : QueueEffect
}
```

### QueueContent — renders the list, NEVER sorts

```kotlin
@Composable
fun QueueContent(
    uiState: QueueUiState,
    isRefreshing: Boolean,
    onTaskAction: (TaskUiModel, ActionUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            QueueUiState.Loading -> {
                CircularProgressIndicator(
                    color = PriCtaBg,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            is QueueUiState.Error -> {
                Text(uiState.message, style = WiomTextStyle.B1_16_Regular, color = NegativeText,
                    modifier = Modifier.align(Alignment.Center))
            }
            is QueueUiState.Success, is QueueUiState.Offline -> {
                val tasks = when (uiState) {
                    is QueueUiState.Success -> uiState.tasks
                    is QueueUiState.Offline -> uiState.tasks
                    else -> emptyList()
                }

                LazyColumn(
                    contentPadding = PaddingValues(WiomSpacing.spacing16),
                    verticalArrangement = Arrangement.spacedBy(WiomSpacing.spacing12),
                ) {
                    items(
                        items = tasks,
                        key = { it.taskId },    // stable key for animations
                    ) { task ->
                        TaskCard(
                            task = task,
                            onActionClick = onTaskAction,
                        )
                    }
                }
            }
        }

        // SWR refresh indicator — non-blocking, does NOT hide cached content
        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                color = PriCtaBg,
            )
        }
    }
}
```

**CRITICAL:** The `LazyColumn` renders `tasks` in the order received from `observeResolvedTasks()` which preserves `ORDER BY queue_position ASC` from the DAO. There is no `.sortedBy`, no `Comparator`, no reordering of any kind.

---

## Assurance Strip — Data-Driven Chip Array

Renders whatever chips the API returns. Currently 4. If API returns 5, renders 5. If API returns 3, renders 3.

### Resolved model

```kotlin
data class AssuranceChipUiModel(
    val chipId: String,
    val labelHi: String,
    val value: String,                          // "4.2", "98%", "3/5"
    val colorToken: String,                     // "positive", "warning", "negative"
    val drillDownRoute: String?,
)
```

### Resolution

```kotlin
fun resolveChips(
    schemas: List<AssuranceChipSchemaEntity>,
    data: List<AssuranceChipDataEntity>,
): List<AssuranceChipUiModel> {
    val dataMap = data.associateBy { it.chipId }
    return schemas
        .sortedBy { it.displayOrder }           // schema controls order, not client
        .mapNotNull { schema ->
            val chipData = dataMap[schema.chipId] ?: return@mapNotNull null
            AssuranceChipUiModel(
                chipId = schema.chipId,
                labelHi = schema.labelHi,
                value = chipData.value,
                colorToken = chipData.stateColor,
                drillDownRoute = schema.drillDownRoute,
            )
        }
}
```

### AssuranceStrip composable

```kotlin
@Composable
fun AssuranceStrip(
    chips: List<AssuranceChipUiModel>,
    onChipClick: (AssuranceChipUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Scrollable row — handles any number of chips without layout assumptions
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.spacing8),
        contentPadding = PaddingValues(horizontal = WiomSpacing.spacing16),
    ) {
        items(items = chips, key = { it.chipId }) { chip ->
            AssuranceChipCard(chip = chip, onClick = { onChipClick(chip) })
        }
    }
}

@Composable
fun AssuranceChipCard(
    chip: AssuranceChipUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bgColor, textColor) = resolveColorToken(chip.colorToken)
    Card(
        onClick = onClick,
        modifier = modifier.width(140.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgNeutralPri),
        border = BorderStroke(1.dp, StrokeNeutralPri),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.spacing12)) {
            Text(text = chip.labelHi, style = WiomTextStyle.B3_12_Regular, color = SecText)
            Spacer(Modifier.height(WiomSpacing.spacing4))
            Text(text = chip.value, style = WiomTextStyle.T3_20_Bold, color = textColor)
        }
    }
}
```

---

## Wallet Surface — Schema-Driven Line Items

```kotlin
@Composable
fun WalletContent(
    balance: String,                                // formatted from paise → "₹1,234"
    nextSettlement: String,                         // formatted date
    lineItems: List<WalletLineItemUiModel>,         // resolved from schema + data
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(WiomSpacing.spacing16)) {
        // Balance header
        Text(text = "वॉलेट बैलेंस", style = WiomTextStyle.B2_14_Regular, color = SecText)
        Text(text = balance, style = WiomTextStyle.T2_24_Bold, color = PriText)
        Text(text = "अगला सेटलमेंट: $nextSettlement", style = WiomTextStyle.B3_12_Regular, color = HintText)

        Spacer(Modifier.height(WiomSpacing.spacing24))

        // Line items — rendered from API, never hardcoded
        lineItems.forEach { item ->
            WalletLineItemRow(item = item)
            HorizontalDivider(color = StrokeNeutralSec)
        }
    }
}

data class WalletLineItemUiModel(
    val labelHi: String,                            // from schema
    val amount: String,                             // formatted: "+₹250" or "-₹50"
    val isCredit: Boolean,
    val timestamp: String,                          // formatted date
)

@Composable
fun WalletLineItemRow(item: WalletLineItemUiModel, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = WiomSpacing.spacing12),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(text = item.labelHi, style = WiomTextStyle.B1_16_Regular, color = PriText)
            Text(text = item.timestamp, style = WiomTextStyle.B3_12_Regular, color = HintText)
        }
        Text(
            text = item.amount,
            style = WiomTextStyle.L1_16_Bold,
            color = if (item.isCredit) PositiveText else NegativeText,
        )
    }
}
```

---

## Handling Unknown Schema Values

The app MUST NOT crash when the API returns a value the app doesn't recognize. Every `when` branch that maps schema tokens → UI must have a safe `else` fallback.

```kotlin
// CORRECT — safe fallback
fun resolveColorToken(token: String): Pair<Color, Color> = when (token) {
    "positive" -> BgPositivePri to PositiveText
    "negative" -> BgNegativePri to NegativeText
    "warning"  -> BgWarningPri to WarningText
    "neutral"  -> BgNeutralSec to SecText
    "brand"    -> BgBrandFocus to OnDarkText
    else -> {
        Timber.w("Unknown color token: $token — using neutral fallback")
        BgNeutralSec to SecText
    }
}

// CORRECT — skip unknown task type, don't crash
val stateDef = states.firstOrNull { it.stateId == task.currentState }
    ?: run { Timber.w("Unknown state, skipping"); return null }

// WRONG — crashes on unknown value
fun resolveColorToken(token: String): Pair<Color, Color> = when (token) {
    "positive" -> ...
    "negative" -> ...
    else -> throw IllegalArgumentException("Unknown token: $token")  // NEVER
}
```

---

## Tier Classification — When Is a New Screen Acceptable?

Not every screen is a renderer. Some surfaces genuinely need a dedicated screen (Tier 3). The rule is: **if the surface can be described as schema[type][state] → render, it's a renderer, not a screen.**

| Surface | Approach | Why |
|---------|----------|-----|
| Task queue | Generic `TaskCard` renderer | Tasks differ by schema, not by screen |
| Task detail | Generic `TaskDetail` renderer | Same — actions, labels, timer from schema |
| Assurance strip | Generic `AssuranceStrip` | Chip count and content from API |
| Wallet | Generic `WalletContent` | Line items from schema |
| Capability Intervention recovery | **Dedicated screen (Tier 3)** | Genuinely new interaction pattern — guided multi-step flow |
| Onboarding / Auth | **Dedicated screen (Tier 3)** | One-time flows, not schema-driven |
| Settings | **Dedicated screen (Tier 3)** | Static UI, not data-driven |

**Rule:** When building a Tier 3 screen, build it as a generic renderer where possible so future amendments to that surface are Tier 2.

---

## Testing Schema-Driven Renderers

### ViewModel / Repository tests

```kotlin
@Test
fun `should resolve task from schema and data`() = runTest {
    val schema = TaskTypeSchemaEntity(
        taskType = "INSTALL",
        schemaVersion = 1,
        statesJson = Json.encodeToString(listOf(
            TaskStateDefinition(stateId = "OFFER_RECEIVED", labelHi = "ऑफर मिला", labelEn = "Offer Received",
                colorToken = "warning", allowedActions = listOf(
                    ActionDefinition(actionId = "CLAIM", labelHi = "स्वीकार करें", labelEn = "Accept", actionType = "primary")
                ))
        )),
        updatedAt = 0L,
    )
    val task = TaskEntity(taskId = "t1", taskType = "INSTALL", currentState = "OFFER_RECEIVED",
        queuePosition = 1, updatedAt = 0L)

    schemaDao.upsertTaskSchemas(listOf(schema))
    taskDao.insertAll(listOf(task))

    val resolved = taskRepository.observeResolvedTasks().first()

    assertEquals(1, resolved.size)
    assertEquals("ऑफर मिला", resolved[0].labelHi)
    assertEquals("warning", resolved[0].colorToken)
    assertEquals(1, resolved[0].actions.size)
    assertEquals("CLAIM", resolved[0].actions[0].actionId)
}

@Test
fun `should skip task when schema is missing for task type`() = runTest {
    // No schema inserted for "NEW_TASK_TYPE"
    val task = TaskEntity(taskId = "t1", taskType = "NEW_TASK_TYPE", currentState = "OPEN",
        queuePosition = 1, updatedAt = 0L)
    taskDao.insertAll(listOf(task))

    val resolved = taskRepository.observeResolvedTasks().first()

    assertEquals(0, resolved.size)  // gracefully skipped, not crashed
}

@Test
fun `should preserve queue order from DAO — no local sorting`() = runTest {
    val tasks = listOf(
        TaskEntity(taskId = "t3", taskType = "INSTALL", currentState = "OFFER_RECEIVED", queuePosition = 1, updatedAt = 0L),
        TaskEntity(taskId = "t1", taskType = "INSTALL", currentState = "OFFER_RECEIVED", queuePosition = 2, updatedAt = 0L),
        TaskEntity(taskId = "t2", taskType = "INSTALL", currentState = "OFFER_RECEIVED", queuePosition = 3, updatedAt = 0L),
    )
    taskDao.insertAll(tasks)

    val resolved = taskRepository.observeResolvedTasks().first()

    // Order matches queue_position, NOT taskId alphabetical
    assertEquals(listOf("t3", "t1", "t2"), resolved.map { it.taskId })
}

@Test
fun `should render assurance strip with variable chip count`() = runTest {
    // 5 chips instead of 4 — app must handle gracefully
    val schemas = (1..5).map {
        AssuranceChipSchemaEntity(chipId = "chip_$it", labelHi = "चिप $it", labelEn = "Chip $it",
            displayOrder = it, schemaVersion = 1)
    }
    val data = (1..5).map {
        AssuranceChipDataEntity(chipId = "chip_$it", value = "$it", stateColor = "positive", updatedAt = 0L)
    }

    val resolved = resolveChips(schemas, data)

    assertEquals(5, resolved.size)  // renders all 5, not capped at 4
}
```

### Build rule verification tests

```kotlin
@Test
fun `no screen files named after specific task types`() {
    val forbiddenPatterns = listOf("InstallScreen", "RestoreScreen", "NetboxScreen", "ReturnScreen",
        "ShiftScreen", "SwapScreen")
    val screenFiles = File("feature/").walkTopDown()
        .filter { it.extension == "kt" && it.name.contains("Screen") }
        .map { it.name }
        .toList()

    forbiddenPatterns.forEach { pattern ->
        assertFalse(
            screenFiles.any { it.contains(pattern) },
            "RULE 3 VIOLATION: Found per-type screen file matching '$pattern'"
        )
    }
}

@Test
fun `no local sort calls on task or queue collections`() {
    val sourceFiles = File("feature/").walkTopDown()
        .filter { it.extension == "kt" }
        .toList()

    val violations = sourceFiles.flatMap { file ->
        file.readLines().mapIndexedNotNull { lineNum, line ->
            if (line.contains(Regex("\\.(sortBy|sortedBy|sortWith|sortedWith)")) &&
                line.contains(Regex("task|queue", RegexOption.IGNORE_CASE))) {
                "${file.name}:${lineNum + 1}: $line"
            } else null
        }
    }

    assertTrue(violations.isEmpty(), "RULE 5 VIOLATION: Local sort on task/queue found:\n${violations.joinToString("\n")}")
}
```

---

## Performance Rules (Main Thread & Compose Layout)

**Why these exist:** Wallet screen shipped with a white screen / blank page on budget devices. Root cause: repository flows ran API mapping on `Dispatchers.Main`, and `Column + verticalScroll` composed all cards in a single frame. Build succeeded, but the UI was unusable. These rules prevent that class of bug.

### Rule 12: Repository flows MUST use `flowOn(Dispatchers.IO)`

Every `Flow`-returning function in a repository that does network I/O or non-trivial mapping **must** end with `.flowOn(Dispatchers.IO)`. ViewModels collect flows via `viewModelScope.launch` which defaults to `Dispatchers.Main`. Without `flowOn`, the entire API call + JSON deserialization + DTO→model mapping runs on the main thread, blocking rendering.

```kotlin
// ✅ CORRECT
override fun getWalletHome(): Flow<Result<WalletHomeResponse>> = flow {
    val apiResponse = api.getWalletHome()
    emit(Result.success(apiResponse.toModel()))
}.flowOn(Dispatchers.IO)

// ❌ WRONG — runs on Main, causes white screen on slow devices
override fun getWalletHome(): Flow<Result<WalletHomeResponse>> = flow {
    val apiResponse = api.getWalletHome()
    emit(Result.success(apiResponse.toModel()))
}
```

### Rule 13: Suspend repository functions MUST use `withContext(Dispatchers.IO)`

Every `suspend fun` in a repository that performs network I/O must wrap its body in `withContext(Dispatchers.IO)`.

```kotlin
// ✅ CORRECT
override suspend fun withdraw(amountPaise: Long): Result<WithdrawResponse> = withContext(Dispatchers.IO) {
    val response = api.withdraw(request)
    Result.success(response.toModel())
}

// ❌ WRONG — caller's dispatcher (Main) handles network call
override suspend fun withdraw(amountPaise: Long): Result<WithdrawResponse> {
    val response = api.withdraw(request)
    return Result.success(response.toModel())
}
```

### Rule 14: Scrollable screens with multiple cards MUST use `LazyColumn`

Any screen that renders 3+ cards/sections in a scrollable container **must** use `LazyColumn`, not `Column(modifier = Modifier.verticalScroll(...))`. `Column + verticalScroll` composes ALL children in a single frame — on budget Android devices this blocks the main thread for 1–2 seconds, causing a white screen.

```kotlin
// ✅ CORRECT — items composed incrementally across frames
LazyColumn {
    item(key = "wallet_card") { WalletCardSection(...) }
    item(key = "deposit_card") { DepositCardSection(...) }
    item(key = "recent_activity") { RecentActivitySection(...) }
}

// ❌ WRONG — all children composed in one frame, blocks main thread
Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
    WalletCardSection(...)
    DepositCardSection(...)
    RecentActivitySection(...)
}
```

### Rule 15: No `animateContentSize()` on list items or repeated rows

`animateContentSize()` forces extra measure passes on every frame for the item it's attached to. On list items (transaction rows, ledger entries, task cards) this causes layout thrashing. Use explicit `AnimatedVisibility` for expand/collapse if needed.

```kotlin
// ❌ WRONG — extra measure pass on every frame per row
Row(modifier = Modifier.animateContentSize()) { ... }

// ✅ OK — no animation overhead per row
Row(modifier = Modifier.fillMaxWidth()) { ... }
```

### Performance check (run before every build):
```bash
# Rule 12: Repository flows must have flowOn(Dispatchers.IO)
for f in $(grep -rl '\.flowOn\|fun.*Flow<' core/data/ --include="*.kt" | sort -u); do
    grep -q 'fun.*Flow<' "$f" && ! grep -q 'flowOn' "$f" && echo "BLOCKED — $f has Flow functions without flowOn(Dispatchers.IO)"
done
echo "Performance check: flowOn — done"

# Rule 14: No Column + verticalScroll in screens with multiple sections
grep -rl 'verticalScroll' feature/ --include="*Screen.kt" --include="*Content.kt" && echo "BLOCKED — verticalScroll in screen file. Use LazyColumn." || echo "Performance check: LazyColumn — OK"

# Rule 15: No animateContentSize on row/list items
grep -rn 'animateContentSize' feature/ --include="*.kt" | grep -i 'row\|item\|entry\|card' && echo "BLOCKED — animateContentSize on list item" || echo "Performance check: animateContentSize — OK"
```

---

## Anti-patterns — Reject on Sight

| Wrong | Right | Rule violated |
|-------|-------|---------------|
| `InstallScreen.kt` | `TaskCard` renders all types | Rule 3 |
| `if (task.type == "INSTALL")` in UI | Schema resolution in repository | Rule 1 |
| `Text("इंस्टॉल बाकी")` in composable | `Text(task.labelHi)` from schema | Rule 2 |
| `Color(0xFFE53935)` in screen file | `resolveColorToken(task.colorToken)` | Rule 2 |
| `tasks.sortedBy { it.priority }` | Render in DAO query order | Rule 5 |
| `if (chips.size == 4)` | `LazyRow` renders any count | Rule 4 |
| `when (task.state) { "SCHEDULED" -> ... }` | `resolveTask()` in repository | Rule 1 |
| Throwing on unknown schema token | `else` fallback + `Timber.w` | Crash prevention |
| `flow { api.call() }` without `flowOn` | `.flowOn(Dispatchers.IO)` on every repo flow | Rule 12 |
| `Column + verticalScroll` in screen with 3+ cards | `LazyColumn` with keyed `item()` blocks | Rule 14 |
| `animateContentSize()` on list rows | Remove or use `AnimatedVisibility` for expand | Rule 15 |

---

## Checklist — Before Any PR

- [ ] No per-type screen files (`<TaskType>Screen.kt`)
- [ ] No hardcoded state strings in UI or ViewModel layers
- [ ] No Hindi string literals in composables — all labels from `TaskUiModel`
- [ ] No raw hex colors in screen/renderer files — all via `resolveColorToken()`
- [ ] No `.sortBy` / `.sortedBy` on task or queue lists
- [ ] No hardcoded chip count assumptions in assurance strip
- [ ] No hardcoded wallet line item types
- [ ] Every `when` on schema tokens has an `else` fallback
- [ ] Unknown task types / states are gracefully skipped, never crashed
- [ ] Queue renders in DAO query order (`ORDER BY queue_position ASC`)
- [ ] Timer reads deadline from task data, threshold from schema
- [ ] Schema sync is version-bumped, not every-sync
- [ ] Automated build-rule check script passes
- [ ] Repository flows use `flowOn(Dispatchers.IO)` — no main-thread I/O
- [ ] Scrollable screens with 3+ cards use `LazyColumn`, not `Column + verticalScroll`
- [ ] No `animateContentSize()` on repeated list items
