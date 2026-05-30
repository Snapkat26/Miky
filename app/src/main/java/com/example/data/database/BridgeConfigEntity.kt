package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.BridgeConfig

@Entity(tableName = "bridge_configs")
data class BridgeConfigEntity(
    @PrimaryKey val bridgeId: String,
    val bridgeType: String,
    val apiUrl: String,
    val webSocketUrl: String,
    val bridgeAlias: String,
    val authToken: String,
    val isEnabled: Boolean,
    val isConnected: Boolean,
    val lastSyncTime: Long
) {
    fun toDomain(): BridgeConfig = BridgeConfig(
        bridgeId = bridgeId,
        bridgeType = bridgeType,
        apiUrl = apiUrl,
        webSocketUrl = webSocketUrl,
        bridgeAlias = bridgeAlias,
        authToken = authToken,
        isEnabled = isEnabled,
        isConnected = isConnected,
        lastSyncTime = lastSyncTime
    )

    companion object {
        fun fromDomain(config: BridgeConfig): BridgeConfigEntity = BridgeConfigEntity(
            bridgeId = config.bridgeId,
            bridgeType = config.bridgeType,
            apiUrl = config.apiUrl,
            webSocketUrl = config.webSocketUrl,
            bridgeAlias = config.bridgeAlias,
            authToken = config.authToken,
            isEnabled = config.isEnabled,
            isConnected = config.isConnected,
            lastSyncTime = config.lastSyncTime
        )
    }
}
