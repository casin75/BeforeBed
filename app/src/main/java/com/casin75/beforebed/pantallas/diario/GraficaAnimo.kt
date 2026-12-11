package com.casin75.beforebed.pantallas.diario

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.casin75.beforebed.R

// Gráfica de líneas con el ánimo (1 a 5 estrellas) de las últimas noches.
// Es una vista nuestra: la dibujamos a mano con Canvas.
class GraficaAnimo(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    // Ánimo de cada noche, de la más antigua a la más nueva
    var valores: List<Int> = listOf()
        set(nuevos) {
            field = nuevos
            invalidate()      // vuelve a dibujar la gráfica
        }

    // "Pinceles": uno para la línea, otro para los puntos y otro para las guías
    val linea = Paint(Paint.ANTI_ALIAS_FLAG)
    val punto = Paint(Paint.ANTI_ALIAS_FLAG)
    val guia = Paint()

    init {
        linea.color = ContextCompat.getColor(context, R.color.primario)
        linea.strokeWidth = 6f
        punto.color = ContextCompat.getColor(context, R.color.luna)
        guia.color = ContextCompat.getColor(context, R.color.texto_suave)
        guia.alpha = 60
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val margen = 20f
        val alto = height - 2 * margen
        val ancho = width - 2 * margen

        // 5 líneas horizontales, una por cada nivel de ánimo
        for (nivel in 1..5) {
            val y = margen + alto - (nivel - 1) * alto / 4
            canvas.drawLine(margen, y, margen + ancho, y, guia)
        }

        if (valores.isEmpty()) return

        // Calculamos dónde va cada punto: x = número de noche, y = ánimo
        var separacion = 0f
        if (valores.size > 1) {
            separacion = ancho / (valores.size - 1)
        }
        for (i in valores.indices) {
            val x = margen + i * separacion
            val y = margen + alto - (valores[i] - 1) * alto / 4

            if (i > 0) {
                val xAnterior = margen + (i - 1) * separacion
                val yAnterior = margen + alto - (valores[i - 1] - 1) * alto / 4
                canvas.drawLine(xAnterior, yAnterior, x, y, linea)
            }
            canvas.drawCircle(x, y, 10f, punto)
        }
    }
}
