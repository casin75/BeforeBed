package com.casin75.beforebed.pantallas.diario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentDiarioBinding
import com.casin75.beforebed.datos.Entrada
import java.text.SimpleDateFormat
import java.util.Calendar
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

        binding.btnAnadir.setOnClickListener { elegirNocheOlvidada() }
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

    // Gráfica con el ánimo de las últimas 14 noches y, debajo, la media de felicidad de ESTA semana
    fun mostrarGrafica(lista: List<Entrada>) {
        // La lista viene de la más nueva a la más antigua: cogemos 14 y les damos la vuelta
        val ultimas = lista.take(14).reversed()

        if (ultimas.isEmpty()) {
            binding.cardGrafica.visibility = View.GONE
            return
        }
        binding.cardGrafica.visibility = View.VISIBLE

        val animos = mutableListOf<Int>()
        for (entrada in ultimas) {
            animos.add(entrada.animo)
        }
        binding.grafica.valores = animos

        // Media de esta semana: solo las noches escritas desde el lunes a las 00:00
        val lunes = Calendar.getInstance()
        lunes.firstDayOfWeek = Calendar.MONDAY
        lunes.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        lunes.set(Calendar.HOUR_OF_DAY, 0)
        lunes.set(Calendar.MINUTE, 0)
        lunes.set(Calendar.SECOND, 0)
        lunes.set(Calendar.MILLISECOND, 0)

        var suma = 0
        var noches = 0
        for (entrada in lista) {
            if (entrada.timestamp >= lunes.timeInMillis) {
                suma += entrada.animo
                noches++
            }
        }

        if (noches == 0) {
            binding.tvMedia.text = getString(R.string.diario_media_sin_noches)
        } else {
            binding.tvMedia.text = resources.getQuantityString(R.plurals.diario_media_semana, noches, suma.toFloat() / noches, noches)
        }
    }

    // AlertDialog con las noches de los últimos 3 días que no tienen entrada.
    // Al elegir una, se abre el formulario de Inicio para escribir esa noche.
    fun elegirNocheOlvidada() {
        val formatoDia = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val formatoBonito = SimpleDateFormat("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES"))

        // Días que ya tienen entrada
        val diasEscritos = mutableListOf<String>()
        for (entrada in todas) {
            diasEscritos.add(formatoDia.format(Date(entrada.timestamp)))
        }

        // Ayer, anteayer y hace 3 días: solo los que están vacíos
        val diasAtras = mutableListOf<Int>()
        val textos = mutableListOf<String>()
        for (n in 1..3) {
            val calendario = Calendar.getInstance()
            calendario.add(Calendar.DAY_OF_YEAR, -n)
            if (!diasEscritos.contains(formatoDia.format(calendario.time))) {
                diasAtras.add(n)
                textos.add(formatoBonito.format(calendario.time).replaceFirstChar { it.uppercase() })
            }
        }

        if (diasAtras.isEmpty()) {
            Toast.makeText(requireContext(), R.string.diario_olvidada_ninguna, Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.diario_olvidada_titulo)
            .setItems(textos.toTypedArray()) { _, elegido ->
                findNavController().navigate(R.id.action_diario_to_registro, bundleOf("diasAtras" to diasAtras[elegido]))
            }
            .setNegativeButton(R.string.ajustes_cancelar, null)
            .show()
    }

    // Ir a la pantalla Detalle pasándole el id de la entrada
    fun abrirDetalle(id: Long) {
        findNavController().navigate(R.id.action_diario_to_detalle, bundleOf("entradaId" to id))
    }
}
