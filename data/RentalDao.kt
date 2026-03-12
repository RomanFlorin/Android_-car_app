package com.example.exam26a.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Query("SELECT * FROM rentals ORDER BY date DESC, amount DESC")
    fun getAllRentals(): Flow<List<Rental>>

    @Query("SELECT * FROM rentals WHERE id = :id")
    suspend fun getRentalById(id: Int): Rental?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rental: Rental)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rentals: List<Rental>)

    @Query("DELETE FROM rentals WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM rentals")
    suspend fun deleteAll()
}
