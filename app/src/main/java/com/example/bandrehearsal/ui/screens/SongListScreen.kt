package com.example.bandrehearsal.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bandrehearsal.R
import com.example.bandrehearsal.domain.Song
import com.example.bandrehearsal.ui.SongsError
import com.example.bandrehearsal.ui.SongsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongListScreen(
    uiState: SongsUiState,
    onSongClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onDeleteSong: (String) -> Unit,
    onReload: () -> Unit,
    onSimulateError: () -> Unit,
    onClearAll: () -> Unit,
    onRestoreInitial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.list_title)) },
                actions = {
                    IconButton(onClick = onReload) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.action_reload),
                        )
                    }
                    SongListMenu(
                        onSimulateError = onSimulateError,
                        onClearAll = onClearAll,
                        onRestoreInitial = onRestoreInitial,
                    )
                },
            )
        },
        floatingActionButton = {
            if (uiState is SongsUiState.Success || uiState is SongsUiState.Empty) {
                FloatingActionButton(onClick = onAddClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.action_add_song),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState) {
                SongsUiState.Loading -> LoadingContent()
                SongsUiState.Empty -> MessageContent(
                    title = stringResource(R.string.empty_title),
                    message = stringResource(R.string.empty_message),
                    primaryActionLabel = stringResource(R.string.action_restore_initial),
                    onPrimaryAction = onRestoreInitial,
                )
                is SongsUiState.Error -> MessageContent(
                    title = stringResource(R.string.error_title),
                    message = stringResource(uiState.reason.messageRes()),
                    primaryActionLabel = stringResource(R.string.action_retry),
                    onPrimaryAction = onReload,
                    secondaryActionLabel = stringResource(R.string.action_restore_initial),
                    onSecondaryAction = onRestoreInitial,
                )
                is SongsUiState.Success -> SongsList(
                    songs = uiState.songs,
                    onSongClick = onSongClick,
                    onDeleteSong = onDeleteSong,
                )
            }
        }
    }
}

@StringRes
private fun SongsError.messageRes(): Int = when (this) {
    SongsError.Unreadable -> R.string.error_unreadable
    SongsError.Corrupted -> R.string.error_corrupted
    SongsError.Simulated -> R.string.error_simulated
    SongsError.SaveFailed -> R.string.error_save_failed
}

@Composable
private fun SongListMenu(
    onSimulateError: () -> Unit,
    onClearAll: () -> Unit,
    onRestoreInitial: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.action_more_options),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_simulate_error)) },
                onClick = {
                    expanded = false
                    onSimulateError()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_clear_all)) },
                onClick = {
                    expanded = false
                    onClearAll()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_restore_initial)) },
                onClick = {
                    expanded = false
                    onRestoreInitial()
                },
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = stringResource(R.string.loading_songs))
    }
}

@Composable
private fun MessageContent(
    title: String,
    message: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onPrimaryAction) {
            Text(primaryActionLabel)
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onSecondaryAction) {
                Text(secondaryActionLabel)
            }
        }
    }
}

@Composable
private fun SongsList(
    songs: List<Song>,
    onSongClick: (String) -> Unit,
    onDeleteSong: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.list_count, songs.size),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = songs, key = { song -> song.id }) { song ->
                SongCard(
                    song = song,
                    onClick = { onSongClick(song.id) },
                    onDelete = { onDeleteSong(song.id) },
                )
            }
        }
    }
}

@Composable
private fun SongCard(
    song: Song,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Campos opcionais (Int? e String?) tratados com "?: texto padrão".
    val bpmLabel = song.bpm?.let { stringResource(R.string.song_bpm_format, it) }
        ?: stringResource(R.string.song_bpm_undefined)
    val keyLabel = song.key?.let { stringResource(R.string.song_key_format, it) }
        ?: stringResource(R.string.song_key_undefined)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "$keyLabel • $bpmLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = song.notes ?: stringResource(R.string.song_notes_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (song.isRehearsed) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.song_rehearsed),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.action_delete_song),
                )
            }
        }
    }
}
