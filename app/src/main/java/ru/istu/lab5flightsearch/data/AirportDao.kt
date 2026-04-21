package ru.istu.lab5flightsearch.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    @Query(
        """
        SELECT * FROM airport
        WHERE UPPER(iata_code) LIKE '%' || UPPER(:query) || '%'
           OR LOWER(name) LIKE '%' || LOWER(:query) || '%'
        ORDER BY passengers DESC
        LIMIT 8
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query(
        """
        SELECT * FROM airport
        WHERE UPPER(iata_code) = UPPER(:query)
           OR LOWER(name) = LOWER(:query)
        ORDER BY passengers DESC
        LIMIT 1
        """
    )
    suspend fun findExactAirport(query: String): AirportEntity?

    @Query(
        """
        SELECT * FROM airport
        WHERE UPPER(iata_code) LIKE '%' || UPPER(:query) || '%'
           OR LOWER(name) LIKE '%' || LOWER(:query) || '%'
        ORDER BY passengers DESC
        LIMIT 1
        """
    )
    suspend fun findTopAirport(query: String): AirportEntity?

    @Query("SELECT * FROM airport WHERE UPPER(iata_code) = UPPER(:iataCode) LIMIT 1")
    suspend fun getAirportByCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT * FROM airport
        WHERE UPPER(iata_code) != UPPER(:departureCode)
        ORDER BY passengers DESC
        """
    )
    fun observeDestinations(departureCode: String): Flow<List<AirportEntity>>
}
