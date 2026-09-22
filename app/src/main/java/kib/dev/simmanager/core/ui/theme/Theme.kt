package kib.dev.simmanager.core.ui.theme

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: data/regal-navy-gold-theme-spec.json (v1.0.0)
// Regenerate with: node scripts/generate-android-theme.mjs
//
// Role mapping is a best-effort translation from a 5-swatch brand palette
// (ink/navy/gold/platinum/white) onto Material3's larger ColorScheme surface.
// Check contrast on secondary/tertiary/container roles before shipping —
// they're derived, not hand-picked like primary/background/surface were.

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RegalDarkColorScheme = darkColorScheme(
    primary = Gold500,
    onPrimary = Ink500,
    primaryContainer = Gold600,
    onPrimaryContainer = NeutralWhite,
    secondary = Navy300,
    onSecondary = NeutralWhite,
    secondaryContainer = Navy400,
    onSecondaryContainer = NeutralWhite,
    tertiary = Gold400,
    onTertiary = Ink500,
    background = Navy500,
    onBackground = NeutralWhite,
    surface = Navy500,
    onSurface = NeutralWhite,
    surfaceVariant = Navy600,
    onSurfaceVariant = Navy200,
    outline = Navy300,
    outlineVariant = Navy400,
    inverseSurface = NeutralWhite,
    inverseOnSurface = Navy500,
    inversePrimary = Gold500,
    scrim = Ink500,
    error = FeedbackDanger,
    onError = NeutralWhite,
)

private val RegalLightColorScheme = lightColorScheme(
    primary = Gold700,
    onPrimary = Ink500,
    primaryContainer = Gold800,
    onPrimaryContainer = NeutralWhite,
    secondary = Navy500,
    onSecondary = NeutralWhite,
    secondaryContainer = Navy100,
    onSecondaryContainer = Ink500,
    tertiary = Gold700,
    onTertiary = Ink500,
    background = NeutralWhite,
    onBackground = Ink500,
    surface = NeutralWhite,
    onSurface = Ink500,
    surfaceVariant = Platinum500,
    onSurfaceVariant = Navy500,
    outline = Platinum500,
    outlineVariant = Navy100,
    inverseSurface = Navy500,
    inverseOnSurface = NeutralWhite,
    inversePrimary = Gold700,
    scrim = Ink500,
    error = FeedbackDanger,
    onError = NeutralWhite,
)

@Composable
fun KibSimManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is deliberately OFF by default: this is a branded theme
    // (Regal Navy & Gold), and dynamicColor would override it with the
    // device wallpaper palette. Flip to true only if you want Material You
    // to take precedence over the brand palette on Android 12+.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            if (darkTheme) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)
        }
        darkTheme -> RegalDarkColorScheme
        else -> RegalLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RegalTypography,
        shapes = RegalShapes,
        content = content
    )
}
