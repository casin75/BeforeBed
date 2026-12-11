package com.casin75.beforebed.pantallas.diario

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
import com.casin75.beforebed.databinding.FragmentDiarioBinding
import com.casin75.beforebed.datos.Entrada
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        val app = requireActivity().application as BeforeBedApp
        app.dao.entradas().observe(viewLifecycleOwner) { lista ->
            todas = lista
            mostrar(lista)
            mostrarGrafica(lista)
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

    // Gráfica con el ánimo de las últimas 14 noches y su media
    fun mostrarGrafica(lista: List<Entrada>) {
        // La lista viene de la más nueva a la más antigua: cogemos 14 y les damos la vuelta
        val ultimas = lista.take(14).reversed()

        if (ultimas.isEmpty()) {
            binding.cardGrafica.visibility = View.GONE
            return
        }
        binding.cardGrafica.visibility = View.VISIBLE

        val animos = mutableListOf<Int>()
        var suma = 0
        for (entrada in ultimas) {
            animos.add(entrada.animo)
            suma += entrada.animo
        }
        binding.grafica.valores = animos
        binding.tvMedia.text = getString(R.string.diario_media, suma.toFloat() / animos.size)
    }

    // DatePickerDialog: elegir un día y ver solo las entradas de ese día
    fun elegirDia() {
        val dialogo = DatePickerDialog(requireContext())
        dialogo.setOnDateSetListener { _, anio, mes, dia ->
            val elegido = String.format("%02d/%02d/%04d", dia, mes + 1, anio)   // los meses van de 0 a 11

            val delDia = mutableListOf<Entrada>()
            for (entrada in todas) {
                val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(entrada.timestamp))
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
