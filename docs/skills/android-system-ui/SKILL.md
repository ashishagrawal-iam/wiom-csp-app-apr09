---
name: android-system-ui
description: Governs edge-to-edge display, system bar insets, status bar / navigation bar handling, safe areas, and keyboard insets for Android apps targeting API 35+. Use when creating activities, building screens with Scaffold, handling keyboard visibility, or when content overlaps system bars.
---

# System UI & Insets Handling

## Why This Exists

Android 15 (API 35) enforces edge-to-edge display by default. Apps with `targetSdk = 35` draw behind system bars (status bar + navigation bar) unless they explicitly handle insets. If insets are ignored, app content renders under the clock, battery icon, and gesture navigation bar — making the top and bottom of the screen unusable.

This is not optional. Every Activity, every Screen, every bottom sheet must account for insets.

---

## 3 Non-Negotiable Rules

| # | Rule | Violation | Fix |
|---|------|-----------|-----|
| 1 | **Every Activity must call `enableEdgeToEdge()` before `setContent`** | System bar colors are unpredictable, content clips under bars on some OEMs | Add `enableEdgeToEdge()` in `onCreate` before `setContent` |
| 2 | **Every Scaffold's `paddingValues` must be consumed** | Content draws under status bar and navigation bar | Apply `Modifier.padding(paddingValues)` to the root content container inside Scaffold |
| 3 | **Fullscreen overlays (sheets, dialogs, toasts) must respect bottom insets** | Toast/sheet content hidden behind gesture navigation bar | Use `WindowInsets.navigationBars` or `WindowInsets.ime` padding on overlay content |

---

## Activity Setup (do this ONCE per Activity)

```kotlin
import androidx.activity.enableEdgeToEdge

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  // MUST be before setContent
        setContent {
            MyTheme {
                // ...
            }
        }
    }
}
```

`enableEdgeToEdge()` does three things:
1. Draws app behind system bars (status + nav)
2. Makes system bars transparent/translucent
3. Sets light/dark system bar icons based on theme

Without it, system bar behavior is OEM-dependent and unpredictable.

---

## Scaffold Pattern (every screen)

```kotlin
@Composable
fun MyScreen() {
    Scaffold(
        containerColor = WiomColors.BgScreen,
    ) { paddingValues ->
        // paddingValues contains: top = status bar height, bottom = nav bar height
        // MUST be applied — never ignore this parameter
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)  // ← CRITICAL
        ) {
            // Screen content — now safe from system bar overlap
        }
    }
}
```

**Why Scaffold, not manual WindowInsets?**
Scaffold automatically consumes `WindowInsets.systemBars` and exposes them as `paddingValues`. This is the standard M3 pattern. Manual `WindowInsets` padding should only be used for components outside a Scaffold (rare).

---

## Non-Scaffold screens with bottom-anchored content

When a screen uses a raw `Box` or `Column` instead of `Scaffold`, Compose does **not**
automatically apply navigation bar insets. Any element anchored to the bottom
(`Alignment.BottomCenter`, `Arrangement.Bottom`) will render behind the gesture nav bar
unless you add `navigationBarsPadding()` explicitly.

```kotlin
// ✅ CORRECT — navigationBarsPadding() before any fixed bottom padding
Box(
    modifier = Modifier
        .fillMaxSize()
        .imePadding(),          // keyboard handling
) {
    // scrollable content ...

    TextButton(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()        // ← clears the nav bar
            .padding(bottom = WiomSpacing.lg),
    ) { ... }
}

// ❌ WRONG — only fixed padding, nav bar clips the button
TextButton(
    modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = WiomSpacing.lg),
) { ... }
```

**Rule:** Any composable positioned at the bottom of a non-Scaffold screen must use
`.navigationBarsPadding()` before any fixed `padding(bottom = ...)`.

---

## Bottom Sheets & Overlays

Bottom sheets (`ModalBottomSheet`) handle navigation bar insets automatically when using M3. For custom overlays:

```kotlin
// Custom overlay — must handle nav bar inset manually
Box(
    modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.navigationBars),  // ← prevents content behind nav bar
    contentAlignment = Alignment.BottomCenter,
) {
    ToastContent()
}
```

---

## Keyboard (IME) Insets

When a text field is focused, the software keyboard pushes content up. Handle with:

```kotlin
Scaffold(
    contentWindowInsets = WindowInsets.ime,  // ← Scaffold adjusts for keyboard
) { paddingValues ->
    // Content auto-adjusts when keyboard opens
}

// OR for specific elements:
Modifier.windowInsetsPadding(WindowInsets.ime)
```

**Rule:** Never use `android:windowSoftInputMode="adjustResize"` in manifest — Compose handles this via `WindowInsets.ime`.

---

## Header + Status Bar Interaction

For screens with a colored header (like the CSP Home with `brand.secondary` bg):

```kotlin
// Option 1: Header extends behind status bar (immersive branded header)
// Use Scaffold with NO top bar, apply statusBars padding to content AFTER header
Scaffold { paddingValues ->
    Column(Modifier.padding(paddingValues)) {
        HomeHeader()  // Already below status bar due to paddingValues
        // ... rest of content
    }
}

// Option 2: Header fills status bar area (full bleed)
// Apply padding to header internally
Scaffold(
    contentWindowInsets = WindowInsets(0)  // Scaffold doesn't consume insets
) { _ ->
    Column {
        HomeHeader(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)  // Header absorbs status bar
        )
        // ... rest of content uses Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    }
}
```

For CSP App: Use Option 1 (standard). The header is 48dp below the status bar, not behind it.

---

## LazyColumn Bottom Padding

When a LazyColumn is the last element and reaches the bottom of the screen, the last item can be hidden behind the navigation bar if Scaffold padding isn't flowing through:

```kotlin
LazyColumn(
    contentPadding = PaddingValues(bottom = WiomSpacing.LG),  // Extra breathing room
) {
    // items
}
```

If the LazyColumn is inside a Scaffold with consumed `paddingValues`, this is handled automatically. Only add explicit bottom padding for extra visual breathing room.

---

## Drawer Insets

`ModalNavigationDrawer` handles system bar insets automatically for the drawer content. No manual insets needed on drawer panels.

---

## Checklist (Before Every Screen PR)

- [ ] Activity has `enableEdgeToEdge()` before `setContent`
- [ ] Scaffold's `paddingValues` is applied to root content modifier
- [ ] Bottom overlays (toast, snackbar, FAB) respect `WindowInsets.navigationBars`
- [ ] Text input screens handle `WindowInsets.ime`
- [ ] Content is not clipped by status bar or navigation bar on test device
- [ ] Tested on: device with gesture navigation AND device with 3-button navigation

---

## Anti-Patterns to Reject

| Wrong | Right |
|-------|-------|
| Ignoring Scaffold's `paddingValues` parameter | `Modifier.padding(paddingValues)` |
| `android:fitsSystemWindows="true"` in XML | `enableEdgeToEdge()` + Scaffold |
| `adjustResize` in manifest for keyboard | `WindowInsets.ime` in Compose |
| Hardcoded status bar height (24.dp, 25.dp) | `WindowInsets.statusBars` |
| Setting `statusBarColor` in theme XML | `enableEdgeToEdge()` handles this |
| Adding top padding to every screen manually | Let Scaffold handle it via `paddingValues` |
