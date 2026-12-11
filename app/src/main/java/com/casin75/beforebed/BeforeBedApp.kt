package com.casin75.beforebed

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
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
        aplicarModo(prefs.modoOscuro)   // modo claro u oscuro
        Avisos.programar(this)           // aviso de cada noche
    }

    // Cambia toda la app a modo oscuro (true) o claro (false)
    fun aplicarModo(oscuro: Boolean) {
        if (oscuro) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
