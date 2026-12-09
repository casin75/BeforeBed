package com.casin75.beforebed

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.casin75.beforebed.databinding.ActivityMainBinding

/**
 * Única Activity de la app. Contiene:
 *  - Un NavHostFragment donde se van cambiando las pantallas (fragments).
 *  - El menú inferior (BottomNavigation): Inicio · Diario · Ajustes.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // Conecta el menú inferior con el nav_graph (los id del menú = id de los destinos)
        binding.bottomNav.setupWithNavController(navController)

        // El menú inferior se oculta en Login y en Detalle
        navController.addOnDestinationChangedListener { _, destino, _ ->
            binding.bottomNav.visibility = when (destino.id) {
                R.id.loginFragment, R.id.detalleFragment -> View.GONE
                else -> View.VISIBLE
            }
        }

        // Si el usuario todavía no se ha registrado, empezamos en Login
        val prefs = (application as BeforeBedApp).prefs
        if (savedInstanceState == null && !prefs.hayUsuario()) {
            val opciones = NavOptions.Builder()
                .setPopUpTo(R.id.inicioFragment, true)   // quita Inicio de la pila
                .build()
            navController.navigate(R.id.loginFragment, null, opciones)
        }
    }
}
