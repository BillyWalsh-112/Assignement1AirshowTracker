package org.setu.AirshowTracker.models

// Data model representing a single airshow event
data class Airshow(
    var id: Long = 0L,
    var title: String = "",
    var description: String = "",
    var location: String = "",
    var date: String = "",
    var theme: String = "",
    var aircraft: String = "",
    var imageUri: String? = null,
    var lat: Double = 0.0,
    var lng: Double = 0.0

) {
    // Checks the airshow is valid before it is saved
    fun validate() {
        require(title.isNotBlank()) { "Title must not be empty." }
        require(lat.isFinite() && lat in -90.0..90.0) { "Latitude must be between -90 and 90." }
        require(lng.isFinite() && lng in -180.0..180.0) { "Longitude must be between -180 and 180." }
    }

}
