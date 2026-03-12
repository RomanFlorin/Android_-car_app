package com.example.exam26a.data

import android.util.Log
import kotlinx.coroutines.flow.Flow

class RentalRepository(
    private val apiService: ApiService,
    private val rentalDao: RentalDao
) {
    val rentals: Flow<List<Rental>> = rentalDao.getAllRentals()

    suspend fun refreshRentals() {
        try {
            val networkRentals = apiService.getRentals()
            rentalDao.deleteAll()
            rentalDao.upsertAll(networkRentals)
            Log.d("RentalRepository", "Rentals refreshed from network")
        } catch (e: Exception) {
            Log.e("RentalRepository", "Failed to refresh rentals: ${e.message}")
            throw e
        }
    }

    suspend fun getRentalById(id: Int): Rental {
        return try {
            val networkRental = apiService.getRental(id)
            rentalDao.upsert(networkRental)
            networkRental
        } catch (e: Exception) {
            Log.e("RentalRepository", "Failed to fetch rental detail: ${e.message}. Falling back to DB.")
            rentalDao.getRentalById(id) ?: throw e
        }
    }

    suspend fun addRental(rental: Rental) {
        try {
            val addedRental = apiService.addRental(rental)
            rentalDao.upsert(addedRental)
            Log.d("RentalRepository", "Rental added successfully")
        } catch (e: Exception) {
            Log.e("RentalRepository", "Failed to add rental: ${e.message}")
            throw e
        }
    }

    suspend fun deleteRental(id: Int) {
        try {
            apiService.deleteRental(id)
            rentalDao.deleteById(id)
            Log.d("RentalRepository", "Rental deleted successfully")
        } catch (e: Exception) {
            Log.e("RentalRepository", "Failed to delete rental: ${e.message}")
            throw e
        }
    }

    suspend fun fetchAllRentalsForAnalytics() {
        try {
            val networkRentals = apiService.getAllRentals()
            rentalDao.upsertAll(networkRentals)
            Log.d("RentalRepository", "All rentals fetched for analytics")
        } catch (e: Exception) {
            Log.e("RentalRepository", "Failed to fetch all rentals: ${e.message}")
            throw e
        }
    }
}
