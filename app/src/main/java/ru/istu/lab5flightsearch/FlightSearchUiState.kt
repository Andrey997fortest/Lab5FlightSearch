package ru.istu.lab5flightsearch

import ru.istu.lab5flightsearch.data.AirportEntity
import ru.istu.lab5flightsearch.data.FlightUiItem

enum class ScreenMode {
    FAVORITES,
    RESULTS,
}

data class FlightSearchUiState(
    val searchText: String = "",
    val suggestions: List<AirportEntity> = emptyList(),
    val flights: List<FlightUiItem> = emptyList(),
    val screenMode: ScreenMode = ScreenMode.FAVORITES,
    val emptyMessageResId: Int = R.string.empty_favorites,
    val selectedAirportCode: String? = null,
)
