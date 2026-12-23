package com.coda.spatial.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Coda design tokens adapted natively for PICO OS 6 SpatialUI.
 * Uses Coda's signature warm coral-red accent (#EC4949) while respecting
 * the window's native frosted-glass Material.Regular surface and Vibrant contrast.
 */
object CodaPalette {
    val Accent = Color(0xFFEC4949)
    val AccentDeep = Color(0xFFC92929)
    val AccentSoft = Color(0x33EC4949)

    val SurfaceCard = Color(0x1EFFFFFF)
    val SurfaceCardStrong = Color(0x2EFFFFFF)
    val SurfaceGlassOverlay = Color(0x3D12141C)
    val BorderSubtle = Color(0x24FFFFFF)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xB8E2E8F0)
    val TextTertiary = Color(0x7ACBD5E1)
}

object CodaDimens {
    val PagePadding = 28.dp
    val SectionSpacing = 26.dp
    val CardRadius = 20.dp
    val CoverRadius = 18.dp
    val SmallRadius = 12.dp
    val MiniPlayerHeight = 76.dp
    val MiniPlayerClearance = 104.dp
}

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
