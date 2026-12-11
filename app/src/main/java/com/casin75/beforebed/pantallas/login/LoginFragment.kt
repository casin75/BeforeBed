package com.casin75.beforebed.pantallas.login

import android.Manifest
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentLoginBinding
import com.casin75.beforebed.datos.Preferencias
import java.security.MessageDigest

// Pantalla "Login":
//  - La primera vez: crear cuenta con correo, contraseña y cómo quieres que te llamemos.
//  - Después de cerrar sesión: entrar con el correo y la contraseña de esa cuenta.
// Todo se guarda en el móvil (SharedPreferences), sin servidor.
class LoginFragment : Fragment() {

    lateinit var binding: FragmentLoginBinding
    lateinit var prefs: Preferencias
    var creandoCuenta = true   // true = crear cuenta, false = entrar

    // Pide el permiso de notificaciones. Acepte o no, vamos a Inicio
    val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        findNavController().navigate(R.id.action_login_to_inicio)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = (requireActivity().application as BeforeBedApp).prefs

        // Si ya hay una cuenta en este móvil, se entra con ella; si no, se crea
        if (prefs.hayCuenta()) {
            binding.etEmail.setText(prefs.email)
            modoEntrar()
        } else {
            modoCrearCuenta()
        }

        binding.btnEmpezar.setOnClickListener { continuar() }
        binding.btnOtraCuenta.setOnClickListener { modoCrearCuenta() }
    }

    // Crear cuenta: se ve también "¿Cómo quieres que te llame?"
    fun modoCrearCuenta() {
        creandoCuenta = true
        binding.etNombre.visibility = View.VISIBLE
        binding.btnOtraCuenta.visibility = View.GONE
        binding.btnEmpezar.text = getString(R.string.login_boton_empezar)
        binding.tvError.visibility = View.GONE
    }

    // Entrar: solo correo y contraseña
    fun modoEntrar() {
        creandoCuenta = false
        binding.etNombre.visibility = View.GONE
        binding.btnOtraCuenta.visibility = View.VISIBLE
        binding.btnEmpezar.text = getString(R.string.login_boton_entrar)
    }

    // Comprueba los datos y, si están bien, abre la sesión
    fun continuar() {
        val email = binding.etEmail.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()
        val nombre = binding.etNombre.text.toString().trim()

        // Patterns.EMAIL_ADDRESS es una expresión regular de Android que comprueba que parece un correo
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mostrarError(R.string.login_error_email)
            return
        }
        if (password.length < 6) {
            mostrarError(R.string.login_error_password)
            return
        }

        if (creandoCuenta) {
            if (nombre.isEmpty()) {
                mostrarError(R.string.login_error_nombre_vacio)
                return
            }
            prefs.email = email
            prefs.passwordHash = resumen(password)
            prefs.nombre = nombre
        } else {
            // Comparamos el resumen de lo que ha escrito con el resumen guardado
            if (email != prefs.email || resumen(password) != prefs.passwordHash) {
                mostrarError(R.string.login_error_credenciales)
                return
            }
        }

        prefs.sesionIniciada = true
        pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun mostrarError(texto: Int) {
        binding.tvError.text = getString(texto)
        binding.tvError.visibility = View.VISIBLE
    }

    // SHA-256: convierte la contraseña en un "resumen" del que no se puede sacar la contraseña.
    // Así, aunque alguien leyera las preferencias del móvil, no vería la contraseña.
    fun resumen(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
