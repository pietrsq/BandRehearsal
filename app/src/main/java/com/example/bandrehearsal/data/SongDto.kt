package com.example.bandrehearsal.data

import com.example.bandrehearsal.domain.Song
import kotlinx.serialization.Serializable

/**
 * Modelo da camada de dados: é o formato gravado/lido em JSON (kotlinx.serialization).
 * Fica separado de [Song] para o domínio não depender da forma de persistência.
 */
@Serializable
data class SongDto(
    val id: String,
    val title: String,
    val artist: String,
    val bpm: Int? = null,
    val key: String? = null,
    val notes: String? = null,
    val isRehearsed: Boolean = false,
)

fun SongDto.toDomain(): Song = Song(
    id = id,
    title = title,
    artist = artist,
    bpm = bpm,
    key = key,
    notes = notes,
    isRehearsed = isRehearsed,
)

fun Song.toDto(): SongDto = SongDto(
    id = id,
    title = title,
    artist = artist,
    bpm = bpm,
    key = key,
    notes = notes,
    isRehearsed = isRehearsed,
)
