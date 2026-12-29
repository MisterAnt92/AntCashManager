# AntCashManager — App Spec

## Versione corrente: v1.9.8  
_Aggiornato: 2026-12-29_

---

## SDD Process

Seguire questo ciclo per ogni nuova feature:

1. Scegli una feature `[PLANNED]` da questa spec
2. Pianifica in plan mode (questo file + agenti in `.github/agents/`)
3. Implementa step-by-step — compile check a ogni gruppo logico (`compileFullDebugKotlin`)
4. Verifica visiva nell'app reale: golden path + edge case
5. Segna `[DONE]` in questa spec e incrementa la versione header
6. Ogni componente grafico, colore o icona nuovo introdotto dalla feature deve essere in `composeModule` (mai creato ad-hoc nello Screen) con i 3 `@Preview` (Light/Dark/2x), **prima** di marcare `[DONE]`; aggiorna l'inventario in `.github/agents/agent-compose-ui.agent.md`

---

## Core features

- `[DONE]` CRUD transazioni (tipo, importo, categoria, payee, location, note, tag, ricorrenza, buoni pasto)
- `[DONE]` Multi-profilo con avatar, colore, condivisione transazioni
- `[DONE]` Categorie per profilo (default + personalizzate, nascoste, riordinabili, non-nascondibili default, ripristino default)
- `[DONE]` Receipt scan OCR (ML Kit, 3 step: capture → processing → review)
- `[DONE]` Backup/Restore locale + Google Drive (AES-GCM v4, WorkManager, frequenze configurabili)
- `[DONE]` 14 lingue (en, it, fr, de, es, hi, ja, ko, pl, ru, uk, zh, zh-rTW)
- `[DONE]` Material You (dynamic color), multi-tema (light/dark/system), accessibilità
- `[DONE]` Foldable support (split-pane Home/Transactions/Categories) + tablet grid layouts
- `[DONE]` Saldo Reale: valore storico inserito manualmente (globale, non per-profilo), Room entity `real_balance_entries` (v17→v18), `RealBalanceRepository`, 4 UseCase (Get latest/history, Set, Delete all), card Home cliccabile → schermata `ui.screen.home.totalAmount` (riepilogo saldo totale sincronizzato col filtro data di Home, input/salvataggio, differenza, statistiche storiche), toggle on/off su Home card e in Impostazioni → Visualizzazione, 13 locale
- `[DONE]` Widget per saldo rapido
- `[DONE]` "App functionality": elenco informativo delle funzioni dell'app per categoria, raggiunto dalla sidebar (`ui/screen/functionalitylist/`)
- `[DONE]` Rimosso il tutorial Reveal-spotlight; al primo avvio (o per chi aggiorna senza transazioni) una dialog one-shot chiede se visualizzare "App functionality" (`ui/screen/functionalityPrompt/`, flag `has_seen_functionality_prompt`)
- `[DONE]` Trick natalizio (1–31 dicembre): overlay casuale ad ogni avvio a freddo tra neve bianca, cristalli di ghiaccio rotanti, regalo che si apre e Babbo Natale che attraversa con il sacco dei doni; cappellino di Babbo Natale su una lettera di alcuni `AppText` senza cifre (40% sui titoli, 10% sul resto); a dicembre il dialog dei ringraziamenti (card Versione nelle Impostazioni, Home, drawer) riproduce una variante casuale all'apertura

---

## Analytics & comparison

- `[DONE]` Firebase Analytics con whitelist eventi + GDPR consent
- `[DONE]` SpendingForecastCard: media 3 mesi + proiezione fine mese (attiva dal 3° giorno)
- `[DONE]` Period comparison: delta% income/expense + TrendDirection reale (UP/DOWN/NEUTRAL, soglia 5%)
- `[DONE]` TrendBadge su IncomeExpenseRow (chip colorato con freccia + percentuale)
- `[DONE]` TrendBadge enhancement: valore assoluto delta + animazione `animateContentSize` + contentDescription accessibilità
- `[DONE]` Savings rate / obiettivi: SavingsRateCard + HomeState (savingsRate, savingsAmount, savingsGoalRate) + SettingsRepository.getSavingsGoalRate()
- `[DONE]` Budget per categoria: Room entity (v15→v16), CategoryBudgetRepository, 3 UseCase (Get/Set/Delete), UI wallet chip + LinearProgressIndicator su CategoryItem, BudgetEditDialog, 14 locale
- `[PLANNED]` Analytics eventi trend/budget (whitelist in `AnalyticsConstants`)

