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
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.data.model.EntradaConRespuestas
import com.casin75.beforebed.data.model.Pregunta
import com.casin75.beforebed.databinding.DetalleDialogoBorrarBinding
import com.casin75.beforebed.databinding.DetalleItemRespuestaBinding
import com.casin75.beforebed.databinding.FragmentDetalleBinding
import com.casin75.beforebed.ui.diario.adapter.EntradaAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * PANTALLA "DETALLE DE UNA NOCHE"
 * Responsable: Carlos Castillo Parras
 *
 * 📌 RESUMEN PARA EXPLICAR:
 *  1. Recibe del Diario el id de la entrada ("entradaId").
 *  2. Lee de Room la entrada CON sus respuestas (EntradaConRespuestas, relación 1 a N).
 *  3. Pinta la fecha, el ánimo (RatingBar), la etiqueta "Tarde" y cada pregunta con su respuesta.
 *  4. Botón papelera → DIÁLOGO PERSONALIZADO para confirmar → borra y vuelve al Diario.
 */
class DetalleFragment : Fragment() {

    // ViewBinding de fragment_detalle.xml
    private var _binding: FragmentDetalleBinding? = null
    private val binding get() = _binding!!

    private val repository by lazy { (requireActivity().application as BeforeBedApp).repository }

    // La entrada que estamos viendo (la guardamos para poder borrarla luego)
    private var entrada: Entrada? = null

    // ───────────────────────── Ciclo de vida ─────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Recogemos el id que nos mandó el Diario en el Bundle
        val entradaId = requireArguments().getLong("entradaId")

        binding.btnAtras.setOnClickListener { findNavController().navigateUp() }
        binding.btnBorrar.setOnClickListener { confirmarBorrado() }

        // 2. Leemos de Room en una CORRUTINA (nunca en el hilo principal)
        viewLifecycleOwner.lifecycleScope.launch {
            val datos = repository.obtenerDetalle(entradaId)

            if (datos == null) {
                // Por si la entrada ya no existe (se borró)
                Toast.makeText(requireContext(), R.string.detalle_no_encontrada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
                return@launch
            }

            // Las respuestas solo guardan el ID de la pregunta, no su texto.
            // Leemos las preguntas para poder mostrar "¿Qué has aprendido hoy?" etc.
            val preguntas = repository.obtenerPreguntas()

            entrada = datos.entrada
            mostrar(datos, preguntas)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ───────────────────────── Pintar la pantalla ─────────────────────────

    /** 3. Rellena la pantalla con los datos de la entrada. */
    private fun mostrar(datos: EntradaConRespuestas, preguntas: List<Pregunta>) {
        val e = datos.entrada

        binding.tvFecha.text = EntradaAdapter.formatearFecha(e.timestamp)   // "Lunes, 7 dic"
        binding.ratingAnimo.rating = e.animo.toFloat()                      // estrellas 1..5

        // Etiqueta "Tarde" solo si no respondió a tiempo
        binding.tvTarde.visibility = if (e.aTiempo) View.GONE else View.VISIBLE

        // Foto (opcional): si no hay, ocultamos el ImageView
        mostrarFoto(e.rutaFoto)

        // Una fila por respuesta: "01  ¿Pregunta?"  +  respuesta
        // 📌 Inflamos detalle_item_respuesta.xml tantas veces como respuestas haya
        //    y las añadimos al LinearLayout "contenedorRespuestas".
        binding.contenedorRespuestas.removeAllViews()
        var numero = 1
        for (respuesta in datos.respuestas.sortedBy { it.preguntaId }) {   // en el orden de las preguntas
            val fila = DetalleItemRespuestaBinding.inflate(layoutInflater, binding.contenedorRespuestas, false)

            // Buscamos el texto de la pregunta por su id
            val pregunta = preguntas.find { it.id == respuesta.preguntaId }

            fila.tvNumero.text = String.format("%02d", numero)             // 01, 02, 03...
            fila.tvPregunta.text = pregunta?.texto ?: getString(R.string.detalle_pregunta)
            fila.tvRespuesta.text = respuesta.texto
            fila.separador.visibility = if (numero == 1) View.GONE else View.VISIBLE  // línea entre filas

            binding.contenedorRespuestas.addView(fila.root)
            numero++
        }
    }

    /** Muestra la foto si la entrada tiene una. Si falla al cargarla, simplemente no se ve. */
    private fun mostrarFoto(ruta: String?) {
        if (ruta.isNullOrBlank()) {
            binding.ivFoto.visibility = View.GONE
            return
        }
        try {
            binding.ivFoto.setImageURI(Uri.parse(ruta))
            binding.ivFoto.visibility = View.VISIBLE
        } catch (e: Exception) {
            binding.ivFoto.visibility = View.GONE
        }
    }

    // ───────────────────────── Borrar ─────────────────────────

    /**
     * DIÁLOGO 2: AlertDialog PERSONALIZADO (diseño propio en detalle_dialogo_borrar.xml).
     * 📌 Con setView() le metemos nuestro layout en vez del diálogo estándar de Android.
     */
    private fun confirmarBorrado() {
        val e = entrada ?: return       // si aún no ha cargado, no hacemos nada

        // Inflamos el layout del diálogo y ponemos el mensaje con la fecha
        val vista = DetalleDialogoBorrarBinding.inflate(layoutInflater)
        vista.tvMensaje.text = getString(
            R.string.detalle_confirmar_mensaje,
            EntradaAdapter.formatearFecha(e.timestamp).lowercase()
        )

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setView(vista.root)
            .create()

        // Botón Cancelar: cierra el diálogo y no pasa nada
        vista.btnCancelar.setOnClickListener { dialogo.dismiss() }

        // Botón Borrar: borra de Room (en corrutina) y vuelve al Diario
        vista.btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            viewLifecycleOwner.lifecycleScope.launch {
                // 📌 Las respuestas de esta entrada se borran solas gracias al
                //    onDelete = CASCADE de la clave foránea en Respuesta.kt
                repository.borrar(e)
                Toast.makeText(requireContext(), R.string.detalle_borrada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
                // Al volver, el Diario se actualiza solo porque observa un LiveData
            }
        }

        dialogo.show()
    }
}
