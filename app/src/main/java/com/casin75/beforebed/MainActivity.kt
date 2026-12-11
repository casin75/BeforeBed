package com.casin75.beforebed

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.casin75.beforebed.databinding.ActivityMainBinding

// Única Activity: contiene las pantallas (fragments) y el menú de abajo
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // Conecta el menú de abajo con las pantallas del nav_graph
        binding.bottomNav.setupWithNavController(navController)

        // La app se dibuja de borde a borde (detrás de las barras del sistema).
        // Arriba dejamos hueco para la barra de estado. Abajo, el menú se estira solo
        // por detrás de la barrita de gestos, así queda todo del mismo color.
        // Si el menú está oculto, dejamos ese hueco nosotros para que no se tape nada.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            var abajo = 0
            if (binding.bottomNav.visibility != View.VISIBLE) {
                abajo = barras.bottom
            }
            vista.setPadding(0, barras.top, 0, abajo)
            insets
        }

        // En Login, Detalle y al escribir una noche olvidada no se ve el menú de abajo
        navController.addOnDestinationChangedListener { _, destino, _ ->
            if (destino.id == R.id.loginFragment || destino.id == R.id.detalleFragment || destino.id == R.id.registroFragment) {
                binding.bottomNav.visibility = View.GONE
            } else {
                binding.bottomNav.visibility = View.VISIBLE
            }
            ViewCompat.requestApplyInsets(binding.root)   // recalcular el hueco de abajo
        }

        // Si todavía no hay nombre guardado, empezamos en Login
        val prefs = (application as BeforeBedApp).prefs
        if (savedInstanceState == null && prefs.nombre.isEmpty()) {
            navController.navigate(R.id.action_inicio_to_login)
        }
    }
}
