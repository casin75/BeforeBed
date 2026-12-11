package com.casin75.beforebed.datos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

// Todas las consultas a la base de datos
@Dao
interface DiarioDao {

    @Query("SELECT * FROM preguntas ORDER BY id")
    suspend fun preguntas(): List<Pregunta>

    // Todas las entradas, la más nueva primero. LiveData = avisa sola cuando cambian
    @Query("SELECT * FROM entradas ORDER BY timestamp DESC")
    fun entradas(): LiveData<List<Entrada>>

    // Solo las fechas de las entradas (para la racha de Inicio)
    @Query("SELECT timestamp FROM entradas")
    suspend fun fechas(): List<Long>

    // Una entrada con sus respuestas (para el Detalle)
    @Transaction
    @Query("SELECT * FROM entradas WHERE id = :id")
    suspend fun entradaConRespuestas(id: Long): EntradaConRespuestas?

    @Insert
    suspend fun guardarEntrada(entrada: Entrada): Long     // devuelve el id nuevo

    @Insert
    suspend fun guardarRespuestas(respuestas: List<Respuesta>)

    @Delete
    suspend fun borrarEntrada(entrada: Entrada)
}
