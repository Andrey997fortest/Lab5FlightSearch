package ru.istu.lab5flightsearch.data

data class FlightUiItem(
    val departureCode: String,
    val destinationCode: String,
    val destinationName: String?,
    val isFavorite: Boolean,
)
