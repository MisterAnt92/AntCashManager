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

/**
 * Returns a localized content description for a given icon key.
 */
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

@Composable
fun CategoriesScreen() {
    val viewModel: CategoriesViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Show error snackbar when errorState changes
    LaunchedEffect(state.errorState.isError) {
        if (state.errorState.isError && state.errorState.message != null) {
            snackbarHostState.showSnackbar(state.errorState.message!!)
        }
    }

    Box {
        CategoriesContent(
            state = state,
            onAddCategory = { name, icon, color, type ->
                viewModel.emitEvent(CategoryEvent.AddCategoryEvent(name, icon, color, type))
            },
            onUpdateCategory = { category ->
                viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(category))
            },
            onDeleteCategory = { category ->
                viewModel.emitEvent(CategoryEvent.DeleteCategoryEvent(category))
            },
            onSetCategoryHidden = { category, hidden ->
                viewModel.emitEvent(CategoryEvent.SetCategoryHiddenEvent(category, hidden))
            },
            onReorderCategories = { categories ->
                viewModel.emitEvent(CategoryEvent.ReorderCategoriesEvent(categories))
            },
            onEvent = viewModel::emitEvent,
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
        )
    }
}

@Composable
internal fun CategoriesContent(
    state: CategoriesState,
    onAddCategory: (String, String, Long, String) -> Unit = { _, _, _, _ -> },
    onUpdateCategory: (Category) -> Unit = {},
    onDeleteCategory: (Category) -> Unit = {},
    onSetCategoryHidden: (Category, Boolean) -> Unit = { _, _ -> },
    onReorderCategories: (List<Category>) -> Unit = {},
    onEvent: (CategoryEvent) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val selectedTab = state.selectedTabIndex
    var showAddDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }
    var showReorderDialog by remember { mutableStateOf(false) }
    var reorderDialogCategories by remember { mutableStateOf(emptyList<Category>()) }

    val currentCategories =
        if (selectedTab == 0) state.expenseCategories else state.incomeCategories
    val currentDefaultCategories =
        if (selectedTab == 0) state.defaultExpenseCategories else state.defaultIncomeCategories
    val currentCustomCategories =
        if (selectedTab == 0) state.customExpenseCategories else state.customIncomeCategories

    // Foldable device support
    val displayFeatures = LocalDisplayFeatures.current
    val adaptiveLayoutInfo = rememberAdaptiveLayoutInfo(displayFeatures = displayFeatures)
    val foldingFeature = adaptiveLayoutInfo.foldingFeature

    val tabs =
        listOf(
            stringResource(R.string.categories_tab_expense),
            stringResource(R.string.categories_tab_income),
        )
    val currentType = if (selectedTab == 0) "EXPENSE" else "INCOME"

    // Configure screen header with actions
    val headerConfigCallback = LocalScreenHeaderConfigCallback.current
    val categoriesTitle = stringResource(R.string.common_categories)
    LaunchedEffect(currentCategories.size, selectedTab) {
        headerConfigCallback?.invoke(
            ScreenHeaderConfig(
                title = categoriesTitle,
                hasOrderOption = false,
            ),
        )
    }

    if (state.isLoading) {
        CategoriesSkeletonLoader(
            horizontalPadding = adaptiveLayoutInfo.horizontalPadding,
            isExpanded = adaptiveLayoutInfo.isExpanded && !adaptiveLayoutInfo.hasFold,
            modifier = modifier,
        )
        return
    }

    // Error state overlay (FASE 5: Error Feedback UX)
    if (state.errorState.isError) {
        AntErrorState(
            mascotRes = R.drawable.ic_piggy_bank,
            title = state.errorState.message ?: stringResource(R.string.error_generic),
            subtitle = stringResource(R.string.error_generic_subtitle),
            modifier = modifier.fillMaxSize(),
            retryLabel = null,
            onRetry = null,
        )
        return
    }

    // FASE 1: Composable for list pane
    @Composable
    fun CategoryListPane() {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.categories_add_content_desc),
                    )
                }
            },
            modifier =
                modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("categories_screen"),
        ) { innerPadding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                            top = 0.dp,
                            end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                            bottom = innerPadding.calculateBottomPadding(),
                        ),
            ) {
                SecondaryTabRow(
                    selectedTabIndex = selectedTab,
                    indicator = {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTab),
                        )
                    },
                    divider = { HorizontalDivider() },
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { onEvent(CategoryEvent.SelectTabEvent(index)) },
                            text = { AppText(title, fontWeight = FontWeight.SemiBold) },
                        )
                    }
                }

                VerticalSpacer(SpacingSize.SM)

                val isGridLayout = adaptiveLayoutInfo.isExpanded && !adaptiveLayoutInfo.hasFold
                if (currentDefaultCategories.isEmpty() && currentCustomCategories.isEmpty()) {
                    AntEmptyState(
                        mascotRes = R.drawable.ic_ant_mascot,
                        title = stringResource(R.string.categories_empty),
                        subtitle = stringResource(R.string.categories_empty_subtitle),
                        modifier = Modifier.fillMaxSize(),
                        actionLabel = stringResource(R.string.categories_restore_defaults),
                        onAction = { onEvent(CategoryEvent.RestoreDefaultCategoriesEvent) },
                    )
                } else if (isGridLayout) {
                    // FASE 2: Tablet 3-column grid for expanded screens without fold
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 80.dp),
                    ) {
                        item(key = "default_section_header", span = { GridItemSpan(maxLineSpan) }) {
                            CategorySectionHeader(
                                title = stringResource(R.string.categories_default_section),
                                count = currentDefaultCategories.size,
                                onReorder = {
                                    onEvent(CategoryEvent.LogReorderOpenedEvent)
                                    reorderDialogCategories = currentDefaultCategories.filterNot { it.isHidden }
                                    showReorderDialog = true
                                },
                            )
                        }
                        items(currentDefaultCategories, key = { if (it.id != 0L) it.id else "${it.type}_${it.name}" }) { category ->
                            CategoryItem(
                                category = category,
                                onClick = {
                                    onEvent(CategoryEvent.LogItemClickedEvent(category.name, currentDefaultCategories.indexOf(category)))
                                    categoryToEdit = category
                                },
                                onDelete = {
                                    if (!category.isDefault) {
                                        categoryToDelete = category
                                    }
                                },
                                onToggleHidden = { onSetCategoryHidden(category, !category.isHidden) },
                                budget = state.budgets[category.id],
                                spentAmount = state.categoryExpenseTotals[category.id] ?: 0.0,
                                onSetBudget = { onEvent(CategoryEvent.OpenBudgetDialogEvent(category.id)) },
                            )
                        }
                        item(key = "custom_section_header", span = { GridItemSpan(maxLineSpan) }) {
                            CategorySectionHeader(
                                title = stringResource(R.string.categories_custom_section),
                                count = currentCustomCategories.size,
                                onReorder = {
                                    onEvent(CategoryEvent.LogReorderOpenedEvent)
                                    reorderDialogCategories = currentCustomCategories.filterNot { it.isHidden }
                                    showReorderDialog = true
                                },
                            )
                        }
                        items(currentCustomCategories, key = { if (it.id != 0L) it.id else "custom_${it.type}_${it.name}" }) { category ->
                            CategoryItem(
                                category = category,
                                onClick = {
                                    onEvent(CategoryEvent.LogItemClickedEvent(category.name, currentCustomCategories.indexOf(category)))
                                    categoryToEdit = category
                                },
                                onDelete = { categoryToDelete = category },
                                onToggleHidden = { onSetCategoryHidden(category, !category.isHidden) },
                                budget = state.budgets[category.id],
                                spentAmount = state.categoryExpenseTotals[category.id] ?: 0.0,
                                onSetBudget = { onEvent(CategoryEvent.OpenBudgetDialogEvent(category.id)) },
                            )
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            TextButton(
                                onClick = { onEvent(CategoryEvent.RestoreDefaultCategoriesEvent) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                AppText(stringResource(R.string.categories_restore_defaults))
                            }
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) { VerticalSpacer(SpacingSize.XXXL) }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item(key = "default_section_header") {
                            CategorySectionHeader(
                                title = stringResource(R.string.categories_default_section),
                                count = currentDefaultCategories.size,
                                onReorder = {
                                    onEvent(CategoryEvent.LogReorderOpenedEvent)
                                    reorderDialogCategories = currentDefaultCategories.filterNot { it.isHidden }
                                    showReorderDialog = true
                                },
                            )
                        }
                        items(currentDefaultCategories, key = { if (it.id != 0L) it.id else "${it.type}_${it.name}" }) { category ->
                            CategoryItem(
                                category = category,
                                onClick = {
                                    onEvent(CategoryEvent.LogItemClickedEvent(category.name, currentDefaultCategories.indexOf(category)))
                                    categoryToEdit = category
                                },
                                onDelete = {
                                    if (!category.isDefault) {
                                        categoryToDelete = category
                                    }
                                },
                                onToggleHidden = { onSetCategoryHidden(category, !category.isHidden) },
                                budget = state.budgets[category.id],
                                spentAmount = state.categoryExpenseTotals[category.id] ?: 0.0,
                                onSetBudget = { onEvent(CategoryEvent.OpenBudgetDialogEvent(category.id)) },
                            )
                        }
                        item(key = "custom_section_header") {
                            CategorySectionHeader(
                                title = stringResource(R.string.categories_custom_section),
                                count = currentCustomCategories.size,
                                onReorder = {
                                    onEvent(CategoryEvent.LogReorderOpenedEvent)
                                    reorderDialogCategories = currentCustomCategories.filterNot { it.isHidden }
                                    showReorderDialog = true
                                },
                            )
                        }
                        items(currentCustomCategories, key = { if (it.id != 0L) it.id else "custom_${it.type}_${it.name}" }) { category ->
                            CategoryItem(
                                category = category,
                                onClick = {
                                    onEvent(CategoryEvent.LogItemClickedEvent(category.name, currentCustomCategories.indexOf(category)))
                                    categoryToEdit = category
                                },
                                onDelete = { categoryToDelete = category },
                                onToggleHidden = { onSetCategoryHidden(category, !category.isHidden) },
                                budget = state.budgets[category.id],
                                spentAmount = state.categoryExpenseTotals[category.id] ?: 0.0,
                                onSetBudget = { onEvent(CategoryEvent.OpenBudgetDialogEvent(category.id)) },
                            )
                        }
                        item {
                            TextButton(
                                onClick = { onEvent(CategoryEvent.RestoreDefaultCategoriesEvent) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                AppText(stringResource(R.string.categories_restore_defaults))
                            }
                        }
                        item { VerticalSpacer(SpacingSize.XXXL) }
                    }
                }
            }
        }
    }

    // Main layout logic - split-pane or single-pane
    if (adaptiveLayoutInfo.hasFold && foldingFeature != null) {
        FoldableAwareLayout(
            foldingFeature = foldingFeature,
            modifier = Modifier.fillMaxSize(),
            topContent = { _, _ ->
                CategoryListPane()
            },
            bottomContent = { _, _ ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppText(
                        text = "Select a category to view details",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    } else {
        CategoryListPane()
    }

    if (showAddDialog || categoryToEdit != null) {
        AddCategoryDialog(
            categoryToEdit = categoryToEdit,
            onConfirm = { name, icon, color, isHidden ->
                if (categoryToEdit != null) {
                    onUpdateCategory(
                        categoryToEdit!!.copy(
                            name = name,
                            icon = icon,
                            color = color,
                            isHidden = isHidden,
                        ),
                    )
                } else {
                    onAddCategory(name, icon, color, currentType)
                }
                showAddDialog = false
                categoryToEdit = null
            },
            onDismiss = {
                showAddDialog = false
                categoryToEdit = null
            },
        )
    }

    if (showReorderDialog) {
        CategoriesReorderDialog(
            categories = reorderDialogCategories,
            onDismiss = { showReorderDialog = false },
            onConfirm = { reordered ->
                onReorderCategories(reordered)
                showReorderDialog = false
            },
        )
    }

    // BudgetEditDialog — driven by state.editingBudgetCategoryId
    val editingBudgetCategoryId = state.editingBudgetCategoryId
    if (editingBudgetCategoryId != null) {
        val budgetCategory = state.categories.find { it.id == editingBudgetCategoryId }
        if (budgetCategory != null) {
            BudgetEditDialog(
                categoryName = translateCategory(budgetCategory.name),
                existingBudget = state.budgets[editingBudgetCategoryId],
                onConfirm = { limit ->
                    onEvent(CategoryEvent.SetBudgetEvent(editingBudgetCategoryId, limit))
                },
                onDelete = if (state.budgets.containsKey(editingBudgetCategoryId)) {
                    { onEvent(CategoryEvent.DeleteBudgetEvent(editingBudgetCategoryId)) }
                } else null,
                onDismiss = { onEvent(CategoryEvent.OpenBudgetDialogEvent(null)) },
            )
        }
    }

    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { AppText(stringResource(R.string.categories_delete_title)) },
            text = {
                AppText(
                    stringResource(
                        R.string.categories_delete_message,
                        translateCategory(category.name),
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory(category)
                        categoryToDelete = null
                    },
                ) {
                    AppText(
                        stringResource(R.string.dialog_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun CategorySectionHeader(
    title: String,
    count: Int,
    onReorder: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(
            text = "$title ($count)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (count > 1) {
            TextButton(onClick = onReorder) {
                AppText(stringResource(R.string.categories_reorder))
            }
        }
    }
}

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
