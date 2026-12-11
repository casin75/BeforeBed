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
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.databinding.FragmentAjustesBinding
import com.casin75.beforebed.datos.Preferencias
import com.casin75.beforebed.notificaciones.Avisos

// Pantalla "Ajustes": activar el aviso, elegir su hora, cambiar el nombre y probar el aviso
class AjustesFragment : Fragment() {

    lateinit var binding: FragmentAjustesBinding
    lateinit var prefs: Preferencias

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentAjustesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = (requireActivity().application as BeforeBedApp).prefs

        binding.switchAvisos.isChecked = prefs.avisosActivados
        mostrarDatos()

        binding.switchAvisos.setOnClickListener { cambiarAvisos() }
        binding.btnHora.setOnClickListener { elegirHora() }
        binding.btnNombre.setOnClickListener { cambiarNombre() }
        binding.btnProbar.setOnClickListener { probarAviso() }
    }

    // Switch: activar o desactivar el aviso
    fun cambiarAvisos() {
        prefs.avisosActivados = binding.switchAvisos.isChecked
        Avisos.programar(requireContext())
    }

    // TimePickerDialog: elegir la hora del aviso
    fun elegirHora() {
        val dialogo = TimePickerDialog(requireContext(), { _, hora, minuto ->
            prefs.horaAviso = hora
            prefs.minutoAviso = minuto
            Avisos.programar(requireContext())
            mostrarDatos()
        }, prefs.horaAviso, prefs.minutoAviso, true)
        dialogo.show()
    }

    // AlertDialog con una caja de texto para cambiar el nombre
    fun cambiarNombre() {
        val vista = layoutInflater.inflate(R.layout.dialog_ajustes_nombre, null)
        val etNombre = vista.findViewById<EditText>(R.id.etNombre)
        etNombre.setText(prefs.nombre)

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.ajustes_cambiar_nombre)
            .setView(vista)
            .setPositiveButton(R.string.ajustes_guardar) { _, _ ->
                val nombre = etNombre.text.toString().trim()
                if (nombre.isNotEmpty()) {
                    prefs.nombre = nombre
                    mostrarDatos()
                }
            }
            .setNegativeButton(R.string.ajustes_cancelar, null)
            .show()
    }

    // Botón para ver el aviso ahora mismo
    fun probarAviso() {
        if (Avisos.tienePermiso(requireContext())) {
            Avisos.mostrar(requireContext())
        } else {
            Toast.makeText(requireContext(), R.string.ajustes_sin_permiso, Toast.LENGTH_SHORT).show()
        }
    }

    fun mostrarDatos() {
        binding.tvHora.text = String.format("%02d:%02d", prefs.horaAviso, prefs.minutoAviso)
        binding.tvNombre.text = prefs.nombre
    }
}
