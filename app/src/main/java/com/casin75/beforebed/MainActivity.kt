package com.casin75.beforebed

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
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

        // En Login y en Detalle no se ve el menú de abajo
        navController.addOnDestinationChangedListener { _, destino, _ ->
            if (destino.id == R.id.loginFragment || destino.id == R.id.detalleFragment) {
                binding.bottomNav.visibility = View.GONE
            } else {
                binding.bottomNav.visibility = View.VISIBLE
            }
        }

        // Si todavía no hay nombre guardado, empezamos en Login
        val prefs = (application as BeforeBedApp).prefs
        if (savedInstanceState == null && prefs.nombre.isEmpty()) {
            navController.navigate(R.id.action_inicio_to_login)
        }
    }
}
