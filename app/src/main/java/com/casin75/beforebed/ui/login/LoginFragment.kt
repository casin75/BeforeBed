package com.casin75.beforebed.ui.login

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.casin75.beforebed.R
import com.casin75.beforebed.data.prefs.PrefsManager

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var etNombre: EditText
    private lateinit var etPin: EditText
    private lateinit var tvError: TextView
    private lateinit var prefs: PrefsManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = PrefsManager(requireContext())

        etNombre = view.findViewById(R.id.etNombre)
        etPin = view.findViewById(R.id.etPin)
        tvError = view.findViewById(R.id.tvError)
        val btnEmpezar = view.findViewById<Button>(R.id.btnEmpezar)

        btnEmpezar.setOnClickListener { intentarEmpezar() }

        // El botón "hecho" del teclado en el campo PIN hace lo mismo
        etPin.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentarEmpezar()
                true
            } else {
                false
            }
        }
    }

    private fun intentarEmpezar() {
        val nombre = etNombre.text.toString().trim()
        val pin = etPin.text.toString()

        if (!datosValidos(nombre, pin)) return

        guardarUsuario(nombre, pin)

        // Los siguientes commits añadirán aquí: permiso y navegación
    }

    private fun guardarUsuario(nombre: String, pin: String) {
        prefs.nombre = nombre
        prefs.pin = pin // queda vacío si el usuario no quiso PIN
    }

    private fun datosValidos(nombre: String, pin: String): Boolean {
        if (nombre.isEmpty()) {
            mostrarError(getString(R.string.login_error_nombre_vacio))
            return false
        }
        // El PIN es opcional: vacío vale, pero si se escribe debe tener 4 dígitos
        if (pin.isNotEmpty() && pin.length != 4) {
            mostrarError(getString(R.string.login_error_pin_invalido))
            return false
        }
        tvError.visibility = View.GONE
        return true
    }

    private fun mostrarError(mensaje: String) {
        tvError.text = mensaje
        tvError.visibility = View.VISIBLE
    }
}