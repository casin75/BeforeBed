package com.casin75.beforebed.ui.ajustes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.casin75.beforebed.databinding.FragmentAjustesBinding

/**
 * Pantalla: AjustesFragment
 * Responsable: (por asignar)
 *  - Switch para activar/desactivar avisos y TimePickerDialog para la hora.
 *  - Guardar en PrefsManager.
 */
class AjustesFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentAjustesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjustesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO: ajustes del aviso
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
