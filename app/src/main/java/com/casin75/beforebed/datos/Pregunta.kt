package com.casin75.beforebed.datos

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "preguntas": las 3 preguntas de cada noche (se crean en BaseDatos)
@Entity(tableName = "preguntas")
data class Pregunta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val texto: String
)
