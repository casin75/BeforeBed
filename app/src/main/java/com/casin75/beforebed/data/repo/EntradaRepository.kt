package com.casin75.beforebed.data.repo

import androidx.lifecycle.LiveData
import androidx.room.withTransaction
import com.casin75.beforebed.data.db.AppDatabase
import com.casin75.beforebed.data.db.EntradaDao
import com.casin75.beforebed.data.db.PreguntaDao
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.data.model.EntradaConRespuestas
import com.casin75.beforebed.data.model.Pregunta
import com.casin75.beforebed.data.model.Respuesta
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Repositorio: es lo ÚNICO que usan las pantallas para leer o guardar datos.
 * Así ninguna pantalla habla directamente con Room.
 */
class EntradaRepository(
    private val entradaDao: EntradaDao,
    private val preguntaDao: PreguntaDao,
    private val db: AppDatabase? = null
) {

    /** Lista de entradas (para el Diario). Se actualiza sola cuando cambian los datos. */
    val entradas: LiveData<List<Entrada>> = entradaDao.obtenerTodas()

    suspend fun obtenerPreguntas(): List<Pregunta> = preguntaDao.obtenerTodas()

    suspend fun obtenerDetalle(id: Long): EntradaConRespuestas? = entradaDao.obtenerConRespuestas(id)

    suspend fun borrar(entrada: Entrada) = entradaDao.borrar(entrada)

    /** true si ya hay alguna entrada guardada hoy (la usa Inicio). */
    suspend fun haRespondidoHoy(): Boolean {
        val zona = ZoneId.systemDefault()
        val hoy = LocalDate.now(zona)
        val desde = hoy.atStartOfDay(zona).toInstant().toEpochMilli()
        val hasta = hoy.plusDays(1).atStartOfDay(zona).toInstant().toEpochMilli() - 1
        return entradaDao.obtenerEntre(desde, hasta).isNotEmpty()
    }

    /**
     * Guarda una entrada con sus respuestas.
     * Primero inserta la entrada para conocer su id y luego las respuestas con ese id.
     */
    suspend fun guardarEntrada(entrada: Entrada, respuestas: List<Respuesta>): Long {
        val guardar: suspend () -> Long = {
            val id = entradaDao.insertarEntrada(entrada)
            entradaDao.insertarRespuestas(respuestas.map { it.copy(entradaId = id) })
            id
        }
        // Si tenemos la base de datos, lo hacemos en una transacción (todo o nada)
        return db?.withTransaction { guardar() } ?: guardar()
    }

    /**
     * Racha = número de días seguidos con al menos una entrada, contando hacia atrás desde hoy.
     * Si hoy todavía no ha respondido, la racha cuenta desde ayer.
     */
    suspend fun calcularRacha(): Int {
        val zona = ZoneId.systemDefault()
        val dias = entradaDao.obtenerTimestamps()
            .map { Instant.ofEpochMilli(it).atZone(zona).toLocalDate() }
            .toSet()

        var dia = LocalDate.now(zona)
        if (dia !in dias) dia = dia.minusDays(1)

        var racha = 0
        while (dia in dias) {
            racha++
            dia = dia.minusDays(1)
        }
        return racha
    }
}
