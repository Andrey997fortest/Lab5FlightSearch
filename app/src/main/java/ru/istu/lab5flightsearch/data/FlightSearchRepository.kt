package ru.istu.lab5flightsearch.data

import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun searchAirports(query: String): Flow<List<AirportEntity>>
    suspend fun findBestAirport(query: String): AirportEntity?
    suspend fun getAirportByCode(iataCode: String): AirportEntity?
    fun observeFlightsFrom(departureCode: String): Flow<List<FlightUiItem>>
    fun observeFavoriteFlights(): Flow<List<FlightUiItem>>
    suspend fun addFavorite(departureCode: String, destinationCode: String)
    suspend fun removeFavorite(departureCode: String, destinationCode: String)
}
