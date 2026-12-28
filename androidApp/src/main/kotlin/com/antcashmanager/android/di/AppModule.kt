package com.antcashmanager.android.di

import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.EngagementTracker
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.analytics.tracker.ProfileTracker
import com.antcashmanager.android.analytics.tracker.SegmentationTracker
import com.antcashmanager.android.analytics.tracker.SessionTracker
import com.antcashmanager.android.data.backup.BackupService
import com.antcashmanager.android.data.receipt.MlKitReceiptOcrService
import com.antcashmanager.android.data.repository.AndroidDebugDataRepository
import com.antcashmanager.android.data.repository.AndroidFeedbackRepository
import com.antcashmanager.android.navigation.NavSettingsViewModel
import com.antcashmanager.android.ui.screen.categories.CategoriesViewModel
import com.antcashmanager.android.ui.screen.charts.ChartsViewModel
import com.antcashmanager.android.ui.screen.home.HomeViewModel
import com.antcashmanager.android.ui.screen.home.transactionDetail.TransactionDetailsViewModel
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanViewModel
import com.antcashmanager.android.ui.screen.settings.SettingsViewModel
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataViewModel
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayViewModel
import com.antcashmanager.android.ui.screen.settings.profiles.ProfilesViewModel
import com.antcashmanager.android.ui.screen.transactions.TransactionsViewModel
import com.antcashmanager.android.ui.screen.transactions.addImport.AddTransactionViewModel
import com.antcashmanager.android.ui.screen.transactions.addImport.manager.SuggestionsManager
import com.antcashmanager.android.ui.screen.transactions.addImport.manager.TransactionLoadManager
import com.antcashmanager.android.ui.screen.transactions.addImport.manager.TransactionSubmitManager
import com.antcashmanager.android.ui.screen.tutorial.TutorialViewModel
import com.antcashmanager.android.ui.theme.ThemeViewModel
import com.antcashmanager.android.ui.widget.GlanceWidgetUpdateNotifier
import com.antcashmanager.android.util.ProfilePhotoStorage
import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.data.local.AppDatabase
import com.antcashmanager.data.local.DatabaseProvider
import com.antcashmanager.data.manager.ProfileManagerImpl
import com.antcashmanager.data.repository.CategoryBudgetRepositoryImpl
import com.antcashmanager.data.repository.CategoryRepositoryImpl
import com.antcashmanager.data.repository.ProfileRepositoryImpl
import com.antcashmanager.data.repository.SettingsRepositoryImpl
import com.antcashmanager.data.repository.TransactionRepositoryImpl
import com.antcashmanager.data.security.LocalDataCipherImpl
import com.antcashmanager.domain.manager.ProfileManager
import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.repository.CategoryBudgetRepository
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.DebugDataRepository
import com.antcashmanager.domain.repository.FeedbackRepository
import com.antcashmanager.domain.repository.ProfileRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.security.LocalDataCipher
import com.antcashmanager.domain.service.ReceiptOcrService
import com.antcashmanager.domain.service.WidgetUpdateNotifier
import com.antcashmanager.domain.usecase.SendFeedbackEmailUseCase
import com.antcashmanager.domain.usecase.ShareTransactionUseCase
import com.antcashmanager.domain.usecase.category.DeleteCategoryBudgetUseCase
import com.antcashmanager.domain.usecase.category.DeleteCategoryUseCase
import com.antcashmanager.domain.usecase.category.EnsureDefaultCategoriesUseCase
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.category.GetCategoryBudgetsUseCase
import com.antcashmanager.domain.usecase.category.InsertCategoryUseCase
import com.antcashmanager.domain.usecase.category.RestoreDefaultCategoriesUseCase
import com.antcashmanager.domain.usecase.category.SetCategoryBudgetUseCase
import com.antcashmanager.domain.usecase.category.UpdateCategoryUseCase
import com.antcashmanager.domain.usecase.profile.CreateProfileUseCase
import com.antcashmanager.domain.usecase.profile.DeleteProfileUseCase
import com.antcashmanager.domain.usecase.profile.GetActiveProfileUseCase
import com.antcashmanager.domain.usecase.profile.GetProfileByIdUseCase
import com.antcashmanager.domain.usecase.profile.GetProfilesUseCase
import com.antcashmanager.domain.usecase.profile.SwitchProfileUseCase
import com.antcashmanager.domain.usecase.profile.UpdateProfileUseCase
import com.antcashmanager.domain.usecase.receipt.CreateTransactionFromReceiptUseCase
import com.antcashmanager.domain.usecase.receipt.ScanReceiptUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.ImportDebugDataUseCase
import com.antcashmanager.domain.usecase.settings.ResetAllPreferencesUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SettingsUseCasesProvider
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import com.antcashmanager.domain.usecase.category.DeleteAllCategoriesUseCase
import com.antcashmanager.android.domain.usecase.backup.CreateBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.RestoreBackupUseCase
import com.antcashmanager.android.domain.usecase.drive.AuthorizeDriveUseCase
import com.antcashmanager.android.domain.usecase.drive.CompleteDriveConsentUseCase
import com.antcashmanager.android.domain.usecase.drive.DisconnectDriveUseCase
import com.antcashmanager.android.domain.usecase.drive.IsDriveAvailableUseCase
import com.antcashmanager.android.domain.usecase.drive.IsDriveConnectedUseCase
import com.antcashmanager.android.domain.usecase.profile.DeleteProfilePhotoUseCase
import com.antcashmanager.android.domain.usecase.backup.CancelAutoBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.ScheduleAutoBackupUseCase
import com.antcashmanager.android.domain.usecase.profile.SaveProfilePhotoUseCase
import com.antcashmanager.android.domain.usecase.widget.LoadWidgetSettingsUseCase
import com.antcashmanager.android.domain.usecase.widget.NotifyWidgetsTransactionsChangedUseCase
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetMealVoucherSummaryUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionByIdUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsByDateRangeUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.SyncTransactionCategoriesUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import com.antcashmanager.domain.validation.TransactionValidator
import com.antcashmanager.domain.validation.TransactionValidatorImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

