package com.casin75.beforebed.datos

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "entradas": lo que el usuario escribe una noche
@Entity(tableName = "entradas")
data class Entrada(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,            // fecha y hora en milisegundos
    val aTiempo: Boolean = true,    // false si respondió tarde al aviso (estilo BeReal)
    val animo: Int,                 // de 1 a 5 estrellas
    val rutaFoto: String? = null    // foto del día (puede no haber)
)
