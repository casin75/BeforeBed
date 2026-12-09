package com.casin75.beforebed.data.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Una entrada junto con todas sus respuestas (para la pantalla de Detalle).
 * Room la rellena automáticamente con la relación entradas.id = respuestas.entradaId.
 */
data class EntradaConRespuestas(
    @Embedded val entrada: Entrada,
    @Relation(parentColumn = "id", entityColumn = "entradaId")
    val respuestas: List<Respuesta>
)
