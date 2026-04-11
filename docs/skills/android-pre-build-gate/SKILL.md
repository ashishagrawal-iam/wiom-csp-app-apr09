---
name: android-pre-build-gate
description: Mandatory pre-build verification gate. Agent MUST run this before every ./gradlew assembleDebug. No exceptions. Catches skill violations before they reach the user's phone.
---

# Pre-Build Gate

**This is not optional. Run before EVERY build. No exceptions.**

The agent writes code, then builds. Between those two steps, this gate runs. If any check fails, fix before building. The user should NEVER see a skill violation on their phone.

---

## Why This Exists

Skills exist but the agent violates them because:
1. Skills are read at task start, then forgotten during implementation
2. No verification step between code writing and APK building
3. Violations are only caught when the user reports broken UI

This gate closes that gap. It's the agent's responsibility to run it, not the user's to catch bugs.

---

## The Gate (run ALL checks before building)

### Check 1: Label keys exist in JSON (Rule 10)

```bash
python3 -c "
import json, re, glob
labels = {}
for f in glob.glob('app/src/main/assets/*_labels_*.json') + glob.glob('app/src/main/assets/*_hi_en.json'):
    labels.update(json.load(open(f)))
violations = []
for f in sorted(glob.glob('feature/*/src/main/java/**/*.kt', recursive=True)):
    content = open(f).read()
    for m in re.finditer(r'WiomLabels\.(?:get|format)\(\"([^\"]+)\"', content):
        key = m.group(1)
        if key not in labels:
            line = content[:m.start()].count('\n') + 1
            violations.append(f'{f.split(\"/\")[-1]}:{line} — \"{key}\" not in JSON')
if violations:
    print(f'BLOCKED — {len(violations)} missing keys:')
    for v in violations: print(f'  {v}')
else:
    print('CHECK 1 PASSED: All label keys exist in JSON')
"
```

### Check 2: Parameterized labels use format() not get() (Rule 7)

```bash
python3 -c "
import json, re, glob
labels = {}
for f in glob.glob('app/src/main/assets/*_labels_*.json') + glob.glob('app/src/main/assets/*_hi_en.json'):
    labels.update(json.load(open(f)))
param_keys = {k for k, v in labels.items() if '{' in v.get('hi', '') or '{' in v.get('en', '')}
violations = []
for f in sorted(glob.glob('feature/*/src/main/java/**/*.kt', recursive=True)):
    content = open(f).read()
    for m in re.finditer(r'WiomLabels\.get\(\"([^\"]+)\"\)', content):
        key = m.group(1)
        if key in param_keys:
            line = content[:m.start()].count('\n') + 1
            violations.append(f'{f.split(\"/\")[-1]}:{line} — get(\"{key}\") but label has placeholders')
if violations:
    print(f'BLOCKED — {len(violations)} Rule 7 violations:')
    for v in violations: print(f'  {v}')
else:
    print('CHECK 2 PASSED: No get() on parameterized labels')
"
```

### Check 3: No raw hex colors in screen files (Rule 2)

```bash
grep -rn 'Color(0x' feature/ --include="*Screen.kt" --include="*Content.kt" --include="*Sheet.kt" && echo "BLOCKED — raw hex colors found" || echo "CHECK 3 PASSED: No raw hex colors"
```

### Check 4: Text input screens have imePadding (System UI skill)

```bash
for f in $(grep -rl 'TextField\|TextInput\|KeyboardOptions' feature/ --include="*.kt"); do
    grep -q 'imePadding' "$f" || echo "BLOCKED — $f has text input but no imePadding()"
done
echo "CHECK 4 DONE"
```

### Check 5: No per-type task screens (Rule 3)

```bash
find feature/ -name "*InstallScreen*" -o -name "*RestoreScreen*" -o -name "*NetboxScreen*" | grep . && echo "BLOCKED — per-type screens found" || echo "CHECK 5 PASSED"
```

### Check 6: Mock mode covers all operations (Mock Data Skill Rule 1)

```bash
# Every repository call in ViewModel should have a useMockData guard
for f in $(grep -rl 'repository\.' feature/ --include="*ViewModel.kt"); do
    unguarded=$(grep -n 'repository\.' "$f" | grep -v 'useMockData' | grep -v '//' | head -5)
    if [ -n "$unguarded" ]; then
        echo "WARNING — $f has repository calls without mock guard:"
        echo "$unguarded"
    fi
done
echo "CHECK 6 DONE"
```

### Check 7: Repository flows have flowOn(Dispatchers.IO) (Rule 12)

```bash
# Every Flow-returning function in a repository must have flowOn
violations=0
for f in $(grep -rl 'fun.*Flow<' core/data/ --include="*.kt" 2>/dev/null); do
    missing=$(grep -n 'fun.*Flow<' "$f" | while read line; do
        linenum=$(echo "$line" | cut -d: -f1)
        # Check if flowOn appears anywhere in the function body (next 20 lines)
        tail -n +"$linenum" "$f" | head -20 | grep -q 'flowOn' || echo "$f:$linenum"
    done)
    if [ -n "$missing" ]; then
        echo "BLOCKED — Flow without flowOn: $missing"
        violations=1
    fi
done
[ "$violations" -eq 0 ] && echo "CHECK 7 PASSED: All repository flows have flowOn(Dispatchers.IO)"
```

### Check 8: No Column + verticalScroll in screen files (Rule 14)

```bash
grep -rl 'verticalScroll' feature/ --include="*Screen.kt" --include="*Content.kt" 2>/dev/null && echo "BLOCKED — verticalScroll found in screen file. Use LazyColumn for screens with multiple cards." || echo "CHECK 8 PASSED: No verticalScroll in screen files"
```

### Check 9: No animateContentSize on list items (Rule 15)

```bash
grep -rn 'animateContentSize' feature/ --include="*.kt" | grep -i 'Row\|Item\|Entry\|Card' && echo "BLOCKED — animateContentSize on list/row item causes layout thrashing" || echo "CHECK 9 PASSED: No animateContentSize on list items"
```

---

## Agent Workflow (mandatory)

```
1. Write/modify code
2. Run ALL 9 checks above
3. Fix every BLOCKED violation
4. Re-run checks — all must PASS
5. ONLY THEN: ./gradlew assembleDebug
6. Install on device
```

**If the agent skips this gate and a violation reaches the user's phone, it is a process failure — not a code bug.**

---

## When to Run

- Before EVERY `./gradlew assembleDebug`
- After EVERY code modification, before building
- After agent subprocesses complete their work (they may have introduced violations)

## When NOT to Run

- Never skip because "it's just a small change"
- Never skip because "I'm confident the code is correct"
- Never skip because "I already checked manually"

The gate runs. Every time. No exceptions.
