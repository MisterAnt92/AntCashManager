package com.antcashmanager.di

import com.antcashmanager.data.local.AppDatabase
import com.antcashmanager.data.local.DatabaseProvider
import com.antcashmanager.data.manager.ProfileManagerImpl
import com.antcashmanager.data.repository.CategoryBudgetRepositoryImpl
import com.antcashmanager.data.repository.CategoryRepositoryImpl
import com.antcashmanager.data.repository.ProfileRepositoryImpl
import com.antcashmanager.data.repository.RealBalanceRepositoryImpl
import com.antcashmanager.data.repository.SettingsRepositoryImpl
import com.antcashmanager.data.repository.TransactionRepositoryImpl
import com.antcashmanager.data.security.LocalDataCipherImpl
import com.antcashmanager.domain.manager.ProfileManager
import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.repository.CategoryBudgetRepository
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.ProfileRepository
import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.security.LocalDataCipher
import com.antcashmanager.domain.usecase.category.DeleteAllCategoriesUseCase
import com.antcashmanager.domain.usecase.category.DeleteCategoryBudgetUseCase
import com.antcashmanager.domain.usecase.category.DeleteCategoryUseCase
import com.antcashmanager.domain.usecase.category.EnsureDefaultCategoriesUseCase
import com.antcashmanager.domain.usecase.category.FindOrphanCategoriesUseCase
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.category.GetCategoryBudgetsUseCase
import com.antcashmanager.domain.usecase.category.InsertCategoryUseCase
import com.antcashmanager.domain.usecase.category.RestoreDefaultCategoriesUseCase
import com.antcashmanager.domain.usecase.category.SetCategoryBudgetUseCase
import com.antcashmanager.domain.usecase.category.UpdateCategoryUseCase
import com.antcashmanager.domain.usecase.feedback.SendFeedbackEmailUseCase
import com.antcashmanager.domain.usecase.profile.CreateProfileUseCase
import com.antcashmanager.domain.usecase.profile.DeleteProfileUseCase
import com.antcashmanager.domain.usecase.profile.GetActiveProfileUseCase
import com.antcashmanager.domain.usecase.profile.GetProfileByIdUseCase
import com.antcashmanager.domain.usecase.profile.GetProfilesUseCase
import com.antcashmanager.domain.usecase.profile.ObserveActiveProfileIdUseCase
import com.antcashmanager.domain.usecase.profile.SwitchProfileUseCase
import com.antcashmanager.domain.usecase.profile.UpdateProfileUseCase
import com.antcashmanager.domain.usecase.realBalance.DeleteAllRealBalanceEntriesUseCase
import com.antcashmanager.domain.usecase.realBalance.GetLatestRealBalanceUseCase
import com.antcashmanager.domain.usecase.realBalance.GetRealBalanceHistoryUseCase
import com.antcashmanager.domain.usecase.realBalance.SetRealBalanceUseCase
import com.antcashmanager.domain.usecase.receipt.CreateTransactionFromReceiptUseCase
import com.antcashmanager.domain.usecase.receipt.ScanReceiptUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.ImportDebugDataUseCase
import com.antcashmanager.domain.usecase.settings.ResetAllPreferencesUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.settings.provider.SettingsUseCasesProvider
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetMealVoucherSummaryUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionByIdUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsByDateRangeUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.ShareTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.SyncTransactionCategoriesUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import com.antcashmanager.domain.validation.TransactionValidator
import com.antcashmanager.domain.validation.TransactionValidatorImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.map
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.Module
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Scope di processo condiviso (Supervisor + Default): non viene cancellato finché il processo vive. */
public val appScopeQualifier: Qualifier = named("appScope")

/**
 * Modulo Koin del data layer del modulo `shared`: database, cifratura, repository e validator.
 * Va incluso in `appModules` insieme a [sharedUseCaseModule].
 */
public val sharedDataModule: Module =
    module {
            single { DatabaseProvider.getDatabase(androidApplication()) }
            single<LocalDataCipher> { LocalDataCipherImpl(androidApplication()) }
            single<ProfileRepository> {
                ProfileRepositoryImpl(
                    profileDao = get<AppDatabase>().profileDao(),
                )
            }
            single(appScopeQualifier) { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
            single<ProfileManager> {
                ProfileManagerImpl(
                    profileRepository = get(),
                    scope = get(appScopeQualifier),
                )
            }
            single<TransactionRepository> {
                TransactionRepositoryImpl(
                    transactionDao = get<AppDatabase>().transactionDao(),
                    localDataCipher = get(),
                    profileManager = get(),
                    widgetUpdateNotifier = get(),
                )
            }
            single<SettingsRepository> { SettingsRepositoryImpl(androidApplication(), get()) }
            single<CategoryRepository> {
                CategoryRepositoryImpl(
                    categoryDao = get<AppDatabase>().categoryDao(),
                    profileManager = get(),
                )
            }
            single<CategoryBudgetRepository> {
                CategoryBudgetRepositoryImpl(dao = get<AppDatabase>().categoryBudgetDao())
            }
            single<RealBalanceRepository> {
                RealBalanceRepositoryImpl(dao = get<AppDatabase>().realBalanceDao())
            }
            single<TransactionValidator> { TransactionValidatorImpl() }
    }

/**
 * Modulo Koin dei use case definiti in `shared`. Le dipendenze di piattaforma (es. [ReceiptOcrService], [DebugDataRepository]) sono risolte dall'app.
 */
public val sharedUseCaseModule: Module =
    module {
            factory { GetTransactionsUseCase(transactionRepository = get()) }
            factory { GetTransactionsByDateRangeUseCase(transactionRepository = get()) }
            factory { GetTransactionSuggestionsUseCase(repository = get(), settingsRepository = get()) }
            factory { InsertTransactionUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
            factory { UpdateTransactionUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
            factory { DeleteTransactionUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
            factory { DeleteAllTransactionsUseCase(transactionRepository = get(), dispatcher = Dispatchers.IO) }
            factory { DeleteAllCategoriesUseCase(categoryRepository = get()) }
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
            factory { FindOrphanCategoriesUseCase() }
            factory { SetCategoryBudgetUseCase(repository = get()) }
            factory { DeleteCategoryBudgetUseCase(repository = get()) }

            // Real balance use cases
            factory { GetLatestRealBalanceUseCase(repository = get()) }
            factory { GetRealBalanceHistoryUseCase(repository = get()) }
            factory { SetRealBalanceUseCase(repository = get()) }
            factory { DeleteAllRealBalanceEntriesUseCase(repository = get()) }

            // Profile use cases
            factory { GetProfilesUseCase(profileRepository = get()) }
            factory { GetActiveProfileUseCase(profileRepository = get()) }
            factory { ObserveActiveProfileIdUseCase(profileManager = get()) }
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
                    setHasSeenFunctionalityPrompt =
                        SetSettingUseCase<Boolean>(setter = { repo.setHasSeenFunctionalityPrompt(it) }),
                    resetAllPreferences = ResetAllPreferencesUseCase(settingsRepository = repo),
                )
            }
    }
