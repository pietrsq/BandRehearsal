package com.example.bandrehearsal.domain

/** Limites e valor padrão de andamento usados pela validação e pelo metrônomo. */
object Bpm {
    const val MIN = 30
    const val MAX = 300
    const val DEFAULT = 120

    val range: IntRange = MIN..MAX
}
