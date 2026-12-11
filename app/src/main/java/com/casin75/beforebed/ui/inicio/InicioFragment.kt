package com.casin75.beforebed.ui.inicio

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File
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
 *  - Foto del día opcional con la cámara: pide el permiso CAMERA en tiempo de ejecución.
 *  - Si ya ha respondido hoy, en lugar del formulario se muestra un mensaje de "hecho".
 */
class InicioFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BeforeBedApp }

    /** Cada pregunta junto a la caja de texto donde se responde. */
    private val campos = mutableListOf<Pair<Pregunta, InicioItemPreguntaBinding>>()

    /** Ruta de la foto del día ya hecha (null = sin foto). Se guarda en la Entrada. */
    private var rutaFoto: String? = null

    /** Archivo donde la cámara está guardando la foto ahora mismo. */
    private var fotoPendiente: File? = null

    // ---------- PERMISO DE CÁMARA ----------
    // registerForActivityResult se crea como propiedad: tiene que existir ANTES de que se muestre la pantalla

    /** Muestra el diálogo del sistema "¿Permitir que Before Bed haga fotos?" y recibe la respuesta. */
    private val pedirPermisoCamara =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            when {
                concedido -> abrirCamara()
                // Lo ha denegado, pero aún se le puede volver a preguntar más adelante
                shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) ->
                    Toast.makeText(requireContext(), R.string.inicio_foto_permiso_denegado, Toast.LENGTH_SHORT).show()
                // Lo ha denegado para siempre: Android ya no muestra el diálogo, solo queda ir a Ajustes
                else -> mostrarDialogoAjustes()
            }
        }

    /** Abre la app de cámara; la foto se guarda en la URI que le pasamos. Devuelve true si la hizo. */
    private val hacerFoto =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { hecha ->
            val archivo = fotoPendiente ?: return@registerForActivityResult
            fotoPendiente = null
            if (hecha) {
                rutaFoto?.let { File(it).delete() }   // si la está repitiendo, borramos la anterior
                rutaFoto = archivo.absolutePath
                if (_binding != null) mostrarFoto()
            } else {
                archivo.delete()                       // canceló: no dejamos archivos vacíos
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Si Android recreó la pantalla (girar el móvil o volver de la cámara), recuperamos la foto
        savedInstanceState?.let {
            rutaFoto = it.getString(CLAVE_FOTO)
            fotoPendiente = it.getString(CLAVE_PENDIENTE)?.let { ruta -> File(ruta) }
        }

        // Saludo: "Buenas noches, Elías" + "Miércoles, 9 de diciembre"
        binding.tvSaludo.text = getString(R.string.inicio_saludo, app.prefs.nombre)
        binding.tvFecha.text = LocalDate.now().format(FORMATO_FECHA)
            .replaceFirstChar { it.uppercase() }

        binding.btnGuardar.setOnClickListener { guardar() }
        binding.btnVerDiario.setOnClickListener { irAlDiario() }
        binding.btnFoto.setOnClickListener { comprobarPermisoCamara() }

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
        mostrarFoto()
    }

    // ---------- FOTO DEL DÍA ----------

    /**
     * Los 3 casos de un permiso peligroso:
     *  1) Ya concedido -> abrimos la cámara directamente.
     *  2) Ya lo denegó una vez -> le explicamos para qué lo queremos y luego lo pedimos.
     *  3) Primera vez -> lo pedimos sin más.
     */
    private fun comprobarPermisoCamara() {
        val permiso = Manifest.permission.CAMERA
        when {
            ContextCompat.checkSelfPermission(requireContext(), permiso) ==
                PackageManager.PERMISSION_GRANTED -> abrirCamara()

            shouldShowRequestPermissionRationale(permiso) ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.inicio_foto_permiso_titulo)
                    .setMessage(R.string.inicio_foto_permiso_explicacion)
                    .setPositiveButton(R.string.inicio_continuar) { _, _ -> pedirPermisoCamara.launch(permiso) }
                    .setNegativeButton(R.string.inicio_cancelar, null)
                    .show()

            else -> pedirPermisoCamara.launch(permiso)
        }
    }

    /** Crea el archivo de la foto y abre la cámara para que la guarde ahí. */
    private fun abrirCamara() {
        val contexto = requireContext()
        // Carpeta privada de la app: files/fotos/ (la que declara res/xml/file_paths.xml)
        val carpeta = File(contexto.filesDir, "fotos").apply { mkdirs() }
        val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")

        // La cámara es OTRA app: no puede escribir en nuestros archivos con una ruta normal,
        // así que el FileProvider le da una URI "content://" con permiso temporal
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", archivo)

        fotoPendiente = archivo
        try {
            hacerFoto.launch(uri)
        } catch (e: ActivityNotFoundException) {
            fotoPendiente = null
            Toast.makeText(contexto, R.string.inicio_foto_sin_camara, Toast.LENGTH_SHORT).show()
        }
    }

    /** Enseña la vista previa si hay foto y cambia el texto del botón. */
    private fun mostrarFoto() {
        val ruta = rutaFoto
        if (ruta == null || !File(ruta).exists()) {
            binding.ivFoto.visibility = View.GONE
            binding.btnFoto.setText(R.string.inicio_foto_hacer)
            return
        }
        binding.ivFoto.setImageURI(null)   // obliga a recargar aunque sea la misma ruta
        binding.ivFoto.setImageURI(Uri.fromFile(File(ruta)))
        binding.ivFoto.visibility = View.VISIBLE
        binding.btnFoto.setText(R.string.inicio_foto_repetir)
    }

    /** Permiso denegado para siempre: le ofrecemos abrir los ajustes de la app. */
    private fun mostrarDialogoAjustes() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.inicio_foto_permiso_titulo)
            .setMessage(R.string.inicio_foto_permiso_ajustes)
            .setPositiveButton(R.string.inicio_foto_ir_ajustes) { _, _ ->
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", requireContext().packageName, null)
                )
                startActivity(intent)
            }
            .setNegativeButton(R.string.inicio_cancelar, null)
            .show()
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

        val entrada = Entrada(timestamp = ahora, aTiempo = aTiempo, animo = animo, rutaFoto = rutaFoto)
        val respuestas = campos.map { (pregunta, fila) ->
            Respuesta(preguntaId = pregunta.id, texto = fila.etRespuesta.text.toString().trim())
        }

        binding.btnGuardar.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.guardarEntrada(entrada, respuestas)
            rutaFoto = null   // la foto ya pertenece a la entrada guardada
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

    /** Guarda la foto por si Android destruye la pantalla mientras la cámara está abierta. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CLAVE_FOTO, rutaFoto)
        outState.putString(CLAVE_PENDIENTE, fotoPendiente?.absolutePath)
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

        private const val CLAVE_FOTO = "rutaFoto"
        private const val CLAVE_PENDIENTE = "fotoPendiente"

        private val FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    }
}
