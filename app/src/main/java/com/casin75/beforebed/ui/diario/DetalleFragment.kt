package com.casin75.beforebed.ui.diario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.casin75.beforebed.databinding.FragmentDetalleBinding

/**
 * Pantalla: DetalleFragment
 * Responsable: (por asignar, mismo que Diario)
 *  - Muestra una entrada con sus respuestas: repository.obtenerDetalle(entradaId).
 *  - Botón borrar con AlertDialog de confirmación.
 */
class DetalleFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentDetalleBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Id de la entrada que nos pasa el Diario
        val entradaId = requireArguments().getLong("entradaId")
        // TODO: cargar y mostrar la entrada
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
