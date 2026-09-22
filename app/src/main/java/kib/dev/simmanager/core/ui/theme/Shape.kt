package kib.dev.simmanager.core.ui.theme

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: data/regal-navy-gold-theme-spec.json (v1.0.0)
// Regenerate with: node scripts/generate-android-theme.mjs
//
// The spec's radii scale (none/sm/md/lg/pill) has 3 useful UI steps; Material3
// Shapes wants 5 (extraSmall..extraLarge). extraLarge is extrapolated from the
// sm->md->lg growth ratio since the spec doesn't define one. Pill is exposed
// separately below for chips/tags/CTAs, matching the spec's own carve-out.

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val RegalShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/** Not part of Material3's Shapes slots — spec reserves this for pills/tags/CTAs only. */
val RegalPillShape = RoundedCornerShape(percent = 50)
