package com.antcashmanager.android.ui.screen.settings.profiles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.content.res.Configuration
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.screen.settings.profiles.view.ProfilesContent
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import org.koin.androidx.compose.koinViewModel

/**
 * Route: binds [ProfilesViewModel] from Koin and forwards state to [ProfilesScreen].
 * Glue only, no UI of its own.
 */
@Composable
fun ProfilesRoute(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val viewModel: ProfilesViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProfilesScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        navController = navController,
        modifier = modifier,
    )
}

/** Stateless profiles screen: all data comes from [state], all actions go to [onEvent]. */
@Composable
internal fun ProfilesScreen(
    state: ProfilesState,
    onEvent: (ProfilesEvent) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    ProfilesContent(
        state = state,
        onEvent = onEvent,
        onNavigateBack = { navController.safePopBackStack() },
        modifier = modifier,
    )
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — ProfilesScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "ProfilesScreen - Light")
@Composable
private fun ProfilesScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfilesScreen(state = ProfilesState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "ProfilesScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfilesScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ProfilesScreen(state = ProfilesState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "ProfilesScreen - 2x", fontScale = 2.0f)
@Composable
private fun ProfilesScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfilesScreen(state = ProfilesState(), onEvent = {}, navController = rememberNavController())
    }
}
