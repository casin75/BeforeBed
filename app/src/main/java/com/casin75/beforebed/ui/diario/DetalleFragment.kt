package com.casin75.beforebed.ui.diario

import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.EntradaConRespuestas
import com.casin75.beforebed.databinding.FragmentDetalleBinding
import com.casin75.beforebed.ui.diario.adapter.EntradaAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File

/**
 * Pantalla: DetalleFragment
 * Responsable: Carlos Castillo Parras
 *  - Muestra una entrada con sus respuestas: repository.obtenerDetalle(entradaId).
 *  - Botón borrar con AlertDialog de confirmación.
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
        binding.tvEstado.setText(if (entrada.aTiempo) R.string.detalle_a_tiempo else R.string.detalle_tarde)
        binding.ratingAnimo.rating = entrada.animo.toFloat()
        mostrarFoto(entrada.rutaFoto)

        // Una pareja pregunta + respuesta por cada respuesta guardada
        binding.contenedorRespuestas.removeAllViews()
        datos.respuestas.sortedBy { it.preguntaId }.forEach { respuesta ->
            val textoPregunta = preguntas[respuesta.preguntaId] ?: getString(R.string.detalle_pregunta)
            binding.contenedorRespuestas.addView(crearTexto(textoPregunta, esPregunta = true))
            binding.contenedorRespuestas.addView(crearTexto(respuesta.texto, esPregunta = false))
        }
    }

    /** Crea un TextView para una pregunta (pequeño y de color) o para una respuesta (normal). */
    private fun crearTexto(texto: String, esPregunta: Boolean): TextView {
        val tv = TextView(requireContext())
        tv.text = texto
        val margenArriba = if (esPregunta) 20 else 4
        tv.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(margenArriba) }

        if (esPregunta) {
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.noche_primario))
        } else {
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.noche_texto))
        }
        return tv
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

    /** AlertDialog: pide confirmación antes de borrar. */
    private fun confirmarBorrado() {
        val entrada = detalle?.entrada ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.detalle_confirmar_titulo)
            .setMessage(R.string.detalle_confirmar_mensaje)
            .setNegativeButton(R.string.detalle_cancelar, null)
            .setPositiveButton(R.string.detalle_confirmar_borrar) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    // Al borrar la entrada, sus respuestas se borran solas (CASCADE)
                    repository.borrar(entrada)
                    Toast.makeText(requireContext(), R.string.detalle_borrada, Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
            }
            .show()
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
