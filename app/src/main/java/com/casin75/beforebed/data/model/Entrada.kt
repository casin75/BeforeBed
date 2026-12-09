package com.casin75.beforebed.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Una entrada del diario = lo que el usuario responde una noche.
 */
@Entity(tableName = "entradas")
data class Entrada(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,            // Fecha y hora en milisegundos (System.currentTimeMillis())
    val aTiempo: Boolean = true,    // false si respondió tarde (estilo BeReal)
    val animo: Int,                 // Cómo se ha sentido, de 1 a 5
    val rutaFoto: String? = null    // Foto opcional (puede ser null)
)
