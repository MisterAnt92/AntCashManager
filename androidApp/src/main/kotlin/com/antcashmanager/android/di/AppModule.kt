package com.antcashmanager.android.di

import com.antcashmanager.di.sharedDataModule
import com.antcashmanager.di.sharedUseCaseModule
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
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListViewModel
import com.antcashmanager.android.ui.screen.home.HomeViewModel
import com.antcashmanager.android.ui.screen.home.totalAmount.TotalAmountViewModel
import com.antcashmanager.android.ui.screen.home.transactionDetail.TransactionDetailsViewModel
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanViewModel
import com.antcashmanager.android.ui.screen.settings.SettingsViewModel
import com.antcashmanager.android.ui.screen.importWithAI.ImportWithAIViewModel
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataViewModel
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayViewModel
import com.antcashmanager.android.ui.screen.settings.profiles.ProfilesViewModel
import com.antcashmanager.android.ui.screen.transactions.TransactionsViewModel
import com.antcashmanager.android.ui.screen.transactions.addImport.AddTransactionViewModel
import com.antcashmanager.android.ui.screen.functionalityPrompt.FunctionalityPromptViewModel
import com.antcashmanager.android.ui.theme.ThemeViewModel
import com.antcashmanager.android.ui.widget.GlanceWidgetUpdateNotifier
import com.antcashmanager.android.util.ProfilePhotoStorage
import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.android.work.RecurringTransactionsScheduler
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.repository.DebugDataRepository
import com.antcashmanager.domain.repository.FeedbackRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.service.ReceiptOcrService
import com.antcashmanager.domain.service.WidgetUpdateNotifier
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.android.domain.usecase.backup.CreateBackupUseCase
import com.antcashmanager.android.domain.usecase.transaction.GenerateDueRecurringTransactionsUseCase
import com.antcashmanager.android.domain.usecase.backup.GenerateImportStructureTemplateUseCase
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
import com.antcashmanager.android.domain.usecase.widget.TrackWidgetTapUseCase
import com.antcashmanager.android.domain.usecase.widget.NotifyWidgetsTransactionsChangedUseCase
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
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
        single<WidgetUpdateNotifier> { GlanceWidgetUpdateNotifier(androidApplication()) }
        single { ProfilePhotoStorage(androidApplication()) }
        single { AutoBackupScheduler(androidApplication()) }
        single { RecurringTransactionsScheduler(androidApplication()) }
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
                categoryBudgetRepository = get(),
                widgetUpdateNotifier = get(),
            )
        }
        factory<ReceiptOcrService> { MlKitReceiptOcrService() }

        // ─────────────────────────────────────────────────────────────────────────────
        // WEEK 3: KMP READINESS - DOMAIN VALIDATION & PREFERENCES STORAGE
        // ─────────────────────────────────────────────────────────────────────────────

        // Domain validation for transactions
    }

val useCaseModule =
    module {
        factory { LoadWidgetSettingsUseCase(settingsRepository = get()) }
        factory { TrackWidgetTapUseCase(analyticsManager = get()) }
        factory { NotifyWidgetsTransactionsChangedUseCase(widgetUpdateNotifier = get()) }
        factory { ScheduleAutoBackupUseCase(autoBackupScheduler = get()) }
        factory { CancelAutoBackupUseCase(autoBackupScheduler = get()) }
        factory { CreateBackupUseCase(backupService = get()) }
        factory { GenerateDueRecurringTransactionsUseCase(transactionRepository = get()) }
        factory { RestoreBackupUseCase(backupService = get()) }
        factory { IsDriveAvailableUseCase(driveBackupGateway = get()) }
        factory { IsDriveConnectedUseCase(driveBackupGateway = get()) }
        factory { AuthorizeDriveUseCase(driveBackupGateway = get()) }
        factory { CompleteDriveConsentUseCase(driveBackupGateway = get()) }
        factory { DisconnectDriveUseCase(driveBackupGateway = get()) }
        factory { SaveProfilePhotoUseCase(profilePhotoStorage = get()) }
        factory { DeleteProfilePhotoUseCase(profilePhotoStorage = get()) }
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
        viewModel { FunctionalityListViewModel(analyticsManager = get()) }
        viewModel {
            HomeViewModel(
                getTransactionsUseCase = get(),
                filterTransactionsUseCase = get(),
                getTransactionSuggestionsUseCase = get(),
                getDateFilterStateUseCase =
                    GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getDateFilterState),
                setDateFilterStateUseCase =
                    SetSettingUseCase<SavedDateFilter>(setter = get<SettingsRepository>()::setDateFilterState),
                getCategoriesUseCase = get(),
                settingsRepository = get(),
                getMealVoucherSummaryUseCase = get(),
                segmentationTracker = get<SegmentationTracker>(),
                analyticsManager = get(),
                getLatestRealBalanceUseCase = get(),
            )
        }
        viewModel {
            TotalAmountViewModel(
                getTransactionsUseCase = get(),
                getDateFilterStateUseCase =
                    GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getDateFilterState),
                getLatestRealBalanceUseCase = get(),
                getRealBalanceHistoryUseCase = get(),
                setRealBalanceUseCase = get(),
                settingsRepository = get(),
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
                getTransactionsUseCase = get(),
                findOrphanCategoriesUseCase = get(),
            )
        }
        viewModel {
            ChartsViewModel(
                getTransactionsByDateRangeUseCase = get(),
                getDateFilterStateUseCase =
                    GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getDateFilterState),
                setDateFilterStateUseCase =
                    SetSettingUseCase<SavedDateFilter>(setter = get<SettingsRepository>()::setDateFilterState),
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
                getDateFilterStateUseCase = GetSettingUseCase<SavedDateFilter>(getter = get<SettingsRepository>()::getDateFilterState),
                setDateFilterStateUseCase = SetSettingUseCase<SavedDateFilter>(setter = get<SettingsRepository>()::setDateFilterState),
                settingsRepository = get<SettingsRepository>(),
                engagementTracker = get<EngagementTracker>(),
                analyticsManager = get<AnalyticsManager>(),
            )
        }

        viewModel { (transactionId: Long?) ->
            AddTransactionViewModel(
                getCategoriesUseCase = get(),
                getMealVoucherValueUseCase = GetSettingUseCase<Double>(getter = get<SettingsRepository>()::getMealVoucherValue),
                getTransactionSuggestionsUseCase = get(),
                insertTransactionUseCase = get(),
                updateTransactionUseCase = get(),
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
                observeActiveProfileIdUseCase = get(),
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
                deleteAllRealBalanceEntriesUseCase = get(),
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
        factory { GenerateImportStructureTemplateUseCase() }
        viewModel {
            ImportWithAIViewModel(
                generateImportStructureTemplateUseCase = get(),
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
            FunctionalityPromptViewModel(
                setHasSeenFunctionalityPromptUseCase =
                    SetSettingUseCase<Boolean>(setter = get<SettingsRepository>()::setHasSeenFunctionalityPrompt),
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
                observeActiveProfileIdUseCase = get(),
                saveProfilePhotoUseCase = get(),
                deleteProfilePhotoUseCase = get(),
                profileTracker = get(),
            )
        }
    }

/** Aggregazione di tutti i moduli Koin dell'app. */
val appModules = listOf(sharedDataModule, sharedUseCaseModule, dataModule, useCaseModule, presentationModule, driveBackupModule)
