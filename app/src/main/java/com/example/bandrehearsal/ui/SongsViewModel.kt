package com.example.bandrehearsal.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bandrehearsal.data.SimulatedLoadException
import com.example.bandrehearsal.data.SongsRepository
import com.example.bandrehearsal.domain.Bpm
import com.example.bandrehearsal.domain.Song
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

class SongsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SongsRepository(application)

    private val _uiState = MutableStateFlow<SongsUiState>(SongsUiState.Loading)
    val uiState: StateFlow<SongsUiState> = _uiState.asStateFlow()

    private var songs: List<Song> = emptyList()
    private var loadJob: Job? = null

    init {
        loadSongs()
    }

    fun loadSongs(simulateFailure: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = SongsUiState.Loading
            try {
                songs = repository.loadSongs(simulateFailure)
                publishSongs()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SongsUiState.Error(e.toSongsError())
            }
        }
    }

    fun restoreInitialSongs() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = SongsUiState.Loading
            try {
                songs = repository.restoreInitialSongs()
                publishSongs()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SongsUiState.Error(e.toSongsError())
            }
        }
    }

    fun addSong(
        title: String,
        artist: String,
        bpmText: String,
        keyText: String,
        notesText: String,
    ) {
        val song = Song(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            artist = artist.trim(),
            bpm = bpmText.toBpmOrNull(),
            key = keyText.toNullIfBlank(),
            notes = notesText.toNullIfBlank(),
        )
        persist(songs + song)
    }

    fun updateSong(songId: String, bpm: Int?, notes: String?, isRehearsed: Boolean) {
        persist(
            songs.map { song ->
                if (song.id == songId) {
                    song.copy(
                        bpm = bpm?.takeIf { it in Bpm.range },
                        notes = notes?.toNullIfBlank(),
                        isRehearsed = isRehearsed,
                    )
                } else {
                    song
                }
            },
        )
    }

    fun removeSong(songId: String) {
        persist(songs.filterNot { it.id == songId })
    }

    fun clearAll() {
        persist(emptyList())
    }

    /** Só altera a lista quando ela já foi carregada, para nunca sobrescrever dados salvos. */
    private fun persist(newSongs: List<Song>) {
        val state = _uiState.value
        if (state !is SongsUiState.Success && state !is SongsUiState.Empty) return

        songs = newSongs
        publishSongs()
        viewModelScope.launch {
            try {
                repository.saveSongs(newSongs)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SongsUiState.Error(SongsError.SaveFailed)
            }
        }
    }

    private fun publishSongs() {
        _uiState.value = if (songs.isEmpty()) {
            SongsUiState.Empty
        } else {
            SongsUiState.Success(songs)
        }
    }

    private fun Throwable.toSongsError(): SongsError = when (this) {
        is SimulatedLoadException -> SongsError.Simulated
        is SerializationException -> SongsError.Corrupted
        else -> SongsError.Unreadable
    }

    private fun String.toNullIfBlank(): String? = trim().takeIf { it.isNotEmpty() }

    private fun String.toBpmOrNull(): Int? = trim().toIntOrNull()?.takeIf { it in Bpm.range }
}
