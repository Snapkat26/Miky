package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BridgeConfigDao {
    @Query("SELECT * FROM bridge_configs")
    fun getAllConfigs(): Flow<List<BridgeConfigEntity>>

    @Query("SELECT * FROM bridge_configs WHERE bridgeId = :id")
    suspend fun getConfigById(id: String): BridgeConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateConfig(config: BridgeConfigEntity)
}
