# AGENTS.md — AntCashManager

Single source of rules for AI coding agents. Specialized agents in `.github/agents/` add layer-specific templates only; they never repeat what is here.

---

## 1. Git policy (zero exceptions)

- **Never** run `git add`, `git commit`, `git push` without explicit approval **in the current message**.
- Valid approval: `procedi`, `vai`, `sì`, `yes`, `commit`, `push`, `go ahead`. **Not** valid: `ok`, `looks good`, silence, approval from an earlier message.
- Before asking: show `git diff --stat`, list files, propose the commit message, report test/build result.
- Complete the whole task first; never commit partial work. Never commit to `main`.

## 2. Workflow — step by step (mandatory)

1. **Analyze** — `grep`/`rg` first, then `Read` only the files you will touch. Reuse existing code before writing new.
2. **Plan** — list the files to change, one line each. For multi-step tasks, state the steps and wait for confirmation.
3. **Implement one file at a time.** After each file: check imports and `package` match the directory.
4. **Verify light** — re-read only the edited region, not the whole file. Compile **once per logical group** with `compileFullDebugKotlin`, not after every edit.
5. **Confirm** — summarize what changed and stop; wait before the next step of a multi-step task.
   For feature UI: launch the app, verify the golden path visually, confirm edge cases.
   Then update `docs/APP_SPEC.md`: mark `[DONE]`, bump the version header.
   If you added UI components: update the inventory in `.github/agents/agent-compose-ui.agent.md`.

## 3. Token discipline

- Do not re-read a file you just wrote or edited.
- Gradle output: always `2>&1 | tail -30`. Never paste full logs.
- Run targeted tests (`--tests "*ClassName*"`), not the whole suite, unless asked.
- In replies show the relevant diff, never whole files.
- Do not spawn subagents, write summary/README/report files, or add docs unless asked.
- Do not narrate what you are about to do; do it, then report the outcome.

## 4. Architecture

```
Presentation (androidApp)  →  Domain (shared/commonMain)  →  Data (shared/androidMain)
```
- Package-by-feature. Domain is pure Kotlin: no Android imports in `commonMain`.
- **KMP scope: Android only.** iOS is out of scope — do not create `iosMain`, iOS targets, or `expect/actual` for iOS. Keep `commonMain` platform-free so iOS can be added later.
- Reference features: `ui/screen/home`, `ui/screen/categories`, `ui/screen/settings`.
- **Widget** (`ui/widget/`, Glance): leggono i dati solo tramite use case (ottenuti da Koin via `WidgetDependencies`), mai dai repository.

