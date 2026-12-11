package com.casin75.beforebed.ui.diario.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.casin75.beforebed.R
import com.casin75.beforebed.data.model.Entrada
import com.casin75.beforebed.databinding.ItemEntradaBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ItemDiario = lo que se pinta en CADA TARJETA del Diario.
 *  - entrada:     la entrada guardada en la base de datos (fecha, ánimo, si fue a tiempo...)
 *  - vistaPrevia: un trozo de la primera respuesta, para que se vea de qué iba esa noche
 *
 * 📌 PARA EXPLICAR: es una data class "de pantalla". No se guarda en la base de datos,
 *    solo junta los dos datos que necesita la tarjeta.
 */
data class ItemDiario(
    val entrada: Entrada,
    val vistaPrevia: String?
)

/**
 * ADAPTADOR del RecyclerView del Diario.
 *
 * 📌 PARA EXPLICAR: el RecyclerView no sabe pintar nuestros datos.
 *    El adaptador hace de "puente" entre la LISTA de datos y las TARJETAS de la pantalla.
 *    Tiene 3 métodos obligatorios:
 *      1. onCreateViewHolder → crea una tarjeta vacía (infla item_entrada.xml)
 *      2. onBindViewHolder   → rellena una tarjeta con los datos de la posición X
 *      3. getItemCount       → dice cuántas tarjetas hay
 *
 * @param alPulsar función que se ejecuta al tocar una tarjeta.
 *                 La decide el Fragment (en nuestro caso: abrir el Detalle).
 */
class EntradaAdapter(
    private val alPulsar: (Entrada) -> Unit
) : RecyclerView.Adapter<EntradaAdapter.EntradaViewHolder>() {

    // La lista de tarjetas que se están mostrando ahora mismo
    private var lista: List<ItemDiario> = emptyList()

    /**
     * VIEWHOLDER: guarda las vistas de UNA tarjeta (fecha, texto, estrellas...).
     * Usamos ViewBinding (ItemEntradaBinding) para no tener que hacer findViewById.
     */
    class EntradaViewHolder(val binding: ItemEntradaBinding) :
        RecyclerView.ViewHolder(binding.root)

    // 1️⃣ Crear una tarjeta vacía a partir del XML item_entrada.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntradaViewHolder {
        val binding = ItemEntradaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EntradaViewHolder(binding)
    }

    // 2️⃣ Rellenar la tarjeta de la posición "position" con sus datos
    override fun onBindViewHolder(holder: EntradaViewHolder, position: Int) {
        val item = lista[position]
        val entrada = item.entrada
        val b = holder.binding

        // Fecha bonita: "Lunes, 7 dic"
        b.tvFecha.text = formatearFecha(entrada.timestamp)

        // Vista previa: si no hay texto, ponemos "Sin texto"
        if (item.vistaPrevia.isNullOrBlank()) {
            b.tvVistaPrevia.text = b.root.context.getString(R.string.diario_sin_texto)
        } else {
            b.tvVistaPrevia.text = item.vistaPrevia
        }

        // RatingBar con el ánimo (de 1 a 5 estrellas)
        b.ratingAnimo.rating = entrada.animo.toFloat()

        // Etiqueta "Tarde": solo se ve si NO respondió a tiempo (estilo BeReal)
        if (entrada.aTiempo) {
            b.tvTarde.visibility = View.GONE
        } else {
            b.tvTarde.visibility = View.VISIBLE
        }

        // Al tocar la tarjeta, avisamos al Fragment
        b.root.setOnClickListener { alPulsar(entrada) }
    }

    // 3️⃣ Cuántas tarjetas hay
    override fun getItemCount(): Int = lista.size

    /**
     * El Fragment llama a este método cuando cambian los datos.
     * notifyDataSetChanged() le dice al RecyclerView que vuelva a pintarlo todo.
     */
    fun actualizar(nuevaLista: List<ItemDiario>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    /**
     * companion object = lo que en Java sería "static".
     * Así el Detalle también puede usar EntradaAdapter.formatearFecha(...) sin crear un adaptador.
     */
    companion object {
        // "EEEE, d MMM" → "lunes, 7 dic"   (EEEE = día de la semana, d = día, MMM = mes corto)
        private val FORMATO = SimpleDateFormat("EEEE, d MMM", Locale.forLanguageTag("es-ES"))

        /** Convierte los milisegundos guardados en Room en texto: 1765318440000 → "Lunes, 7 dic" */
        fun formatearFecha(timestamp: Long): String {
            val texto = FORMATO.format(Date(timestamp))
                .replace(".", "")                  // algunos móviles escriben "dic."
            return texto.replaceFirstChar { it.uppercase() }  // "lunes" → "Lunes"
        }
    }
}
