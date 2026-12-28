# Theme System - Design Tokens & Material 3

## Overview

The theme system centralizes all design decisions (colors, typography, shapes) in one place following **Material Design 3** principles. All screens are wrapped with `AntCashManagerTheme()` to ensure consistent styling.

## Files

### `Color.kt`
Neutrali, errori, semantici e override high-contrast. Gli accenti NON sono qui: vengono dalle scale.

**Semantic colors (fissi, uguali in tutti i temi):**
- `IncomeGreen = Color(0xFF00B341)` / `IncomeGreenDark = Color(0xFF66BB6A)` - entrate
- `ExpenseRed = Color(0xFFFF3B30)` / `ExpenseRedDark = Color(0xFFFF8A80)` - uscite

### `ColorScales.kt`
Scale tonali HCT (tono 0–100) generate offline dai seed del brand, con `materialyoucolor`.
Ogni scala mantiene tinta e croma del seed e varia solo il tono. **Non modificare a mano**: rigenerare lo script.

| Scala | Seed | Tema |
|-------|------|------|
| `DefaultPrimary` | `#E65100` (arancio) | Light, Dark, System |
| `DefaultSecondary` | `#C1006E` (magenta) | Light, Dark, System |
| `DefaultTertiary` | `#0073A1` (blu) | Light, Dark, System |
| `AnnaPrimary` | `#1B8A3C` (verde) | Anna |
| `AnnaSecondary` | `#C62828` (rosso) | Anna |
| `AnnaTertiary` | `#A05C00` (ambra) | Anna |

### `ThemeSwatches.kt`
`AppTheme.swatchColors(darkTheme)`: tre colori di anteprima (primario, secondario, terziario) per il selettore del tema.

### `Theme.kt`
Root Material 3 theme composable.

**Features:**
- ✅ Dynamic color (Material You on Android 12+)
- ✅ Dark mode support
- ✅ High contrast mode
- ✅ Large text accessibility
- ✅ Reduce motion support
- ✅ Runtime theme switching (via Locals)

**Usage:**
```kotlin
// Wrap entire app or screen
AntCashManagerTheme(
    darkTheme = false,
    dynamicColor = true  // Material You
) {
    MyScreen()
}
```

## Design Token Usage

### Colors

**Primary Actions:**
```kotlin
Button(
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary
    )
)
```

**Text:**
```kotlin
Text(
    "Title",
    color = MaterialTheme.colorScheme.onBackground,
    style = MaterialTheme.typography.headlineSmall
)
```

**Status Indicators:**
```kotlin
Text("Income", color = IncomeGreen)
Text("Expense", color = ExpenseRed)
```

**Backgrounds:**
```kotlin
Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = Modifier.fillMaxSize()
) {
    // Content
}
```

### Typography

**Never hardcode font sizes.** Use Material 3 styles:

```kotlin
// ✅ CORRECT
Text("Title", style = MaterialTheme.typography.headlineLarge)

// ❌ WRONG
Text("Title", fontSize = 32.sp, fontWeight = FontWeight.Bold)
```

**Semantic text mapping:**
- Headlines (h1, h2, h3) → `headlineSmall/Medium/Large`
- Body text → `bodySmall/Medium/Large`
- Labels/captions → `labelSmall/Medium/Large`

### Spacing

Use **dp units: 8, 16, 24** (multiples of 8):

```kotlin
Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // Items with 16dp spacing
}

Box(modifier = Modifier.padding(16.dp)) {
    // 16dp padding on all sides
}
```

## Composition Locals (Runtime Theme Control)

### Available Locals

```kotlin
LocalReduceMotion       // Disable animations for accessibility
LocalResponsiveTypography  // Scaled typography for large text
LocalHighContrast       // High contrast mode
```

**Access in composables:**
```kotlin
val reduceMotion = LocalReduceMotion.current
val typography = LocalResponsiveTypography.current

if (reduceMotion) {
    // Skip animations
} else {
    // Play animation
}
```

## Theme Switching

### Change Theme at Runtime

Use `ThemeViewModel` to switch themes:

```kotlin
// Inject into ViewModel
class SettingsViewModel(val themeViewModel: ThemeViewModel) : ... {
    private fun onThemeChange(theme: AppTheme) {
        themeViewModel.setTheme(theme)  // Updates all screens via Local
    }
}
```

**Supported themes:**
- `LIGHT` - Light mode
- `DARK` - Dark mode
- `SYSTEM` - Follow device setting
- `ANNA` - Anna theme variant

## Testing & Previews

### Preview with Themes

```kotlin
@Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MyScreenPreview() {
    AntCashManagerTheme {
        MyScreen()
    }
}
```

### Testing with Different Themes

```kotlin
@Test
fun testScreenInLightTheme() {
    composeTestRule.setContent {
        AntCashManagerTheme(darkTheme = false) {
            MyScreen()
        }
    }
    // Assertions...
}
```

## Color Reference

### Toni dei ruoli d'accento (Material 3)
| Ruolo | Light | Dark |
|-------|-------|------|
| primary | tono 40 | tono 80 |
| onPrimary | tono 100 | tono 20 |
| primaryContainer | tono 90 | tono 30 |
| onPrimaryContainer | tono 10 | tono 90 |
| inversePrimary | tono 80 | tono 40 |

Secondary e tertiary usano gli stessi toni, sulla propria scala.

### Contrasto
Tutte le coppie `on*`/container e `primary`/sfondo sono sopra 4.5:1 (WCAG AA), in tutti i temi e modalità.
Minimo misurato: 6.16:1 (`primary` su sfondo chiaro).

### Neutrali (invariati)
Sfondi, superfici, contorni ed errori restano in `Color.kt` (`SurfaceLight`, `OutlineDark`, `ErrorLight`, ecc.).

## Accessibility

### Large Text
Enable via Settings → Display → Large Text

```kotlin
// Automatically scaled if user enables large text
Text("Body text", style = MaterialTheme.typography.bodyLarge)
```

### Reduced Motion
Enable via Settings → Accessibility → Reduce Motion

```kotlin
val reduceMotion = LocalReduceMotion.current
if (!reduceMotion) {
    // Play animation
}
```

### High Contrast
Enable via Settings → Accessibility → High Contrast

```kotlin
val highContrast = LocalHighContrast.current
val color = if (highContrast) Color.Black else MaterialTheme.colorScheme.surface
```

## Guidelines

### ✅ DO

- Use `MaterialTheme.colorScheme.*` for standard colors
- Use `MaterialTheme.typography.*` for all text
- Wrap screens with `AntCashManagerTheme()`
- Use semantic color names (`IncomeGreen`, `ExpenseRed`)
- Test with Light, Dark, and 2× font scale

### ❌ DON'T

- Hardcode colors (e.g., `Color(0xFF123456)`)
- Hardcode font sizes (e.g., `fontSize = 16.sp`)
- Use custom colors outside of design system
- Skip theme wrapping for screens
- Ignore accessibility locals

## Future Enhancements

1. **Theme customization UI** - Let users pick custom primary color
2. **Per-screen theme overrides** - Special branding for settings
3. **Animated theme transitions** - Smooth color changes when switching
4. **Export design tokens** - Generate CSS/JSON for web

---

**Maintained by:** Claude (auto-agent)  
**Last updated:** 2026-10-03  
**Material Design Version:** 3.0
