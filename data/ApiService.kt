package com.example.exam26a.data

import retrofit2.http.*

interface ApiService {
    @GET("rentals")
    suspend fun getRentals(): List<Rental>

    @GET("rental/{id}")
    suspend fun getRental(@Path("id") id: Int): Rental

    @POST("rental")
    suspend fun addRental(@Body rental: Rental): Rental

    @DELETE("rental/{id}")
    suspend fun deleteRental(@Path("id") id: Int): Rental

    @GET("allRentals")
    suspend fun getAllRentals(): List<Rental>
}
