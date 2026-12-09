package com.casin75.beforebed

import android.app.Application
import com.casin75.beforebed.data.db.AppDatabase
import com.casin75.beforebed.data.prefs.PrefsManager
import com.casin75.beforebed.data.repo.EntradaRepository

/**
 * Clase Application: se crea una sola vez al abrir la app.
 * Aquí guardamos la base de datos, el repositorio y las preferencias
 * para poder usarlos desde cualquier pantalla:
 *
 *   val app = requireActivity().application as BeforeBedApp
 *   app.repository ...
 */
class BeforeBedApp : Application() {

    // "by lazy" = solo se crean la primera vez que se usan
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { EntradaRepository(database.entradaDao(), database.preguntaDao(), database) }
    val prefs by lazy { PrefsManager(this) }
}
