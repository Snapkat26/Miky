package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactThemeDao {
    @Query("SELECT * FROM contact_themes WHERE contactAddress = :address")
    fun getThemeForContact(address: String): Flow<ContactThemeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTheme(theme: ContactThemeEntity)

    @Delete
    suspend fun deleteTheme(theme: ContactThemeEntity)
}
