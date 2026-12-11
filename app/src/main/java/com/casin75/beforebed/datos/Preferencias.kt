package com.casin75.beforebed.datos

import android.content.Context

// Datos pequeños guardados con SharedPreferences: nombre y ajustes
class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences("beforebed_prefs", Context.MODE_PRIVATE)

    var nombre: String
        get() = prefs.getString("nombre", "") ?: ""
        set(valor) = prefs.edit().putString("nombre", valor).apply()

    var avisosActivados: Boolean
        get() = prefs.getBoolean("avisos_activados", true)
        set(valor) = prefs.edit().putBoolean("avisos_activados", valor).apply()

    var horaAviso: Int
        get() = prefs.getInt("hora_aviso", 22)
        set(valor) = prefs.edit().putInt("hora_aviso", valor).apply()

    var minutoAviso: Int
        get() = prefs.getInt("minuto_aviso", 0)
        set(valor) = prefs.edit().putInt("minuto_aviso", valor).apply()

    var modoOscuro: Boolean
        get() = prefs.getBoolean("modo_oscuro", true)
        set(valor) = prefs.edit().putBoolean("modo_oscuro", valor).apply()

    // Cuándo saltó el último aviso (para saber si se responde tarde)
    var ultimoAviso: Long
        get() = prefs.getLong("ultimo_aviso", 0L)
        set(valor) = prefs.edit().putLong("ultimo_aviso", valor).apply()
}
