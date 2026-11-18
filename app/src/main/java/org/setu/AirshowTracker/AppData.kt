package org.setu.AirshowTracker

import org.setu.AirshowTracker.models.AirshowJSONStore
import android.content.Context
import java.io.File
// Holds the single shared store used by every screen
object AppData {

    lateinit var airshows: AirshowJSONStore
        private set

    // Creates the store, pointing it at airshows.json in the app's private storage
    fun initialize(context: Context) {
        val file = File(context.filesDir, "airshows.json")
        airshows = AirshowJSONStore(file)
    }
}


