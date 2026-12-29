---
description: "Compose Screen and UI components: koinViewModel + state + onEvent wiring, component inventory to reuse, previews, navigation extensions, 13-locale i18n. Use when creating or editing Screens, view/ sub-composables or ui/components."
---

# Agent: Compose UI

Rules live in [AGENTS.md §8, §9, §11](../../AGENTS.md). This file gives the real wiring and the component inventory.

## Screen wiring (from `home/HomeScreen.kt`)

Pattern: `XRoute` (binding Koin, senza UI e senza preview) → `XScreen(state, onEvent, navController, modifier)` stateless, con i 3 `@Preview` → `XContent` in `view/`. Esempio sotto: la parte di `HomeRoute`/`HomeScreen`.

```kotlin
@Composable
fun HomeScreen(navController: NavController, modifier: Modifier = Modifier) {
    val viewModel: HomeViewModel = koinViewModel()               // org.koin.androidx.compose
    val state by viewModel.state.collectAsStateWithLifecycle()   // androidx.lifecycle.compose

    HomeContent(
        state = state,
        onEvent = viewModel::emitEvent,                          // ← emitEvent, NOT onEvent
        onAddTransaction = { navController.navigateToAddTransaction() },
        modifier = modifier,
    )
}

@Composable
internal fun HomeContent(state: HomeState, onEvent: (HomeEvent) -> Unit, onAddTransaction: () -> Unit, modifier: Modifier = Modifier) { … }
```
- `Content` gets plain values + lambdas → previewable and testable. Sub-composables in `view/`.
- Navigation: only `NavigationExtensions.kt` and `AppRoute`. No string literals. Full list:
  `navigateToHome()`, `navigateToCharts()`, `navigateToTransactions()`, `navigateToCategories()`,
  `navigateToDisplaySettings()`, `navigateToDataManagement()`,
  `navigateToReceiptScan()`, `navigateToAddTransaction()`,
  `navigateToEditTransaction(transactionId: Long)`,
  `navigateToBottomTab(route)`, `navigateToSettings(route)`, `navigateToTransaction(route)`,
  `safePopBackStack()`.
  **`navigateToTutorial()` does NOT exist** — tutorial is a Reveal overlay activated via `TutorialViewModel.emitEvent(TutorialEvent.StartTutorial)` from NavGraph.kt, not a route.
- **Top/bottom bar**: managed globally in `NavGraph.kt`. Hidden automatically when `AppRoute.isSubScreen(route) == true`. Sub-screen composables must NOT include their own Scaffold with a top bar.
- Header: `LocalScreenHeaderConfigCallback` + `ScreenHeaderConfig` (see HomeScreen) instead of a custom top bar.
  ```kotlin
  val headerCallback = LocalScreenHeaderConfigCallback.current
  LaunchedEffect(Unit) {
      headerCallback(ScreenHeaderConfig(title = "My Title", showSearchIcon = true, ...))
  }
  ```

## Component inventory — `composeModule` (reuse, never recreate)

**Regola vincolante: ogni nuovo componente grafico riusabile, colore semantico o palette DEVE finire qui, mai creato/duplicato ad-hoc in `androidApp/ui/screen/`.** Prima di scrivere un nuovo componente/colore/palette, cerca in questa tabella; se non esiste, aggiungilo al gruppo corretto invece di scriverlo nello Screen. La *scelta* di quale `Icons.*` passare a un componente esistente (es. `AppCategoryCard(icon: ImageVector?)`) resta normale responsabilità dello Screen/ViewModel: non va centralizzata di per sé.

Modulo Gradle separato (`:composeModule`, package `com.antcashmanager.compose.*`): solo componenti Compose puri + preview, organizzati per **uso** (non per tipo tecnico di widget), senza logica di business, Context, ViewModel o dipendenze da `androidApp`. Un componente che oggi riceveva un domain model o chiamava un util di business riceve invece parametri primitivi già calcolati dal chiamante (es. `formattedAmount: String`, `icon: ImageVector?`, `photoBitmap: ImageBitmap?`) — vedi gli Screen/ViewModel per come costruirli.

