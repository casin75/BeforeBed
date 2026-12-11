package com.casin75.beforebed.ui.diario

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
import com.casin75.beforebed.databinding.DetalleDialogoBorrarBinding
import com.casin75.beforebed.databinding.DetalleItemRespuestaBinding
import com.casin75.beforebed.databinding.FragmentDetalleBinding
import com.casin75.beforebed.ui.diario.adapter.formatearFecha
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

// Pantalla "Detalle": muestra una noche con sus respuestas y permite borrarla
class DetalleFragment : Fragment() {

    lateinit var binding: FragmentDetalleBinding
    var entrada: Entrada? = null      // la entrada que estamos viendo

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = requireArguments().getLong("entradaId")     // id que nos manda el Diario
        val repository = (requireActivity().application as BeforeBedApp).repository

        binding.btnAtras.setOnClickListener { findNavController().navigateUp() }
        binding.btnBorrar.setOnClickListener { confirmarBorrado() }

        // Leer la entrada de la base de datos (Room obliga a hacerlo dentro de launch)
        lifecycleScope.launch {
            val datos = repository.obtenerDetalle(id) ?: return@launch
            val preguntas = repository.obtenerPreguntas()
            entrada = datos.entrada

            binding.tvFecha.text = formatearFecha(datos.entrada.timestamp)
            binding.ratingAnimo.rating = datos.entrada.animo.toFloat()
            if (datos.entrada.aTiempo) {
                binding.tvTarde.visibility = View.GONE
            }

            // Una fila por cada respuesta (detalle_item_respuesta.xml)
            var numero = 1
            for (respuesta in datos.respuestas) {
                val fila = DetalleItemRespuestaBinding.inflate(layoutInflater, binding.contenedorRespuestas, false)

                // Buscar el texto de la pregunta
                for (pregunta in preguntas) {
                    if (pregunta.id == respuesta.preguntaId) {
                        fila.tvPregunta.text = pregunta.texto
                    }
                }
                fila.tvNumero.text = "0$numero"
                fila.tvRespuesta.text = respuesta.texto
                if (numero == 1) {
                    fila.separador.visibility = View.GONE
                }

                binding.contenedorRespuestas.addView(fila.root)
                numero++
            }
        }
    }

    // Diálogo personalizado: "¿Borrar esta entrada?"
    fun confirmarBorrado() {
        val e = entrada ?: return
        val vista = DetalleDialogoBorrarBinding.inflate(layoutInflater)
        vista.tvMensaje.text = getString(R.string.detalle_confirmar_mensaje, formatearFecha(e.timestamp))

        val dialogo = MaterialAlertDialogBuilder(requireContext()).setView(vista.root).create()

        vista.btnCancelar.setOnClickListener { dialogo.dismiss() }
        vista.btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            lifecycleScope.launch {
                val repository = (requireActivity().application as BeforeBedApp).repository
                repository.borrar(e)     // sus respuestas se borran solas (CASCADE)
                Toast.makeText(requireContext(), R.string.detalle_borrada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
        dialogo.show()
    }
}
