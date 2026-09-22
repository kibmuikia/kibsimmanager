#!/usr/bin/env node
// file: scripts/generate-android-theme.mjs
//
// Compiles data/regal-navy-gold-theme-spec.json into:
//   app/src/main/java/kib/dev/simmanager/ui/theme/Color.kt
//   app/src/main/java/kib/dev/simmanager/ui/theme/Shape.kt
//   app/src/main/java/kib/dev/simmanager/ui/theme/Type.kt
//   app/src/main/java/kib/dev/simmanager/ui/theme/Theme.kt
//
// This is the Kotlin/Compose sibling of scripts/generate-tokens.mjs.
// Same idea (single JSON source of truth, resolve {refs}, deep-merge the
// light variant) but it emits Kotlin objects/ColorScheme instead of CSS vars,
// because Compose wants two fully-resolved ColorScheme instances (light/dark)
// rather than a cascade-based override.
//
// NEVER hand-edit the generated .kt files — edit the JSON spec and re-run.
// Usage: node scripts/generate-android-theme.mjs

import { existsSync, mkdirSync, readFileSync, writeFileSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, "..");
const PACKAGE = "kib.dev.simmanager.core.ui.theme";

const SPEC_CANDIDATES = [
  path.join(ROOT, "data/regal-navy-gold-theme-spec.json"),
  path.join(ROOT, "data/theme_data/regal-navy-gold-theme-spec.json"),
];
const SPEC_PATH = SPEC_CANDIDATES.find(existsSync) ?? SPEC_CANDIDATES[0];
const OUT_DIR = path.join(
  ROOT,
  "app/src/main/java/kib/dev/simmanager/core/ui/theme",
);

if (!existsSync(SPEC_PATH)) {
  console.error(`[generate-android-theme] Spec not found at ${SPEC_PATH}`);
  process.exit(1);
}

const spec = JSON.parse(readFileSync(SPEC_PATH, "utf-8"));

// ---- helpers ---------------------------------------------------------------

function clone(o) { return JSON.parse(JSON.stringify(o)); }

function deepMerge(target, source) {
  const result = clone(target);
  for (const [k, v] of Object.entries(source)) {
    result[k] = v && typeof v === "object" && !Array.isArray(v)
      ? deepMerge(result[k] || {}, v)
      : v;
  }
  return result;
}

function resolveRef(ref, context) {
  const parts = ref.slice(1, -1).split(".");
  let curr = context;
  for (const p of parts) {
    if (!curr || typeof curr !== "object" || !(p in curr)) {
      throw new Error(`Unresolvable reference: ${ref} (failed at "${p}")`);
    }
    curr = curr[p];
  }
  return typeof curr === "string" && curr.startsWith("{")
    ? resolveRef(curr, context)
    : curr;
}

function resolve(val, context) {
  return typeof val === "string" && val.startsWith("{") && val.endsWith("}")
    ? resolveRef(val, context)
    : val;
}

// "navy" + "500" -> "Navy500"; "onSecondary" -> "OnSecondary"
function pascal(...parts) {
  return parts
    .map((p) => String(p).replace(/^[a-z]/, (c) => c.toUpperCase()))
    .join("");
}

// "#RRGGBB" -> "0xFFRRGGBB" (Compose Color() wants ARGB, alpha = FF)
function toComposeHex(hex) {
  const clean = hex.replace("#", "").toUpperCase();
  return `0xFF${clean}`;
}

// ---- 1. flatten palette into named Color constants -------------------------

const paletteContext = spec.palette || {};
const colorConstants = []; // { name, hex }
const constNameByRef = {}; // "navy.500" -> "Navy500"

for (const [group, steps] of Object.entries(paletteContext)) {
  for (const [step, hex] of Object.entries(steps)) {
    if (step.startsWith("_") || step === "description") continue;
    const name = pascal(group, step === "white" ? "" : step) +
      (group === "neutral" ? pascal(step) : "");
    // simpler, predictable naming: Group + Step, e.g. Navy500, GoldA700, NeutralWhite
    const finalName = group === "neutral" ? `Neutral${pascal(step)}` : `${pascal(group)}${step}`;
    colorConstants.push({ name: finalName, hex });
    constNameByRef[`${group}.${step}`] = finalName;
  }
}

