package com.casin75.beforebed.ui.login

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.R
import com.casin75.beforebed.data.prefs.PrefsManager

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var etNombre: EditText
    private lateinit var etPin: EditText
    private lateinit var tvError: TextView
    private lateinit var prefs: PrefsManager

    // Resultado del diálogo del permiso: acepte o no, el login continúa
    private val pedirPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            continuarTrasPermiso()
        }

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
        pedirPermisoSiHaceFalta()
    }

    private fun guardarUsuario(nombre: String, pin: String) {
        prefs.nombre = nombre
        prefs.pin = pin // queda vacío si el usuario no quiso PIN
    }

    private fun pedirPermisoSiHaceFalta() {
        // Antes de Android 13 (API 33) el permiso no se pide en tiempo de ejecución
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            continuarTrasPermiso()
            return
        }
        val yaConcedido = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (yaConcedido) {
            continuarTrasPermiso()
        } else {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun continuarTrasPermiso() {
        // Va a Inicio y Login desaparece de la pila (popUpTo está en el nav_graph)
        findNavController().navigate(R.id.action_login_to_inicio)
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