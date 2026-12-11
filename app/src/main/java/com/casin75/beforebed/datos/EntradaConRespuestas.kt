package com.casin75.beforebed.datos

import androidx.room.Embedded
import androidx.room.Relation

// Una entrada junto con todas sus respuestas (relación 1 a N). La usa el Detalle.
data class EntradaConRespuestas(
    @Embedded val entrada: Entrada,
    @Relation(parentColumn = "id", entityColumn = "entradaId")
    val respuestas: List<Respuesta>
)
