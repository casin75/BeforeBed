package com.casin75.beforebed.pantallas.diario

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.casin75.beforebed.databinding.ItemEntradaBinding
import com.casin75.beforebed.datos.Entrada
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Adaptador de la lista del Diario: coge las entradas y las pinta en tarjetas
class EntradaAdapter(
    var lista: List<Entrada>,
    val alPulsar: (Entrada) -> Unit      // qué hacer al tocar una tarjeta
) : RecyclerView.Adapter<EntradaAdapter.Tarjeta>() {

    // Guarda las vistas de una tarjeta (item_entrada.xml)
    class Tarjeta(val binding: ItemEntradaBinding) : RecyclerView.ViewHolder(binding.root)

    // 1. Crea una tarjeta vacía
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tarjeta {
        val binding = ItemEntradaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Tarjeta(binding)
    }

    // 2. Rellena la tarjeta número "position"
    override fun onBindViewHolder(holder: Tarjeta, position: Int) {
        val entrada = lista[position]

        holder.binding.tvFecha.text = formatearFecha(entrada.timestamp)
        holder.binding.ratingAnimo.rating = entrada.animo.toFloat()

        // "Tarde" solo sale si no respondió a tiempo
        if (entrada.aTiempo) {
            holder.binding.tvTarde.visibility = View.GONE
        } else {
            holder.binding.tvTarde.visibility = View.VISIBLE
        }

        holder.binding.root.setOnClickListener { alPulsar(entrada) }
    }

    // 3. Cuántas tarjetas hay
    override fun getItemCount(): Int {
        return lista.size
    }
}

// Pasa la fecha guardada (milisegundos) a texto: "Lunes, 7 dic"
fun formatearFecha(timestamp: Long): String {
    val formato = SimpleDateFormat("EEEE, d MMM", Locale.forLanguageTag("es-ES"))
    return formato.format(Date(timestamp)).replace(".", "").replaceFirstChar { it.uppercase() }
}
