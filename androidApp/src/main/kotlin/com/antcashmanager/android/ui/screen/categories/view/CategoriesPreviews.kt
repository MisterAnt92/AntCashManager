package com.antcashmanager.android.ui.screen.categories.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElderlyWoman
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.LocalScreenHeaderConfigCallback
import com.antcashmanager.android.navigation.ScreenHeaderConfig
import com.antcashmanager.android.ui.components.layout.FoldableAwareLayout
import com.antcashmanager.android.ui.components.layout.LocalDisplayFeatures
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.android.ui.components.state.AntEmptyState
import com.antcashmanager.android.ui.components.state.AntErrorState
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.categories.CategoriesState
import com.antcashmanager.android.ui.screen.categories.CategoriesViewModel
import com.antcashmanager.android.ui.screen.categories.CategoryEvent
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.util.translateCategory
import com.antcashmanager.domain.model.Category
import org.koin.androidx.compose.koinViewModel

@Preview(showBackground = true, name = "CategoriesScreen - 10 inch", widthDp = 840, heightDp = 1280)
@Composable
private fun CategoriesContentPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoriesContent(
            state =
                CategoriesState(
                    expenseCategories =
                        listOf(
                            Category(
                                id = 1,
                                name = "Casa",
                                icon = "home",
                                color = 0xFF4FC3F7,
                                type = "EXPENSE",
                                isDefault = true,
                            ),
                            Category(
                                id = 2,
                                name = "Cibo",
                                icon = "restaurant",
                                color = 0xFFE57373,
                                type = "EXPENSE",
                                isDefault = true,
                            ),
                            Category(
                                id = 3,
                                name = "Shopping",
                                icon = "shopping_bag",
                                color = 0xFFDCE775,
                                type = "EXPENSE",
                            ),
                        ),
                    incomeCategories =
                        listOf(
                            Category(
                                id = 10,
                                name = "Stipendio",
                                icon = "payments",
                                color = 0xFF81C784,
                                type = "INCOME",
                                isDefault = true,
                            ),
                            Category(
                                id = 11,
                                name = "Freelance",
                                icon = "work",
                                color = 0xFFA1887F,
                                type = "INCOME",
                                isDefault = true,
                            ),
                        ),
                ),
            modifier = Modifier,
        )
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - Empty")
@Composable
private fun CategoriesContentEmptyPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoriesContent(
            state =
                CategoriesState(
                    expenseCategories = emptyList(),
                    incomeCategories = emptyList(),
                ),
            modifier = Modifier,
        )
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - Dark")
@Composable
private fun CategoriesContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategoriesContent(
            state =
                CategoriesState(
                    expenseCategories =
                        listOf(
                            Category(
                                id = 1,
                                name = "Trasporti",
                                icon = "directions_car",
                                color = 0xFF64B5F6,
                                type = "EXPENSE",
                                isDefault = true,
                            ),
                        ),
                    incomeCategories =
                        listOf(
                            Category(
                                id = 10,
                                name = "Stipendio",
                                icon = "payments",
                                color = 0xFF81C784,
                                type = "INCOME",
                                isDefault = true,
                            ),
                        ),
                ),
            modifier = Modifier,
        )
    }
}

@Preview(showBackground = true, name = "AddCategoryDialog")
@Composable
private fun AddCategoryDialogPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AddCategoryDialog(
            onConfirm = { _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — CategoriesScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "CategoriesScreen - Light")
@Composable
private fun CategoriesScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoriesScreen(state = CategoriesState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategoriesScreen(state = CategoriesState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - 2x", fontScale = 2.0f)
@Composable
private fun CategoriesScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoriesScreen(state = CategoriesState(), onEvent = {})
    }
}
