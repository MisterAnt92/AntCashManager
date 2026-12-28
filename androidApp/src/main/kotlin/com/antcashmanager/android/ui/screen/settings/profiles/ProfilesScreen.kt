package com.antcashmanager.android.ui.screen.settings.profiles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.screen.settings.profiles.view.ProfilesContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfilesScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val viewModel: ProfilesViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfilesContent(
        state = state,
        onEvent = viewModel::emitEvent,
        onNavigateBack = { navController.safePopBackStack() },
        modifier = modifier,
    )
}
