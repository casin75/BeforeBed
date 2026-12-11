package com.casin75.beforebed.datos

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabla "respuestas": la respuesta a una pregunta dentro de una entrada.
// CASCADE: si se borra la entrada, sus respuestas se borran solas.
@Entity(
    tableName = "respuestas",
    foreignKeys = [
        ForeignKey(entity = Entrada::class, parentColumns = ["id"], childColumns = ["entradaId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Pregunta::class, parentColumns = ["id"], childColumns = ["preguntaId"])
    ],
    indices = [Index("entradaId"), Index("preguntaId")]
)
data class Respuesta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val entradaId: Long = 0,
    val preguntaId: Long,
    val texto: String
)
