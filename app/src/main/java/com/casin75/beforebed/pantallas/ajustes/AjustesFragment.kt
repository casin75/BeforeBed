package com.casin75.beforebed.pantallas.ajustes

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentAjustesBinding
import com.casin75.beforebed.notificaciones.Avisos

// Pantalla "Ajustes": aviso de cada noche, su hora, modo oscuro, nombre y cerrar sesión
class AjustesFragment : Fragment() {

    lateinit var binding: FragmentAjustesBinding
    lateinit var app: BeforeBedApp

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentAjustesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as BeforeBedApp

        binding.switchAvisos.isChecked = app.prefs.avisosActivados
        binding.switchModoOscuro.isChecked = app.prefs.modoOscuro
        mostrarDatos()

        // Switch del aviso
        binding.switchAvisos.setOnClickListener {
            app.prefs.avisosActivados = binding.switchAvisos.isChecked
            Avisos.programar(requireContext())
        }

        // Switch del modo oscuro: la app cambia de colores al momento
        binding.switchModoOscuro.setOnClickListener {
            app.prefs.modoOscuro = binding.switchModoOscuro.isChecked
            app.aplicarModo(app.prefs.modoOscuro)
        }

        binding.btnHora.setOnClickListener { elegirHora() }
        binding.btnNombre.setOnClickListener { cambiarNombre() }
        binding.btnCerrarSesion.setOnClickListener { cerrarSesion() }

        // Ver el aviso ahora mismo
        binding.btnProbar.setOnClickListener {
            if (Avisos.tienePermiso(requireContext())) {
                Avisos.mostrar(requireContext())
            } else {
                Toast.makeText(requireContext(), R.string.ajustes_sin_permiso, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // TimePickerDialog: elegir la hora del aviso
    fun elegirHora() {
        val dialogo = TimePickerDialog(requireContext(), { _, hora, minuto ->
            app.prefs.horaAviso = hora
            app.prefs.minutoAviso = minuto
            Avisos.programar(requireContext())
            mostrarDatos()
        }, app.prefs.horaAviso, app.prefs.minutoAviso, true)
        dialogo.show()
    }

    // AlertDialog con una caja de texto para cambiar el nombre
    fun cambiarNombre() {
        val caja = EditText(requireContext())
        caja.setText(app.prefs.nombre)

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.ajustes_cambiar_nombre)
            .setView(caja)
            .setPositiveButton(R.string.ajustes_guardar) { _, _ ->
                val nombre = caja.text.toString().trim()
                if (nombre.isNotEmpty()) {
                    app.prefs.nombre = nombre
                    mostrarDatos()
                }
            }
            .setNegativeButton(R.string.ajustes_cancelar, null)
            .show()
    }

    // AlertDialog de confirmación: se borra el nombre y se vuelve al Login
    // ("¿Cómo quieres que te llame?"). Las noches del diario NO se borran.
    fun cerrarSesion() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.ajustes_cerrar_sesion)
            .setMessage(R.string.ajustes_cerrar_sesion_mensaje)
            .setPositiveButton(R.string.ajustes_cerrar_sesion) { _, _ ->
                app.prefs.nombre = ""
                // Ir a Login quitando todas las pantallas de la pila (no se puede volver con "atrás")
                val opciones = NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build()
                findNavController().navigate(R.id.loginFragment, null, opciones)
            }
            .setNegativeButton(R.string.ajustes_cancelar, null)
            .show()
    }

    fun mostrarDatos() {
        val hora = String.format("%02d:%02d", app.prefs.horaAviso, app.prefs.minutoAviso)
        binding.tvHora.text = getString(R.string.ajustes_hora, hora)
        binding.tvNombre.text = getString(R.string.ajustes_nombre, app.prefs.nombre)
    }
}
