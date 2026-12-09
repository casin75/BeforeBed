package com.casin75.beforebed.ui.diario

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.EntradaConRespuestas
import com.casin75.beforebed.databinding.DetalleDialogoBorrarBinding
import com.casin75.beforebed.databinding.DetalleItemRespuestaBinding
import com.casin75.beforebed.databinding.FragmentDetalleBinding
import com.casin75.beforebed.ui.diario.adapter.EntradaAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File

/**
 * Pantalla: DetalleFragment (diseño del Figma "04 · Detalle")
 * Responsable: Carlos Castillo Parras
 *  - Muestra una entrada con sus respuestas: repository.obtenerDetalle(entradaId).
 *  - Botón borrar con un AlertDialog personalizado de confirmación (Figma "05 · Confirmar borrado").
 */
class DetalleFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentDetalleBinding? = null
    private val binding get() = _binding!!

    private val repository by lazy { (requireActivity().application as BeforeBedApp).repository }

    /** La entrada que se está mostrando (la necesitamos para poder borrarla). */
    private var detalle: EntradaConRespuestas? = null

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

        binding.btnAtras.setOnClickListener { findNavController().navigateUp() }
        binding.btnBorrar.setOnClickListener { confirmarBorrado() }

        // Leer de Room siempre en una corrutina (nunca en el hilo principal)
        viewLifecycleOwner.lifecycleScope.launch {
            val cargado = repository.obtenerDetalle(entradaId)
            if (cargado == null) {
                // Por si se borró mientras tanto
                Toast.makeText(requireContext(), R.string.detalle_no_encontrada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
                return@launch
            }
            // Las respuestas solo guardan el id de la pregunta: buscamos su texto
            val preguntas = repository.obtenerPreguntas().associate { it.id to it.texto }
            detalle = cargado
            mostrar(cargado, preguntas)
        }
    }

    /** Rellena la pantalla con los datos de la entrada. */
    private fun mostrar(datos: EntradaConRespuestas, preguntas: Map<Long, String>) {
        val entrada = datos.entrada

        binding.tvFecha.text = EntradaAdapter.formatearFecha(entrada.timestamp)
        binding.tvTarde.visibility = if (entrada.aTiempo) View.GONE else View.VISIBLE
        binding.ratingAnimo.rating = entrada.animo.toFloat()
        mostrarFoto(entrada.rutaFoto)

        // Una fila "01 ¿Pregunta?" + respuesta por cada respuesta guardada
        binding.contenedorRespuestas.removeAllViews()
        datos.respuestas.sortedBy { it.preguntaId }.forEachIndexed { indice, respuesta ->
            val fila = DetalleItemRespuestaBinding.inflate(layoutInflater, binding.contenedorRespuestas, false)
            fila.separador.visibility = if (indice == 0) View.GONE else View.VISIBLE
            fila.tvNumero.text = String.format("%02d", indice + 1)
            fila.tvPregunta.text = preguntas[respuesta.preguntaId] ?: getString(R.string.detalle_pregunta)
            fila.tvRespuesta.text = respuesta.texto
            binding.contenedorRespuestas.addView(fila.root)
        }
    }

    /** Muestra la foto si existe. Vale tanto una ruta de fichero como un "content://...". */
    private fun mostrarFoto(ruta: String?) {
        if (ruta.isNullOrBlank()) {
            binding.ivFoto.visibility = View.GONE
            return
        }
        try {
            val uri = if (ruta.startsWith("content://") || ruta.startsWith("file://")) {
                Uri.parse(ruta)
            } else {
                val fichero = File(ruta)
                if (!fichero.exists()) {
                    binding.ivFoto.visibility = View.GONE
                    return
                }
                Uri.fromFile(fichero)
            }
            binding.ivFoto.setImageURI(uri)
            binding.ivFoto.visibility = View.VISIBLE
        } catch (e: Exception) {
            // Si la foto ya no existe o no se puede leer, simplemente no la enseñamos
            binding.ivFoto.visibility = View.GONE
        }
    }

    /**
     * AlertDialog personalizado: papelera, título, "La entrada del lunes, 7 dic se borrará..."
     * y los botones Cancelar / Borrar (layout detalle_dialogo_borrar.xml).
     */
    private fun confirmarBorrado() {
        val entrada = detalle?.entrada ?: return
        val vista = DetalleDialogoBorrarBinding.inflate(layoutInflater)
        vista.tvMensaje.text = getString(
            R.string.detalle_confirmar_mensaje,
            EntradaAdapter.formatearFecha(entrada.timestamp).lowercase()
        )

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setView(vista.root)
            .create()

        vista.btnCancelar.setOnClickListener { dialogo.dismiss() }
        vista.btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            viewLifecycleOwner.lifecycleScope.launch {
                // Al borrar la entrada, sus respuestas se borran solas (CASCADE)
                repository.borrar(entrada)
                Toast.makeText(requireContext(), R.string.detalle_borrada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
        dialogo.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
