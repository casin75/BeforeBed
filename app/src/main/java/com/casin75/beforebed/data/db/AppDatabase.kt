package com.casin75.beforebed.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.data.model.Pregunta
import com.casin75.beforebed.data.model.Respuesta

/**
 * Base de datos SQLite de la app (Room).
 * Se usa siempre la misma instancia (patrón singleton) con AppDatabase.getInstance(context).
 */
@Database(
    entities = [Entrada::class, Respuesta::class, Pregunta::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun entradaDao(): EntradaDao
    abstract fun preguntaDao(): PreguntaDao

    companion object {
        @Volatile
        private var INSTANCIA: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCIA ?: synchronized(this) {
                INSTANCIA ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "beforebed.db"
                )
                    .addCallback(crearPreguntasPorDefecto)
                    .build()
                    .also { INSTANCIA = it }
            }
        }

        /** Al crear la base de datos por primera vez, insertamos las 3 preguntas. */
        private val crearPreguntasPorDefecto = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL("INSERT INTO preguntas (texto) VALUES ('¿Qué has aprendido hoy?')")
                db.execSQL("INSERT INTO preguntas (texto) VALUES ('¿Qué ha sido lo mejor del día?')")
                db.execSQL("INSERT INTO preguntas (texto) VALUES ('¿Qué harías distinto mañana?')")
            }
        }
    }
}
