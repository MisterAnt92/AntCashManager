package com.antcashmanager.android.ui.components.card

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import com.antcashmanager.android.test.base.BaseInstrumentationTest
import com.antcashmanager.compose.surfaces.EqualHeightRow
import com.antcashmanager.compose.surfaces.equalHeightCell
import com.antcashmanager.compose.theme.AntCashManagerTheme
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Test strumentali di [EqualHeightRow]: le celle affiancate devono avere la
 * stessa altezza anche quando il contenuto è diverso.
 */
class EqualHeightRowTest : BaseInstrumentationTest() {
    @Test
    fun equalHeightRow_cellsShareHeight_whenContentDiffers() {
        composeTestRule.setContent {
            AntCashManagerTheme(dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EqualHeightRow {
                        Column(modifier = equalHeightCell(Modifier.testTag(TAG_SHORT))) {
                            Text(text = "Entrate")
                        }
                        Column(modifier = equalHeightCell(Modifier.testTag(TAG_TALL))) {
                            Text(text = "Uscite")
                            Text(text = "-28%")
                            Text(text = "€66,10")
                        }
                    }
                }
            }
        }

        val shortHeight = composeTestRule.onNodeWithTag(TAG_SHORT).fetchSemanticsNode().size.height
        val tallHeight = composeTestRule.onNodeWithTag(TAG_TALL).fetchSemanticsNode().size.height

        assertEquals(tallHeight, shortHeight)
    }

    private companion object {
        const val TAG_SHORT = "equal_height_short"
        const val TAG_TALL = "equal_height_tall"
    }
}
