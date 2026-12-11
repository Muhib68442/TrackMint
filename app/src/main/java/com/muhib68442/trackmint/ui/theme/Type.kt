package com.muhib68442.trackmint.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.muhib68442.trackmint.R

val Poppins = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
)

private fun TextStyle.poppins(weight: FontWeight? = null): TextStyle =
    copy(fontFamily = Poppins, fontWeight = weight ?: fontWeight)

val TrackMintTypography: Typography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.poppins(FontWeight.SemiBold),
        displayMedium = t.displayMedium.poppins(FontWeight.SemiBold),
        displaySmall = t.displaySmall.poppins(FontWeight.SemiBold),
        headlineLarge = t.headlineLarge.poppins(FontWeight.SemiBold),
        headlineMedium = t.headlineMedium.poppins(FontWeight.SemiBold),
        headlineSmall = t.headlineSmall.poppins(FontWeight.SemiBold),
        titleLarge = t.titleLarge.poppins(FontWeight.SemiBold),
        titleMedium = t.titleMedium.poppins(FontWeight.Medium),
        titleSmall = t.titleSmall.poppins(FontWeight.Medium),
        bodyLarge = t.bodyLarge.poppins(),
        bodyMedium = t.bodyMedium.poppins(),
        bodySmall = t.bodySmall.poppins(),
        labelLarge = t.labelLarge.poppins(FontWeight.Medium),
        labelMedium = t.labelMedium.poppins(FontWeight.Medium),
        labelSmall = t.labelSmall.poppins(FontWeight.Medium),
    )
}
