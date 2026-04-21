package ru.istu.lab5flightsearch.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class OfflineFlightSearchRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao,
) : FlightSearchRepository {

    override fun searchAirports(query: String): Flow<List<AirportEntity>> = airportDao.searchAirports(query)

    override suspend fun findBestAirport(query: String): AirportEntity? {
        val normalized = query.trim()
        return airportDao.findExactAirport(normalized) ?: airportDao.findTopAirport(normalized)
    }

    override suspend fun getAirportByCode(iataCode: String): AirportEntity? = airportDao.getAirportByCode(iataCode)

    override fun observeFlightsFrom(departureCode: String): Flow<List<FlightUiItem>> {
        return combine(
            airportDao.observeDestinations(departureCode),
            favoriteDao.observeFavorites(),
        ) { airports, favorites ->
            val favoritePairs = favorites.map { it.departureCode.uppercase() to it.destinationCode.uppercase() }.toSet()
            airports.map { airport ->
                FlightUiItem(
                    departureCode = departureCode.uppercase(),
                    destinationCode = airport.iataCode.uppercase(),
                    destinationName = airport.name,
                    isFavorite = favoritePairs.contains(departureCode.uppercase() to airport.iataCode.uppercase()),
                )
            }
        }
    }

    override fun observeFavoriteFlights(): Flow<List<FlightUiItem>> {
        return favoriteDao.observeFavorites().map { favorites ->
            favorites.map {
                FlightUiItem(
                    departureCode = it.departureCode.uppercase(),
                    destinationCode = it.destinationCode.uppercase(),
                    destinationName = null,
                    isFavorite = true,
                )
            }
        }
    }

    override suspend fun addFavorite(departureCode: String, destinationCode: String) {
        if (favoriteDao.countFavorite(departureCode, destinationCode) == 0) {
            favoriteDao.insertFavorite(
                FavoriteEntity(
                    departureCode = departureCode.uppercase(),
                    destinationCode = destinationCode.uppercase(),
                ),
            )
        }
    }

    override suspend fun removeFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.deleteFavorite(departureCode, destinationCode)
    }
}
