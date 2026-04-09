---
feature: Home Shell
current_version: v1 (complete)
status: Header + drawer + screen layout (sticky strip + scrollable feed) — all done
next_version: N/A — home shell is stable. Features (strip, feed, drilldowns) are separate features.
code_path: feature/home/ui/HomeScreen.kt + feature/home/viewmodel/HomeViewModel.kt
spec_path: docs/features/home-shell/
labels: home_labels_hi_en.json (shared with task feed)
dependencies: [Foundation]
---

## What's here
- Home_Visual_Spec_v3_0_Refactored.md — Home screen layout, strip, task card, batch, incident
- home_labels_hi_en.json — 80+ Hindi/English keys

## Built
- HomeScreen.kt — Scaffold with sticky header + strip above scrollable feed
- HomeViewModel.kt — state machine, CTA routing by execution mode, card morphing
- AppNavGraph.kt — home + task drilldown + wallet + netbox routes
- MockData.kt — unified TaskDetail objects (card + drilldown in one)

## Architecture
- Header + strip are fixed (don't scroll)
- Feed is LazyColumn below strip
- Task drilldowns navigate to full screen (§2.11 action drilldown)
- Chip drilldowns open as bottom sheet (read-only)
- Shared HomeViewModel scoped to nav graph
