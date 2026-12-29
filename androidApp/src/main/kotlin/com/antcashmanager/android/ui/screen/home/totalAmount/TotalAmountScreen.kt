package com.antcashmanager.android.ui.screen.home.totalAmount

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.screen.home.totalAmount.view.TotalAmountContent
import com.antcashmanager.compose.theme.AntCashManagerTheme
import org.koin.androidx.compose.koinViewModel

/** Route: binds [TotalAmountViewModel] from Koin and forwards state to [TotalAmountScreen]. */
@Composable
fun TotalAmountRoute(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val viewModel: TotalAmountViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.emitEvent(TotalAmountEvent.ScreenOpenedEvent)
    }

    TotalAmountScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        onNavigateBack = { navController.safePopBackStack() },
        modifier = modifier,
    )
}

/** Stateless Total Amount screen: all data comes from [state], all actions go to [onEvent]. */
@Composable
internal fun TotalAmountScreen(
    state: TotalAmountState,
    onEvent: (TotalAmountEvent) -> Unit,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    TotalAmountContent(
        state = state,
        onRealBalanceInputChanged = { onEvent(TotalAmountEvent.UpdateRealBalanceInputEvent(it)) },
        onSaveRealBalance = { onEvent(TotalAmountEvent.SaveRealBalanceEvent) },
        onShowRealBalanceCardChanged = { onEvent(TotalAmountEvent.SetShowRealBalanceCardEvent(it)) },
        onDismissSaveResult = { onEvent(TotalAmountEvent.DismissSaveResultEvent) },
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@Preview(showBackground = true, name = "TotalAmountScreen - Light")
@Composable
private fun TotalAmountScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TotalAmountScreen(state = TotalAmountState(totalBalance = 1500.0, currentRealBalance = 1450.0), onEvent = {})
    }
}

@Preview(showBackground = true, name = "TotalAmountScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TotalAmountScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TotalAmountScreen(state = TotalAmountState(totalBalance = 1500.0, currentRealBalance = 1450.0), onEvent = {})
    }
}

@Preview(showBackground = true, name = "TotalAmountScreen - 2x", fontScale = 2.0f)
@Composable
private fun TotalAmountScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TotalAmountScreen(state = TotalAmountState(totalBalance = 1500.0, currentRealBalance = 1450.0), onEvent = {})
    }
}
