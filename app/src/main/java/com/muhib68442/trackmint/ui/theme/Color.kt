package com.muhib68442.trackmint.ui.theme

import androidx.compose.ui.graphics.Color

// TrackMint brand palette — mint green seed, neutral warm-green surfaces.
internal val Mint10 = Color(0xFF00210F)
internal val Mint20 = Color(0xFF00391C)
internal val Mint30 = Color(0xFF00522B)
internal val Mint40 = Color(0xFF1E6A3C)
internal val Mint80 = Color(0xFF8BD5A2)
internal val Mint90 = Color(0xFFA6F2BE)

internal val LightPrimary = Mint40
internal val LightOnPrimary = Color(0xFFFFFFFF)
internal val LightPrimaryContainer = Mint90
internal val LightOnPrimaryContainer = Mint10

internal val DarkPrimary = Mint80
internal val DarkOnPrimary = Mint20
internal val DarkPrimaryContainer = Mint30
internal val DarkOnPrimaryContainer = Mint90

internal val SuccessLight = Color(0xFF1B7A3D)
internal val SuccessDark = Color(0xFF7FDB9A)
internal val DangerLight = Color(0xFFB3261E)
internal val DangerDark = Color(0xFFFFB4AB)

/** Semantic colors that are not part of the Material 3 color scheme. */
data class TrackMintColors(
    val success: Color,
    val danger: Color,
)

internal val LocalTrackMintColors = androidx.compose.runtime.staticCompositionLocalOf {
    TrackMintColors(success = SuccessLight, danger = DangerLight)
}

/** Convenience accessor: `MaterialTheme.trackMintColors.success`. */
val androidx.compose.material3.MaterialTheme.trackMintColors: TrackMintColors
    @androidx.compose.runtime.Composable
    @androidx.compose.runtime.ReadOnlyComposable
    get() = LocalTrackMintColors.current
