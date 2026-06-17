package com.example.proyecto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.widget.CalendarView
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.adapter.EventoAdapter
import com.example.proyecto.db.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Calendar

class CalendarioFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: EventoAdapter
    private var fechaSeleccionada: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_calendario, container, false)
        dbHelper = DatabaseHelper(requireContext())

        val calendarView: CalendarView = view.findViewById(R.id.calendar_view)
        val rvEventos: RecyclerView = view.findViewById(R.id.rv_eventos_calendario)
        val tvLabel: TextView = view.findViewById(R.id.tv_eventos_fecha_label)
        val fabAdd: FloatingActionButton = view.findViewById(R.id.fab_add_event_calendar)

        rvEventos.layoutManager = LinearLayoutManager(requireContext())
        adapter = EventoAdapter(emptyList(),
            onMapClick = { evento -> Toast.makeText(context, "Mapa: ${evento.ubicacion}", Toast.LENGTH_SHORT).show() },
            onContactClick = { evento -> Toast.makeText(context, "Contacto: ${evento.contacto}", Toast.LENGTH_SHORT).show() }
        )
        rvEventos.adapter = adapter

        // Fecha actual por defecto
        val c = Calendar.getInstance()
        fechaSeleccionada = String.format("%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
        actualizarListaEventos(fechaSeleccionada, tvLabel)

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            fechaSeleccionada = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            actualizarListaEventos(fechaSeleccionada, tvLabel)
        }

        fabAdd.setOnClickListener {
            val bundle = Bundle().apply {
                putString("fecha_seleccionada", fechaSeleccionada)
            }
            findNavController().navigate(R.id.nav_add_event, bundle)
        }

        return view
    }

    private fun actualizarListaEventos(fecha: String, label: TextView) {
        val eventos = dbHelper.getEventosFiltrados(null, fecha, fecha)
        adapter.updateEvents(eventos)
        
        if (eventos.isNotEmpty()) {
            label.visibility = View.VISIBLE
            label.text = "Eventos para el $fecha:"
        } else {
            label.visibility = View.VISIBLE
            label.text = "No hay eventos para el $fecha. ¡Crea uno!"
        }
    }
}