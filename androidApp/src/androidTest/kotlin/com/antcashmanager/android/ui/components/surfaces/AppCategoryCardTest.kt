package com.antcashmanager.android.ui.components.surfaces

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.antcashmanager.android.test.base.BaseInstrumentationTest
import com.antcashmanager.compose.surfaces.AppCategoryCard
import com.antcashmanager.compose.theme.AntCashManagerTheme
import org.junit.Test

/**
 * Instrumentation tests per [AppCategoryCard] component.
 *
 * Testa:
 * - Visualizzazione del nome categoria
 * - Click callback
 * - Visualizzazione del subtitle opzionale
 */
class AppCategoryCardTest : BaseInstrumentationTest() {
    @Test
    fun categoryCard_shouldDisplayCategoryName() {
        composeTestRule.setContent {
            AntCashManagerTheme {
                AppCategoryCard(
                    name = "Alimentari",
                    icon = Icons.Filled.Fastfood,
                    colorValue = 0xFF4CAF50,
                    isSelected = false,
                    onClick = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("Alimentari")
            .assertIsDisplayed()
    }

    @Test
    fun categoryCard_shouldCallOnClick_whenClicked() {
        var clicked = false

        composeTestRule.setContent {
            AntCashManagerTheme {
                AppCategoryCard(
                    name = "Alimentari",
                    icon = null,
                    colorValue = 0xFF4CAF50,
                    isSelected = false,
                    onClick = { clicked = true },
                )
            }
        }

        composeTestRule
            .onNodeWithText("Alimentari")
            .performClick()

        assert(clicked)
    }

    @Test
    fun categoryCard_shouldDisplaySubtitle_whenProvided() {
        composeTestRule.setContent {
            AntCashManagerTheme {
                AppCategoryCard(
                    name = "Alimentari",
                    icon = null,
                    colorValue = 0xFF4CAF50,
                    isSelected = false,
                    onClick = {},
                    subtitle = "Uscita",
                )
            }
        }

        composeTestRule
            .onNodeWithText("Uscita")
            .assertIsDisplayed()
    }

    @Test
    fun categoryCard_shouldDisplayInitial_whenIconIsNull() {
        composeTestRule.setContent {
            AntCashManagerTheme {
                AppCategoryCard(
                    name = "Alimentari",
                    icon = null,
                    colorValue = 0xFF4CAF50,
                    isSelected = false,
                    onClick = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("A")
            .assertIsDisplayed()
    }
}
