package com.example.domain.model

data class BridgeConfig(
    val bridgeId: String, // "RCS" or "IMESSAGE" or local custom ID
    val bridgeType: String, // "RCS_FALLBACK", "IMESSAGE_BLUEBUBBLES", "IMESSAGE_BEEPER"
    val apiUrl: String = "",
    val webSocketUrl: String = "",
    val bridgeAlias: String = "",
    val authToken: String = "",
    val isEnabled: Boolean = false,
    val isConnected: Boolean = false,
    val lastSyncTime: Long = 0
)
