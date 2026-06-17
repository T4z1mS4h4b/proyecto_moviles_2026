package com.example.proyecto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.adapter.EventoAdapter
import com.example.proyecto.db.DatabaseHelper
import com.example.proyecto.model.Evento
import java.util.Calendar

class InicioFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: EventoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_inicio, container, false)
        dbHelper = DatabaseHelper(requireContext())
        
        val rvEventos: RecyclerView = view.findViewById(R.id.rv_eventos_inicio)
        rvEventos.layoutManager = LinearLayoutManager(requireContext())
        
        val listaEventos = dbHelper.getAllEventos()
        
        adapter = EventoAdapter(listaEventos, 
            onMapClick = { evento -> Toast.makeText(context, "Ubicación: ${evento.ubicacion}", Toast.LENGTH_SHORT).show() },
            onContactClick = { evento -> Toast.makeText(context, "Contacto: ${evento.contacto}", Toast.LENGTH_SHORT).show() }
        )
        
        rvEventos.adapter = adapter
        
        return view
    }
}