| Gruppo (package `compose.<gruppo>`) | Need | Use |
|---|---|---|
| `theme` | Colori / temi / tipografia | `AntCashManagerTheme`, `IncomeGreen`/`ExpenseRed`, `ColorScales`, `ThemeConstants`, `ThemeSwatches`, `rememberResponsiveTypography()`, Google Font Poppins (`Type.kt`) |
| `foundation` | Testo / icone / spaziatura base | `AppText`, `AppIcon`, `AppSpacer` (`VerticalSpacer`/`HorizontalSpacer`, `SpacingSize`), `TextLink`, `ScreenHeader`, `AppSwitch`, `AppRadioButton`, `AppSlider`, `AppListItem`, `AppDivider` |
| `actions` | Bottoni | `AppButton`, `ReorderButtons`, `VisibilityToggleButton` |
| `inputs` | Input / filtri | `AppTextField`, `AppUnitDropdown`, `AutocompleteTextField`, `SearchComponent`, `DateRangeFilter` (richiede `displayText: String` già calcolato — vedi `getRangeDisplayText` in `androidApp`) |
| `surfaces` | Card / contenitori | `AppCard`, `AppCardSectionHeader`, `AppCategoryCard` (parametri `name`/`icon: ImageVector?`/`colorValue`, non `Category`), `EqualHeightRow` + `equalHeightCell()` |
| `lists` | Righe di lista/selezione | `AppCategoryListItem`, `AppSelectionItemCard` (stesso pattern `icon: ImageVector?` di `AppCategoryCard`) |
| `display` | Presentazione dati | `MoneyText`/`BalanceText`/`TransactionAmountText`/`CompactMoneyText` (ricevono `formattedAmount: String` + `isNegative: Boolean`, non `amount: Double`), `TransactionIconBadge`, `ProfileAvatar` (riceve `photoBitmap: ImageBitmap?` già caricato, non `Profile`), `TransactionDetailsPane` (riceve `title`/`categoryAndTypeLabel`/`formattedAmount`/`isNoteValid`) |
| `feedback` | Dialog / stato / loading | `AppHelpDialog`, `HelpDialogContent`/`HelpButton`, `AppExitConfirmationDialog`, `AnalyticsConsentDialog`, `BlockingProgressDialog`, `AntEmptyState`, `AntErrorState`, `SkeletonLoader`, `TransactionSkeletonLoader` |
| `motion` | Animazioni riusabili | `AnimatedCard`, `AnimatedCounter`, `AnimatedListItem`, `FadeInOnAppear`, `SlideInOnAppear`, `AntSplashScreen`, `BouncingAnt`, `AntEasterEggAnimation`, `ShimmerGradientBackground` (rispettano `LocalReduceMotion`) |
| `navigation` | Navigazione laterale | `NavigationRailTablet`, `LeftSidebar` (riceve `List<NavItemUi>` — route/label/icon/onClick già risolti dal chiamante — e parametri profilo primitivi, non `BottomNavItem`/`Profile`; `onFooterTap` sostituisce il tap-counter interno, gestito da `NavGraph` con `SecretTapCounter`) |
| `layout` | Scaffolding responsive | `AntScreenScaffold`, `FoldableAwareLayout`, `rememberAdaptiveLayoutInfo()`, `LocalDisplayFeatures`, `isFoldVertical`/`isFoldHorizontal` |
| `decorative` | Effetti festivi (dicembre) | `FestiveOverlay` (param `dismissOnTap`), `SnowFall` (`FlakeShape.DOT`/`CRYSTAL`), `GiftBox`, `SantaPassing`, `drawSantaHat` (usato da `AppText`), `isFestiveSeason()`, `festiveHatLetterIndex()`, `FestiveVariant` |
| `locals` | CompositionLocal di presentazione | `LocalCurrencyFormat`, `LocalAmountsMasked` |

Demo / sezione segreta (restano in `androidApp`, non in `composeModule`): `SecretAnimationsScreen` (7 tap sulla versione nel drawer; replay di tutte le animazioni), `SecretTapCounter` (`ui/secret/`, stateful), `AppText(forceFestiveHat = true)` solo per la demo del cappello.

### Screen-specific composables (non in `ui/components/`, ma riusabili come pattern)

| Composable | File | Note |
|---|---|---|
| `IncomeExpenseRow` | `home/view/IncomeExpenseRow.kt` | Carte income/expense con `TrendBadge` opzionale (`incomeDeltaPercent`, `expenseDeltaPercent: Double?`) |
| `TrendBadge` | `home/view/IncomeExpenseRow.kt` | Chip colorato con icona freccia e delta% — `private`, usato dentro `IncomeExpenseRow` |
| `SpendingForecastCard` | `charts/view/ChartCards.kt` | Media 3 mesi + proiezione fine mese (attiva dal giorno 3 del mese) |
| `QuickStatsCard` | `charts/view/ChartCards.kt` | Statistiche giornaliere (max, avg, giorni tracciati) |
| `ChartsDetailsBottomSheet` | `charts/view/ChartsDetailsBottomSheet.kt` | Bottom sheet con breakdown categoria + `TrendDirection` reale |
| `SavingsRateCard` | `home/view/SavingsRateCard.kt` | Risparmio del periodo + tasso% + barra progresso vs goal. Visibile quando `totalIncome > 0`. Params: `savingsAmount`, `savingsRate`, `savingsGoalRate` |
| `BudgetEditDialog` | `categories/view/BudgetEditDialog.kt` | Dialog per impostare/aggiornare/eliminare il budget mensile di una categoria. Params: `categoryName`, `existingBudget`, `onConfirm`, `onDelete`, `onDismiss` |
| `DisplaySections` (`FormattingSection`, `PaymentTypeSection`, `OtherSection`, …) | `displaySettings/view/DisplaySections.kt` | Sezioni della schermata Display; `internal` perché usate da `DisplayContent` |
| `ProfilesSections` (`ActiveProfileHeader`, `ProfileItem`, `ProfileFormDialog`, `ColorSwatch`) | `profiles/view/ProfilesSections.kt` | Componenti Profili; `ProfilesContent` è la parte previewabile di `ProfilesScreen` |
| `SettingsDataSections` (`DataManagementSection`, `AutoBackupPathSection`, `SecuritySection`, …) | `dataManagement/view/SettingsDataSections.kt` | Sezioni Dati e backup; `SettingsDataContent` in `view/SettingsDataContent.kt` |
| `FunctionalityCategoryCard` | `functionalitylist/view/FunctionalityCategoryCard.kt` | Card categoria espandibile (chevron animato) per la schermata "App functionality"; sotto-voci solo informative |

