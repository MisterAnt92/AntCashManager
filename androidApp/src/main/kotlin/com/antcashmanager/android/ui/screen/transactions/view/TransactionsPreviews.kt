package com.antcashmanager.android.ui.screen.transactions.view

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import co.touchlab.kermit.Logger
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.AppRoute
import com.antcashmanager.android.navigation.LocalScreenHeaderConfigCallback
import com.antcashmanager.android.navigation.navigateToAddTransaction
import com.antcashmanager.android.navigation.ScreenHeaderConfig
import com.antcashmanager.android.ui.base.LocalMultiPaneCoordinator
import com.antcashmanager.android.ui.components.animation.SkeletonLoader
import com.antcashmanager.android.ui.components.filter.DateRangeFilter
import com.antcashmanager.android.ui.components.filter.SearchComponent
import com.antcashmanager.android.ui.components.layout.FoldableAwareLayout
import com.antcashmanager.android.ui.components.layout.LocalDisplayFeatures
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.android.ui.components.state.AntEmptyState
import com.antcashmanager.android.ui.components.state.AntErrorState
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionDisplayType
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import com.antcashmanager.android.ui.screen.transactions.TransactionsState
import com.antcashmanager.android.ui.screen.transactions.TransactionsViewModel
import com.antcashmanager.android.ui.screen.transactions.event.TransactionsEvent

@Preview(showBackground = true, name = "TransactionsContent - Light")
@Composable
private fun TransactionsContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsContent(
            params = TransactionsContentParams(
                state = TransactionsState(),
                onEvent = {},
                navController = null,
                transactionDisplayType = TransactionDisplayType.TREND,
            ),
        )
    }
}

@Preview(showBackground = true, name = "TransactionsContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionsContent(
            params = TransactionsContentParams(
                state = TransactionsState(),
                onEvent = {},
                navController = null,
                transactionDisplayType = TransactionDisplayType.TREND,
            ),
        )
    }
}

@Preview(showBackground = true, name = "TransactionsContent - 2x", fontScale = 2.0f)
@Composable
private fun TransactionsContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsContent(
            params = TransactionsContentParams(
                state = TransactionsState(),
                onEvent = {},
                navController = null,
                transactionDisplayType = TransactionDisplayType.TREND,
            ),
        )
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — TransactionsScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "TransactionsScreen - Light")
@Composable
private fun TransactionsScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsScreen(state = TransactionsState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "TransactionsScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionsScreen(state = TransactionsState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "TransactionsScreen - 2x", fontScale = 2.0f)
@Composable
private fun TransactionsScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsScreen(state = TransactionsState(), onEvent = {})
    }
}
