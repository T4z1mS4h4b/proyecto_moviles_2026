package com.example.proyecto.model

import java.io.Serializable

data class Evento(
    val id: Int? = null,
    val categoria: String,
    val fecha: String,
    val hora: String,
    val descripcion: String,
    val estatus: String,
    val ubicacion: String,
    val contacto: String,
    val recordatorio: String
) : Serializable
