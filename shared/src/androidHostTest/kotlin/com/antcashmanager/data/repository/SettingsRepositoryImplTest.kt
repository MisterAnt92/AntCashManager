package com.antcashmanager.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.antcashmanager.data.local.DatabaseEncryptionManager
import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.model.DateFilterPreset
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.TransactionDisplayType
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files
import com.antcashmanager.domain.manager.ProfileManager

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryImplTest {
    private lateinit var tempDir: File
    private lateinit var testScope: CoroutineScope
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var context: Context
    private lateinit var repository: SettingsRepositoryImpl

    @Before
    fun setup() {
        tempDir = Files.createTempDirectory("settings_repo_test").toFile()
        testScope = CoroutineScope(UnconfinedTestDispatcher() + Job())
        dataStore =
            PreferenceDataStoreFactory.create(scope = testScope) {
                File(tempDir, "test.preferences_pb")
            }
        context = mockk(relaxed = true)
        every { context.applicationContext } returns context
        every { context.filesDir } returns tempDir
        val profileManager: ProfileManager = mockk(relaxed = true)
        every { profileManager.activeProfileId } returns kotlinx.coroutines.flow.MutableStateFlow(1L)
        every { profileManager.getActiveProfileIdSync() } returns 1L
        mockkObject(DatabaseEncryptionManager)
        every { DatabaseEncryptionManager.setEncryptionDesired(any(), any()) } just Runs
        repository = SettingsRepositoryImpl(context = context, profileManager = profileManager)
    }


    /** Scrive nello stesso file che il repository apre per il profilo 1 (settings_profile_1). */
    private suspend fun seedProfileStore(block: MutablePreferences.() -> Unit) {
        File(tempDir, "datastore").mkdirs()
        // Scope dedicato: va cancellato prima che il repository apra lo stesso file
        val seedScope = CoroutineScope(UnconfinedTestDispatcher() + Job())
        try {
            val profileStore =
                PreferenceDataStoreFactory.create(scope = seedScope) {
                    File(tempDir, "datastore/settings_profile_1.preferences_pb")
                }
            profileStore.edit { it.block() }
        } finally {
            seedScope.cancel()
        }
    }

    @After
    fun tearDown() {
        unmockkObject(DatabaseEncryptionManager)
        testScope.cancel()
        tempDir.deleteRecursively()
    }

    @Test
    fun getTheme_shouldReturnSystem_whenNoThemeIsStored() =
        runTest {
            assertEquals(AppTheme.SYSTEM, repository.getTheme().first())
        }

    @Test
    fun getTheme_shouldFallbackToSystem_whenStoredThemeIsInvalid() =
        runTest {
            dataStore.edit { it[stringPreferencesKey("theme")] = "BOGUS" }

            assertEquals(AppTheme.SYSTEM, repository.getTheme().first())
        }

    @Test
    fun getLanguage_shouldFallbackToSystem_whenStoredLanguageIsInvalid() =
        runTest {
            dataStore.edit { it[stringPreferencesKey("language")] = "BOGUS" }

            assertEquals(AppLanguage.SYSTEM, repository.getLanguage().first())
        }

    @Test
    fun getTransactionDisplayType_shouldFallbackToTrend_whenStoredValueIsInvalid() =
        runTest {
            dataStore.edit { it[stringPreferencesKey("transaction_display_type")] = "BOGUS" }

            assertEquals(TransactionDisplayType.TREND, repository.getTransactionDisplayType().first())
        }

    @Test
    fun setTheme_shouldPersistAndBeReadableViaGetTheme_whenCalled() =
        runTest {
            repository.setTheme(AppTheme.DARK)

            assertEquals(AppTheme.DARK, repository.getTheme().first())
        }

    @Test
    fun getDateFilterState_shouldReturnNormalizedDefault_whenNothingStored() =
        runTest {
            val filter = repository.getDateFilterState().first()

            assertEquals(DateFilterPreset.DEFAULT_INDEX, filter.presetIndex)
            assertTrue(filter.from <= filter.to)
        }

    @Test
    fun setDateFilterState_shouldNormalizeFromAndTo_whenFromIsAfterTo() =
        runTest {
            repository.setDateFilterState(
                SavedDateFilter(presetIndex = 2, from = 2000L, to = 1000L),
            )

            val filter = repository.getDateFilterState().first()
            assertEquals(1000L, filter.from)
            assertEquals(2000L, filter.to)
        }

    @Test
    fun setDateFilterState_shouldBeReadableBack_whenStored() =
        runTest {
            repository.setDateFilterState(SavedDateFilter(presetIndex = 5, from = 1000L, to = 3000L))

            val filter = repository.getDateFilterState().first()
            assertEquals(5, filter.presetIndex)
            assertEquals(1000L, filter.from)
            assertEquals(3000L, filter.to)
        }

    @Test
    fun getDateFilterState_shouldMigrateLegacyHomeIndex_whenOnlyLegacyHomeKeysExist() =
        runTest {
            // Vecchio indice Home 3 = "Anno", nell'elenco unico è 5
            seedProfileStore {
                this[intPreferencesKey("home_date_filter_preset")] = 3
                this[longPreferencesKey("home_date_filter_from")] = 1000L
                this[longPreferencesKey("home_date_filter_to")] = 2000L
            }

            val filter = repository.getDateFilterState().first()
            assertEquals(5, filter.presetIndex)
            assertEquals(1000L, filter.from)
            assertEquals(2000L, filter.to)
        }

    @Test
    fun getDateFilterState_shouldMigrateLegacyChartsIndex_whenOnlyLegacyChartsKeysExist() =
        runTest {
            // Vecchio indice Grafici 2 = "3 mesi", nell'elenco unico è 3
            seedProfileStore {
                this[intPreferencesKey("charts_date_filter_preset")] = 2
            }

            assertEquals(3, repository.getDateFilterState().first().presetIndex)
        }

    @Test
    fun getDateFilterState_shouldPreferNewKey_whenNewAndLegacyKeysExist() =
        runTest {
            seedProfileStore {
                this[intPreferencesKey("home_date_filter_preset")] = 1
            }
            repository.setDateFilterState(SavedDateFilter(presetIndex = 4, from = 1000L, to = 2000L))

            assertEquals(4, repository.getDateFilterState().first().presetIndex)
        }

    @Test
    fun setDataEncryptionEnabled_shouldPersistFlagAndNotifyEncryptionManager_whenEnabled() =
        runTest {
            repository.setDataEncryptionEnabled(true)

            assertEquals(true, repository.getDataEncryptionEnabled().first())
            verify(exactly = 1) { DatabaseEncryptionManager.setEncryptionDesired(context, true) }
        }

    @Test
    fun resetAllPreferences_shouldRestoreAllDefaults_whenCalled() =
        runTest {
            repository.setTheme(AppTheme.DARK)
            repository.setLanguage(AppLanguage.ITALIAN)
            repository.setCurrencySymbol("$")
            repository.setTransactionDisplayType(TransactionDisplayType.CATEGORY)

            repository.resetAllPreferences()

            assertEquals(AppTheme.SYSTEM, repository.getTheme().first())
            assertEquals(AppLanguage.SYSTEM, repository.getLanguage().first())
            assertEquals("€", repository.getCurrencySymbol().first())
            assertEquals(TransactionDisplayType.TREND, repository.getTransactionDisplayType().first())
        }

    @Test
    fun getShowCharts_shouldReturnDefaultTrue_whenNotStored() =
        runTest {
            assertEquals(true, repository.getShowCharts().first())
        }

    @Test
    fun setShowCharts_shouldPersistBooleanValue_whenToggled() =
        runTest {
            repository.setShowCharts(false)

            assertEquals(false, repository.getShowCharts().first())
        }

    @Test
    fun getHighContrast_shouldReturnDefaultFalse_whenNotStored() =
        runTest {
            assertEquals(false, repository.getHighContrast().first())
        }

    @Test
    fun setHighContrast_shouldPersistBooleanValue_whenToggled() =
        runTest {
            repository.setHighContrast(true)

            assertEquals(true, repository.getHighContrast().first())
        }

    @Test
    fun getLargeText_shouldReturnDefaultFalse_whenNotStored() =
        runTest {
            assertEquals(false, repository.getLargeText().first())
        }

    @Test
    fun setLargeText_shouldPersistBooleanValue_whenToggled() =
        runTest {
            repository.setLargeText(true)

            assertEquals(true, repository.getLargeText().first())
        }

    @Test
    fun getReduceMotion_shouldReturnDefaultFalse_whenNotStored() =
        runTest {
            assertEquals(false, repository.getReduceMotion().first())
        }

    @Test
    fun setReduceMotion_shouldPersistBooleanValue_whenToggled() =
        runTest {
            repository.setReduceMotion(true)

            assertEquals(true, repository.getReduceMotion().first())
        }

    @Test
    fun getCurrencySymbol_shouldReturnDefaultEuro_whenNotStored() =
        runTest {
            assertEquals("€", repository.getCurrencySymbol().first())
        }

    @Test
    fun setCurrencySymbol_shouldPersistCustomSymbol_whenSet() =
        runTest {
            repository.setCurrencySymbol("$")

            assertEquals("$", repository.getCurrencySymbol().first())
        }

    @Test
    fun getDecimalDigits_shouldReturnDefault2_whenNotStored() =
        runTest {
            assertEquals(2, repository.getDecimalDigits().first())
        }

    @Test
    fun setDecimalDigits_shouldPersistCustomValue_whenSet() =
        runTest {
            repository.setDecimalDigits(3)

            assertEquals(3, repository.getDecimalDigits().first())
        }

    @Test
    fun getDecimalSeparator_shouldReturnDefaultComma_whenNotStored() =
        runTest {
            assertEquals(",", repository.getDecimalSeparator().first())
        }

    @Test
    fun setDecimalSeparator_shouldPersistCustomValue_whenSet() =
        runTest {
            repository.setDecimalSeparator(".")

            assertEquals(".", repository.getDecimalSeparator().first())
        }

    @Test
    fun getThousandsSeparator_shouldReturnDefaultEmpty_whenNotStored() =
        runTest {
            assertEquals("", repository.getThousandsSeparator().first())
        }

    @Test
    fun setThousandsSeparator_shouldPersistCustomValue_whenSet() =
        runTest {
            repository.setThousandsSeparator(" ")

            assertEquals(" ", repository.getThousandsSeparator().first())
        }

    @Test
    fun getMealVoucherValue_shouldReturnDefault5_29_whenNotStored() =
        runTest {
            assertEquals(5.29, repository.getMealVoucherValue().first(), 0.001)
        }

    @Test
    fun setMealVoucherValue_shouldPersistCustomValue_whenSet() =
        runTest {
            repository.setMealVoucherValue(15.0)

            assertEquals(15.0, repository.getMealVoucherValue().first(), 0.001)
        }

    @Test
    fun getDateFormat_shouldReturnDefaultDDMMYYYY_whenNotStored() =
        runTest {
            assertEquals("dd/MM/yyyy", repository.getDateFormat().first())
        }

    @Test
    fun setDateFormat_shouldPersistCustomFormat_whenSet() =
        runTest {
            repository.setDateFormat("MM/dd/yyyy")

            assertEquals("MM/dd/yyyy", repository.getDateFormat().first())
        }

    @Test
    fun getSuggestionsEnabled_shouldReturnDefaultTrue_whenNotStored() =
        runTest {
            assertEquals(true, repository.getSuggestionsEnabled().first())
        }

    @Test
    fun setSuggestionsEnabled_shouldPersistBooleanValue_whenToggled() =
        runTest {
            repository.setSuggestionsEnabled(false)

            assertEquals(false, repository.getSuggestionsEnabled().first())
        }

    @Test
    fun getLastBackupTimestamp_shouldReturnDefault0_whenNotStored() =
        runTest {
            assertEquals(0L, repository.getLastBackupTimestamp().first())
        }

    @Test
    fun setLastBackupTimestamp_shouldPersistTimestamp_whenSet() =
        runTest {
            val timestamp = System.currentTimeMillis()
            repository.setLastBackupTimestamp(timestamp)

            assertEquals(timestamp, repository.getLastBackupTimestamp().first())
        }

    @Test
    fun getShowQuickInsightsCard_shouldReturnDefaultTrue_whenNotStored() =
        runTest {
            assertEquals(true, repository.getShowQuickInsightsCard().first())
        }

    @Test
    fun setShowQuickInsightsCard_shouldPersistBooleanValue_whenToggled() =
        runTest {
            repository.setShowQuickInsightsCard(false)

            assertEquals(false, repository.getShowQuickInsightsCard().first())
        }

    @Test
    fun getWidgetBackgroundColor_shouldReturnDefaultBlack_whenNotStored() =
        runTest {
            assertEquals(-16777216L, repository.getWidgetBackgroundColor().first())
        }

    @Test
    fun setWidgetBackgroundColor_shouldPersistCustomColor_whenSet() =
        runTest {
            val color = 0xFF4CAF50L
            repository.setWidgetBackgroundColor(color)

            assertEquals(color, repository.getWidgetBackgroundColor().first())
        }

    @Test
    fun getWidgetOpacity_shouldReturnDefault100_whenNotStored() =
        runTest {
            // Widget opacity is represented as Int (0-100, where 100 = fully opaque)
            assertEquals(100, repository.getWidgetOpacity().first())
        }

    @Test
    fun setWidgetOpacity_shouldPersistCustomValue_whenSet() =
        runTest {
            // Set opacity to 80 (80% opaque)
            repository.setWidgetOpacity(80)

            assertEquals(80, repository.getWidgetOpacity().first())
        }
}
