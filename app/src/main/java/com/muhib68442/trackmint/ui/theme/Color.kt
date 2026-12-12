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
internal val WarningLight = Color(0xFF8A5A00)
internal val WarningDark = Color(0xFFF2C166)
internal val InfoLight = Color(0xFF2F5D8A)
internal val InfoDark = Color(0xFFA9C9EA)

internal val SuccessSoftLight = Color(0xFFE3F4E8)
internal val SuccessSoftDark = Color(0xFF123324)
internal val DangerSoftLight = Color(0xFFFBE6E3)
internal val DangerSoftDark = Color(0xFF3B1512)

internal val HeroGradientLight = listOf(Color(0xFF0E5A32), Color(0xFF1E8A52))
internal val HeroGradientDark = listOf(Color(0xFF0B3D23), Color(0xFF14663B))

/** Categorical palette for donut/bar charts, readable on light and dark surfaces. */
internal val ChartPalette = listOf(
    Color(0xFF2BB673),
    Color(0xFF3AA6C9),
    Color(0xFFF2B84B),
    Color(0xFFE8735A),
    Color(0xFF8B7BE8),
    Color(0xFF4C86E8),
    Color(0xFFE56AA6),
    Color(0xFF7FCB6A),
)

/** Semantic colors that are not part of the Material 3 color scheme. */
data class TrackMintColors(
    val success: Color,
    val danger: Color,
    val warning: Color,
    val info: Color,
    val successSoft: Color,
    val dangerSoft: Color,
    val heroGradient: List<Color>,
    val chart: List<Color>,
)

internal val LocalTrackMintColors = androidx.compose.runtime.staticCompositionLocalOf {
    TrackMintColors(
        success = SuccessLight,
        danger = DangerLight,
        warning = WarningLight,
        info = InfoLight,
        successSoft = SuccessSoftLight,
        dangerSoft = DangerSoftLight,
        heroGradient = HeroGradientLight,
        chart = ChartPalette,
    )
}

/** Convenience accessor: `MaterialTheme.trackMintColors.success`. */
val androidx.compose.material3.MaterialTheme.trackMintColors: TrackMintColors
    @androidx.compose.runtime.Composable
    @androidx.compose.runtime.ReadOnlyComposable
    get() = LocalTrackMintColors.current
