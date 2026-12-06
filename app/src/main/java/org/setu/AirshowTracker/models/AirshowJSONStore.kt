package org.setu.AirshowTracker.models

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import timber.log.Timber
import java.io.File
import java.util.concurrent.atomic.AtomicLong

// Stores airshows in memory and saves them to a JSON file after every change
class AirshowJSONStore(private val file: File) : AirshowStore {

    // Holds all airshows in memory
    private val airshows = ArrayList<Airshow>()
    // Counter used to give each new airshow a unique ID
    private val lastId = AtomicLong(0L)

    // Gson converts the list to/from JSON text
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    // Load existing airshows as soon as the store is created
    init {
        load()
    }

    // Reads the JSON file (if it exists) into the list
    private fun load() {
        if (!file.exists()) return

        // TypeToken tells Gson the JSON is a list of Airshow objects (not just a plain list)
        val type = object : TypeToken<ArrayList<Airshow>>() {}.type

        val loaded: ArrayList<Airshow> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        airshows.clear()
        airshows.addAll(loaded)

        // Continue IDs from the highest one already saved
        lastId.set(airshows.maxOfOrNull { it.id } ?: 0L)
        Timber.i("Loaded ${airshows.size} airshows from ${file.name}")
    }

    // Writes the whole list to the JSON file
    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(airshows))
        Timber.d("Saved ${airshows.size} airshows")
    }

    // Returns the full list of stored airshows
    override fun findAll(): List<Airshow> {
        return airshows
    }

    // Removes every airshow and saves the now-empty list
    override fun deleteAll() {
        airshows.clear()
        save()
        Timber.i("Store deleteAll: all airshows removed")
    }

    // Assigns a new unique ID, adds the airshow and saves
    override fun create(airshow: Airshow) {
        airshow.validate()
        airshow.id = lastId.incrementAndGet()
        airshows.add(airshow)
        save()
        Timber.d("Store create: id=${airshow.id}")
    }

    // Finds an airshow by ID, updates its fields and saves. Returns true if found.
    override fun update(airshow: Airshow): Boolean {
        airshow.validate()
        val found = findOne(airshow.id)
        return if (found != null) {
            found.title = airshow.title
            found.description = airshow.description
            found.location = airshow.location
            found.date = airshow.date
            found.theme = airshow.theme
            found.aircraft = airshow.aircraft
            found.imageUri = airshow.imageUri
            found.lat = airshow.lat
            found.lng = airshow.lng
            save()
            Timber.d("Store update: id=${airshow.id}")
            true
        } else {
            false
        }
    }

    // Removes an airshow by ID and saves. Returns true if it existed.
    override fun delete(id: Long): Boolean {
        val found = findOne(id)
        return if (found != null) {
            airshows.remove(found)
            save()
            Timber.d("Store delete: id=$id")
            true
        } else {
            false
        }
    }

    // Finds and returns a single airshow by its ID, or null if not found
    override fun findOne(id: Long): Airshow? {
        return airshows.find { it.id == id }
    }
}