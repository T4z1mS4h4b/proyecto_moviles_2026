package com.example.proyecto.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.model.Evento

class EventoAdapter(
    private var events: List<Evento>,
    private val onMapClick: (Evento) -> Unit,
    private val onContactClick: (Evento) -> Unit,
    private val onEditClick: ((Evento) -> Unit)? = null,
    private val onDeleteClick: ((Evento) -> Unit)? = null
) : RecyclerView.Adapter<EventoAdapter.EventoViewHolder>() {

    class EventoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFecha: TextView = view.findViewById(R.id.item_tv_fecha)
        val tvHora: TextView = view.findViewById(R.id.item_tv_hora)
        val tvCategoria: TextView = view.findViewById(R.id.item_tv_categoria)
        val tvStatus: TextView = view.findViewById(R.id.item_tv_status)
        val tvDescripcion: TextView = view.findViewById(R.id.item_tv_descripcion)
        val btnMap: ImageButton = view.findViewById(R.id.item_btn_map)
        val btnContact: ImageButton = view.findViewById(R.id.item_btn_contact)
        val btnEdit: ImageButton = view.findViewById(R.id.item_btn_edit)
        val btnDelete: ImageButton = view.findViewById(R.id.item_btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evento, parent, false)
        return EventoViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventoViewHolder, position: Int) {
        val event = events[position]
        holder.tvFecha.text = event.fecha
        holder.tvHora.text = event.hora
        holder.tvCategoria.text = event.categoria
        holder.tvStatus.text = event.estatus
        holder.tvDescripcion.text = event.descripcion

        holder.btnMap.setOnClickListener { onMapClick(event) }
        holder.btnContact.setOnClickListener { onContactClick(event) }
        
        holder.btnEdit.visibility = if (onEditClick != null) View.VISIBLE else View.GONE
        holder.btnDelete.visibility = if (onDeleteClick != null) View.VISIBLE else View.GONE
        
        holder.btnEdit.setOnClickListener { onEditClick?.invoke(event) }
        holder.btnDelete.setOnClickListener { onDeleteClick?.invoke(event) }
    }

    override fun getItemCount() = events.size

    fun updateEvents(newEvents: List<Evento>) {
        events = newEvents
        notifyDataSetChanged()
    }
}
