package com.casin75.beforebed.data.db

import androidx.room.Dao
import androidx.room.Query
import com.casin75.beforebed.data.model.Pregunta

/** Consultas sobre las preguntas. */
@Dao
interface PreguntaDao {

    @Query("SELECT * FROM preguntas ORDER BY id")
    suspend fun obtenerTodas(): List<Pregunta>
}
