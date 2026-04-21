package ru.istu.lab5flightsearch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite ORDER BY departure_code, destination_code")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query(
        "SELECT COUNT(*) FROM favorite WHERE UPPER(departure_code) = UPPER(:departureCode) AND UPPER(destination_code) = UPPER(:destinationCode)"
    )
    suspend fun countFavorite(departureCode: String, destinationCode: String): Int

    @Insert
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query(
        "DELETE FROM favorite WHERE UPPER(departure_code) = UPPER(:departureCode) AND UPPER(destination_code) = UPPER(:destinationCode)"
    )
    suspend fun deleteFavorite(departureCode: String, destinationCode: String)
}
