package com.wiom.csp.core.common.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * All tokens extracted from Component Registry §1 — Token Sheet (Wiom Figma Aligned).
 * v1.0 implements light theme only. Dark mode = Tier 1 parameter change.
 *
 * Rules:
 * - No raw hex colors in UI code — always use WiomColors.*
 * - No raw sp values — always use WiomTextStyle.*
 * - No raw dp spacing — always use WiomSpacing.*
 * - No raw dp radius — always use WiomRadius.*
 */

// §1.1 — Color Tokens

object WiomColors {

    // Brand
    val brandPrimary = Color(0xFFD9008D)       // brand/600 — Primary CTA bg, brand accent
    val brandSecondary = Color(0xFF443152)      // brand/secondary — Header bg, dark brand surfaces
    val brandTint = Color(0xFFFFE5F6)           // brand/100 — Brand tinted bg, secondary CTA bg
    val brandStroke = Color(0xFFFFB2E4)         // brand/300 — Low emphasis brand strokes
    val brandSelection = Color(0xFFFFCCED)      // brand/200 — Selected item bg, card borders

    // Text
    val textPrimary = Color(0xFF161021)         // neutral/900 — 13.0:1 sunlight PASS
    val textSecondary = Color(0xFF5C5469)       // neutral/700 darkened — 5.0:1 sunlight PASS
    val textHint = Color(0xFFA7A1B2)            // neutral/500 — 1.8:1 (decorative only, never critical info)
    val textInverse = Color(0xFFFFFFFF)         // neutral/white — Text on dark/brand backgrounds
    val textOnBrand = Color(0xFFFFFFFF)         // pri_cta_fg — 3.4:1 sunlight PASS (large)

    // Backgrounds
    val bgScreen = Color(0xFFF5F6F7)           // Grayscale/100 — Screen background
    val bgSurface = Color(0xFFFFFFFF)          // neutral/white — Card surfaces
    val bgSecondary = Color(0xFFE8E4F0)        // neutral/200 — Tertiary backgrounds
    val bgDisabled = Color(0xFFD7D3E0)         // neutral/300 — Disabled state backgrounds
    val bgBrandTint = Color(0xFFFFE5F6)        // brand/100 — Brand tinted areas
    val bgOverdue = Color(0xFFFFEBEE)          // negative tint — Overdue timer strip
    val bgUrgent = Color(0xFFFFF3E0)           // warning tint — Urgent timer strip
    val bgPositive = Color(0xFFE8F5E9)         // positive/100 — Success backgrounds
    val bgNegative = Color(0xFFFFEBEE)         // negative/100 — Error backgrounds
    val bgWarning = Color(0xFFFFF3E0)          // warning/200 — Warning backgrounds
    val bgCaution = Color(0xFFFFF8E1)          // caution/200 — Caution backgrounds
    val bgInfo = Color(0xFFE3F2FD)             // info/100 — Info backgrounds

    // State / Semantic — all used for text at ≥14sp (large text threshold)
    val statePositive = Color(0xFF2E7D32)      // positive/600 — 3.6:1 sunlight PASS (large)
    val stateNegative = Color(0xFFC62828)      // negative/600 — 4.0:1 sunlight PASS (large)
    val stateWarning = Color(0xFFBF360C)       // sunlight-safe replacement — 3.9:1 PASS (large)
    val stateCaution = Color(0xFFE65100)       // caution/600 — 2.7:1 (on tinted bg only, never on white)
    val stateInfo = Color(0xFF0D47A1)          // info/600 — 6.0:1 sunlight PASS

    // Strokes & Dividers
    val strokePrimary = Color(0xFFE8E4F0)      // neutral/200 — Card borders, dividers
    val strokeSecondary = Color(0xFFD7D3E0)    // neutral/300 — Alternative borders, disabled
    val strokeFocus = Color(0xFF352D42)        // neutral/800 — Focused state borders
    val strokeBrand = Color(0xFFFFB2E4)        // brand/300 — Brand accent strokes

    // Accent borders (§4) — driven by timer_state, not task type
    val accentDefault = Color(0xFFD7D3E0)      // neutral/300 — normal timer state
    // overdue → stateNegative (#C62828), urgent → stateWarning (#BF360C)

    // Figma-specific (§1.5)
    val inputFieldBg = Color(0xFFFAF8FC)       // Warm purple-tinted — Action sheet input fields
    val inputFieldBorder = Color(0xFFD7D3E0)   // Normal border — Focused = brandPrimary, Error = stateNegative
    val dialogBg = Color(0xFFF7F5FA)           // Warm surface — Bottom sheets / action sheets

