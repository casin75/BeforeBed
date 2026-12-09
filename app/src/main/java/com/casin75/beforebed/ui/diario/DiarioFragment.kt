package com.casin75.beforebed.ui.diario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentDiarioBinding

/**
 * Pantalla: DiarioFragment
 * Responsable: (por asignar)
 *  - Lista de entradas con RecyclerView (el Adapter va en ui/diario/adapter).
 *  - Datos: repository.entradas (LiveData).
 *  - Al pulsar una entrada: ir a Detalle pasando su id (ver abrirDetalle).
 */
class DiarioFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentDiarioBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO: RecyclerView con las entradas
    }

    /** Abre la pantalla de Detalle de una entrada (úsalo desde el Adapter al pulsar). */
    private fun abrirDetalle(entradaId: Long) {
        findNavController().navigate(
            R.id.action_diario_to_detalle,
            bundleOf("entradaId" to entradaId)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
