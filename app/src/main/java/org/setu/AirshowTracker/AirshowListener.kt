package org.setu.AirshowTracker

import org.setu.AirshowTracker.models.Airshow

// Lets the adapter tell the list screen when a card is tapped or long-pressed
interface AirshowListener {
    // Called on a normal tap (opens the edit screen)
    fun onAirshowClick(airshow: Airshow)
    // Called on a long-press (asks to delete). Returns true if handled
    fun onAirshowLongClick(airshow: Airshow): Boolean
}
