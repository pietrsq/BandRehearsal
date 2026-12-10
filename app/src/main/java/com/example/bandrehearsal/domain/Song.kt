package com.example.bandrehearsal.domain

/**
 * Modelo de domínio (imutável). Os campos opcionais usam tipos anuláveis:
 * [bpm] (Int?), [key] e [notes] (String?).
 */
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val bpm: Int? = null,
    val key: String? = null,
    val notes: String? = null,
    val isRehearsed: Boolean = false,
)
