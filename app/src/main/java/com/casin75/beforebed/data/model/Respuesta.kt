package com.casin75.beforebed.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Respuesta a una pregunta dentro de una entrada.
 * Si se borra la Entrada, sus respuestas se borran solas (CASCADE).
 */
@Entity(
    tableName = "respuestas",
    foreignKeys = [
        ForeignKey(
            entity = Entrada::class,
            parentColumns = ["id"],
            childColumns = ["entradaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Pregunta::class,
            parentColumns = ["id"],
            childColumns = ["preguntaId"]
        )
    ],
    indices = [Index("entradaId"), Index("preguntaId")]
)
data class Respuesta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val entradaId: Long = 0,   // Se rellena al guardar (ver EntradaRepository)
    val preguntaId: Long,
    val texto: String
)
