package com.casin75.beforebed.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.casin75.beforebed.databinding.FragmentLoginBinding

/**
 * Pantalla: LoginFragment
 * Responsable: (por asignar)
 *  - Pedir nombre (y PIN si queréis) y guardarlo con PrefsManager.
 *  - Pedir el permiso de notificaciones.
 *  - Al terminar: findNavController().navigate(R.id.action_login_to_inicio)
 */
class LoginFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO: formulario de registro
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