    // Incident block (§5)
    val incidentBg = Color(0xFFFFFDE7)        // Incident block tinted bg
    val incidentBorder = Color(0xFFFFC107)    // 3dp amber top border
}

// §1.2 — Typography Scale
// Font: Noto Sans Devanagari / System default (Material 3)
// Devanagari headroom: +4dp for matras in all line heights
// Tracking: ≤12sp uses 0.3-0.4sp letter-spacing
// Scale: 12 / 14 / 16 / 20 / 24 / 32 / 40 / 48
// Weights: 400 (Regular), 600 (SemiBold), 700 (Bold) — no weight 500

object WiomTextStyle {
    val chipValue = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,       // 700
        lineHeight = 32.sp,                 // +4dp Devanagari headroom
        letterSpacing = 0.sp,
    )
    val chipLabel = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,   // 600
        lineHeight = 20.sp,                 // +4dp
        letterSpacing = 0.3.sp,             // ≤12sp tracking rule
    )
    val chipState = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,   // 600
        lineHeight = 20.sp,                 // +4dp
        letterSpacing = 0.3.sp,             // ≤12sp tracking rule
    )
    val cardIdentity = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,   // 600
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val reasonTimer = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,   // 600
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val reasonTimerOverdue = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,       // 700
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val cta = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,       // 700
        lineHeight = 28.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val ctaSecondary = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,   // 600
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val body = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,     // 400
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,     // 400
        lineHeight = 20.sp,                 // +4dp
        letterSpacing = 0.4.sp,             // ≤12sp tracking rule
    )
    val bannerText = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,   // 600
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val batchCount = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,       // 700
        lineHeight = 28.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val batchRow = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,     // 400
        lineHeight = 24.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val menuItem = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,     // 400
        lineHeight = 28.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
    val headerTitle = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,       // 700
        lineHeight = 28.sp,                 // +4dp
        letterSpacing = 0.sp,
    )
}

// §1.3 — Spacing (4dp Grid)

object WiomSpacing {
    val xxs: Dp = 2.dp   // Dot-to-label gap
    val xs: Dp = 4.dp    // Icon-to-text, tight inline
    val sm: Dp = 8.dp    // Between cards, chip internal
    val md: Dp = 12.dp   // Card content padding
    val lg: Dp = 16.dp   // Screen horizontal margin
    val xl: Dp = 20.dp   // Strip horizontal padding
}

// §1.4 — Elevation & Borders

object WiomRadius {
    val card: Dp = 12.dp     // All cards
    val chip: Dp = 6.dp      // Assurance chips
    val cta: Dp = 16.dp      // CTA buttons
    val dialog: Dp = 24.dp   // Bottom sheets, action sheets (top corners only)
}

object WiomElevation {
    // Tonal elevation (budget GPU constraint). No shadows except menu drawer and modals.
    // Level 0: Screen bg = bgScreen
    // Level 1: Cards, chips = bgSurface + 1dp border strokePrimary
    // Level 2: Banners, header = brandSecondary for header
    // Level 4: Menu drawer = shadow 0dp 4dp 12dp rgba(22,16,33,0.25)
    val cardBorderWidth: Dp = 1.dp
    val accentBorderWidth: Dp = 4.dp         // Left accent border on cards
    val interCardGap: Dp = 10.dp             // Gap between cards in feed
}

object WiomComponent {
    // Header (§2.1)
    val headerHeight: Dp = 48.dp
    val headerIconSize: Dp = 48.dp           // Wiom standard, NOT 24dp icon + 48dp tap
    val headerIconMargin: Dp = 16.dp         // From edge
    val headerNameMaxWidth: Dp = 180.dp      // Truncated

    // Badge (§2.1)
    val badgeSize: Dp = 14.dp

    // Drawer (§2.1)
    val drawerWidth: Dp = 260.dp
    val drawerRowHeight: Dp = 48.dp
    val drawerIconSize: Dp = 24.dp

    // CTA (§2.2)
    val ctaPaddingVertical: Dp = 12.dp
    val ctaPaddingHorizontal: Dp = 16.dp
    val ctaHeight: Dp = 52.dp               // ~content-hugging: 12+28+12

    // Banner (§2.5)
    val bannerMinHeight: Dp = 44.dp
    val bannerHorizontalMargin: Dp = 12.dp
    val bannerTopMargin: Dp = 4.dp
    val bannerAccentWidth: Dp = 3.dp
    val bannerIconSize: Dp = 18.dp
    val bannerDismissSize: Dp = 24.dp

    // Action Sheet drag handle (§2.7)
    val dragHandleWidth: Dp = 36.dp
    val dragHandleHeight: Dp = 4.dp
    val dragHandleTopMargin: Dp = 12.dp
}