// feedback colors that are NOT palette refs (raw hex, e.g. danger/success)
const feedback = spec.semanticColors?.feedback || {};
for (const [key, val] of Object.entries(feedback)) {
  if (key.startsWith("_")) continue;
  if (typeof val === "string" && !val.startsWith("{")) {
    const finalName = `Feedback${pascal(key)}`;
    colorConstants.push({ name: finalName, hex: val });
    constNameByRef[`feedback.${key}`] = finalName;
  }
}

// ---- 2. resolve a semantic path down to its Color.kt constant name ---------

function refToConstName(ref, context) {
  // ref like "{palette.navy.500}" -> resolve down to the underlying hex path
  const parts = ref.slice(1, -1).split(".");
  if (parts[0] === "palette") {
    const key = parts.slice(1).join(".");
    if (constNameByRef[key]) return constNameByRef[key];
  }
  // fall back: resolve to hex value directly, register an ad-hoc constant
  const hex = resolveRef(ref, context);
  const adHocName = `Custom${hex.replace("#", "")}`;
  if (!colorConstants.find((c) => c.name === adHocName)) {
    colorConstants.push({ name: adHocName, hex });
  }
  return adHocName;
}

const rootContext = { palette: spec.palette, semanticColors: spec.semanticColors };
const lightMergedSemantic = deepMerge(
  spec.semanticColors || {},
  spec.lightThemeVariant?.semanticColors || {},
);
const lightContext = { palette: spec.palette, semanticColors: lightMergedSemantic };

// ---- 3. Material3 role mapping ----------------------------------------------
// Material3's ColorScheme has more roles than a 5-swatch brand palette defines,
// so this is a deliberate, documented best-effort mapping — adjust to taste.

function buildRoles(sem, context) {
  const g = (path) => refToConstName(sem_get(sem, path), context);
  return {
    primary: g("brand.primary"),
    onPrimary: g("text.onLight"), // component.button.primary always uses onLight text
    primaryContainer: g("brand.accentHover"),
    onPrimaryContainer: g("text.onDark"),
    secondary: g("brand.secondary"),
    onSecondary: g("text.onDark"),
    secondaryContainer: g("border.subtle"),
    onSecondaryContainer: g("text.primary"),
    tertiary: g("text.accent"),
    onTertiary: g("text.onLight"),
    background: g("background.base"),
    onBackground: g("text.primary"),
    surface: g("surface.card"),
    onSurface: g("text.primary"),
    surfaceVariant: g("surface.panel"),
    onSurfaceVariant: g("text.secondary"),
    outline: g("border.default"),
    outlineVariant: g("border.subtle"),
    inverseSurface: g("background.inverse"),
    inverseOnSurface: g("text.inverse"),
    inversePrimary: g("brand.accent"),
    scrim: constNameByRef["ink.500"] ?? g("background.sunken"),
    error: constNameByRef["feedback.danger"],
    onError: g("text.onDark"),
  };
}

function sem_get(sem, dotted) {
  let curr = sem;
  for (const p of dotted.split(".")) curr = curr[p];
  return curr;
}

const darkRoles = buildRoles(spec.semanticColors, rootContext);
const lightRoles = buildRoles(lightMergedSemantic, lightContext);

// ---- 4. emit Color.kt --------------------------------------------------------

const colorKt = `package ${PACKAGE}

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: ${path.relative(ROOT, SPEC_PATH)} (v${spec.meta?.version ?? "1.0.0"})
// Regenerate with: node scripts/generate-android-theme.mjs

import androidx.compose.ui.graphics.Color

// ---- Raw palette (mode-agnostic) ----
${colorConstants.map((c) => `val ${c.name} = Color(${toComposeHex(c.hex)})`).join("\n")}
`;

// ---- 5. emit Theme.kt (ColorScheme + entry point) ---------------------------

function roleLines(roles) {
  return Object.entries(roles)
    .map(([role, constName]) => `    ${role} = ${constName},`)
    .join("\n");
}

const themeKt = `package ${PACKAGE}

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: ${path.relative(ROOT, SPEC_PATH)} (v${spec.meta?.version ?? "1.0.0"})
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
${roleLines(darkRoles)}
)

private val RegalLightColorScheme = lightColorScheme(
${roleLines(lightRoles)}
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
`;

// ---- 6. emit Shape.kt ---------------------------------------------------------

function pxToDp(px) {
  return parseFloat(String(px).replace("px", ""));
}

