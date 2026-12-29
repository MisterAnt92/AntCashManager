package com.antcashmanager.android.ui.screen.functionalityList.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListConstant
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListEvent
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListState
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListViewModel
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import org.koin.androidx.compose.koinViewModel

/** Route: ottiene [com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListViewModel] da Koin e inoltra lo state a [FunctionalityListScreen]. */
@Composable
fun FunctionalityListRoute(navController: NavController) {
    val viewModel: FunctionalityListViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.emitEvent(FunctionalityListEvent.Opened)
    }

    FunctionalityListScreen(state = state, onEvent = viewModel::emitEvent, navController = navController)
}

/**
 * Schermata "App functionality": elenco sintetico, raggruppato per categoria, delle funzioni
 * reali dell'app. Le voci sono solo informative: nessuna navigazione dalle sotto-funzionalità.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FunctionalityListScreen(
    state: FunctionalityListState,
    onEvent: (FunctionalityListEvent) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { AppText(stringResource(R.string.functionality_list_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.safePopBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { FunctionalityListIntro() }
            items(FunctionalityListConstant.categories, key = { it.id }) { category ->
                FunctionalityCategoryCard(
                    category = category,
                    expanded = category.id in state.expandedCategoryIds,
                    onToggle = { onEvent(FunctionalityListEvent.ToggleCategory(category.id)) },
                )
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — FunctionalityListScreen
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "FunctionalityListScreen - Light")
@Composable
private fun FunctionalityListScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityListScreen(
            state = FunctionalityListState(expandedCategoryIds = setOf("transactions")),
            onEvent = {},
            navController = rememberNavController(),
        )
    }
}

@Preview(showBackground = true, name = "FunctionalityListScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FunctionalityListScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        FunctionalityListScreen(
            state = FunctionalityListState(),
            onEvent = {},
            navController = rememberNavController(),
        )
    }
}

@Preview(showBackground = true, name = "FunctionalityListScreen - 2x", fontScale = 2.0f)
@Composable
private fun FunctionalityListScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityListScreen(
            state = FunctionalityListState(expandedCategoryIds = setOf("categories")),
            onEvent = {},
            navController = rememberNavController(),
        )
    }
}
