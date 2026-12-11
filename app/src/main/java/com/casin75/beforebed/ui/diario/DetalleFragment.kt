package com.casin75.beforebed.ui.diario

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.databinding.DetalleItemRespuestaBinding
import com.casin75.beforebed.databinding.FragmentDetalleBinding
import com.casin75.beforebed.ui.diario.adapter.formatearFecha
import kotlinx.coroutines.launch
import java.io.File

// Pantalla "Detalle": muestra una noche con sus respuestas y permite borrarla
class DetalleFragment : Fragment() {

    lateinit var binding: FragmentDetalleBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = requireArguments().getLong("entradaId")     // id que nos manda el Diario
        val repository = (requireActivity().application as BeforeBedApp).repository

        binding.btnAtras.setOnClickListener { findNavController().navigateUp() }

        // Leer la entrada de la base de datos (Room obliga a hacerlo dentro de launch)
        lifecycleScope.launch {
            val datos = repository.obtenerDetalle(id) ?: return@launch
            val preguntas = repository.obtenerPreguntas()

            binding.tvFecha.text = formatearFecha(datos.entrada.timestamp)
            binding.ratingAnimo.rating = datos.entrada.animo.toFloat()
            if (datos.entrada.aTiempo) {
                binding.tvTarde.visibility = View.GONE
            }

            // Foto de la noche (solo si se hizo una y el archivo sigue existiendo)
            val ruta = datos.entrada.rutaFoto
            if (ruta != null && File(ruta).exists()) {
                binding.ivFoto.setImageURI(Uri.fromFile(File(ruta)))
                binding.ivFoto.visibility = View.VISIBLE
            }

            // Una fila por cada respuesta
            for (respuesta in datos.respuestas) {
                val fila = DetalleItemRespuestaBinding.inflate(layoutInflater, binding.contenedorRespuestas, false)
                for (pregunta in preguntas) {
                    if (pregunta.id == respuesta.preguntaId) {
                        fila.tvPregunta.text = pregunta.texto
                    }
                }
                fila.tvRespuesta.text = respuesta.texto
                binding.contenedorRespuestas.addView(fila.root)
            }

            // Botón borrar: AlertDialog para confirmar
            binding.btnBorrar.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("¿Borrar esta entrada?")
                    .setMessage("No podrás recuperarla.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Borrar") { _, _ ->
                        lifecycleScope.launch {
                            repository.borrar(datos.entrada)     // sus respuestas se borran solas (CASCADE)
                            datos.entrada.rutaFoto?.let { File(it).delete() }   // y borramos su foto del móvil
                            findNavController().navigateUp()
                        }
                    }
                    .show()
            }
        }
    }
}