const radii = spec.shape?.radii || {};
const sm = pxToDp(radii.sm ?? "2px");
const md = pxToDp(radii.md ?? "6px");
const lg = pxToDp(radii.lg ?? "12px");
// Material3 Shapes wants 5 steps (extraSmall..extraLarge); the spec only
// gives sm/md/lg, so extraLarge extrapolates lg by the same sm->md->lg ratio.
const xl = Math.round(lg * (lg / md) * 10) / 10;

const shapeKt = `package ${PACKAGE}

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: ${path.relative(ROOT, SPEC_PATH)} (v${spec.meta?.version ?? "1.0.0"})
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
    extraSmall = RoundedCornerShape(${sm}.dp),
    small = RoundedCornerShape(${sm}.dp),
    medium = RoundedCornerShape(${md}.dp),
    large = RoundedCornerShape(${lg}.dp),
    extraLarge = RoundedCornerShape(${xl}.dp)
)

/** Not part of Material3's Shapes slots — spec reserves this for pills/tags/CTAs only. */
val RegalPillShape = RoundedCornerShape(percent = 50)
`;

// ---- 7. emit Type.kt ------------------------------------------------------

// rem -> sp, assuming 1rem = 16sp (standard base)
function remToSp(rem) {
  return Math.round(parseFloat(rem.replace("rem", "")) * 16);
}

const scale = spec.typography?.scale || {};
const weights = spec.typography?.weights || {};
const lineHeights = spec.typography?.lineHeights || {};

const typeKt = `package ${PACKAGE}

// AUTO-GENERATED — DO NOT EDIT DIRECTLY
// Source: ${path.relative(ROOT, SPEC_PATH)} (v${spec.meta?.version ?? "1.0.0"})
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

private val Regular = FontWeight(${weights.regular ?? 400})
private val Medium = FontWeight(${weights.medium ?? 500})
private val Bold = FontWeight(${weights.bold ?? 700})

private const val LineHeightTight = ${lineHeights.tight ?? 1.1}f
private const val LineHeightNormal = ${lineHeights.normal ?? 1.4}f
private const val LineHeightRelaxed = ${lineHeights.relaxed ?? 1.7}f

val RegalTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = Bold,
        fontSize = ${remToSp(scale.xxl ?? "3.5rem")}.sp,
        lineHeight = (${remToSp(scale.xxl ?? "3.5rem")} * LineHeightTight).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = Bold,
        fontSize = ${remToSp(scale.xl ?? "2.5rem")}.sp,
        lineHeight = (${remToSp(scale.xl ?? "2.5rem")} * LineHeightTight).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = Medium,
        fontSize = ${remToSp(scale.lg ?? "1.75rem")}.sp,
        lineHeight = (${remToSp(scale.lg ?? "1.75rem")} * LineHeightNormal).sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Medium,
        fontSize = ${remToSp(scale.md ?? "1.25rem")}.sp,
        lineHeight = (${remToSp(scale.md ?? "1.25rem")} * LineHeightNormal).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Regular,
        fontSize = ${remToSp(scale.base ?? "1rem")}.sp,
        lineHeight = (${remToSp(scale.base ?? "1rem")} * LineHeightRelaxed).sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Regular,
        fontSize = ${remToSp(scale.sm ?? "0.875rem")}.sp,
        lineHeight = (${remToSp(scale.sm ?? "0.875rem")} * LineHeightNormal).sp
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = Medium,
        fontSize = ${remToSp(scale.xs ?? "0.75rem")}.sp,
        lineHeight = (${remToSp(scale.xs ?? "0.75rem")} * LineHeightNormal).sp,
        letterSpacing = 0.5.sp
    )
)
`;

// ---- write ------------------------------------------------------------------

mkdirSync(OUT_DIR, { recursive: true });
writeFileSync(path.join(OUT_DIR, "Color.kt"), colorKt, "utf-8");
writeFileSync(path.join(OUT_DIR, "Theme.kt"), themeKt, "utf-8");
writeFileSync(path.join(OUT_DIR, "Shape.kt"), shapeKt, "utf-8");
writeFileSync(path.join(OUT_DIR, "Type.kt"), typeKt, "utf-8");

console.log(`✓ Generated Color.kt, Theme.kt, Shape.kt, Type.kt in ${path.relative(ROOT, OUT_DIR)}`);
