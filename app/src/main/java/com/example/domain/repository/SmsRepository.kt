package com.example.domain.repository

import com.example.domain.model.BridgeConfig
import com.example.domain.model.ContactTheme
import com.example.domain.model.Conversation
import com.example.domain.model.SmsMessage
import kotlinx.coroutines.flow.Flow

data class DeviceContact(
    val name: String,
    val phone: String
)

interface SmsRepository {
    fun getConversationsFlow(): Flow<List<Conversation>>
    fun getMessagesForThreadFlow(threadId: Long): Flow<List<SmsMessage>>
    
    suspend fun sendMessage(threadId: Long, recipient: String, body: String, protocol: String = "SMS"): Boolean
    suspend fun sendMediaMessage(
        threadId: Long,
        recipient: String,
        mediaType: String, // "IMAGE", "VIDEO", "AUDIO", "LINK", "DELETED"
        mediaUrl: String?,
        body: String,
        duration: String? = null,
        linkTitle: String? = null,
        linkSnippet: String? = null,
        protocol: String = "SMS"
    ): Boolean
    
    suspend fun deleteMessage(id: String): Boolean
    suspend fun deleteThread(threadId: Long): Boolean
    
    fun getContactThemeFlow(address: String): Flow<ContactTheme?>
    suspend fun saveContactTheme(theme: ContactTheme)
    
    fun getBridgeConfigsFlow(): Flow<List<BridgeConfig>>
    suspend fun updateBridgeConfig(config: BridgeConfig)
    
    suspend fun syncSystemTelephony()
    suspend fun handleReceivedSms(
        sender: String,
        body: String,
        timestamp: Long,
        mediaType: String? = null,
        mediaUrl: String? = null,
        mediaDuration: String? = null,
        linkTitle: String? = null,
        linkSnippet: String? = null
    )
    
    fun getDeviceContacts(): List<DeviceContact>
}
