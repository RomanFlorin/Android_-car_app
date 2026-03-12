package com.example.exam26a.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rentals")
data class Rental(
    @PrimaryKey
    val id: Int,
    val date: String,
    val amount: Double,
    val type: String,
    val category: String,
    val description: String
)
