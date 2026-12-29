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
import com.antcashmanager.compose.layout.FoldableAwareLayout
import com.antcashmanager.compose.layout.LocalDisplayFeatures
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.compose.feedback.AntEmptyState
import com.antcashmanager.compose.feedback.AntErrorState
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.android.ui.screen.categories.CategoriesState
import com.antcashmanager.android.ui.screen.categories.CategoriesViewModel
import com.antcashmanager.android.ui.screen.categories.CategoryEvent
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.android.util.translateCategory
import com.antcashmanager.domain.model.Category
import org.koin.androidx.compose.koinViewModel

/** Map icon key names to Material Icons. */
val categoryIconMap: Map<String, ImageVector> =
    mapOf(
        // Existing icons
        "home" to Icons.Default.Home,
        "directions_car" to Icons.Default.DirectionsCar,
        "restaurant" to Icons.Default.Restaurant,
        "receipt_long" to Icons.AutoMirrored.Filled.ReceiptLong,
        "local_dining" to Icons.Default.LocalDining,
        "theater_comedy" to Icons.Default.TheaterComedy,
        "local_hospital" to Icons.Default.LocalHospital,
        "shopping_bag" to Icons.Default.ShoppingBag,
        "school" to Icons.Default.School,
        "more_horiz" to Icons.Default.MoreHoriz,
        "payments" to Icons.Default.Payments,
        "savings" to Icons.Default.Savings,
        "currency_exchange" to Icons.Default.CurrencyExchange,
        "trending_up" to Icons.AutoMirrored.Filled.TrendingUp,
        "work" to Icons.Default.Work,
        "redeem" to Icons.Default.Redeem,
        "flight" to Icons.Default.Flight,
        "fitness_center" to Icons.Default.FitnessCenter,
        "pets" to Icons.Default.Pets,
        "directions_bus" to Icons.Default.DirectionsBus,
        "lightbulb" to Icons.Default.Lightbulb,
        "celebration" to Icons.Default.Celebration,
        "subscriptions" to Icons.Default.Subscriptions,
        "fastfood" to Icons.Default.Fastfood,
        "star" to Icons.Default.Star,
        "volunteer_activism" to Icons.Default.VolunteerActivism,
        "directions_bike" to Icons.AutoMirrored.Filled.DirectionsBike,
        "shopping_cart" to Icons.Default.ShoppingCart,
        "coffee" to Icons.Default.Coffee,
        "spa" to Icons.Default.Spa,
        // New icons
        "local_bar" to Icons.Default.LocalBar,
        "local_cafe" to Icons.Default.LocalCafe,
        "music_note" to Icons.Default.MusicNote,
        "movie" to Icons.Default.Movie,
        "sports_esports" to Icons.Default.SportsEsports,
        "account_balance" to Icons.Default.AccountBalance,
        "credit_card" to Icons.Default.CreditCard,
        "smartphone" to Icons.Default.Smartphone,
        "laptop" to Icons.Default.Laptop,
        "child_care" to Icons.Default.ChildCare,
        "local_gas_station" to Icons.Default.LocalGasStation,
        "build" to Icons.Default.Build,
        "beach_access" to Icons.Default.BeachAccess,
        "percent" to Icons.Default.Percent,
        "two_wheeler" to Icons.Default.TwoWheeler,
        "storefront" to Icons.Default.Storefront,
        "umbrella" to Icons.Default.Umbrella,
        "sports_soccer" to Icons.Default.SportsSoccer,
        "medication" to Icons.Default.Medication,
        "elderly_woman" to Icons.Default.ElderlyWoman,
    )


