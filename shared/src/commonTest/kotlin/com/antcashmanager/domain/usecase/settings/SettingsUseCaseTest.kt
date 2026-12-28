package com.antcashmanager.domain.usecase.settings

import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.testutil.FakeSettingsRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

class GetThemeUseCaseTest {
    private lateinit var fakeRepo: FakeSettingsRepository
    private lateinit var useCase: GetSettingUseCase<AppTheme>

    @BeforeTest
    fun setup() {
        fakeRepo = FakeSettingsRepository()
        useCase = GetSettingUseCase<AppTheme>(getter = fakeRepo::getTheme)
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
            fakeRepo.setTheme(AppTheme.DARK)

            val theme = useCase().first().getOrThrow()
            assertEquals(AppTheme.DARK, theme)
        }

    @Test
    fun invokeReturnsLIGHTAfterSettingLightTheme() =
        runTest {
            fakeRepo.setTheme(AppTheme.LIGHT)

            val theme = useCase().first().getOrThrow()
            assertEquals(AppTheme.LIGHT, theme)
        }
}

class SetThemeUseCaseTest {
    private lateinit var fakeRepo: FakeSettingsRepository
    private lateinit var setThemeUseCase: SetSettingUseCase<AppTheme>
    private lateinit var getThemeUseCase: GetSettingUseCase<AppTheme>

    @BeforeTest
    fun setup() {
        fakeRepo = FakeSettingsRepository()
        setThemeUseCase = SetSettingUseCase<AppTheme>(setter = fakeRepo::setTheme)
        getThemeUseCase = GetSettingUseCase<AppTheme>(getter = fakeRepo::getTheme)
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
    private lateinit var fakeRepo: FakeSettingsRepository
    private lateinit var useCase: GetSettingUseCase<AppLanguage>

    @BeforeTest
    fun setup() {
        fakeRepo = FakeSettingsRepository()
        useCase = GetSettingUseCase<AppLanguage>(getter = fakeRepo::getLanguage)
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
            fakeRepo.setLanguage(AppLanguage.ITALIAN)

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
    private lateinit var fakeRepo: FakeSettingsRepository
    private lateinit var setLanguageUseCase: SetSettingUseCase<AppLanguage>
    private lateinit var getLanguageUseCase: GetSettingUseCase<AppLanguage>

    @BeforeTest
    fun setup() {
        fakeRepo = FakeSettingsRepository()
        setLanguageUseCase = SetSettingUseCase<AppLanguage>(setter = fakeRepo::setLanguage)
        getLanguageUseCase = GetSettingUseCase<AppLanguage>(getter = fakeRepo::getLanguage)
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
