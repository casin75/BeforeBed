package com.casin75.beforebed.ui.ajustes

import android.Manifest
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.R
import com.casin75.beforebed.data.prefs.PrefsManager
import com.casin75.beforebed.databinding.FragmentAjustesBinding
import com.casin75.beforebed.notificaciones.NotificacionHelper

class AjustesFragment : Fragment() {

    private var _binding: FragmentAjustesBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: PrefsManager

    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) {
                binding.switchAvisos.isChecked = true
                guardarAvisos(true)
            } else {
                binding.switchAvisos.isChecked = false
                mensaje(R.string.ajustes_sin_permiso)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjustesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = (requireActivity().application as BeforeBedApp).prefs

        binding.switchAvisos.isChecked =
            prefs.avisosActivados && NotificacionHelper.tienePermiso(requireContext())
        mostrarHora()
        mostrarNombre()

        binding.switchAvisos.setOnClickListener {
            val activado = binding.switchAvisos.isChecked
            if (activado && !NotificacionHelper.tienePermiso(requireContext())) {
                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                guardarAvisos(activado)
            }
        }

        binding.btnHora.setOnClickListener {
            elegirHora()
        }

        binding.btnNombre.setOnClickListener {
            cambiarNombre()
        }

        binding.btnProbar.setOnClickListener {
            probarAviso()
        }
    }

    private fun guardarAvisos(activado: Boolean) {
        prefs.avisosActivados = activado
        NotificacionHelper.programar(requireContext())
        if (activado) {
            mensaje(R.string.ajustes_avisos_on)
        } else {
            mensaje(R.string.ajustes_avisos_off)
        }
    }

    private fun elegirHora() {
        val dialogo = TimePickerDialog(requireContext(), { _, hora, minuto ->
            prefs.horaAviso = hora
            prefs.minutoAviso = minuto
            mostrarHora()
            NotificacionHelper.programar(requireContext())
            mensaje(R.string.ajustes_hora_guardada)
        }, prefs.horaAviso, prefs.minutoAviso, true)
        dialogo.show()
    }

    private fun cambiarNombre() {
        val vista = layoutInflater.inflate(R.layout.dialog_ajustes_nombre, null)
        val etNombre = vista.findViewById<EditText>(R.id.etNombre)
        etNombre.setText(prefs.nombre)

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.ajustes_cambiar_nombre)
            .setView(vista)
            .setPositiveButton(R.string.ajustes_guardar) { _, _ ->
                val nuevoNombre = etNombre.text.toString().trim()
                if (nuevoNombre.isEmpty()) {
                    mensaje(R.string.ajustes_nombre_vacio)
                } else {
                    prefs.nombre = nuevoNombre
                    mostrarNombre()
                    mensaje(R.string.ajustes_nombre_guardado)
                }
            }
            .setNegativeButton(R.string.ajustes_cancelar, null)
            .show()
    }

    private fun probarAviso() {
        if (NotificacionHelper.tienePermiso(requireContext())) {
            NotificacionHelper.mostrarAviso(requireContext())
        } else {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun mostrarHora() {
        binding.tvHora.text = String.format("%02d:%02d", prefs.horaAviso, prefs.minutoAviso)
    }

    private fun mostrarNombre() {
        binding.tvNombre.text = prefs.nombre
    }

    private fun mensaje(texto: Int) {
        Toast.makeText(requireContext(), texto, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}