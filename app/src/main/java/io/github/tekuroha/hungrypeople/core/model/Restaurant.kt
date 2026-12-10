package io.github.tekuroha.hungrypeople.core.model

import java.time.ZoneId

object RestaurantInfo {
    const val shortName = "HUNGRY PEOPLE"
    const val phoneDisplay = "+40 729 131 637"
    const val phoneDial = "+40729131637"

    // The supplied contact numbers use the Romanian country code; all displayed schedule
    // calculations therefore use restaurant-local Bucharest time rather than device time.
    val zoneId: ZoneId = ZoneId.of("Europe/Bucharest")
    val schedule = RestaurantSchedule(zoneId)
}
