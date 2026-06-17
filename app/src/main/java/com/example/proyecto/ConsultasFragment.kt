package com.example.proyecto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.adapter.EventoAdapter
import com.example.proyecto.db.DatabaseHelper
import com.example.proyecto.model.Evento
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import java.util.*

class ConsultasFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: EventoAdapter
    private var categoriaFiltro: String? = null
    private lateinit var etFechaInicial: EditText
    private lateinit var etFechaFinal: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_consultas, container, false)
        dbHelper = DatabaseHelper(requireContext())
        
        val rvResultados: RecyclerView = view.findViewById(R.id.rv_resultados)
        val btnConsultar: Button = view.findViewById(R.id.btn_consultar_action)
        val toggleCategoria: MaterialButtonToggleGroup = view.findViewById(R.id.toggle_group_categoria_filtro)
        etFechaInicial = view.findViewById(R.id.et_fecha_inicial)
        etFechaFinal = view.findViewById(R.id.et_fecha_final)
        val btnToggleFiltros: MaterialButton = view.findViewById(R.id.btn_toggle_filtros)
        val layoutFiltrosContainer: LinearLayout = view.findViewById(R.id.layout_filtros_container)
        
        btnToggleFiltros.setOnClickListener {
            if (layoutFiltrosContainer.visibility == View.VISIBLE) {
                layoutFiltrosContainer.visibility = View.GONE
                btnToggleFiltros.text = "Mostrar filtros"
                btnToggleFiltros.setIconResource(R.drawable.ic_expand_more)
            } else {
                layoutFiltrosContainer.visibility = View.VISIBLE
                btnToggleFiltros.text = "Ocultar filtros"
                btnToggleFiltros.setIconResource(R.drawable.ic_expand_less)
            }
        }
        
        rvResultados.layoutManager = LinearLayoutManager(requireContext())
        
        // Cargar todos inicialmente
        val listaInicial = dbHelper.getAllEventos()
        adapter = EventoAdapter(listaInicial,
            onMapClick = { evento -> Toast.makeText(context, "Mapa: ${evento.ubicacion}", Toast.LENGTH_SHORT).show() },
            onContactClick = { evento -> Toast.makeText(context, "Contacto: ${evento.contacto}", Toast.LENGTH_SHORT).show() },
            onEditClick = { evento -> mostrarDialogoEdicion(evento) },
            onDeleteClick = { evento -> mostrarDialogoEliminar(evento) }
        )
        rvResultados.adapter = adapter

        // Configurar Calendarios al hacer click en los campos de fecha
        etFechaInicial.setOnClickListener { mostrarDatePicker(etFechaInicial) }
        etFechaFinal.setOnClickListener { mostrarDatePicker(etFechaFinal) }

        toggleCategoria.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                val button: Button = group.findViewById(checkedId)
                categoriaFiltro = button.text.toString()
            } else {
                categoriaFiltro = null
            }
        }

        btnConsultar.setOnClickListener {
            realizarConsulta()
            layoutFiltrosContainer.visibility = View.GONE
            btnToggleFiltros.text = "Mostrar filtros"
            btnToggleFiltros.setIconResource(R.drawable.ic_expand_more)
        }
        
        return view
    }
    
    private fun realizarConsulta() {
        val fechaIn = etFechaInicial.text.toString()
        val fechaFi = etFechaFinal.text.toString()
        
        val resultados = if (categoriaFiltro != null || fechaIn.isNotEmpty() || fechaFi.isNotEmpty()) {
            dbHelper.getEventosFiltrados(
                categoriaFiltro, 
                if (fechaIn.isEmpty()) null else fechaIn, 
                if (fechaFi.isEmpty()) null else fechaFi
            )
        } else {
            dbHelper.getAllEventos()
        }
        
        adapter.updateEvents(resultados)
    }

    private fun mostrarDialogoEdicion(evento: Evento) {
        val view = layoutInflater.inflate(R.layout.dialog_edit_evento, null)
        val spStatus = view.findViewById<Spinner>(R.id.sp_edit_status)
        val etContacto = view.findViewById<EditText>(R.id.et_edit_contacto)
        val etUbicacion = view.findViewById<EditText>(R.id.et_edit_ubicacion)

        val adapterStatus = ArrayAdapter.createFromResource(requireContext(), R.array.status_eventos, android.R.layout.simple_spinner_item)
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatus.adapter = adapterStatus
        
        val pos = resources.getStringArray(R.array.status_eventos).indexOf(evento.estatus)
        if (pos >= 0) spStatus.setSelection(pos)
        
        etContacto.setText(evento.contacto)
        etUbicacion.setText(evento.ubicacion)

        AlertDialog.Builder(requireContext())
            .setTitle("Editar Evento")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevoEstatus = spStatus.selectedItem.toString()
                val nuevoContacto = etContacto.text.toString()
                val nuevaUbicacion = etUbicacion.text.toString()
                val evEditado = evento.copy(estatus = nuevoEstatus, contacto = nuevoContacto, ubicacion = nuevaUbicacion)
                dbHelper.updateEvento(evEditado)
                realizarConsulta()
                Toast.makeText(context, "Evento actualizado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoEliminar(evento: Evento) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Evento")
            .setMessage("¿Estás seguro de eliminar este evento?")
            .setPositiveButton("Eliminar") { _, _ ->
                evento.id?.let {
                    dbHelper.deleteEvento(it)
                    realizarConsulta()
                    Toast.makeText(context, "Evento eliminado", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            val fecha = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
            editText.setText(fecha)
        }, year, month, day)
        
        dpd.show()
    }
}