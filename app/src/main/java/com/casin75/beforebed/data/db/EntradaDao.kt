package com.casin75.beforebed.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.data.model.EntradaConRespuestas
import com.casin75.beforebed.data.model.Respuesta

/** Consultas sobre las entradas del diario y sus respuestas. */
@Dao
interface EntradaDao {

    /** Inserta una entrada y devuelve su id. */
    @Insert
    suspend fun insertarEntrada(entrada: Entrada): Long

    @Insert
    suspend fun insertarRespuestas(respuestas: List<Respuesta>)

    /** Todas las entradas, la más reciente primero (se actualiza sola: LiveData). */
    @Query("SELECT * FROM entradas ORDER BY timestamp DESC")
    fun obtenerTodas(): LiveData<List<Entrada>>

    /** Una entrada con sus respuestas, para la pantalla de Detalle. */
    @Transaction
    @Query("SELECT * FROM entradas WHERE id = :id")
    suspend fun obtenerConRespuestas(id: Long): EntradaConRespuestas?

    /** Entradas entre dos instantes (por ejemplo, las de un día concreto). */
    @Query("SELECT * FROM entradas WHERE timestamp BETWEEN :desde AND :hasta ORDER BY timestamp DESC")
    suspend fun obtenerEntre(desde: Long, hasta: Long): List<Entrada>

    /** Solo las fechas de todas las entradas (para calcular la racha). */
    @Query("SELECT timestamp FROM entradas ORDER BY timestamp DESC")
    suspend fun obtenerTimestamps(): List<Long>

    @Delete
    suspend fun borrar(entrada: Entrada)
}
