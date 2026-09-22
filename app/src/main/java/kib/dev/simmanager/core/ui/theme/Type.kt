package kib.dev.simmanager.core.ui.theme

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: data/regal-navy-gold-theme-spec.json (v1.0.0)
// Regenerate with: node scripts/generate-android-theme.mjs
//
// The spec's font families (Fraunces/Playfair Display for display, Inter for
// body, JetBrains Mono for mono) are web font stacks with no bundled Android
// equivalent yet. This maps them to the closest system generic
// (FontFamily.Serif / .SansSerif / .Monospace) so the weight/size/line-height
// rhythm is correct today. Swap DisplayFontFamily/BodyFontFamily/MonoFontFamily
// for real FontFamily(Font(R.font.xxx)) resources once you add the actual
// font files under res/font/ — everything else here will keep working as-is.

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val DisplayFontFamily = FontFamily.Serif      // stands in for Fraunces/Playfair Display
val BodyFontFamily = FontFamily.SansSerif     // stands in for Inter
val MonoFontFamily = FontFamily.Monospace     // stands in for JetBrains Mono

private val Regular = FontWeight(400)
private val Medium = FontWeight(500)
private val Bold = FontWeight(700)

private const val LineHeightTight = 1.1f
private const val LineHeightNormal = 1.4f
private const val LineHeightRelaxed = 1.7f

val RegalTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = Bold,
        fontSize = 56.sp,
        lineHeight = (56 * LineHeightTight).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = Bold,
        fontSize = 40.sp,
        lineHeight = (40 * LineHeightTight).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = Medium,
        fontSize = 28.sp,
        lineHeight = (28 * LineHeightNormal).sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Medium,
        fontSize = 20.sp,
        lineHeight = (20 * LineHeightNormal).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Regular,
        fontSize = 16.sp,
        lineHeight = (16 * LineHeightRelaxed).sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Regular,
        fontSize = 14.sp,
        lineHeight = (14 * LineHeightNormal).sp
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Medium,
        fontSize = 12.sp,
        lineHeight = (12 * LineHeightNormal).sp,
        letterSpacing = 0.5.sp
    )
)
