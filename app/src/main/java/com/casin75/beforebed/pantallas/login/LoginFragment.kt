package com.casin75.beforebed.pantallas.login

import android.Manifest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentLoginBinding

// Pantalla "Login": la primera vez pide el nombre y el permiso de notificaciones
class LoginFragment : Fragment() {

    lateinit var binding: FragmentLoginBinding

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

        binding.btnEmpezar.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()

            if (nombre.isEmpty()) {
                binding.tvError.text = getString(R.string.login_error_nombre_vacio)
                binding.tvError.visibility = View.VISIBLE
            } else {
                val prefs = (requireActivity().application as BeforeBedApp).prefs
                prefs.nombre = nombre
                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
