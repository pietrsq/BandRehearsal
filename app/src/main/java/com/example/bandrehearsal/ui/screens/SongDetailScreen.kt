package com.example.bandrehearsal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bandrehearsal.R
import com.example.bandrehearsal.domain.Bpm
import com.example.bandrehearsal.domain.Song
import com.example.bandrehearsal.ui.SongsUiState
import kotlinx.coroutines.delay

private const val BEATS_PER_BAR = 4
private const val MILLIS_PER_MINUTE = 60_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongDetailScreen(
    uiState: SongsUiState,
    songId: String,
    onSave: (songId: String, bpm: Int?, notes: String?, isRehearsed: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = (uiState as? SongsUiState.Success)?.songs?.firstOrNull { it.id == songId }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(song?.title ?: stringResource(R.string.detail_title_fallback)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when {
            song != null -> SongDetailContent(
                song = song,
                onSave = onSave,
                modifier = contentModifier,
            )
            uiState is SongsUiState.Loading -> Box(
                modifier = contentModifier,
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            else -> Box(
                modifier = contentModifier,
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.detail_not_found))
            }
        }
    }
}

@Composable
private fun SongDetailContent(
    song: Song,
    onSave: (songId: String, bpm: Int?, notes: String?, isRehearsed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var bpmText by rememberSaveable(song.id) { mutableStateOf(song.bpm?.toString().orEmpty()) }
    var notesText by rememberSaveable(song.id) { mutableStateOf(song.notes.orEmpty()) }
    var isRehearsed by rememberSaveable(song.id) { mutableStateOf(song.isRehearsed) }
    var isMetronomeRunning by remember { mutableStateOf(false) }
    var currentBeat by remember { mutableIntStateOf(0) }

    val parsedBpm = bpmText.toIntOrNull()
    val isBpmInvalid = bpmText.isNotEmpty() && (parsedBpm == null || parsedBpm !in Bpm.range)
    val validBpm: Int? = parsedBpm?.takeIf { it in Bpm.range }
    val metronomeBpm = validBpm ?: Bpm.DEFAULT

    // Operação assíncrona na UI: o metrônomo usa uma coroutine que é cancelada
    // automaticamente quando ele é parado, o BPM muda ou a tela sai da composição.
    LaunchedEffect(isMetronomeRunning, metronomeBpm) {
        if (!isMetronomeRunning) {
            currentBeat = 0
            return@LaunchedEffect
        }
        var beat = 1
        while (true) {
            currentBeat = beat
            delay(MILLIS_PER_MINUTE / metronomeBpm)
            beat = if (beat == BEATS_PER_BAR) 1 else beat + 1
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.detail_artist_format, song.artist),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = song.key?.let { stringResource(R.string.song_key_format, it) }
                ?: stringResource(R.string.song_key_undefined),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        MetronomeCard(
            bpm = metronomeBpm,
            isBpmDefined = validBpm != null,
            isRunning = isMetronomeRunning,
            currentBeat = currentBeat,
            onDecrease = { bpmText = (metronomeBpm - 1).coerceAtLeast(Bpm.MIN).toString() },
            onIncrease = { bpmText = (metronomeBpm + 1).coerceAtMost(Bpm.MAX).toString() },
            onToggle = { isMetronomeRunning = !isMetronomeRunning },
        )

        OutlinedTextField(
            value = bpmText,
            onValueChange = { newValue -> bpmText = newValue.filter { it.isDigit() }.take(3) },
            label = { Text(stringResource(R.string.field_bpm)) },
            isError = isBpmInvalid,
            supportingText = if (isBpmInvalid) {
                { Text(stringResource(R.string.field_bpm_error, Bpm.MIN, Bpm.MAX)) }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = notesText,
            onValueChange = { notesText = it },
            label = { Text(stringResource(R.string.field_notes)) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.field_rehearsed))
            Switch(checked = isRehearsed, onCheckedChange = { isRehearsed = it })
        }

        Button(
            onClick = { onSave(song.id, validBpm, notesText.takeIf { it.isNotBlank() }, isRehearsed) },
            enabled = !isBpmInvalid,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_save))
        }
    }
}

@Composable
private fun MetronomeCard(
    bpm: Int,
    isBpmDefined: Boolean,
    isRunning: Boolean,
    currentBeat: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.metronome_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.song_bpm_format, bpm),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            if (!isBpmDefined) {
                Text(
                    text = stringResource(R.string.metronome_default_hint, Bpm.DEFAULT),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (beat in 1..BEATS_PER_BAR) {
                    val isActive = isRunning && currentBeat == beat
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = beat.toString(),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onDecrease) {
                    Text(stringResource(R.string.metronome_decrease))
                }
                OutlinedButton(onClick = onIncrease) {
                    Text(stringResource(R.string.metronome_increase))
                }
            }
            Button(onClick = onToggle) {
                Text(
                    stringResource(
                        if (isRunning) R.string.metronome_stop else R.string.metronome_start,
                    ),
                )
            }
        }
    }
}
