package com.casin75.beforebed.ui.diario

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.databinding.FragmentDiarioBinding
import com.casin75.beforebed.ui.diario.adapter.EntradaAdapter
import com.casin75.beforebed.ui.diario.adapter.ItemDiario
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * PANTALLA "MI DIARIO"
 * Responsable: Carlos Castillo Parras
 *
 * 📌 RESUMEN PARA EXPLICAR:
 *  1. Muestra todas las noches guardadas en un RecyclerView (con EntradaAdapter).
 *  2. Los datos vienen de Room a través del repositorio, como LiveData:
 *     cuando se guarda o se borra una entrada, la lista se actualiza SOLA.
 *  3. Botón "Ir a un día" → DatePickerDialog → solo se ven las entradas de ese día.
 *  4. Al tocar una tarjeta → navegamos a DetalleFragment pasándole el id de la entrada.
 */
class DiarioFragment : Fragment() {

    // ViewBinding: acceso directo a las vistas de fragment_diario.xml (sin findViewById).
    // En un Fragment se pone a null en onDestroyView para no gastar memoria.
    private var _binding: FragmentDiarioBinding? = null
    private val binding get() = _binding!!

    // Repositorio: la "puerta" a la base de datos. Lo crea BeforeBedApp una sola vez.
    private val repository by lazy { (requireActivity().application as BeforeBedApp).repository }

    private lateinit var adapter: EntradaAdapter

    // Todas las entradas tal y como llegan de la base de datos
    private var todas: List<Entrada> = emptyList()

    // Día elegido en el calendario. null = no hay filtro, se ven todas
    private var diaElegido: LocalDate? = null

    // ───────────────────────── Ciclo de vida ─────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Preparamos el RecyclerView: lista vertical + nuestro adaptador
        adapter = EntradaAdapter { entrada -> abrirDetalle(entrada.id) }
        binding.rvEntradas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEntradas.adapter = adapter

        // Mes actual encima del título, en mayúsculas: "DICIEMBRE"
        binding.tvMes.text = LocalDate.now().format(FORMATO_MES).uppercase()

        // 2. OBSERVAMOS la lista de Room (LiveData).
        //    Este bloque se ejecuta al abrir la pantalla y cada vez que cambian los datos.
        repository.entradas.observe(viewLifecycleOwner) { lista ->
            todas = lista
            mostrarLista()
        }

        // 3. Botones del filtro por día
        binding.btnIrADia.setOnClickListener { elegirDia() }
        binding.btnVerTodo.setOnClickListener {
            diaElegido = null       // quitamos el filtro
            mostrarLista()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ───────────────────────── Lógica de la pantalla ─────────────────────────

    /** Filtra por día (si hay uno elegido) y pinta la lista. */
    private fun mostrarLista() {
        // a) ¿Qué entradas se ven? Todas, o solo las del día elegido
        val dia = diaElegido
        val visibles = if (dia == null) {
            todas
        } else {
            todas.filter { entrada -> diaDe(entrada.timestamp) == dia }
        }

        // b) La fila "Entradas del 7 de diciembre · Ver todo" solo sale si hay filtro
        if (dia == null) {
            binding.filaFiltro.visibility = View.GONE
            binding.tvVacio.text = getString(R.string.diario_vacio)
        } else {
            binding.filaFiltro.visibility = View.VISIBLE
            binding.tvFiltro.text = getString(R.string.diario_filtro, dia.format(FORMATO_DIA))
            binding.tvVacio.text = getString(R.string.diario_sin_entradas_dia)
        }

        // c) Si no hay entradas, enseñamos el mensaje de "vacío" en lugar de la lista
        if (visibles.isEmpty()) {
            binding.tvVacio.visibility = View.VISIBLE
            binding.rvEntradas.visibility = View.GONE
        } else {
            binding.tvVacio.visibility = View.GONE
            binding.rvEntradas.visibility = View.VISIBLE
        }

        // d) Para cada entrada buscamos su PRIMERA respuesta (la vista previa de la tarjeta).
        //    📌 Room NO deja leer la base de datos en el hilo principal (congelaría la app),
        //       por eso usamos una CORRUTINA: lifecycleScope.launch { ... }
        viewLifecycleOwner.lifecycleScope.launch {
            val items = mutableListOf<ItemDiario>()
            for (entrada in visibles) {
                val detalle = repository.obtenerDetalle(entrada.id)
                val primeraRespuesta = detalle?.respuestas?.firstOrNull()?.texto
                items.add(ItemDiario(entrada, primeraRespuesta))
            }
            adapter.actualizar(items)
        }
    }

    /**
     * DIÁLOGO 1: DatePickerDialog para elegir un día.
     * Al aceptar, guardamos el día y volvemos a pintar la lista filtrada.
     */
    private fun elegirDia() {
        val inicial = diaElegido ?: LocalDate.now()

        val dialogo = DatePickerDialog(
            requireContext(),
            { _, anio, mes, dia ->
                // ⚠️ En DatePickerDialog los meses van de 0 (enero) a 11 (diciembre): sumamos 1
                diaElegido = LocalDate.of(anio, mes + 1, dia)
                mostrarLista()
            },
            inicial.year, inicial.monthValue - 1, inicial.dayOfMonth
        )
        // No dejamos elegir días del futuro (todavía no hay entradas)
        dialogo.datePicker.maxDate = System.currentTimeMillis()
        dialogo.show()
    }

    /**
     * NAVEGACIÓN: vamos al Detalle con el Navigation Component.
     * Le pasamos el id de la entrada en un Bundle con la clave "entradaId".
     */
    private fun abrirDetalle(entradaId: Long) {
        findNavController().navigate(
            R.id.action_diario_to_detalle,
            bundleOf("entradaId" to entradaId)
        )
    }

    /** Room guarda la fecha en milisegundos. Esto la convierte en un día (sin hora). */
    private fun diaDe(timestamp: Long): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()

    companion object {
        private val ES = Locale.forLanguageTag("es-ES")
        private val FORMATO_DIA = DateTimeFormatter.ofPattern("d 'de' MMMM", ES)  // "7 de diciembre"
        private val FORMATO_MES = DateTimeFormatter.ofPattern("LLLL", ES)         // "diciembre"
    }
}
