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
 * Pantalla: DiarioFragment
 * Responsable: Carlos Castillo Parras
 *  - Lista de entradas con RecyclerView + EntradaAdapter.
 *  - Datos: repository.entradas (LiveData): la lista se actualiza sola al guardar o borrar.
 *  - Botón "Ir a un día": DatePickerDialog que filtra la lista por ese día.
 *  - Al pulsar una entrada: va a Detalle pasando su id.
 */
class DiarioFragment : Fragment() {

    // ViewBinding: _binding solo existe mientras la vista está creada
    private var _binding: FragmentDiarioBinding? = null
    private val binding get() = _binding!!

    private val repository by lazy { (requireActivity().application as BeforeBedApp).repository }
    private lateinit var adapter: EntradaAdapter

    /** Todas las entradas que nos da Room (sin filtrar). */
    private var todas: List<Entrada> = emptyList()

    /** Día elegido en el DatePicker. null = mostrar todas. */
    private var diaElegido: LocalDate? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Al pulsar una tarjeta abrimos su Detalle
        adapter = EntradaAdapter { entrada -> abrirDetalle(entrada.id) }
        binding.rvEntradas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEntradas.adapter = adapter

        // Mes actual en pequeño encima de "Tus noches, una a una.": "DICIEMBRE"
        binding.tvMes.text = LocalDate.now().format(FORMATO_MES).uppercase()

        // Cada vez que cambian las entradas en la base de datos, se vuelve a pintar la lista
        repository.entradas.observe(viewLifecycleOwner) { lista ->
            todas = lista
            mostrarLista()
        }

        binding.btnIrADia.setOnClickListener { elegirDia() }
        binding.btnVerTodo.setOnClickListener {
            diaElegido = null
            mostrarLista()
        }
    }

    /** Aplica el filtro del día (si lo hay), carga las vistas previas y actualiza la pantalla. */
    private fun mostrarLista() {
        val zona = ZoneId.systemDefault()
        val dia = diaElegido
        val visibles = if (dia == null) todas else todas.filter {
            Instant.ofEpochMilli(it.timestamp).atZone(zona).toLocalDate() == dia
        }

        // Fila "Entradas del ..." + "Ver todo" solo cuando hay un día elegido
        binding.filaFiltro.visibility = if (dia == null) View.GONE else View.VISIBLE
        if (dia != null) {
            binding.tvFiltro.text = getString(R.string.diario_filtro, dia.format(FORMATO_DIA))
        }

        // Mensaje de lista vacía
        binding.tvVacio.text = getString(
            if (dia == null) R.string.diario_vacio else R.string.diario_sin_entradas_dia
        )
        binding.tvVacio.visibility = if (visibles.isEmpty()) View.VISIBLE else View.GONE
        binding.rvEntradas.visibility = if (visibles.isEmpty()) View.GONE else View.VISIBLE

        // La vista previa es la primera respuesta de cada entrada.
        // Room no deja leer en el hilo principal, así que lo hacemos en una corrutina.
        viewLifecycleOwner.lifecycleScope.launch {
            val items = visibles.map { entrada ->
                val primera = repository.obtenerDetalle(entrada.id)
                    ?.respuestas
                    ?.minByOrNull { it.preguntaId }
                    ?.texto
                ItemDiario(entrada, primera)
            }
            adapter.submitList(items)
        }
    }

    /** DatePickerDialog: elige un día y la lista muestra solo las entradas de ese día. */
    private fun elegirDia() {
        val inicial = diaElegido ?: LocalDate.now()
        val dialogo = DatePickerDialog(
            requireContext(),
            { _, anio, mes, diaDelMes ->
                // Ojo: en DatePickerDialog los meses van de 0 a 11
                diaElegido = LocalDate.of(anio, mes + 1, diaDelMes)
                mostrarLista()
            },
            inicial.year, inicial.monthValue - 1, inicial.dayOfMonth
        )
        // No tiene sentido buscar días futuros
        dialogo.datePicker.maxDate = System.currentTimeMillis()
        dialogo.show()
    }

    /** Abre la pantalla de Detalle de una entrada. */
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

    companion object {
        private val ES = Locale.forLanguageTag("es-ES")
        private val FORMATO_DIA = DateTimeFormatter.ofPattern("d 'de' MMMM", ES)
        private val FORMATO_MES = DateTimeFormatter.ofPattern("LLLL", ES)
    }
}
