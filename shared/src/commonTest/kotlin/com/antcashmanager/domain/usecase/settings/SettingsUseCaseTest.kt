package com.antcashmanager.domain.usecase.settings

import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

class GetThemeUseCaseTest {
    private lateinit var themeFlow: MutableStateFlow<AppTheme>
    private lateinit var useCase: GetSettingUseCase<AppTheme>

    @BeforeTest
    fun setup() {
        themeFlow = MutableStateFlow(AppTheme.SYSTEM)
        val settingsRepository = mockk<SettingsRepository>()
        every { settingsRepository.getTheme() } returns themeFlow
        useCase = GetSettingUseCase(getter = settingsRepository::getTheme)
    }

    @Test
    fun invokeReturnsSYSTEMThemeByDefault() =
        runTest {
            val theme = useCase().first().getOrThrow()
            assertEquals(AppTheme.SYSTEM, theme)
        }

    @Test
    fun invokeReturnsDARKAfterSettingDarkTheme() =
        runTest {
            themeFlow.value = AppTheme.DARK

            val theme = useCase().first().getOrThrow()
            assertEquals(AppTheme.DARK, theme)
        }

    @Test
    fun invokeReturnsLIGHTAfterSettingLightTheme() =
        runTest {
            themeFlow.value = AppTheme.LIGHT

            val theme = useCase().first().getOrThrow()
            assertEquals(AppTheme.LIGHT, theme)
        }
}

class SetThemeUseCaseTest {
    private lateinit var themeFlow: MutableStateFlow<AppTheme>
    private lateinit var setThemeUseCase: SetSettingUseCase<AppTheme>
    private lateinit var getThemeUseCase: GetSettingUseCase<AppTheme>

    @BeforeTest
    fun setup() {
        themeFlow = MutableStateFlow(AppTheme.SYSTEM)
        val settingsRepository = mockk<SettingsRepository>()
        every { settingsRepository.getTheme() } returns themeFlow
        coEvery { settingsRepository.setTheme(any()) } answers { themeFlow.value = firstArg() }
        setThemeUseCase = SetSettingUseCase(setter = settingsRepository::setTheme)
        getThemeUseCase = GetSettingUseCase(getter = settingsRepository::getTheme)
    }

    @Test
    fun invokeSetsThemeToDARK() =
        runTest {
            setThemeUseCase(AppTheme.DARK)

            val currentTheme = getThemeUseCase().first().getOrThrow()
            assertEquals(AppTheme.DARK, currentTheme)
        }

    @Test
    fun invokeSetsThemeToLIGHT() =
        runTest {
            setThemeUseCase(AppTheme.LIGHT)

            val currentTheme = getThemeUseCase().first().getOrThrow()
            assertEquals(AppTheme.LIGHT, currentTheme)
        }

    @Test
    fun invokeChangesThemeFromDARKToSYSTEM() =
        runTest {
            setThemeUseCase(AppTheme.DARK)
            assertEquals(AppTheme.DARK, getThemeUseCase().first().getOrThrow())

            setThemeUseCase(AppTheme.SYSTEM)
            assertEquals(AppTheme.SYSTEM, getThemeUseCase().first().getOrThrow())
        }
}

class GetLanguageUseCaseTest {
    private lateinit var languageFlow: MutableStateFlow<AppLanguage>
    private lateinit var useCase: GetSettingUseCase<AppLanguage>

    @BeforeTest
    fun setup() {
        languageFlow = MutableStateFlow(AppLanguage.SYSTEM)
        val settingsRepository = mockk<SettingsRepository>()
        every { settingsRepository.getLanguage() } returns languageFlow
        useCase = GetSettingUseCase(getter = settingsRepository::getLanguage)
    }

    @Test
    fun invoke_shouldReturnSystemLanguage_whenNoLanguageIsSet() =
        runTest {
            val language = useCase().first().getOrThrow()
            assertEquals(AppLanguage.SYSTEM, language)
        }

    @Test
    fun invoke_shouldReturnItalian_whenLanguageIsSetToItalian() =
        runTest {
            languageFlow.value = AppLanguage.ITALIAN

            val language = useCase().first().getOrThrow()
            assertEquals(AppLanguage.ITALIAN, language)
        }

    @Test
    fun invoke_shouldReturnFailure_whenRepositoryThrows() =
        runTest {
            val throwingRepo = mockk<SettingsRepository>()
            every { throwingRepo.getLanguage() } returns flow { throw IllegalStateException("read failure") }

            val result = GetSettingUseCase<AppLanguage>(getter = throwingRepo::getLanguage)().first()

            assertTrue(result.isFailure)
        }
}

class SetLanguageUseCaseTest {
    private lateinit var languageFlow: MutableStateFlow<AppLanguage>
    private lateinit var setLanguageUseCase: SetSettingUseCase<AppLanguage>
    private lateinit var getLanguageUseCase: GetSettingUseCase<AppLanguage>

    @BeforeTest
    fun setup() {
        languageFlow = MutableStateFlow(AppLanguage.SYSTEM)
        val settingsRepository = mockk<SettingsRepository>()
        every { settingsRepository.getLanguage() } returns languageFlow
        coEvery { settingsRepository.setLanguage(any()) } answers { languageFlow.value = firstArg() }
        setLanguageUseCase = SetSettingUseCase(setter = settingsRepository::setLanguage)
        getLanguageUseCase = GetSettingUseCase(getter = settingsRepository::getLanguage)
    }

    @Test
    fun invoke_shouldPersistFrenchLanguage_whenCalledWithFrench() =
        runTest {
            setLanguageUseCase(AppLanguage.FRENCH)

            val currentLanguage = getLanguageUseCase().first().getOrThrow()
            assertEquals(AppLanguage.FRENCH, currentLanguage)
        }

    @Test
    fun invoke_shouldChangeLanguageFromFrenchToSystem_whenCalledAgain() =
        runTest {
            setLanguageUseCase(AppLanguage.FRENCH)
            assertEquals(AppLanguage.FRENCH, getLanguageUseCase().first().getOrThrow())

            setLanguageUseCase(AppLanguage.SYSTEM)
            assertEquals(AppLanguage.SYSTEM, getLanguageUseCase().first().getOrThrow())
        }

    @Test
    fun invoke_shouldReturnFailure_whenRepositorySetLanguageThrows() =
        runTest {
            val throwingRepo = mockk<SettingsRepository>()
            coEvery { throwingRepo.setLanguage(any()) } throws IllegalStateException("write failure")

            val result = SetSettingUseCase<AppLanguage>(setter = throwingRepo::setLanguage)(AppLanguage.GERMAN)

            assertTrue(result.isFailure)
        }
}
