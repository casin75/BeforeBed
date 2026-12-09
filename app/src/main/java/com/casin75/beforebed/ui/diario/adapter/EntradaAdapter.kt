package com.casin75.beforebed.ui.diario.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.databinding.ItemEntradaBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Lo que pinta cada tarjeta del Diario: la entrada y un trozo de su primera respuesta.
 * (Es un modelo solo para la pantalla, por eso vive aquí y no en data/model.)
 */
data class ItemDiario(
    val entrada: Entrada,
    val vistaPrevia: String?
)

/**
 * Adapter del RecyclerView del Diario.
 *  - Usa ListAdapter + DiffUtil: cuando cambia la lista, solo se redibujan las tarjetas que cambian.
 *  - alPulsar: lo que hay que hacer al tocar una tarjeta (el Fragment abre el Detalle).
 */
class EntradaAdapter(
    private val alPulsar: (Entrada) -> Unit
) : ListAdapter<ItemDiario, EntradaAdapter.EntradaViewHolder>(Comparador) {

    /** Guarda las vistas de una tarjeta para no buscarlas cada vez. */
    inner class EntradaViewHolder(private val binding: ItemEntradaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ItemDiario) {
            val entrada = item.entrada
            val contexto = binding.root.context

            binding.tvFecha.text = formatearFecha(entrada.timestamp)
            binding.tvVistaPrevia.text =
                item.vistaPrevia?.takeIf { it.isNotBlank() } ?: contexto.getString(R.string.diario_sin_texto)
            binding.ratingAnimo.rating = entrada.animo.toFloat()

            // Etiqueta "Tarde" solo si NO respondió a tiempo
            binding.tvTarde.visibility = if (entrada.aTiempo) View.GONE else View.VISIBLE

            binding.root.setOnClickListener { alPulsar(entrada) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntradaViewHolder {
        val binding = ItemEntradaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EntradaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EntradaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Le dice a DiffUtil cuándo dos tarjetas son la misma entrada y cuándo ha cambiado su contenido. */
    private object Comparador : DiffUtil.ItemCallback<ItemDiario>() {
        override fun areItemsTheSame(viejo: ItemDiario, nuevo: ItemDiario) =
            viejo.entrada.id == nuevo.entrada.id

        override fun areContentsTheSame(viejo: ItemDiario, nuevo: ItemDiario) =
            viejo == nuevo
    }

    companion object {
        private val FORMATO = DateTimeFormatter.ofPattern(
            "EEEE, d MMM", Locale.forLanguageTag("es-ES")
        )

        /** 1765318440000 → "Lunes, 7 dic" (como en el Figma) */
        fun formatearFecha(timestamp: Long): String =
            Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .format(FORMATO)
                .replace(".", "")              // algunos móviles escriben "dic."
                .replaceFirstChar { it.uppercase() }
    }
}
