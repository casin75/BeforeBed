package com.casin75.beforebed.ui.inicio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.data.model.Pregunta
import com.casin75.beforebed.data.model.Respuesta
import com.casin75.beforebed.databinding.FragmentInicioBinding
import com.casin75.beforebed.databinding.InicioItemPreguntaBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pantalla: InicioFragment (Figma "02 · Inicio")
 * Responsable: Elías Ponce Casín
 *  - Saludo con el nombre del usuario y la fecha de hoy.
 *  - Racha de días seguidos escribiendo (repository.calcularRacha()).
 *  - Las preguntas del día (salen de la base de datos), una caja de texto por pregunta.
 *  - RatingBar para el ánimo (1-5) y botón Guardar → repository.guardarEntrada(...).
 *  - Si ya ha respondido hoy, en lugar del formulario se muestra un mensaje de "hecho".
 */
class InicioFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BeforeBedApp }

    /** Cada pregunta junto a la caja de texto donde se responde. */
    private val campos = mutableListOf<Pair<Pregunta, InicioItemPreguntaBinding>>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Saludo: "Buenas noches, Elías" + "Miércoles, 9 de diciembre"
        binding.tvSaludo.text = getString(R.string.inicio_saludo, app.prefs.nombre)
        binding.tvFecha.text = LocalDate.now().format(FORMATO_FECHA)
            .replaceFirstChar { it.uppercase() }

        binding.btnGuardar.setOnClickListener { guardar() }
        binding.btnVerDiario.setOnClickListener { irAlDiario() }

        cargarDatos()
    }

    /** Lee de Room (siempre en corrutina): racha, si ya respondió hoy y las preguntas. */
    private fun cargarDatos() {
        viewLifecycleOwner.lifecycleScope.launch {
            // 1) Primero leemos TODO de la base de datos (esto tarda un poco)
            val racha = app.repository.calcularRacha()
            val yaRespondio = app.repository.haRespondidoHoy()
            val preguntas = app.repository.obtenerPreguntas()

            // 2) Mientras leíamos, la pantalla puede haberse cerrado (p. ej. la app saltó a Login
            //    porque no hay usuario). Si ya no existe, no tocamos las vistas: evita un crash.
            if (_binding == null) return@launch

            // 3) Ahora sí, pintamos
            mostrarRacha(racha)
            if (yaRespondio) mostrarHecho() else mostrarPreguntas(preguntas)
        }
    }

    private fun mostrarRacha(dias: Int) {
        binding.tvRacha.text = resources.getQuantityString(R.plurals.inicio_racha, dias, dias)
        binding.tvRachaSub.text = getString(
            if (dias == 0) R.string.inicio_racha_empieza else R.string.inicio_racha_sigue
        )
    }

    /** Crea una fila "pregunta + caja de texto" por cada pregunta de la base de datos. */
    private fun mostrarPreguntas(preguntas: List<Pregunta>) {
        binding.grupoFormulario.visibility = View.VISIBLE
        binding.cardHecho.visibility = View.GONE

        binding.contenedorPreguntas.removeAllViews()
        campos.clear()
        preguntas.forEachIndexed { indice, pregunta ->
            val fila = InicioItemPreguntaBinding.inflate(
                layoutInflater, binding.contenedorPreguntas, false
            )
            fila.tvNumero.text = String.format(Locale.getDefault(), "%02d", indice + 1)
            fila.tvPregunta.text = pregunta.texto
            binding.contenedorPreguntas.addView(fila.root)
            campos.add(pregunta to fila)
        }
    }

    /** Ya ha escrito hoy: ocultamos el formulario y mostramos la tarjeta de "hecho". */
    private fun mostrarHecho() {
        binding.grupoFormulario.visibility = View.GONE
        binding.cardHecho.visibility = View.VISIBLE
    }

    /** Comprueba los datos y guarda la entrada con sus respuestas. */
    private fun guardar() {
        // 1) Todas las preguntas tienen que estar respondidas
        var todoBien = true
        campos.forEach { (_, fila) ->
            if (fila.etRespuesta.text.toString().isBlank()) {
                fila.tilRespuesta.error = getString(R.string.inicio_error_respuesta)
                todoBien = false
            } else {
                fila.tilRespuesta.error = null
            }
        }
        if (!todoBien) return

        // 2) El ánimo es obligatorio (de 1 a 5 estrellas)
        val animo = binding.ratingAnimo.rating.toInt()
        if (animo == 0) {
            Toast.makeText(requireContext(), R.string.inicio_error_animo, Toast.LENGTH_SHORT).show()
            return
        }

        // 3) ¿Llega a tiempo? Estilo BeReal: hay un rato desde que salta el aviso
        val ahora = System.currentTimeMillis()
        val ultimoAviso = app.prefs.ultimoAvisoTimestamp
        val aTiempo = ultimoAviso == 0L || ahora - ultimoAviso <= VENTANA_MS

        val entrada = Entrada(timestamp = ahora, aTiempo = aTiempo, animo = animo)
        val respuestas = campos.map { (pregunta, fila) ->
            Respuesta(preguntaId = pregunta.id, texto = fila.etRespuesta.text.toString().trim())
        }

        binding.btnGuardar.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.guardarEntrada(entrada, respuestas)
            val racha = app.repository.calcularRacha()

            if (_binding == null) return@launch   // la pantalla ya no existe

            Toast.makeText(requireContext(), R.string.inicio_guardada, Toast.LENGTH_SHORT).show()
            binding.btnGuardar.isEnabled = true
            mostrarRacha(racha)
            mostrarHecho()
        }
    }

    /** Cambia a la pestaña Diario del menú inferior (así el menú se queda bien marcado). */
    private fun irAlDiario() {
        requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
            .selectedItemId = R.id.diarioFragment
    }

    override fun onDestroyView() {
        super.onDestroyView()
        campos.clear()
        _binding = null
    }

    companion object {
        /** Minutos que hay para responder desde que salta el aviso sin que cuente como "tarde". */
        private const val VENTANA_MINUTOS = 60L
        private const val VENTANA_MS = VENTANA_MINUTOS * 60 * 1000

        private val FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    }
}
