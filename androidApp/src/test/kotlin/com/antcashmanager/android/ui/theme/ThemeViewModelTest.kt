package com.antcashmanager.android.ui.theme

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeViewModelTest : BaseUnitTest() {
    private lateinit var themeFlow: MutableStateFlow<AppTheme>
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var viewModel: ThemeViewModel

    @Before
    fun setup() {
        themeFlow = MutableStateFlow(AppTheme.SYSTEM)
        settingsRepository = mockk(relaxed = true)
        every { settingsRepository.getTheme() } returns themeFlow
        every { settingsRepository.getHighContrast() } returns MutableStateFlow(false)
        every { settingsRepository.getLargeText() } returns MutableStateFlow(false)
        every { settingsRepository.getReduceMotion() } returns MutableStateFlow(false)
        coEvery { settingsRepository.setTheme(any()) } answers { themeFlow.value = firstArg() }
        viewModel = ThemeViewModel(settingsRepository)
    }

    @Test
    fun appTheme_shouldReturnSystemDefault_whenRepositoryHasNoValue() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.state.collect {}
                }
            advanceUntilIdle()

            assertEquals(AppTheme.SYSTEM, viewModel.state.value.appTheme)
            collectJob.cancel()
        }

    @Test
    fun onSetThemeEvent_shouldUpdateRepository_whenThemeEventReceived() =
        runViewModelTest {
            viewModel.emitEvent(ThemeEvent.SetThemeEvent(AppTheme.DARK))
            advanceUntilIdle()

            assertEquals(AppTheme.DARK, themeFlow.value)
        }

    @Test
    fun onSetThemeEvent_shouldUpdateExposedAppTheme_whenThemeChanges() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.state.collect {}
                }
            advanceUntilIdle()

            viewModel.emitEvent(ThemeEvent.SetThemeEvent(AppTheme.LIGHT))
            advanceUntilIdle()

            assertEquals(AppTheme.LIGHT, viewModel.state.value.appTheme)
            collectJob.cancel()
        }
}
