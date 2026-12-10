package com.example.bandrehearsal.ui

import com.example.bandrehearsal.domain.Song

/** Possíveis motivos de falha mostrados ao usuário. */
enum class SongsError {
    Unreadable,
    Corrupted,
    Simulated,
    SaveFailed,
}

/** Estados da operação assíncrona de carregar/salvar o repertório. */
sealed interface SongsUiState {
    data object Loading : SongsUiState
    data object Empty : SongsUiState
    data class Success(val songs: List<Song>) : SongsUiState
    data class Error(val reason: SongsError) : SongsUiState
}
