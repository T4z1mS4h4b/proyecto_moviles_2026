package com.example.proyecto

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MapActivity : AppCompatActivity() {

    private lateinit var map: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize osmdroid configuration
        Configuration.getInstance().load(applicationContext, getPreferences(MODE_PRIVATE))
        
        setContentView(R.layout.activity_map)

        map = findViewById(R.id.map)
        map.setMultiTouchControls(true)
        val mapController = map.controller
        mapController.setZoom(15.0)
        
        // Default to some coordinate (e.g. Mexico City)
        val startPoint = GeoPoint(19.4326, -99.1332)
        mapController.setCenter(startPoint)

        val btnSelect = findViewById<Button>(R.id.btn_select_location)
        btnSelect.setOnClickListener {
            val center = map.mapCenter
            val intent = Intent()
            // Return lat, lon string as location for simplicity, or we could reverse geocode
            intent.putExtra("location", "${center.latitude}, ${center.longitude}")
            setResult(Activity.RESULT_OK, intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}
