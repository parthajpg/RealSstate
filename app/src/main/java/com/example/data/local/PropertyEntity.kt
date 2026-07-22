package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_properties")
data class PropertyEntity(
    @PrimaryKey val id: String,
    val title: String,
    val address: String,
    val city: String,
    val state: String,
    val zipCode: String,
    val price: Double,
    val originalPrice: Double,
    val bedrooms: Int,
    val bathrooms: Double,
    val squareFeet: Int,
    val propertyType: String,
    val listingStatus: String,
    val imageUrl: String,
    val isFavorite: Boolean = true,
    val userNotes: String = "",
    val savedTimestamp: Long = System.currentTimeMillis()
)