// ─────────────────────────────────────────────────────────────────────────────
// Data Layer
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Modulo Koin per il Data Layer:
 * - Database Room
 * - LocalDataCipher
 * - Repository (TransactionRepository, SettingsRepository, CategoryRepository)
 * - AnalyticsManager
 * - Servizi (MlKitReceiptOcrService)
 */
val dataModule =
    module {
        single { DatabaseProvider.getDatabase(androidApplication()) }
        single<LocalDataCipher> { LocalDataCipherImpl(androidApplication()) }
        single<WidgetUpdateNotifier> { GlanceWidgetUpdateNotifier(androidApplication()) }
        single<ProfileRepository> {
            ProfileRepositoryImpl(
                profileDao = get<AppDatabase>().profileDao(),
            )
        }
        single<ProfileManager> { ProfileManagerImpl(get()) }
        single<TransactionRepository> {
            TransactionRepositoryImpl(
                transactionDao = get<AppDatabase>().transactionDao(),
                localDataCipher = get(),
                profileManager = get(),
                widgetUpdateNotifier = get(),
            )
        }
        single<SettingsRepository> { SettingsRepositoryImpl(androidApplication(), get()) }
        single { ProfilePhotoStorage(androidApplication()) }
        single { AutoBackupScheduler(androidApplication()) }
        single<CategoryRepository> {
            CategoryRepositoryImpl(
                categoryDao = get<AppDatabase>().categoryDao(),
                profileManager = get(),
            )
        }
        single<CategoryBudgetRepository> {
            CategoryBudgetRepositoryImpl(dao = get<AppDatabase>().categoryBudgetDao())
        }
        single { AnalyticsManager(androidApplication()) }
        single<FeedbackRepository> { AndroidFeedbackRepository(androidApplication()) }
        single<DebugDataRepository> {
            AndroidDebugDataRepository(
                context = androidApplication(),
                deleteAllTransactionsUseCase = get(),
                insertTransactionUseCase = get(),
            )
        }

        // PHASE 2: Performance & Session & Error Tracking
        single { PerformanceTracker(get<AnalyticsManager>()) }
        single { SessionTracker(get<AnalyticsManager>()) }
        single { ErrorTracker(get<AnalyticsManager>()) }

        // PHASE 3: Advanced Analytics (Segmentation & Engagement)
        single { SegmentationTracker(get<AnalyticsManager>()) }
        single { EngagementTracker(get<AnalyticsManager>()) }
        single { ProfileTracker(get<AnalyticsManager>()) }

        single {
            BackupService(
                transactionRepository = get(),
                categoryRepository = get(),
                settingsRepository = get(),
                widgetUpdateNotifier = get(),
            )
        }
        factory<ReceiptOcrService> { MlKitReceiptOcrService() }

        // ─────────────────────────────────────────────────────────────────────────────
        // WEEK 3: KMP READINESS - DOMAIN VALIDATION & PREFERENCES STORAGE
        // ─────────────────────────────────────────────────────────────────────────────

        // Domain validation for transactions
        single<TransactionValidator> { TransactionValidatorImpl() }
    }