## 5. Commands

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64      # required, build fails without it
./gradlew :androidApp:compileFullDebugKotlin 2>&1 | tail -30      # fast check
./gradlew :androidApp:testFullDebugUnitTest --tests "*HomeViewModel*" 2>&1 | tail -30
./gradlew :shared:testAndroidHostTest 2>&1 | tail -30
./gradlew :androidApp:assembleDebug 2>&1 | tail -30               # end of task only
```
Flavors: `full` / `lite` (dimension `variant`). Use `Full` in task names.

**ktlint (non è un gate):** `./gradlew :androidApp:ktlintCheck` fallisce con violazioni pre-esistenti. Non è eseguito in CI e `androidApp/config/ktlint/baseline.xml` non è collegato al build. Non introdurre nuove violazioni nei file toccati, ma non usarlo come criterio di merge finché non è portato a verde (lavoro separato).

## 6. UseCase (domain)

Base classes in `architectureModule/src/main/kotlin/.../domain/usecase/base/`:

| Params | Flow | Base class | Implement |
|---|---|---|---|
| yes | no | `UseCase<P, R>` | `suspend fun execute(params: P): R` |
| no | no | `NoParamsUseCase<R>` | `suspend fun execute(): R` |
| yes | yes | `ObservableUseCase<P, R>` | `fun execute(params: P): Flow<R>` |
| no | yes | `NoParamsObservableUseCase<R>` | `fun execute(): Flow<R>` |

- `execute()` returns the **raw** `R` and may throw. `invoke()` (final) wraps it in `Result<R>`, runs on the injected dispatcher, preserves `CancellationException`, logs via Kermit. **Never** return `Result` from `execute()` (double wrap), never override `invoke()`.
- Constructor: `dispatcher: CoroutineDispatcher = Dispatchers.Default` (no `Dispatchers.IO` in `commonMain`).
- Domain exceptions: sealed classes in `domain/exception/` only.
- Settings get/set: use generic `GetSettingUseCase<T>` / `SetSettingUseCase<T>` registered in DI with a lambda — do not create per-setting classes.
- Aggregatore ammesso: `SettingsUseCasesProvider` (`shared/.../domain/usecase/settings/provider/`) raggruppa gli use case delle impostazioni per `SettingsViewModel`. Non aggiungere altri aggregatori di use case senza un motivo analogo.
- Max 250 lines, KDoc on the class.
- Location: domain use cases live in `shared/src/commonMain/.../domain/usecase/<feature>/` (one folder per feature: `transaction`, `category`, `profile`, `settings`, `receipt`, `feedback`). Never in the `usecase/` root. `*Params` classes sit next to their use case.
- Every use case takes `dispatcher` as the last constructor parameter (default `Dispatchers.Default`), including those without I/O, so the constructor shape is uniform. Use cases that need Android-only dependencies (backup, Google Drive, profile photos) live in `androidApp/src/main/kotlin/.../android/domain/usecase/` and use the same base classes.

## 7. ViewModel — UDF (presentation)

All ViewModels extend `AndroidBaseViewModel<E, S>` from `androidApp/src/main/kotlin/.../android/ui/base/` (`E` = `<Feature>Event : UIEvent`, `S` = `<Feature>State : UIState`). `UIEvent`/`UIState` come from `:architectureModule`.

- **Public entry point: `emitEvent(event: E)`** (final, non-suspend, thread-safe). Enqueues into `Channel<E>`.
- **Internal routing: `override fun handleEvent(event: E)`** — implement with a `when` that delegates to **private** methods. No other public mutators.
- **Un solo state**: la UI legge solo `state`. Nessuna proprietà pubblica di tipo `Flow`/`StateFlow`/`SharedFlow` oltre a `state`, né accessori di compatibilità. Gli effetti one-shot passano dallo state (es. `pendingShareText` consumato con un evento).
- State: `_state` is a `protected MutableStateFlow` declared in the base class; the ViewModel exposes `val state: StateFlow<...>` and updates it with `_state.update { it.copy(...) }` only (never `_state.value = ...`). Reactive sources: `combine(...)` + `stateIn(viewModelScope, WhileSubscribed(5_000), default)`. A ViewModel that overrides `state` this way (e.g. `DisplayViewModel`, `SettingsViewModel`, `TransactionsViewModel`, `NavSettingsViewModel`) does **not** write to `_state`: its `_state` stays unused.
- Results: `useCase(p).handleError { err -> _state.update { it.copy(errorState = err) } }` (returns value or `null`). For `Flow<Result<R>>`: `.onSuccess { } .onFailure { if (it is CancellationException) throw it; logError(...) }`.
- Logging: `logDebug/logInfo/logWarn/logError` from the base (tag is automatic). Never `Log`, `println`, or a manual `TAG`.
- Dependencies: business data through **UseCases**. **Documented exceptions:** (1) `SettingsRepository` may be injected directly **only** to read preference flows / write preferences in `viewModelScope.launch`; (2) cross-cutting `AnalyticsManager` and the trackers (`ErrorTracker`, `PerformanceTracker`, `EngagementTracker`, `SegmentationTracker`, `ProfileTracker`) may be injected directly. No other repository or service in a ViewModel. No `Context`.
- `activeJob?.cancel()` for restartable operations. State class ≤ 100 lines, in `<Feature>State.kt`, no `typealias`.

## 8. Screen (Compose)

```kotlin
@Composable
fun FeatureScreen(navController: NavController, modifier: Modifier = Modifier) {
    val viewModel: FeatureViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    FeatureContent(state = state, onEvent = viewModel::emitEvent, navController = navController, modifier = modifier)
}
```
- UI reads `state`, calls `onEvent(...)` mapped to `viewModel::emitEvent`. Nessun `viewModel.<flow>.collectAs...`: solo `viewModel.state`. Zero repository access, zero business logic.
- Navigation only via `navigation/NavigationExtensions.kt` (`navigateToHome()`, `navigateToAddTransaction()`, `safePopBackStack()`, …) and `AppRoute` — never string literals.
- Root-only exception: `AntCashManagerNavHost` may inject `SettingsRepository` via Koin for global display prefs.
- Colors/typography from `MaterialTheme`. Only allowed semantic colors outside it: `IncomeGreen`/`ExpenseRed` (`composeModule/.../compose/theme/Color.kt`). Spacing 8/16/24 dp.
- Card affiancate: sempre `EqualHeightRow` + `equalHeightCell()` (`composeModule/.../compose/surfaces/`), gutter `SpacingSize.MD`. Pulsanti affiancati: stessa altezza da `appButtonTouchTargetHeight()`.
- Reuse `composeModule` (componenti UI puri, organizzati per uso: `theme/foundation/actions/inputs/surfaces/lists/display/feedback/motion/navigation/layout/decorative`; inventory in `agent-compose-ui.agent.md`). Nessuna logica di business o dipendenza da Context/ViewModel/Screen: i componenti ricevono solo valori primitivi/già calcolati.
- **MANDATORY — ogni nuovo componente grafico riusabile, colore semantico o palette va aggiunto a `composeModule`** (gruppo corretto), mai creato/duplicato direttamente in `androidApp/ui/screen/`. Vietato: (a) duplicare in più file la stessa lista/palette di colori o icone, (b) hardcodare un `Color(0x...)` che ha già un equivalente semantico in `composeModule/theme` (es. `IncomeGreen`/`ExpenseRed`). La *scelta* di quale `Icons.*` passare a un componente esistente (es. `AppCategoryCard(icon: ImageVector?)`, `AppListItem(leadingIcon = ...)`) resta normale responsabilità dello Screen/ViewModel: non è una violazione, è il dato del chiamante.
- **MANDATORY — every new `@Composable` (including root `*Screen` composables, `composeModule` components, and `screen/<feature>/view/`) must include 3 `@Preview` variants immediately: Light, Dark (`uiMode = Configuration.UI_MODE_NIGHT_YES`, `darkTheme = true`), and 2× font scale (`fontScale = 2.0f`).** See `.github/agents/agent-compose-ui.agent.md` for the exact template.
- **Route + Screen (root `*Screen`):** la root che ottiene il ViewModel da `koinViewModel()` è un `XRoute` (solo binding Koin, nessuna UI, quindi senza preview). La schermata è `XScreen(state, onEvent, navController, modifier)`, stateless, con i 3 `@Preview`. `NavGraph` chiama `XRoute`. Lo stesso vale per i composable non-Screen che usano `koinViewModel()` (es. `TransactionDetailsDialog`). Esclusioni tecniche, senza preview: `NavGraph` (`AntCashManagerNavHost`), i composable Glance in `ui/widget/`, i file del tema (`Theme.kt`, `Color.kt`, `ResponsiveTypography.kt`, `ThemeManager.kt`), e gli helper `@Composable` che restituiscono stringhe senza UI (`translateCategory` in `util/CategoryTranslation.kt`, `translateWeekday` in `util/WeekdayTranslation.kt`).

## 9. Feature layout & limits

```
ui/screen/<feature>/
  <Feature>Screen.kt   ≤ 400 lines     <Feature>ViewModel.kt  (no line limit)
  <Feature>State.kt    ≤ 100           <Feature>Event.kt      (sealed)
  <Feature>Constant.kt (shared consts) model/  view/ (sub-composables)
