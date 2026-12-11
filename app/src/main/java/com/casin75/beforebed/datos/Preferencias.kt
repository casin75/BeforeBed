package com.casin75.beforebed.datos

import android.content.Context

// Datos pequeños guardados con SharedPreferences: nombre y ajustes
class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences("beforebed_prefs", Context.MODE_PRIVATE)

    // Cómo quiere que le llamemos ("Buenas noches, ...")
    var nombre: String
        get() = prefs.getString("nombre", "") ?: ""
        set(valor) = prefs.edit().putString("nombre", valor).apply()

    // Cuenta: correo y contraseña. La contraseña NO se guarda tal cual, sino su resumen SHA-256
    var email: String
        get() = prefs.getString("email", "") ?: ""
        set(valor) = prefs.edit().putString("email", valor).apply()

    var passwordHash: String
        get() = prefs.getString("password_hash", "") ?: ""
        set(valor) = prefs.edit().putString("password_hash", valor).apply()

    // true mientras la sesión está abierta (Ajustes > Cerrar sesión la pone a false)
    var sesionIniciada: Boolean
        get() = prefs.getBoolean("sesion_iniciada", false)
        set(valor) = prefs.edit().putBoolean("sesion_iniciada", valor).apply()

    // ¿Ya se ha creado una cuenta en este móvil?
    fun hayCuenta(): Boolean {
        return email.isNotEmpty()
    }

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
