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

// Pantalla "Diario": lista de todas las noches guardadas
class DiarioFragment : Fragment() {

    lateinit var binding: FragmentDiarioBinding
    lateinit var adapter: EntradaAdapter
    var todas: List<Entrada> = listOf()   // todas las entradas de la base de datos

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentDiarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Preparar la lista
        adapter = EntradaAdapter(listOf()) { entrada -> abrirDetalle(entrada.id) }
        binding.rvEntradas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEntradas.adapter = adapter

        // Cuando cambian las entradas en la base de datos, se pinta la lista
        val repository = (requireActivity().application as BeforeBedApp).repository
        repository.entradas.observe(viewLifecycleOwner) { lista ->
            todas = lista
            mostrar(lista)
        }

        binding.btnIrADia.setOnClickListener { elegirDia() }
    }

    // Pone la lista en pantalla (o el mensaje de "vacío")
    fun mostrar(lista: List<Entrada>) {
        adapter.lista = lista
        adapter.notifyDataSetChanged()

        if (lista.isEmpty()) {
            binding.tvVacio.visibility = View.VISIBLE
        } else {
            binding.tvVacio.visibility = View.GONE
        }
    }

    // DatePickerDialog: elegir un día y ver solo las entradas de ese día
    fun elegirDia() {
        val dialogo = DatePickerDialog(requireContext())
        dialogo.setOnDateSetListener { _, anio, mes, dia ->
            val elegido = String.format("%02d/%02d/%04d", dia, mes + 1, anio)   // los meses van de 0 a 11

            val delDia = mutableListOf<Entrada>()
            for (entrada in todas) {
                val fecha = SimpleDateFormat("dd/MM/yyyy").format(Date(entrada.timestamp))
                if (fecha == elegido) {
                    delDia.add(entrada)
                }
            }
            mostrar(delDia)
        }
        dialogo.show()
    }

    // Ir a la pantalla Detalle pasándole el id de la entrada
    fun abrirDetalle(id: Long) {
        findNavController().navigate(R.id.action_diario_to_detalle, bundleOf("entradaId" to id))
    }
}
