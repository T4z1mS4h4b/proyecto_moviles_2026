package com.example.proyecto

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.activity.result.contract.ActivityResultContracts

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.*
import com.example.proyecto.db.DatabaseHelper
import com.example.proyecto.model.Evento
import com.google.android.material.button.MaterialButtonToggleGroup
import java.util.*

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Locale

class AddEventFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private var categoriaSeleccionada: String = "Cita"
    
    private lateinit var etContacto: EditText
    private lateinit var etUbicacion: EditText

    private val pickContactLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contactUri: Uri? = result.data?.data
            contactUri?.let { uri ->
                val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                requireContext().contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val name = cursor.getString(nameIndex)
                        etContacto.setText(name)
                    }
                }
            }
        }
    }

    private val pickLocationLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val loc = result.data?.getStringExtra("location")
            etUbicacion.setText(loc)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_event, container, false)
        dbHelper = DatabaseHelper(requireContext())

        val etFecha: EditText = view.findViewById(R.id.et_fecha)
        val etHora: EditText = view.findViewById(R.id.et_hora)
        val etDescripcion: EditText = view.findViewById(R.id.et_descripcion)
        etUbicacion = view.findViewById(R.id.et_ubicacion)
        etContacto = view.findViewById(R.id.et_contacto)
        val spinnerStatus: Spinner = view.findViewById(R.id.spinner_status)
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
        
        etContacto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            pickContactLauncher.launch(intent)
        }

        etUbicacion.setOnClickListener {
            val intent = Intent(requireContext(), MapActivity::class.java)
            pickLocationLauncher.launch(intent)
        }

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
            val contacto = etContacto.text.toString()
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
                scheduleNotification(id.toInt(), categoriaSeleccionada, desc, fecha, hora, recordatorio)
                limpiarCampos(etFecha, etHora, etDescripcion, etUbicacion, etContacto)
            } else {
                Toast.makeText(context, "Error al guardar el evento", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun scheduleNotification(eventId: Int, categoria: String, desc: String, fecha: String, hora: String, recordatorio: String) {
        if (recordatorio == "Sin recordatorio") return

        try {
            val format = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault())
            val date = format.parse("$fecha $hora") ?: return
            
            val calendar = Calendar.getInstance()
            calendar.time = date
            
            if (recordatorio == "10 minutos antes") {
                calendar.add(Calendar.MINUTE, -10)
            } else if (recordatorio == "1 día antes") {
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            }

            if (calendar.timeInMillis < System.currentTimeMillis()) return

            val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
                putExtra("title", "Recordatorio: $categoria")
                putExtra("message", desc)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                eventId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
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