package com.example.proyecto

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.adapter.EventoAdapter
import com.example.proyecto.db.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.kizitonwose.calendar.view.CalendarView
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class DayViewContainer(view: View) : ViewContainer(view) {
    val textView: TextView = view.findViewById(R.id.tv_day_text)
    val dotView: View = view.findViewById(R.id.v_day_dot)
    lateinit var day: CalendarDay
}

class CalendarioFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: EventoAdapter
    private var fechaSeleccionada: LocalDate? = null
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private var eventsDates = setOf<String>()
    private lateinit var calendarView: CalendarView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_calendario, container, false)
        dbHelper = DatabaseHelper(requireContext())

        calendarView = view.findViewById(R.id.calendar_view)
        val rvEventos: RecyclerView = view.findViewById(R.id.rv_eventos_calendario)
        val tvLabel: TextView = view.findViewById(R.id.tv_eventos_fecha_label)
        val fabAdd: FloatingActionButton = view.findViewById(R.id.fab_add_event_calendar)

        rvEventos.layoutManager = LinearLayoutManager(requireContext())
        adapter = EventoAdapter(emptyList(),
            onMapClick = { evento -> Toast.makeText(context, "Mapa: ${evento.ubicacion}", Toast.LENGTH_SHORT).show() },
            onContactClick = { evento -> Toast.makeText(context, "Contacto: ${evento.contacto}", Toast.LENGTH_SHORT).show() }
        )
        rvEventos.adapter = adapter
        
        // Load all events dates
        val allEvents = dbHelper.getAllEventos()
        eventsDates = allEvents.map { it.fecha }.toSet()

        fechaSeleccionada = LocalDate.now()
        actualizarListaEventos(dateFormatter.format(fechaSeleccionada), tvLabel)

        calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view).apply {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate) {
                        val oldDate = fechaSeleccionada
                        fechaSeleccionada = day.date
                        calendarView.notifyDateChanged(day.date)
                        oldDate?.let { calendarView.notifyDateChanged(it) }
                        actualizarListaEventos(dateFormatter.format(day.date), tvLabel)
                    }
                }
            }

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                val textView = container.textView
                val dotView = container.dotView
                textView.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    textView.visibility = View.VISIBLE
                    if (data.date == fechaSeleccionada) {
                        textView.setTextColor(Color.WHITE)
                        textView.setBackgroundColor(Color.GRAY)
                    } else {
                        textView.setTextColor(Color.BLACK)
                        textView.background = null
                    }
                    
                    val dateStr = dateFormatter.format(data.date)
                    dotView.visibility = if (eventsDates.contains(dateStr)) View.VISIBLE else View.INVISIBLE
                } else {
                    textView.visibility = View.INVISIBLE
                    dotView.visibility = View.INVISIBLE
                }
            }
        }

        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(12)
        val endMonth = currentMonth.plusMonths(12)
        calendarView.setup(startMonth, endMonth, java.time.DayOfWeek.MONDAY)
        calendarView.scrollToMonth(currentMonth)

        fabAdd.setOnClickListener {
            val bundle = Bundle().apply {
                fechaSeleccionada?.let {
                    putString("fecha_seleccionada", dateFormatter.format(it))
                }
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