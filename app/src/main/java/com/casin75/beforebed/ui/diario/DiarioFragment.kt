package com.casin75.beforebed.ui.diario

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.databinding.FragmentDiarioBinding
import com.casin75.beforebed.ui.diario.adapter.EntradaAdapter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Pantalla "Diario": lista de todas las noches guardadas
class DiarioFragment : Fragment() {

    lateinit var binding: FragmentDiarioBinding
    lateinit var adapter: EntradaAdapter

    var todas: List<Entrada> = listOf()   // todas las entradas de la base de datos
    var diaElegido: String? = null        // día del calendario ("07/12/2026") o null = todas

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentDiarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Preparar la lista (RecyclerView)
        adapter = EntradaAdapter(listOf()) { entrada -> abrirDetalle(entrada.id) }
        binding.rvEntradas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEntradas.adapter = adapter

        // Mes actual arriba: "DICIEMBRE"
        binding.tvMes.text = SimpleDateFormat("MMMM", Locale.forLanguageTag("es-ES")).format(Date()).uppercase()

        // Cada vez que cambian las entradas en la base de datos, se repinta la lista
        val repository = (requireActivity().application as BeforeBedApp).repository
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

    // Pinta la lista (entera o solo el día elegido)
    fun mostrarLista() {
        val visibles = mutableListOf<Entrada>()
        for (entrada in todas) {
            if (diaElegido == null || diaElegido == dia(entrada.timestamp)) {
                visibles.add(entrada)
            }
        }

        // Fila "Entradas del ..." solo si hay un día elegido
        if (diaElegido == null) {
            binding.filaFiltro.visibility = View.GONE
            binding.tvVacio.text = getString(R.string.diario_vacio)
        } else {
            binding.filaFiltro.visibility = View.VISIBLE
            binding.tvFiltro.text = getString(R.string.diario_filtro, diaElegido)
            binding.tvVacio.text = getString(R.string.diario_sin_entradas_dia)
        }

        // Si no hay nada, mostramos el mensaje de "vacío"
        if (visibles.isEmpty()) {
            binding.tvVacio.visibility = View.VISIBLE
        } else {
            binding.tvVacio.visibility = View.GONE
        }

        adapter.lista = visibles
        adapter.notifyDataSetChanged()
    }

    // DatePickerDialog: elegir un día para filtrar
    fun elegirDia() {
        val dialogo = DatePickerDialog(requireContext())
        dialogo.setOnDateSetListener { _, anio, mes, diaDelMes ->
            // Los meses van de 0 a 11, por eso sumamos 1
            diaElegido = String.format("%02d/%02d/%04d", diaDelMes, mes + 1, anio)
            mostrarLista()
        }
        dialogo.show()
    }

    // Ir a la pantalla Detalle pasándole el id de la entrada
    fun abrirDetalle(id: Long) {
        findNavController().navigate(R.id.action_diario_to_detalle, bundleOf("entradaId" to id))
    }

    // Pasa la fecha guardada (milisegundos) a "07/12/2026"
    fun dia(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
