package com.casin75.beforebed.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Pregunta que la app hace cada noche ("¿Qué has aprendido hoy?"...).
 * Las 3 preguntas por defecto se insertan al crear la base de datos (ver AppDatabase).
 */
@Entity(tableName = "preguntas")
data class Pregunta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val texto: String
)
