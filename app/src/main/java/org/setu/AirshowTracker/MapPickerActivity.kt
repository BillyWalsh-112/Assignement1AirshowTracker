package org.setu.AirshowTracker                                  // package name

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

class MapPickerActivity : AppCompatActivity() {
    private lateinit var map: MapView
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        val lat = intent.getDoubleExtra("latitude", 52.245954)
        val lon = intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)

        map.controller.setZoom(18.0)
        map.controller.setCenter(start)
        showExistingMarkers()

        // Opened from the nav drawer: just show the airshows, no picking
        if (intent.getBooleanExtra("viewOnly", false)) {
            findViewById<Button>(R.id.confirmLocationButton).visibility = View.GONE
            // Centre on the most recent airshow that has a location (stays at SETU if none)
            AppData.airshows.findAll().lastOrNull { it.lat != 0.0 || it.lng != 0.0 }?.let {
                map.controller.setZoom(12.0)
                map.controller.setCenter(GeoPoint(it.lat, it.lng))
            }
            return
        }

        setSelectedPoint(start)
        // Listens for taps on the map and moves the pin to the tapped point
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }
        }
        map.overlays.add(MapEventsOverlay(receiver))

        // Sends the chosen location back to the Add/Edit screen and closes the map
        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            val point = selectedPoint ?: return@setOnClickListener
            val result = intent
                .putExtra("latitude", point.latitude)
                .putExtra("longitude", point.longitude)

            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }

    // Places (or moves) the single "Selected location" pin
    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point

        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = "Selected location"
        map.invalidate()
    }

    // Resume/pause the map with the screen to save battery and data
    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        map.onPause()
        super.onPause()
    }

    // Adds a pin for every saved airshow that has a location
    private fun showExistingMarkers() {
        val airshows = AppData.airshows.findAll()               // AppData.airshows

        airshows.forEach { airshow ->
            if (airshow.lat == 0.0 && airshow.lng == 0.0) return@forEach   // skip airshows with no location
            val point = GeoPoint(
                airshow.lat, // latitude                        // lat instead of x
                airshow.lng  // longitude                       // lng instead of y
            )

            val marker = Marker(map).apply {
                position = point
                title = airshow.title
                snippet = airshow.description                   // description instead of desc
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            map.overlays.add(marker)
        }

        map.invalidate()
    }
}