Regenerate: `grep -rhoE "^(internal )?fun [A-Z]\w+\(" composeModule/src/main/kotlin/com/antcashmanager/compose | sort -u`

## Theme & spacing

- `MaterialTheme.colorScheme.*` / `MaterialTheme.typography.*` only. Semantic exceptions: `IncomeGreen`, `ExpenseRed` (`composeModule/.../compose/theme/Color.kt`). Never `Color(0x…)` or `fontSize = N.sp` in screens.
- Nuovo colore semantico o nuova palette (es. una lista di colori categorici riusata in più punti) → aggiunto in `composeModule/.../compose/theme/Color.kt`, mai `Color(0x…)` duplicato in più file. Un componente che mostra un'icona la espone come parametro `ImageVector`/`ImageVector?` (pattern già usato da `AppIcon`, `AppCategoryCard`): lo Screen/ViewModel sceglie liberamente quale `Icons.*` passare — non è una violazione, è un dato del chiamante.
- Spacing: 8 dp between items, 16 dp screen padding, 24 dp section breaks. `Arrangement.spacedBy(8.dp)` for card lists.
- Touch targets via `AppButton` / `clickable(indication = ripple())`.

## Previews

**REQUIRED for every `@Composable` — including root `*Screen` composables, `composeModule` components, and `screen/<feature>/view/`: 3 variants (Light, Dark, 2x font scale). This applies to ALL composables without exception (AGENTS.md §8).**

Every new `@Composable` created must include these 3 previews immediately:

```kotlin
@Preview(showBackground = true, name = "ComponentName - Light")
@Composable
private fun ComponentNameLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ComponentName(/* realistic sample args */)
    }
}

@Preview(showBackground = true, name = "ComponentName - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComponentNameDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ComponentName(/* realistic sample args */)
    }
}

@Preview(showBackground = true, name = "ComponentName - 2x", fontScale = 2.0f)
@Composable
private fun ComponentNameLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ComponentName(/* realistic sample args */)
    }
}
```

**Guidelines:**
- `showBackground = true` on all 3
- Dark uses `darkTheme = true, dynamicColor = false` (not `uiMode` inside theme)
- 2x uses `fontScale = 2.0f` in annotation; same light theme
- Function names: `<ComposableName><Variant>Preview`; all `private`
- Sample args always realistic (never empty `""`, `0`, or defaults that hide real behavior)

## Strings — 13 locales

`values/` + `values-{it,fr,de,es,hi,ja,ko,pl,ru,uk,zh,zh-rTW}`. `grep` first. Translatable → all 13 `strings.xml`; untranslatable (names, symbols, patterns) → only `values/untranslable.xml` with `translatable="false"` (AGENTS.md §11).

## Checklist

- [ ] `koinViewModel()`, `collectAsStateWithLifecycle()`, `viewModel::onEvent`; no repository/business logic
- [ ] Navigation via `NavigationExtensions` / `AppRoute`
- [ ] Reused inventory components; new pure-UI component only if none fits, placed in `composeModule/.../compose/<gruppo>/` (mai logica di business, Context o domain model nella firma)
- [ ] Nuovo componente riusabile/colore semantico/palette → aggiunto a `composeModule`, mai duplicato in `androidApp/ui/screen/` (la scelta di quale icona passare a un componente esistente resta nello Screen)
- [ ] Strings via `stringResource`, present in all 13 locales
- [ ] Colors/typography from `MaterialTheme`; spacing 8/16/24
- [ ] Previews Light+Dark+2x for **every** composable (components, `view/`, and stateless `*Screen`; `*Route` binders are exempt)
- [ ] Screen ≤ 400 lines; sub-composables in `view/`
- [ ] Imports clean, package matches directory