@Composable
fun getIconContentDescription(iconKey: String): String {
    val resId =
        when (iconKey) {
            "home" -> R.string.icon_home
            "directions_car" -> R.string.icon_directions_car
            "restaurant" -> R.string.icon_restaurant
            "receipt_long" -> R.string.icon_receipt_long
            "local_dining" -> R.string.icon_local_dining
            "theater_comedy" -> R.string.icon_theater_comedy
            "local_hospital" -> R.string.icon_local_hospital
            "shopping_bag" -> R.string.icon_shopping_bag
            "school" -> R.string.icon_school
            "more_horiz" -> R.string.icon_more_horiz
            "payments" -> R.string.icon_payments
            "savings" -> R.string.icon_savings
            "currency_exchange" -> R.string.icon_currency_exchange
            "trending_up" -> R.string.icon_trending_up
            "work" -> R.string.icon_work
            "redeem" -> R.string.icon_redeem
            "flight" -> R.string.icon_flight
            "fitness_center" -> R.string.icon_fitness_center
            "pets" -> R.string.icon_pets
            "directions_bus" -> R.string.icon_directions_bus
            "lightbulb" -> R.string.icon_lightbulb
            "celebration" -> R.string.icon_celebration
            "subscriptions" -> R.string.icon_subscriptions
            "fastfood" -> R.string.icon_fastfood
            "star" -> R.string.icon_star
            "volunteer_activism" -> R.string.icon_volunteer_activism
            "directions_bike" -> R.string.icon_directions_bike
            "shopping_cart" -> R.string.icon_shopping_cart
            "coffee" -> R.string.icon_coffee
            "spa" -> R.string.icon_spa
            "local_bar" -> R.string.icon_local_bar
            "local_cafe" -> R.string.icon_local_cafe
            "music_note" -> R.string.icon_music_note
            "movie" -> R.string.icon_movie
            "sports_esports" -> R.string.icon_sports_esports
            "account_balance" -> R.string.icon_account_balance
            "credit_card" -> R.string.icon_credit_card
            "smartphone" -> R.string.icon_smartphone
            "laptop" -> R.string.icon_laptop
            "child_care" -> R.string.icon_child_care
            "local_gas_station" -> R.string.icon_local_gas_station
            "build" -> R.string.icon_build
            "beach_access" -> R.string.icon_beach_access
            "percent" -> R.string.icon_percent
            "two_wheeler" -> R.string.icon_two_wheeler
            "storefront" -> R.string.icon_storefront
            "umbrella" -> R.string.icon_umbrella
            "sports_soccer" -> R.string.icon_sports_soccer
            "medication" -> R.string.icon_medication
            "elderly_woman" -> R.string.icon_elderly_woman
            else -> R.string.categories_icon_label
        }
    return stringResource(resId)
}

val categoryColors =
    listOf(
        // Reds
        0xFFEF5350L, 0xFFE57373L,
        // Oranges
        0xFFFF7043L, 0xFFFF8A65L,
        // Ambers/Yellows
        0xFFFFA726L, 0xFFFFB74DL, 0xFFFFD54FL,
        // Limes/Greens
        0xFFD4E157L, 0xFFDCE775L, 0xFF81C784L, 0xFF66BB6AL,
        // Teals/Cyans
        0xFF26A69AL, 0xFF4DB6ACL, 0xFF4FC3F7L,
        // Blues
        0xFF42A5F5L, 0xFF64B5F6L,
        // Indigos/Purples
        0xFF5C6BC0L, 0xFF7986CBL, 0xFFBA68C8L, 0xFF8E24AAL,
        // Pinks
        0xFFE91E63L, 0xFFF06292L,
        // Neutrals
        0xFFA1887FL, 0xFF90A4AEL,
    )

/**
 * Route: binds [CategoriesViewModel] from Koin and forwards state to [CategoriesScreen].
 * Glue only, no UI of its own.
 */

@Composable
fun CategoriesRoute() {
    val viewModel: CategoriesViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    CategoriesScreen(state = state, onEvent = viewModel::emitEvent)
}

/** Stateless categories screen: all data comes from [state], all actions go to [onEvent]. */
@Composable
internal fun CategoriesScreen(
    state: CategoriesState,
    onEvent: (CategoryEvent) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Show error snackbar when errorState changes
    LaunchedEffect(state.errorState.isError) {
        if (state.errorState.isError && state.errorState.message != null) {
            snackbarHostState.showSnackbar(state.errorState.message!!)
        }
    }

    Box {
        Column {
            OrphanCategoriesBanner(
                orphanCategories = state.orphanCategories,
                onReassignClick = { orphan ->
                    onEvent(CategoryEvent.ShowReassignOrphanCategoryEvent(orphan))
                },
            )
            CategoriesContent(
                state = state,
                onAddCategory = { name, icon, color, type ->
                    onEvent(CategoryEvent.AddCategoryEvent(name, icon, color, type))
                },
                onUpdateCategory = { category ->
                    onEvent(CategoryEvent.UpdateCategoryEvent(category))
                },
                onDeleteCategory = { category ->
                    onEvent(CategoryEvent.DeleteCategoryEvent(category))
                },
                onSetCategoryHidden = { category, hidden ->
                    onEvent(CategoryEvent.SetCategoryHiddenEvent(category, hidden))
                },
                onReorderCategories = { categories ->
                    onEvent(CategoryEvent.ReorderCategoriesEvent(categories))
                },
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
        }

        state.reassigningOrphan?.let { orphan ->
            ReassignOrphanCategoryDialog(
                orphan = orphan,
                categories = state.categories,
                onSelectCategory = { targetCategory ->
                    onEvent(CategoryEvent.ReassignOrphanCategoryEvent(orphan, targetCategory))
                },
                onDismiss = { onEvent(CategoryEvent.ShowReassignOrphanCategoryEvent(null)) },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
        )
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - Light")
@Composable
private fun CategoriesScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoriesScreen(state = CategoriesState(isLoading = false), onEvent = {})
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategoriesScreen(state = CategoriesState(isLoading = false), onEvent = {})
    }
}

@Preview(showBackground = true, name = "CategoriesScreen - 2x", fontScale = 2.0f)
@Composable
private fun CategoriesScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoriesScreen(state = CategoriesState(isLoading = false), onEvent = {})
    }
}