---

## Settings & display

- `[DONE]` Display settings: tema, lingua, font scale, reduce motion, high contrast
- `[DONE]` Material You toggle (dynamic color)
- `[DONE]` Mask amounts (privacy)
- `[DONE]` Transaction icon display (trend / category / none)
- `[DONE]` Payment type breakdown toggle
- `[DONE]` Quick insights card toggle
- `[DONE]` Sezione segreta "Animazioni": 7 tap consecutivi (pausa max 2 s) sulla versione nel footer del drawer aprono una schermata con pulsanti per riprodurre neve, cristalli, regalo, Babbo Natale, easter egg, splash, caricamento e il cappello di prova
- `[PLANNED]` Savings goal rate setting (default 20%)

---

## Data & sicurezza

- `[DONE]` Encryption AES-GCM per note/payee sensibili
- `[DONE]` Encrypted search (load-decrypt-filter in-memory quando encryption ON)
- `[DONE]` Database Room v9→v10 migration
- `[DONE]` Database migration v15→v16 (category_budgets table)
- `[DONE]` "Importa dati con AI": sezione in Gestione Dati che scarica un file JSON con la struttura dati (campi, istruzioni, esempi) da fornire a un assistente AI esterno, che genera un file importabile da "Ripristina backup"

---

## Note architetturali

- KMP Android-only: `commonMain` (domain, pure Kotlin), `androidMain` (Room/DataStore), `androidApp` (UI/Compose)
- Tutti i ViewModel seguono il pattern UDF: `AndroidBaseViewModel<E,S>`, `emitEvent()`, `handleEvent()`
- Navigazione type-safe via `AppRoute` + `NavigationExtensions.kt`
- DI Koin: `dataModule` / `useCaseModule` / `presentationModule`
- Testing: MockK only, `BaseUnitTest`, `BaseUseCaseTest`, `FakeXxxRepository`

---

- `[DONE]` Eccezioni architetturali chiuse: root `*Screen` come `XRoute` + `XScreen` stateless con preview; manager di `addImport` sostituiti da use case e da `AddTransactionFormLogic`; `*Screen.kt` in `view/` sotto 400 righe; `MainActivity` con preview. Restano esclusioni tecniche (NavGraph, Glance, tema).
- `[DONE]` Allineamento architettura: scope di processo iniettato (Koin `appScope`), `SharingStarted.WhileSubscribed` nei flussi di preferenza, rilancio di `CancellationException` nei catch, job tracciati per backup e ripristino, `safePopBackStack` ovunque, Screen oltre 400 righe spezzate in `view/`, preview Light/Dark/2x sui composable UI (eccezione: Screen root che usano Koin, vedi AGENTS §8).

## Navigation & UX flows

- Schema draw.io completo: [`docs/navigation-flow.drawio`](navigation-flow.drawio) — aggiornare ad ogni nuova schermata
- Bottom tabs (phone): Home · Charts (opt) · Transactions
- Bottom tabs (tablet/foldable rail): Home · Charts (opt) · Transactions · Categories · Settings
- Phone: Categories + Settings accessibili via LeftSidebar (hamburger menu)
- Sub-screens (nessun top/bottom bar): AddTransaction, ReceiptScan, Display, DataManagement, Profiles
- Functionality prompt: dialog one-shot al primo avvio (non route), gestita da FunctionalityPromptViewModel in NavGraph.kt; rimanda a FunctionalityRoute.List
- TransactionDetails: dialog inline (non route separata), usato da Home e Transactions
- Back: `safePopBackStack()` — BackHandler priority: sidebar close > exit dialog > popBackStack
- Deep links registrati: home, transactions, categories
- Navigazione type-safe: `AppRoute` + `NavigationExtensions.kt` — mai string literals
