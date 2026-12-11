package com.casin75.beforebed.pantallas.inicio

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentInicioBinding
import com.casin75.beforebed.databinding.InicioItemPreguntaBinding
import com.casin75.beforebed.datos.Entrada
import com.casin75.beforebed.datos.Pregunta
import com.casin75.beforebed.datos.Respuesta
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Pantalla "Inicio": saludo, racha, preguntas de hoy, ánimo y foto del día
class InicioFragment : Fragment() {

    lateinit var binding: FragmentInicioBinding
    lateinit var app: BeforeBedApp

    var preguntas: List<Pregunta> = listOf()
    val cajas = mutableListOf<InicioItemPreguntaBinding>()   // una caja de texto por pregunta
    var rutaFoto: String? = null                             // foto de hoy (si se ha hecho)
    var diasAtras = 0                                        // 0 = hoy; 1, 2 o 3 = noche olvidada (viene del Diario)

    // Pide el permiso de cámara; si lo da, abrimos la cámara
    val pedirPermisoCamara = registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            abrirCamara()
        } else {
            Toast.makeText(requireContext(), R.string.inicio_foto_permiso_denegado, Toast.LENGTH_SHORT).show()
        }
    }

    // Abre la cámara; "hecha" es true si el usuario hizo la foto
    val hacerFoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { hecha ->
        if (hecha) {
            val archivo = archivoFoto()
            rutaFoto = archivo.absolutePath
            binding.ivFoto.setImageURI(null)                    // para que se recargue si se repite
            binding.ivFoto.setImageURI(Uri.fromFile(archivo))
            binding.ivFoto.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as BeforeBedApp
        diasAtras = arguments?.getInt("diasAtras") ?: 0

        // La fecha de la noche que se escribe ("Jueves, 11 de diciembre")
        binding.tvFecha.text = SimpleDateFormat("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES")).format(Date(momento()))
            .replaceFirstChar { it.uppercase() }

        if (diasAtras == 0) {
            binding.tvSaludo.text = getString(R.string.inicio_saludo, app.prefs.nombre)   // "Buenas noches, Carlos"
        } else {
            binding.tvSaludo.text = getString(R.string.inicio_olvidada_titulo)            // "La noche que se te olvidó"
            binding.cardRacha.visibility = View.GONE
        }

        binding.btnGuardar.setOnClickListener { guardar() }
        binding.btnFoto.setOnClickListener { pulsarFoto() }
        binding.btnVerDiario.setOnClickListener {
            if (diasAtras == 0) {
                requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.diarioFragment
            } else {
                findNavController().navigateUp()   // volver al Diario
            }
        }

        cargarDatos()
    }

    // Lee la base de datos y decide qué enseñar
    fun cargarDatos() {
        lifecycleScope.launch {
            val fechas = app.dao.fechas()
            preguntas = app.dao.preguntas()

            // Racha
            val racha = calcularRacha(fechas)
            binding.tvRacha.text = resources.getQuantityString(R.plurals.inicio_racha, racha, racha)
            if (racha == 0) {
                binding.tvRachaSub.text = getString(R.string.inicio_racha_empieza)
            } else {
                binding.tvRachaSub.text = getString(R.string.inicio_racha_sigue)
            }

            // ¿Ya ha escrito esa noche? (hoy, o la noche olvidada)
            var yaEscribioHoy = false
            for (fecha in fechas) {
                if (dia(fecha) == dia(momento())) {
                    yaEscribioHoy = true
                }
            }

            if (yaEscribioHoy) {
                binding.grupoFormulario.visibility = View.GONE
                binding.cardHecho.visibility = View.VISIBLE
            } else {
                binding.grupoFormulario.visibility = View.VISIBLE
                binding.cardHecho.visibility = View.GONE
                mostrarPreguntas()
            }
        }
    }

    // Crea una caja de texto por cada pregunta (inicio_item_pregunta.xml)
    fun mostrarPreguntas() {
        binding.contenedorPreguntas.removeAllViews()
        cajas.clear()
        for (pregunta in preguntas) {
            val caja = InicioItemPreguntaBinding.inflate(layoutInflater, binding.contenedorPreguntas, false)
            caja.tvPregunta.text = pregunta.texto
            binding.contenedorPreguntas.addView(caja.root)
            cajas.add(caja)
        }
    }

    // Botón foto: si ya hay permiso abrimos la cámara, si no lo pedimos
    fun pulsarFoto() {
        val permiso = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            abrirCamara()
        } else {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    // La cámara es otra app: le damos un archivo nuestro a través del FileProvider
    fun abrirCamara() {
        val uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", archivoFoto())
        try {
            hacerFoto.launch(uri)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.inicio_sin_camara, Toast.LENGTH_SHORT).show()
        }
    }

    // La foto de hoy siempre se guarda en el mismo archivo: files/fotos/foto_20261211.jpg
    fun archivoFoto(): File {
        val carpeta = File(requireContext().filesDir, "fotos")
        carpeta.mkdirs()
        val hoy = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(momento()))
        return File(carpeta, "foto_$hoy.jpg")
    }

    // Comprueba los datos y guarda la noche en la base de datos
    fun guardar() {
        // Todas las preguntas tienen que tener respuesta
        for (caja in cajas) {
            if (caja.etRespuesta.text.toString().isBlank()) {
                caja.tilRespuesta.error = getString(R.string.inicio_error_respuesta)
                return
            }
            caja.tilRespuesta.error = null
        }

        // El ánimo es obligatorio
        val animo = binding.ratingAnimo.rating.toInt()
        if (animo == 0) {
            Toast.makeText(requireContext(), R.string.inicio_error_animo, Toast.LENGTH_SHORT).show()
            return
        }

        // Estilo BeReal: hay 1 hora para responder desde la hora del aviso de HOY.
        // Antes del aviso o dentro de esa hora = a tiempo. Más tarde = "tarde".
        val ahora = momento()
        val horaAviso = Calendar.getInstance()
        horaAviso.set(Calendar.HOUR_OF_DAY, app.prefs.horaAviso)
        horaAviso.set(Calendar.MINUTE, app.prefs.minutoAviso)
        horaAviso.set(Calendar.SECOND, 0)
        var aTiempo = ahora <= horaAviso.timeInMillis + 60 * 60 * 1000

        if (!app.prefs.avisosActivados) {
            aTiempo = true    // sin avisos no hay hora límite
        }
        if (diasAtras > 0) {
            aTiempo = false   // una noche olvidada siempre cuenta como "tarde"
        }

        lifecycleScope.launch {
            // 1. Guardamos la entrada y nos devuelve su id
            val entrada = Entrada(timestamp = ahora, aTiempo = aTiempo, animo = animo, rutaFoto = rutaFoto)
            val id = app.dao.guardarEntrada(entrada)

            // 2. Guardamos las respuestas con ese id
            val respuestas = mutableListOf<Respuesta>()
            for (i in preguntas.indices) {
                respuestas.add(Respuesta(entradaId = id, preguntaId = preguntas[i].id, texto = cajas[i].etRespuesta.text.toString()))
            }
            app.dao.guardarRespuestas(respuestas)

            Toast.makeText(requireContext(), R.string.inicio_guardada, Toast.LENGTH_SHORT).show()
            if (diasAtras == 0) {
                cargarDatos()                      // ahora saldrá "Ya has escrito tu noche de hoy"
            } else {
                findNavController().navigateUp()   // noche olvidada: volvemos al Diario
            }
        }
    }

    // Momento de la noche que se escribe: ahora, o la misma hora de hace 1, 2 o 3 días
    fun momento(): Long {
        val calendario = Calendar.getInstance()
        calendario.add(Calendar.DAY_OF_YEAR, -diasAtras)
        return calendario.timeInMillis
    }

    // Días seguidos escribiendo, contando hacia atrás desde hoy (o desde ayer si hoy aún no)
    fun calcularRacha(fechas: List<Long>): Int {
        val dias = mutableListOf<String>()
        for (fecha in fechas) {
            dias.add(dia(fecha))
        }

        val calendario = Calendar.getInstance()
        if (!dias.contains(dia(calendario.timeInMillis))) {
            calendario.add(Calendar.DAY_OF_YEAR, -1)
        }

        var racha = 0
        while (dias.contains(dia(calendario.timeInMillis))) {
            racha++
            calendario.add(Calendar.DAY_OF_YEAR, -1)
        }
        return racha
    }

    // Pasa milisegundos a "07/12/2026" para comparar días
    fun dia(milisegundos: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(milisegundos))
    }
}