val useCaseModule =
    module {
        factory { GetTransactionsUseCase(transactionRepository = get()) }
        factory { GetTransactionsByDateRangeUseCase(transactionRepository = get()) }
        factory { GetTransactionSuggestionsUseCase(repository = get(), settingsRepository = get()) }
        factory { InsertTransactionUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
        factory { UpdateTransactionUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
        factory { DeleteTransactionUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
        factory { DeleteAllTransactionsUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
        factory { DeleteAllCategoriesUseCase(categoryRepository = get()) }
        factory { LoadWidgetSettingsUseCase(settingsRepository = get()) }
        factory { NotifyWidgetsTransactionsChangedUseCase(widgetUpdateNotifier = get()) }
        factory { ScheduleAutoBackupUseCase(autoBackupScheduler = get()) }
        factory { CancelAutoBackupUseCase(autoBackupScheduler = get()) }
        factory { CreateBackupUseCase(backupService = get()) }
        factory { RestoreBackupUseCase(backupService = get()) }
        factory { IsDriveAvailableUseCase(driveBackupGateway = get()) }
        factory { IsDriveConnectedUseCase(driveBackupGateway = get()) }
        factory { AuthorizeDriveUseCase(driveBackupGateway = get()) }
        factory { CompleteDriveConsentUseCase(driveBackupGateway = get()) }
        factory { DisconnectDriveUseCase(driveBackupGateway = get()) }
        factory { SaveProfilePhotoUseCase(profilePhotoStorage = get()) }
        factory { DeleteProfilePhotoUseCase(profilePhotoStorage = get()) }
        factory { FilterTransactionsUseCase() }
        factory { SyncTransactionCategoriesUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
        factory { GetTransactionByIdUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
        factory { GetMealVoucherSummaryUseCase() }

        factory { GetCategoriesUseCase(categoryRepository = get()) }
        factory { InsertCategoryUseCase(categoryRepository = get(), dispatcher = Dispatchers.IO) }
        factory { UpdateCategoryUseCase(categoryRepository = get(), dispatcher = Dispatchers.IO) }
        factory { DeleteCategoryUseCase(categoryRepository = get(), dispatcher = Dispatchers.IO) }
        factory { EnsureDefaultCategoriesUseCase(categoryRepository = get()) }
        factory { RestoreDefaultCategoriesUseCase(categoryRepository = get()) }
        factory { GetCategoryBudgetsUseCase(repository = get()) }
        factory { SetCategoryBudgetUseCase(repository = get()) }
        factory { DeleteCategoryBudgetUseCase(repository = get()) }

        // Profile use cases
        factory { GetProfilesUseCase(profileRepository = get()) }
        factory { GetActiveProfileUseCase(profileRepository = get()) }
        factory { GetProfileByIdUseCase(profileRepository = get()) }
        factory {
            CreateProfileUseCase(
                profileRepository = get(),
                categoryRepository = get(),
                dispatcher = Dispatchers.IO,
            )
        }
        factory { UpdateProfileUseCase(profileRepository = get(), dispatcher = Dispatchers.IO) }
        factory {
            DeleteProfileUseCase(
                profileRepository = get(),
                transactionRepository = get(),
                categoryRepository = get(),
                profileManager = get(),
                dispatcher = Dispatchers.IO,
            )
        }
        factory { SwitchProfileUseCase(profileManager = get()) }

        // ─────────────────────────────────────────────────────────────────────────────
        // GENERIC SETTINGS USE CASES (Consolidation: reduces 33 boilerplate → 2 generics)
        // ─────────────────────────────────────────────────────────────────────────────
        // Pattern: GetSettingUseCase<T> + SetSettingUseCase<T> replace 33 individual classes
        // Impact: Removes 1000+ lines of boilerplate, simplifies DI registration
        //
        // Previously: one class per setting (removed).
        // Now:
        //   factory<GetSettingUseCase<String>> { GetSettingUseCase(getter = { get<SettingsRepository>().getTheme() }) }
        //   factory<SetSettingUseCase<String>> { SetSettingUseCase(setter = { get<SettingsRepository>().setTheme(it) }) }

        // Settings use cases are the generics GetSettingUseCase<T> / SetSettingUseCase<T>.
        // The per-setting classes were removed; ViewModels receive the typed instances.
        //
        // Benefits:
        // - Eliminates 33 boilerplate use case classes
        // - No changes to ViewModel layer (uses specific use cases)
        // - ViewModels can gradually migrate to generics later if needed
        // - Single point of maintenance (generics)

        factory { ScanReceiptUseCase(ocrService = get()) }
        factory { SendFeedbackEmailUseCase(feedbackRepository = get()) }
        factory { ImportDebugDataUseCase(debugDataRepository = get()) }

        // ─────────────────────────────────────────────────────────────────────────────
        // RESTORED: Settings use cases (Legacy support during migration)
        // These are required by ViewModels and Activity that haven't migrated to generics yet.
        // ─────────────────────────────────────────────────────────────────────────────

        factory { CreateTransactionFromReceiptUseCase(transactionRepository = get()) }
        factory { ShareTransactionUseCase() }

        factory {
            val repo = get<SettingsRepository>()
            SettingsUseCasesProvider(
                getTheme = GetSettingUseCase<String>(getter = { repo.getTheme().map { it.name } }),
                setTheme = SetSettingUseCase<String>(setter = { repo.setTheme(AppTheme.valueOf(it)) }),
                getLanguage = GetSettingUseCase<String>(getter = { repo.getLanguage().map { it.name } }),
                setLanguage = SetSettingUseCase<String>(setter = { repo.setLanguage(AppLanguage.valueOf(it)) }),
                getShowCharts = GetSettingUseCase<Boolean>(getter = { repo.getShowCharts() }),
                setShowCharts = SetSettingUseCase<Boolean>(setter = { repo.setShowCharts(it) }),
                getHighContrast = GetSettingUseCase<Boolean>(getter = { repo.getHighContrast() }),
                setHighContrast = SetSettingUseCase<Boolean>(setter = { repo.setHighContrast(it) }),
                getLargeText = GetSettingUseCase<Boolean>(getter = { repo.getLargeText() }),
                setLargeText = SetSettingUseCase<Boolean>(setter = { repo.setLargeText(it) }),
                getReduceMotion = GetSettingUseCase<Boolean>(getter = { repo.getReduceMotion() }),
                setReduceMotion = SetSettingUseCase<Boolean>(setter = { repo.setReduceMotion(it) }),
                getShowTransactionNotes = GetSettingUseCase<Boolean>(getter = { repo.getShowTransactionNotes() }),
                getCurrencySymbol = GetSettingUseCase<String>(getter = { repo.getCurrencySymbol() }),
                setCurrencySymbol = SetSettingUseCase<String>(setter = { repo.setCurrencySymbol(it) }),
                getDecimalDigits = GetSettingUseCase<Int>(getter = { repo.getDecimalDigits() }),
                setDecimalDigits = SetSettingUseCase<Int>(setter = { repo.setDecimalDigits(it) }),
                getDecimalSeparator = GetSettingUseCase<String>(getter = { repo.getDecimalSeparator() }),
                setDecimalSeparator = SetSettingUseCase<String>(setter = { repo.setDecimalSeparator(it) }),
                getThousandsSeparator = GetSettingUseCase<String>(getter = { repo.getThousandsSeparator() }),
                setThousandsSeparator = SetSettingUseCase<String>(setter = { repo.setThousandsSeparator(it) }),
                getTransactionDisplayType =
                    GetSettingUseCase<String>(
                        getter = { repo.getTransactionDisplayType().map { it.name } },
                    ),
                setTransactionDisplayType =
                    SetSettingUseCase<String>(
                        setter = { repo.setTransactionDisplayType(TransactionDisplayType.valueOf(it)) },
                    ),
                setTutorialCompleted = SetSettingUseCase<Boolean>(setter = { repo.setIsTutorialCompleted(it) }),
                resetAllPreferences = ResetAllPreferencesUseCase(settingsRepository = repo),
            )
        }
    }

// ─────────────────────────────────────────────────────────────────────────────
// Presentation Layer (ViewModel)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Modulo Koin per il Presentation Layer.
 * Ogni ViewModel è registrato come `viewModel` (lifecycle-aware singleton per composable).
 * [AddTransactionViewModel] accetta il parametro opzionale `transactionId` via `parametersOf`.
 */
val presentationModule =
    module {
        viewModel {
            HomeViewModel(
                getTransactionsUseCase = get(),
                filterTransactionsUseCase = get(),
                getTransactionSuggestionsUseCase = get(),
                getHomeDateFilterStateUseCase =
                    GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getHomeDateFilterState),
                setHomeDateFilterStateUseCase =
                    SetSettingUseCase<SavedDateFilter>(setter = get<SettingsRepository>()::setHomeDateFilterState),
                getCategoriesUseCase = get(),
                settingsRepository = get(),
                getMealVoucherSummaryUseCase = get(),
                segmentationTracker = get<SegmentationTracker>(),
                analyticsManager = get(),
            )
        }
        viewModel {
            CategoriesViewModel(
                getCategoriesUseCase = get(),
                insertCategoryUseCase = get(),
                updateCategoryUseCase = get(),
                deleteCategoryUseCase = get(),
                restoreDefaultCategoriesUseCase = get(),
                syncTransactionCategoriesUseCase = get(),
                analyticsManager = get(),
                getCategoryBudgetsUseCase = get(),
                setCategoryBudgetUseCase = get(),
                deleteCategoryBudgetUseCase = get(),
            )
        }
        viewModel {
            ChartsViewModel(
                getTransactionsByDateRangeUseCase = get(),
                getChartsDateFilterStateUseCase =
                    GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getChartsDateFilterState),
                setChartsDateFilterStateUseCase =
                    SetSettingUseCase<SavedDateFilter>(setter = get<SettingsRepository>()::setChartsDateFilterState),
                performanceTracker = get<PerformanceTracker>(),
                segmentationTracker = get<SegmentationTracker>(),
                settingsRepository = get(),
                analyticsManager = get(),
            )
        }
        viewModel {
            TransactionsViewModel(
                getTransactionsUseCase = get<GetTransactionsUseCase>(),
                insertTransactionUseCase = get<InsertTransactionUseCase>(),
                updateTransactionUseCase = get<UpdateTransactionUseCase>(),
                deleteTransactionUseCase = get<DeleteTransactionUseCase>(),
                getCategoriesUseCase = get<GetCategoriesUseCase>(),
                filterTransactionsUseCase = get<FilterTransactionsUseCase>(),
                getTransactionSuggestionsUseCase = get<GetTransactionSuggestionsUseCase>(),
                getTransactionsDateFilterStateUseCase = GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getTransactionsDateFilterState),
                setTransactionsDateFilterStateUseCase = SetSettingUseCase<SavedDateFilter>(setter = get<SettingsRepository>()::setTransactionsDateFilterState),
                settingsRepository = get<SettingsRepository>(),
                engagementTracker = get<EngagementTracker>(),
                analyticsManager = get<AnalyticsManager>(),
            )
        }

        // ── Manager per AddTransaction ──
        factory {
            TransactionLoadManager(
                getTransactionByIdUseCase = get(),
                getCategoriesUseCase = get(),
                getMealVoucherValueUseCase = GetSettingUseCase<Double>(getter = get<SettingsRepository>()::getMealVoucherValue),
            )
        }

        factory {
            TransactionSubmitManager(
                insertTransactionUseCase = get(),
                updateTransactionUseCase = get(),
            )
        }

        factory {
            SuggestionsManager(
                getTransactionSuggestionsUseCase = get(),
            )
        }

        viewModel { (transactionId: Long?) ->
            AddTransactionViewModel(
                loadManager = get(),
                submitManager = get(),
                suggestionsManager = get(),
                deleteTransactionUseCase = get(),
                getTransactionByIdUseCase = get(),
                analyticsManager = get(),
                settingsRepository = get(),
                performanceTracker = get<PerformanceTracker>(),
                errorTracker = get<ErrorTracker>(),
                transactionId = transactionId,
                savedStateHandle = get(), // NEW: Per state recovery
            )
        }
        viewModel {
            SettingsViewModel(
                settingsUseCases = get(),
                settingsRepository = get(),
                notifyWidgetsTransactionsChangedUseCase = get(),
                sendFeedbackEmailUseCase = get(),
                importDebugDataUseCase = get(),
                getProfilesUseCase = get(),
                profileManager = get(),
                analyticsManager = get(),
            )
        }
        viewModel {
            DisplayViewModel(
                settingsRepository = get(),
                notifyWidgetsTransactionsChangedUseCase = get(),
                analyticsManager = get(),
                engagementTracker = get<EngagementTracker>(),
            )
        }
        viewModel {
            SettingsDataViewModel(
                settingsRepository = get(),
                deleteAllTransactionsUseCase = get(),
                deleteAllCategoriesUseCase = get(),
                getTransactionsUseCase = get<GetTransactionsUseCase>(),
                updateTransactionUseCase = get<UpdateTransactionUseCase>(),
                createBackupUseCase = get(),
                restoreBackupUseCase = get(),
                isDriveAvailableUseCase = get(),
                isDriveConnectedUseCase = get(),
                authorizeDriveUseCase = get(),
                completeDriveConsentUseCase = get(),
                disconnectDriveUseCase = get(),
                scheduleAutoBackupUseCase = get(),
                cancelAutoBackupUseCase = get(),
                performanceTracker = get<PerformanceTracker>(),
                errorTracker = get<ErrorTracker>(),
                analyticsManager = get(),
            )
        }
        viewModel {
            ReceiptScanViewModel(
                scanReceiptUseCase = get(),
                createTransactionUseCase = get(),
                getCategoriesUseCase = get(),
                getTransactionSuggestionsUseCase = get(),
                analyticsManager = get(),
                performanceTracker = get<PerformanceTracker>(),
                errorTracker = get<ErrorTracker>(),
            )
        }
        viewModelOf(::TransactionDetailsViewModel)
        viewModelOf(::ThemeViewModel)
        viewModel {
            TutorialViewModel(
                setTutorialCompletedUseCase = SetSettingUseCase<Boolean>(setter = get<SettingsRepository>()::setIsTutorialCompleted),
                getTransactionsUseCase = get(),
                analyticsManager = get(),
            )
        }
        viewModel { NavSettingsViewModel(settingsRepository = get()) }
        viewModel {
            ProfilesViewModel(
                getProfilesUseCase = get(),
                createProfileUseCase = get(),
                updateProfileUseCase = get(),
                deleteProfileUseCase = get(),
                switchProfileUseCase = get(),
                getProfileByIdUseCase = get(),
                profileManager = get(),
                saveProfilePhotoUseCase = get(),
                deleteProfilePhotoUseCase = get(),
                profileTracker = get(),
            )
        }
    }

/** Aggregazione di tutti i moduli Koin dell'app. */
val appModules = listOf(dataModule, useCaseModule, presentationModule, driveBackupModule)
