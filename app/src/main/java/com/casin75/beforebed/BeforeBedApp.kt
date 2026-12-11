package com.casin75.beforebed

import android.app.Application
import com.casin75.beforebed.datos.BaseDatos
import com.casin75.beforebed.datos.Preferencias
import com.casin75.beforebed.notificaciones.Avisos

// Se crea una sola vez al abrir la app. Desde cualquier pantalla:
//   val app = requireActivity().application as BeforeBedApp
//   app.dao     → base de datos
//   app.prefs   → nombre y ajustes
class BeforeBedApp : Application() {

    val dao by lazy { BaseDatos.crear(this).dao() }
    val prefs by lazy { Preferencias(this) }

    override fun onCreate() {
        super.onCreate()
        Avisos.programar(this)     // deja programado el aviso de cada noche
    }
}
