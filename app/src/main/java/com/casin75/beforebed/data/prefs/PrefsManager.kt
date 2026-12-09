package com.casin75.beforebed.data.prefs

import android.content.Context

/**
 * Datos pequeños que se guardan con SharedPreferences:
 * el usuario (login local) y los ajustes del aviso.
 */
class PrefsManager(context: Context) {

    private val prefs = context.getSharedPreferences("beforebed_prefs", Context.MODE_PRIVATE)

    // ---- Usuario (lo usa Login) ----
    var nombre: String
        get() = prefs.getString("nombre", "") ?: ""
        set(valor) = prefs.edit().putString("nombre", valor).apply()

    var pin: String
        get() = prefs.getString("pin", "") ?: ""
        set(valor) = prefs.edit().putString("pin", valor).apply()

    /** true si el usuario ya se ha registrado. */
    fun hayUsuario(): Boolean = nombre.isNotBlank()

    // ---- Ajustes del aviso (lo usa Ajustes) ----
    var avisosActivados: Boolean
        get() = prefs.getBoolean("avisos_activados", true)
        set(valor) = prefs.edit().putBoolean("avisos_activados", valor).apply()

    var horaAviso: Int
        get() = prefs.getInt("hora_aviso", 22)
        set(valor) = prefs.edit().putInt("hora_aviso", valor).apply()

    var minutoAviso: Int
        get() = prefs.getInt("minuto_aviso", 0)
        set(valor) = prefs.edit().putInt("minuto_aviso", valor).apply()

    /** Cuándo saltó el último aviso (para saber si la respuesta llega tarde). */
    var ultimoAvisoTimestamp: Long
        get() = prefs.getLong("ultimo_aviso", 0L)
        set(valor) = prefs.edit().putLong("ultimo_aviso", valor).apply()
}
