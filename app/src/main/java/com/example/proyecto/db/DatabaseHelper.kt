package com.example.proyecto.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.proyecto.model.Evento

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "OrganizadorEventos.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_EVENTOS = "eventos"
        const val COLUMN_ID = "id"
        const val COLUMN_CATEGORIA = "categoria"
        const val COLUMN_FECHA = "fecha"
        const val COLUMN_HORA = "hora"
        const val COLUMN_DESCRIPCION = "descripcion"
        const val COLUMN_ESTATUS = "estatus"
        const val COLUMN_UBICACION = "ubicacion"
        const val COLUMN_CONTACTO = "contacto"
        const val COLUMN_RECORDATORIO = "recordatorio"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE $TABLE_EVENTOS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_CATEGORIA TEXT," +
                "$COLUMN_FECHA TEXT," +
                "$COLUMN_HORA TEXT," +
                "$COLUMN_DESCRIPCION TEXT," +
                "$COLUMN_ESTATUS TEXT," +
                "$COLUMN_UBICACION TEXT," +
                "$COLUMN_CONTACTO TEXT," +
                "$COLUMN_RECORDATORIO TEXT)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_EVENTOS")
        onCreate(db)
    }

    fun insertEvento(evento: Evento): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, evento.categoria)
            put(COLUMN_FECHA, evento.fecha)
            put(COLUMN_HORA, evento.hora)
            put(COLUMN_DESCRIPCION, evento.descripcion)
            put(COLUMN_ESTATUS, evento.estatus)
            put(COLUMN_UBICACION, evento.ubicacion)
            put(COLUMN_CONTACTO, evento.contacto)
            put(COLUMN_RECORDATORIO, evento.recordatorio)
        }
        val id = db.insert(TABLE_EVENTOS, null, values)
        db.close()
        return id
    }

    fun getAllEventos(): List<Evento> {
        val lista = mutableListOf<Evento>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_EVENTOS", null)

        if (cursor.moveToFirst()) {
            do {
                val evento = Evento(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPCION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ESTATUS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UBICACION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACTO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORDATORIO))
                )
                lista.add(evento)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    fun getEventosFiltrados(categoria: String?, fechaInicio: String?, fechaFin: String?): List<Evento> {
        val lista = mutableListOf<Evento>()
        val db = this.readableDatabase
        var query = "SELECT * FROM $TABLE_EVENTOS WHERE 1=1"
        val args = mutableListOf<String>()

        if (!categoria.isNullOrEmpty() && categoria != "Todos") {
            query += " AND $COLUMN_CATEGORIA = ?"
            args.add(categoria)
        }
        if (!fechaInicio.isNullOrEmpty() && !fechaFin.isNullOrEmpty()) {
            query += " AND $COLUMN_FECHA BETWEEN ? AND ?"
            args.add(fechaInicio)
            args.add(fechaFin)
        }

        val cursor = db.rawQuery(query, args.toTypedArray())
        if (cursor.moveToFirst()) {
            do {
                lista.add(Evento(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPCION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ESTATUS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UBICACION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACTO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORDATORIO))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    fun updateEstatus(id: Int, nuevoEstatus: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ESTATUS, nuevoEstatus)
        }
        return db.update(TABLE_EVENTOS, values, "$COLUMN_ID=?", arrayOf(id.toString()))
    }

    fun updateEvento(evento: Evento): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, evento.categoria)
            put(COLUMN_FECHA, evento.fecha)
            put(COLUMN_HORA, evento.hora)
            put(COLUMN_DESCRIPCION, evento.descripcion)
            put(COLUMN_ESTATUS, evento.estatus)
            put(COLUMN_UBICACION, evento.ubicacion)
            put(COLUMN_CONTACTO, evento.contacto)
            put(COLUMN_RECORDATORIO, evento.recordatorio)
        }
        return db.update(TABLE_EVENTOS, values, "$COLUMN_ID=?", arrayOf(evento.id.toString()))
    }

    fun deleteEvento(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_EVENTOS, "$COLUMN_ID=?", arrayOf(id.toString()))
    }
}
