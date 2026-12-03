package org.setu.AirshowTracker

import org.setu.AirshowTracker.models.Airshow

interface AirshowListener {
    fun onAirshowClick(airshow: Airshow)
    fun onAirshowLongClick(airshow: Airshow): Boolean
}
