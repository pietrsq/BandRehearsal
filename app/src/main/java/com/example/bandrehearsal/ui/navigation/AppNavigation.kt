package com.example.bandrehearsal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.bandrehearsal.ui.SongsViewModel
import com.example.bandrehearsal.ui.screens.AddSongScreen
import com.example.bandrehearsal.ui.screens.SongDetailScreen
import com.example.bandrehearsal.ui.screens.SongListScreen
import kotlinx.serialization.Serializable

/** Rotas (chaves do Navigation 3). A tela de detalhes recebe apenas o id da música. */
@Serializable
data object SongListRoute : NavKey

@Serializable
data class SongDetailRoute(val songId: String) : NavKey

@Serializable
data object AddSongRoute : NavKey

@Composable
fun BandRehearsalApp() {
    val viewModel: SongsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(SongListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<SongListRoute> {
                SongListScreen(
                    uiState = uiState,
                    onSongClick = { songId -> backStack.add(SongDetailRoute(songId)) },
                    onAddClick = { backStack.add(AddSongRoute) },
                    onDeleteSong = { songId -> viewModel.removeSong(songId) },
                    onReload = { viewModel.loadSongs() },
                    onSimulateError = { viewModel.loadSongs(simulateFailure = true) },
                    onClearAll = { viewModel.clearAll() },
                    onRestoreInitial = { viewModel.restoreInitialSongs() },
                )
            }
            entry<SongDetailRoute> { route ->
                SongDetailScreen(
                    uiState = uiState,
                    songId = route.songId,
                    onSave = { songId, bpm, notes, isRehearsed ->
                        viewModel.updateSong(songId, bpm, notes, isRehearsed)
                        backStack.removeLastOrNull()
                    },
                    onBack = { backStack.removeLastOrNull() },
                )
            }
            entry<AddSongRoute> {
                AddSongScreen(
                    onSave = { title, artist, bpm, key, notes ->
                        viewModel.addSong(title, artist, bpm, key, notes)
                        backStack.removeLastOrNull()
                    },
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
