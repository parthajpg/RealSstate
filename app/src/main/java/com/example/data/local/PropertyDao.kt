package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM saved_properties ORDER BY savedTimestamp DESC")
    fun getAllSavedProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM saved_properties WHERE id = :propertyId LIMIT 1")
    suspend fun getPropertyById(propertyId: String): PropertyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSavedProperty(property: PropertyEntity)

    @Query("DELETE FROM saved_properties WHERE id = :propertyId")
    suspend fun deleteSavedPropertyById(propertyId: String)

    @Query("UPDATE saved_properties SET userNotes = :notes WHERE id = :propertyId")
    suspend fun updateUserNotes(propertyId: String, notes: String)
}
