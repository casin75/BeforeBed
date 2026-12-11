package com.casin75.beforebed.datos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

// Base de datos SQLite de la app (Room) con 3 tablas
@Database(entities = [Entrada::class, Respuesta::class, Pregunta::class], version = 1, exportSchema = false)
abstract class BaseDatos : RoomDatabase() {

    abstract fun dao(): DiarioDao

    companion object {
        fun crear(context: Context): BaseDatos {
            return Room.databaseBuilder(context, BaseDatos::class.java, "beforebed.db")
                .addCallback(object : Callback() {
                    // Solo la primera vez: metemos las 3 preguntas
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("INSERT INTO preguntas (texto) VALUES ('¿Qué has aprendido hoy?')")
                        db.execSQL("INSERT INTO preguntas (texto) VALUES ('¿Qué ha sido lo mejor del día?')")
                        db.execSQL("INSERT INTO preguntas (texto) VALUES ('¿Qué harías distinto mañana?')")
                    }
                })
                .build()
        }
    }
}