```

## 10. DI (Koin) — `androidApp/.../di/AppModule.kt`

- Il modulo `shared` registra da sé i propri binding: `sharedDataModule` (database, repository, manager, validator) e `sharedUseCaseModule` (use case di shared), in `shared/src/androidMain/.../di/SharedModules.kt`. `AppModule` registra solo le dipendenze di piattaforma e i use case che le richiedono, e include i moduli di shared in `appModules`.

`dataModule` (Room, repositories, services) · `useCaseModule` (`factory { }`) · `presentationModule` (`viewModel { }` / `viewModelOf(::X)`; parameterized: `viewModel { (id: Long?) -> ... }`). Register every new UseCase and ViewModel.

## 11. Localization — 13 locales

`values/` (en) + `values-{it,fr,de,es,hi,ja,ko,pl,ru,uk,zh,zh-rTW}/strings.xml`. Every user string via `stringResource(R.string.key)`.

1. `grep -rn "candidate_key\|Candidate text" androidApp/src/main/res/values*/` — reuse if it exists; never create semantic duplicates.
2. **Untranslatable** value (proper noun, symbol, format pattern): add **once** to `values/untranslable.xml` with `translatable="false"`. Never copy it into the locale files (duplicate resource → merge error).
3. **Translatable** text: add a translated value to **all 13** `strings.xml`.
4. Key naming: `<screen>_<component>_<description>`.

## 12. Testing

| Scope | Source set | Base class / helpers |
|---|---|---|
| ViewModel, Android host | `androidApp/src/test/kotlin` | `BaseUnitTest` → `runViewModelTest { }`, `testDispatcher`, `advanceUntilIdle()` |
| UseCase / domain | `shared/src/commonTest/kotlin` | `BaseUseCaseTest` → `runUnitTest { }`; `TestDataBuilder` |
| UseCase / domain (shared) | `shared/src/commonTest/kotlin` | `BaseUseCaseTest` → `runUnitTest { }`, `kotlin.test`, MockK |
| Repository / data | `shared/src/androidHostTest/kotlin` | JUnit4 + MockK |
| Instrumentation (incl. Compose component) | `androidApp/src/androidTest/kotlin` | `AndroidJUnit4`, `createAndroidComposeRule`; Robolectric allowed here only |

- **MockK only** (`mockk`, `every`, `coEvery`, `coVerify`). Mockito/PowerMock/EasyMock forbidden. No Fake repository/service classes anywhere: mock the repository/service directly, backing reactive getters with a locally-held `MutableStateFlow` where stateful behaviour is needed.
- Never `Dispatchers.setMain`, `StandardTestDispatcher()`, or `runTest` by hand in `androidApp` tests — the base classes do it.
- No Robolectric, Room, DataStore, `Context`, file I/O in `src/test`.
- Naming: `method_shouldExpectedBehavior_whenCondition`, **no backticks**. Keep the original intent when updating a test.
- Test ViewModels through `viewModel.emitEvent(Event.X)` + `advanceUntilIdle()`, then assert `state.value`.

## 13. Analytics & protected files

- Log only events whitelisted in `analytics/`; never user content (notes, amounts, payees).
- Domain exception messages (`domain/exception/`, `domain/validation/`) never carry user input or extracted text: keep only codes, ids or exception types. `UseCase.invoke` logs the throwable, so a message with user content would leak through logs.
- Never modify: `build/`, `.gradle/`, `.idea/`, `*.jks`, `google-services.json`, `local.properties`, `secrets.properties`.

## 14. Navigation

- **Routes**: `AppRoute` sealed class — `BottomRoute` (Home, Charts, Transactions, Categories, Settings), `SettingsRoute` (Main, Display, DataManagement, Profiles), `TransactionRoute` (Add with optional `?transactionId={id}`, ReceiptScan). Never string literals in composables.
- **Type-safe functions**: always in `NavigationExtensions.kt` — `navigateToHome()`, `navigateToCharts()`, `navigateToTransactions()`, `navigateToCategories()`, `navigateToDisplaySettings()`, `navigateToDataManagement()`, `navigateToReceiptScan()`, `navigateToAddTransaction()`, `navigateToEditTransaction(id: Long)`, `safePopBackStack()`.
- **Bottom tab navigation**: `navigateToBottomTab(route)` — popUpTo startDestination, saveState=true, restoreState=true, launchSingleTop=true.
- **Sub-screen navigation** (Display, DataManagement, Profiles, AddTransaction, ReceiptScan): `navigateToSettings(route)` or `navigateToTransaction(route)` — launchSingleTop only, NO saveState/restoreState.
- **`isSubScreen()`**: hides top/bottom bar for `add_transaction`, `receipt_scan`, `display`, `settings_data`, `profiles`. Add any new full-screen sub-screen here.
- **Back**: always `safePopBackStack()` — checks `previousBackStackEntry` before pop. Never call `navController.popBackStack()` directly.
- **Tutorial**: is a Reveal spotlight overlay — not a route. Activated via `TutorialViewModel.emitEvent(TutorialEvent.StartTutorial/ForceStartTutorial)` from `NavGraph.kt`. Never add a tutorial route.
- **New screen checklist**: (1) add route in `AppRoute.kt`, (2) add function in `NavigationExtensions.kt`, (3) register `composable()` in `NavGraph.kt`, (4) update `isSubScreen()` / `isSettingsRoute()` if sub-screen, (5) update `docs/navigation-flow.drawio`.
- **Visual schema**: `docs/navigation-flow.drawio` — update on every new screen added.
