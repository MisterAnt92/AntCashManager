package com.antcashmanager.domain.usecase.settings.provider

import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.ResetAllPreferencesUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertSame

class SettingsUseCasesProviderTest : BaseUseCaseTest() {
    private val settingsRepository: SettingsRepository = mockk()

    private fun buildProvider(): SettingsUseCasesProvider =
        SettingsUseCasesProvider(
            getTheme = mockk<GetSettingUseCase<String>>(relaxed = true),
            setTheme = mockk<SetSettingUseCase<String>>(relaxed = true),
            getLanguage = mockk<GetSettingUseCase<String>>(relaxed = true),
            setLanguage = mockk<SetSettingUseCase<String>>(relaxed = true),
            getShowCharts = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setShowCharts = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getHighContrast = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setHighContrast = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getLargeText = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setLargeText = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getReduceMotion = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setReduceMotion = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getShowTransactionNotes = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            getCurrencySymbol = mockk<GetSettingUseCase<String>>(relaxed = true),
            setCurrencySymbol = mockk<SetSettingUseCase<String>>(relaxed = true),
            getDecimalDigits = mockk<GetSettingUseCase<Int>>(relaxed = true),
            setDecimalDigits = mockk<SetSettingUseCase<Int>>(relaxed = true),
            getDecimalSeparator = mockk<GetSettingUseCase<String>>(relaxed = true),
            setDecimalSeparator = mockk<SetSettingUseCase<String>>(relaxed = true),
            getThousandsSeparator = mockk<GetSettingUseCase<String>>(relaxed = true),
            setThousandsSeparator = mockk<SetSettingUseCase<String>>(relaxed = true),
            getTransactionDisplayType = mockk<GetSettingUseCase<String>>(relaxed = true),
            setTransactionDisplayType = mockk<SetSettingUseCase<String>>(relaxed = true),
            setHasSeenFunctionalityPrompt = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            resetAllPreferences = ResetAllPreferencesUseCase(settingsRepository, testDispatcher),
        )

    @Test
    fun provider_shouldExposeSameInstancesItWasBuiltWith() = runUnitTest {
        val getTheme = mockk<GetSettingUseCase<String>>(relaxed = true)
        val provider = SettingsUseCasesProvider(
            getTheme = getTheme,
            setTheme = mockk<SetSettingUseCase<String>>(relaxed = true),
            getLanguage = mockk<GetSettingUseCase<String>>(relaxed = true),
            setLanguage = mockk<SetSettingUseCase<String>>(relaxed = true),
            getShowCharts = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setShowCharts = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getHighContrast = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setHighContrast = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getLargeText = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setLargeText = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getReduceMotion = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            setReduceMotion = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            getShowTransactionNotes = mockk<GetSettingUseCase<Boolean>>(relaxed = true),
            getCurrencySymbol = mockk<GetSettingUseCase<String>>(relaxed = true),
            setCurrencySymbol = mockk<SetSettingUseCase<String>>(relaxed = true),
            getDecimalDigits = mockk<GetSettingUseCase<Int>>(relaxed = true),
            setDecimalDigits = mockk<SetSettingUseCase<Int>>(relaxed = true),
            getDecimalSeparator = mockk<GetSettingUseCase<String>>(relaxed = true),
            setDecimalSeparator = mockk<SetSettingUseCase<String>>(relaxed = true),
            getThousandsSeparator = mockk<GetSettingUseCase<String>>(relaxed = true),
            setThousandsSeparator = mockk<SetSettingUseCase<String>>(relaxed = true),
            getTransactionDisplayType = mockk<GetSettingUseCase<String>>(relaxed = true),
            setTransactionDisplayType = mockk<SetSettingUseCase<String>>(relaxed = true),
            setHasSeenFunctionalityPrompt = mockk<SetSettingUseCase<Boolean>>(relaxed = true),
            resetAllPreferences = ResetAllPreferencesUseCase(settingsRepository, testDispatcher),
        )

        assertSame(getTheme, provider.getTheme)
    }

    @Test
    fun resetAllPreferences_shouldDelegateToRepository_whenInvoked() = runUnitTest {
        coEvery { settingsRepository.resetAllPreferences() } just Runs

        buildProvider().resetAllPreferences().getOrThrow()

        coVerify(exactly = 1) { settingsRepository.resetAllPreferences() }
    }
}
