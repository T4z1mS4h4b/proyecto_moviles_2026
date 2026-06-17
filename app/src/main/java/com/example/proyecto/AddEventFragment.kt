package com.example.proyecto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.*
import com.example.proyecto.db.DatabaseHelper
import com.example.proyecto.model.Evento
import com.google.android.material.button.MaterialButtonToggleGroup
import java.util.*

class AddEventFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private var categoriaSeleccionada: String = "Cita"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_event, container, false)
        dbHelper = DatabaseHelper(requireContext())

        val etFecha: EditText = view.findViewById(R.id.et_fecha)
        val etHora: EditText = view.findViewById(R.id.et_hora)
        val etDescripcion: EditText = view.findViewById(R.id.et_descripcion)
        val etUbicacion: EditText = view.findViewById(R.id.et_ubicacion)
        val spinnerStatus: Spinner = view.findViewById(R.id.spinner_status)
        val spinnerContacto: Spinner = view.findViewById(R.id.spinner_contacto)
        val spinnerRecordatorio: Spinner = view.findViewById(R.id.spinner_recordatorio)
        val btnGuardar: Button = view.findViewById(R.id.btn_guardar)
        val toggleGroup: MaterialButtonToggleGroup = view.findViewById(R.id.toggle_group_categoria)

        // Configurar selectores de Fecha y Hora
        etFecha.setOnClickListener { mostrarDatePicker(etFecha) }
        etHora.setOnClickListener { mostrarTimePicker(etHora) }

        // Recibir fecha desde el calendario si existe
        arguments?.getString("fecha_seleccionada")?.let {
            etFecha.setText(it)
        }

        // Configurar Spinners desde strings.xml
        setupSpinner(spinnerStatus, R.array.status_eventos)
        setupSpinner(spinnerRecordatorio, R.array.recordatorios)
        
        // Spinner de contactos (simulado por ahora con una lista simple)
        val contactosPrueba = arrayOf("Seleccionar contacto...", "Alejandro", "Mariana", "Bernabé", "Martinez", "Cinthya")
        val adapterContactos = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, contactosPrueba)
        adapterContactos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerContacto.adapter = adapterContactos

        toggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                val button: Button = group.findViewById(checkedId)
                categoriaSeleccionada = button.text.toString()
            }
        }

        btnGuardar.setOnClickListener {
            val fecha = etFecha.text.toString()
            val hora = etHora.text.toString()
            val desc = etDescripcion.text.toString()
            val status = spinnerStatus.selectedItem.toString()
            val ubicacion = etUbicacion.text.toString()
            val contacto = spinnerContacto.selectedItem.toString()
            val recordatorio = spinnerRecordatorio.selectedItem.toString()

            if (fecha.isEmpty() || hora.isEmpty() || desc.isEmpty()) {
                Toast.makeText(context, "Por favor llena los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevoEvento = Evento(
                null, categoriaSeleccionada, fecha, hora, desc, status, ubicacion, contacto, recordatorio
            )

            val id = dbHelper.insertEvento(nuevoEvento)
            if (id > 0) {
                Toast.makeText(context, "Evento guardado con éxito", Toast.LENGTH_SHORT).show()
                limpiarCampos(etFecha, etHora, etDescripcion, etUbicacion)
            } else {
                Toast.makeText(context, "Error al guardar el evento", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun setupSpinner(spinner: Spinner, arrayRes: Int) {
        ArrayAdapter.createFromResource(
            requireContext(),
            arrayRes,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }
    }

    private fun limpiarCampos(vararg editTexts: EditText) {
        for (et in editTexts) et.setText("")
    }

    private fun mostrarDatePicker(editText: EditText) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(requireContext(), { _, y, m, d ->
            val fecha = String.format("%04d-%02d-%02d", y, m + 1, d)
            editText.setText(fecha)
        }, year, month, day).show()
    }

    private fun mostrarTimePicker(editText: EditText) {
        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        TimePickerDialog(requireContext(), { _, h, m ->
            val amPm = if (h < 12) "AM" else "PM"
            val hFormatted = if (h % 12 == 0) 12 else h % 12
            val hora = String.format("%02d:%02d %s", hFormatted, m, amPm)
            editText.setText(hora)
        }, hour, minute, false).show()
    }
}