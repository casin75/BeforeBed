package com.casin75.beforebed.ui.inicio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.casin75.beforebed.databinding.FragmentInicioBinding

/**
 * Pantalla: InicioFragment
 * Responsable: (por asignar)
 *  - Saludo con el nombre, racha (repository.calcularRacha()) y las 3 preguntas del día.
 *  - Guardar con repository.guardarEntrada(entrada, respuestas).
 */
class InicioFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO: saludo, racha y preguntas
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
