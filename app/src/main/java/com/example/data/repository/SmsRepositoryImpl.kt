package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Telephony
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.database.AppDatabase
import com.example.data.database.BridgeConfigEntity
import com.example.data.database.ContactThemeEntity
import com.example.domain.model.BridgeConfig
import com.example.domain.model.ContactTheme
import com.example.domain.model.Conversation
import com.example.domain.model.SmsMessage
import com.example.domain.repository.DeviceContact
import com.example.domain.repository.SmsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SmsRepositoryImpl(
    private val context: Context,
    private val database: AppDatabase
) : SmsRepository {

    private val scope = CoroutineScope(Dispatchers.IO)

    // Fallback/Local messages cache for when system Telephony acts up or running in emulator
    private val localConversations = MutableStateFlow<List<Conversation>>(emptyList())
    private val localMessages = MutableStateFlow<List<SmsMessage>>(emptyList())

    init {
        // Pre-populate mock messages with premium customized contacts and iMessage/RCS indicators
        val now = System.currentTimeMillis()
        
        val listConvs = listOf(
            Conversation(
                threadId = 101,
                recipientAddress = "+1234567890",
                recipientName = "Sundar Pichai",
                lastMessageSnippet = "Can't wait for Google I/O updates on messaging apps!",
                lastMessageDate = now - 3600000 * 2,
                unreadCount = 1
            ),
            Conversation(
                threadId = 102,
                recipientAddress = "bluebubbles_bridge",
                recipientName = "iMessage Bridge (BlueBubbles API)",
                lastMessageSnippet = "Check out what I built in Arena's Code Arena!",
                lastMessageDate = now - 600000,
                unreadCount = 0
            ),
            Conversation(
                threadId = 103,
                recipientAddress = "+1987654321",
                recipientName = "Tim Cook",
                lastMessageSnippet = "Are you bridging this using a Mac Mini? Clever fallback.",
                lastMessageDate = now - 3600000 * 5,
                unreadCount = 0
            ),
            Conversation(
                threadId = 104,
                recipientAddress = "rcs_fallback_service",
                recipientName = "Global Business RCS Carrier",
                lastMessageSnippet = "Hello, your RCS service hook path is registered and ready.",
                lastMessageDate = now - 3600000 * 24,
                unreadCount = 0
            )
        )

        val listMsgs = listOf(
            SmsMessage("m1", 101, "+1234567890", "Hey there! How is the new high-fidelity One UI design going?", now - 3600000 * 3, 1, 1, "RCS"),
            SmsMessage("m2", 101, "+1234567890", "We are designing per-contact chat visual theme details, font settings, bubbles, and bridges!", (now - 3600000 * 2.5).toLong(), 2, 1, "SMS"),
            SmsMessage("m3", 101, "+1234567890", "Can't wait for Google I/O updates on messaging apps!", now - 3600000 * 2, 1, 0, "RCS"),

            // Media & high fidelity content inside BlueBubbles Bridge thread 102 (Matching user's screenshots!)
            SmsMessage("m4", 102, "bluebubbles_bridge", "Setting up remote self-hosted bluebubbles interface...", now - 1800000, 1, 1, "iMessage"),
            SmsMessage("m5", 102, "bluebubbles_bridge", "123456789", now - 1500000, 2, 1, "iMessage"),
            SmsMessage("m6", 102, "bluebubbles_bridge", "Are you done?", now - 1400000, 2, 1, "iMessage"),
            // Rich Video card
            SmsMessage(
                id = "m7",
                threadId = 102,
                address = "bluebubbles_bridge",
                body = "Play premium demo video",
                date = now - 1200000,
                type = 1, // Incoming
                read = 1,
                protocolType = "iMessage",
                mediaType = "VIDEO",
                mediaUrl = "https://images.unsplash.com/photo-1611162617213-7d7a39e9b1d7", // high quality placeholder card
                mediaDuration = "1:20"
            ),
            SmsMessage("m8", 102, "bluebubbles_bridge", "ar-5303", now - 1000000, 2, 1, "iMessage"),
            // Simulated deleted messages
            SmsMessage("m9_del1", 102, "bluebubbles_bridge", "You deleted this message", now - 900000, 2, 1, "iMessage", mediaType = "DELETED"),
            SmsMessage("m9_del2", 102, "bluebubbles_bridge", "You deleted this message", now - 850000, 2, 1, "iMessage", mediaType = "DELETED"),
            // Beautiful Rich Link card (Matches Image 2 exactly!)
            SmsMessage(
                id = "m10",
                threadId = 102,
                address = "bluebubbles_bridge",
                body = "https://019e6ba6-279d-7ec0-a3c5-6f67668eac5f.arena.site/",
                date = now - 600000,
                type = 2, // Sent (Outgoing Green bubble!)
                read = 1,
                protocolType = "iMessage",
                mediaType = "LINK",
                mediaUrl = "https://019e6ba6-279d-7ec0-a3c5-6f67668eac5f.arena.site",
                linkTitle = "Mini Talk",
                linkSnippet = "Check out what I built in Arena's Code Arena - Content is user-generated and unverified"
            ),

            // Tim Cook thread 103 messages
            SmsMessage("m11", 103, "+1987654321", "This SMS app supports true AMOLED black dark themes and spring physics.", now - 3600000 * 6, 2, 1, "SMS"),
            SmsMessage("m12", 103, "+1987654321", "Are you bridging this using a Mac Mini? Clever fallback.", now - 3600000 * 5, 1, 1, "iMessage"),

            SmsMessage("m13", 104, "rcs_fallback_service", "This is a virtual carrier gateway.", now - 3600000 * 25, 1, 1, "RCS"),
            SmsMessage("m14", 104, "rcs_fallback_service", "Hello, your RCS service hook path is registered and ready.", now - 3600000 * 24, 1, 1, "RCS")
        )

        localConversations.value = listConvs
        localMessages.value = listMsgs

        // Seed some custom per-contact theme values if none exists
        scope.launch {
            val contactThemeDao = database.contactThemeDao()
            // Sundar - Google Blue aesthetic theme
            val sundarThemeFlow = contactThemeDao.getThemeForContact("+1234567890").firstOrNull()
            if (sundarThemeFlow == null) {
                contactThemeDao.insertOrUpdateTheme(
                    ContactThemeEntity(
                        contactAddress = "+1234567890",
                        fontSizeSp = 17f,
                        fontFamilyName = "SansSerif",
                        fontWeightName = "Normal",
                        incomingBubbleColor = 0xFFE3F2FD.toInt(), // light blue
                        outgoingBubbleColor = 0xFF1976D2.toInt(), // blue
                        bubbleCornerRadiusDp = 20,
                        backgroundGradientStart = 0xFFECEFF1.toInt(),
                        backgroundGradientEnd = 0xFFECEFF1.toInt(),
                        ringtoneUri = null,
                        vibrationPattern = "Short",
                        edgeLightingEnabled = true,
                        edgeLightingColor = 0xFF42A5F5.toInt()
                    )
                )
            }

            // BlueBubbles Bridge - iMessage style bubble colors
            val bridgeTheme = contactThemeDao.getThemeForContact("bluebubbles_bridge").firstOrNull()
            if (bridgeTheme == null) {
                contactThemeDao.insertOrUpdateTheme(
                    ContactThemeEntity(
                        contactAddress = "bluebubbles_bridge",
                        fontSizeSp = 15f,
                        fontFamilyName = "Monospace",
                        fontWeightName = "Medium",
                        incomingBubbleColor = 0xFFF1F0F0.toInt(),
                        outgoingBubbleColor = 0xFF128C7E.toInt(), // WhatsApp Sent Green
                        bubbleCornerRadiusDp = 18,
                        backgroundGradientStart = 0xFF0D0D12.toInt(), // Elegant gradient background
                        backgroundGradientEnd = 0xFF050508.toInt(),
                        ringtoneUri = null,
                        vibrationPattern = "Default",
                        edgeLightingEnabled = true,
                        edgeLightingColor = 0xFF128C7E.toInt()
                    )
                )
            }

            // Populate bridge configs if empty
            val bridgeConfigDao = database.bridgeConfigDao()
            val hasConfigs = bridgeConfigDao.getAllConfigs().firstOrNull()?.isNotEmpty() ?: false
            if (!hasConfigs) {
                bridgeConfigDao.insertOrUpdateConfig(
                    BridgeConfigEntity(
                        bridgeId = "IMESSAGE",
                        bridgeType = "IMESSAGE_BLUEBUBBLES",
                        apiUrl = "https://my-bluebubbles-server.local:1234",
                        webSocketUrl = "wss://my-bluebubbles-server.local:1234/api/v1/websocket",
                        bridgeAlias = "self@icloud.com",
                        authToken = "bluebubbles_secure_passphrase_jwt",
                        isEnabled = true,
                        isConnected = true,
                        lastSyncTime = now
                    )
                )
                bridgeConfigDao.insertOrUpdateConfig(
                    BridgeConfigEntity(
                        bridgeId = "RCS",
                        bridgeType = "RCS_FALLBACK",
                        apiUrl = "https://api.business-rcs-gateway.mock/v2/send",
                        webSocketUrl = "",
                        bridgeAlias = "rcs_verified_corporate",
                        authToken = "carrier_api_v2_secret_key",
                        isEnabled = false,
                        isConnected = false,
                        lastSyncTime = 0
                    )
                )
            }
        }
    }

    override fun getConversationsFlow(): Flow<List<Conversation>> {
        return combine(
            localConversations,
            database.contactThemeDao().getThemeForContact("+1234567890") // trigger query
        ) { local, _ ->
            local.map { conv ->
                val customThemeEntity = withContext(Dispatchers.IO) {
                    database.contactThemeDao().getThemeForContact(conv.recipientAddress).firstOrNull()
                }
                conv.copy(customTheme = customThemeEntity?.toDomain())
            }
        }
    }

    override fun getMessagesForThreadFlow(threadId: Long): Flow<List<SmsMessage>> {
        return localMessages.map { list ->
            list.filter { it.threadId == threadId }.sortedBy { it.date }
        }
    }

    override suspend fun sendMessage(threadId: Long, recipient: String, body: String, protocol: String): Boolean = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val newMessage = SmsMessage(
            id = "msg_${now}",
            threadId = threadId,
            address = recipient,
            body = body,
            date = now,
            type = 2, // Outgoing
            read = 1,
            protocolType = protocol,
            bridgeStatus = "PENDING"
        )

        // Try to insert directly into system telephony provider if we have SEND_SMS/WRITE_SMS permissions
        if (hasSmsPermission()) {
            try {
                val values = ContentValues().apply {
                    put("address", recipient)
                    put("body", body)
                    put("date", now)
                    put("type", 2)
                    put("read", 1)
                }
                context.contentResolver.insert(Uri.parse("content://sms/sent"), values)
            } catch (e: Exception) {
                Log.e("SmsRepository", "Failed writing to Telephony content://sms: ${e.message}")
            }
        }

        val updatedMsgs = localMessages.value.toMutableList()
        updatedMsgs.add(newMessage)
        localMessages.value = updatedMsgs

        // Update conversation snippet
        val updatedConvs = localConversations.value.map { conv ->
            if (conv.threadId == threadId) {
                conv.copy(
                    lastMessageSnippet = body,
                    lastMessageDate = now
                )
            } else {
                conv
            }
        }
        localConversations.value = updatedConvs

        // Simulate delivery update
        if (protocol == "RCS" || protocol == "iMessage") {
            scope.launch {
                kotlinx.coroutines.delay(1200)
                localMessages.value = localMessages.value.map { msg ->
                    if (msg.id == newMessage.id) msg.copy(bridgeStatus = "DELIVERED") else msg
                }
            }
        }

        return@withContext true
    }

    override suspend fun sendMediaMessage(
        threadId: Long,
        recipient: String,
        mediaType: String,
        mediaUrl: String?,
        body: String,
        duration: String?,
        linkTitle: String?,
        linkSnippet: String?,
        protocol: String
    ): Boolean = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val newMessage = SmsMessage(
            id = "msg_${now}",
            threadId = threadId,
            address = recipient,
            body = body,
            date = now,
            type = 2, // Outgoing
            read = 1,
            protocolType = protocol,
            bridgeStatus = "PENDING",
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            mediaDuration = duration,
            linkTitle = linkTitle,
            linkSnippet = linkSnippet
        )

        val updatedMsgs = localMessages.value.toMutableList()
        updatedMsgs.add(newMessage)
        localMessages.value = updatedMsgs

        val updatedConvs = localConversations.value.map { conv ->
            if (conv.threadId == threadId) {
                val prefix = when(mediaType) {
                    "VIDEO" -> "🎥 Video"
                    "AUDIO" -> "🎤 Voice Note"
                    "IMAGE" -> "📷 Image"
                    else -> "🔗 Link"
                }
                conv.copy(
                    lastMessageSnippet = "$prefix $body",
                    lastMessageDate = now
                )
            } else {
                conv
            }
        }
        localConversations.value = updatedConvs

        // Simulate Delivery Status and dynamic simulated response inside iMessage/RCS bridge
        if (protocol == "RCS" || protocol == "iMessage") {
            scope.launch {
                kotlinx.coroutines.delay(1200)
                localMessages.value = localMessages.value.map { msg ->
                    if (msg.id == newMessage.id) msg.copy(bridgeStatus = "DELIVERED") else msg
                }
                
                // If user sent a media/voice note, wait a moment and send a fun simulated feedback
                kotlinx.coroutines.delay(3000)
                val responseMsg = when (mediaType) {
                    "AUDIO" -> "Recieved your voice message! Crystal clear audio quality 👌"
                    "VIDEO" -> "Awesome video! 🎬 Reminds me of the WhatsApp dark UI themes."
                    else -> "Got the media attachment, thanks!"
                }
                handleReceivedSms(recipient, responseMsg, System.currentTimeMillis(), protocolType = protocol)
            }
        }

        return@withContext true
    }

    override suspend fun deleteMessage(id: String): Boolean = withContext(Dispatchers.IO) {
        localMessages.value = localMessages.value.map { msg ->
            if (msg.id == id) {
                // Instantly transform the message into deleted format instead of raw deleting! (Matches Image 2 deleted rows!)
                msg.copy(mediaType = "DELETED", body = "You deleted this message")
            } else {
                msg
            }
        }
        return@withContext true
    }

    override suspend fun deleteThread(threadId: Long): Boolean = withContext(Dispatchers.IO) {
        localConversations.value = localConversations.value.filter { it.threadId != threadId }
        localMessages.value = localMessages.value.filter { it.threadId != threadId }
        return@withContext true
    }

    override fun getContactThemeFlow(address: String): Flow<ContactTheme?> {
        return database.contactThemeDao().getThemeForContact(address).map { it?.toDomain() }
    }

    override suspend fun saveContactTheme(theme: ContactTheme) = withContext(Dispatchers.IO) {
        database.contactThemeDao().insertOrUpdateTheme(ContactThemeEntity.fromDomain(theme))
        
        // Refresh localConversations state to trigger flow collection updates
        val currentConvs = localConversations.value
        localConversations.value = emptyList()
        localConversations.value = currentConvs
    }

    override fun getBridgeConfigsFlow(): Flow<List<BridgeConfig>> {
        return database.bridgeConfigDao().getAllConfigs().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun updateBridgeConfig(config: BridgeConfig) = withContext(Dispatchers.IO) {
        database.bridgeConfigDao().insertOrUpdateConfig(BridgeConfigEntity.fromDomain(config))
    }

    override suspend fun syncSystemTelephony() = withContext(Dispatchers.IO) {
        if (!hasSmsPermission()) {
            Log.d("SmsRepository", "Cannot sync system Telephony, READ_SMS permission not available.")
            return@withContext
        }
        try {
            val projection = arrayOf("_id", "thread_id", "address", "body", "date", "type", "read")
            val cursor = context.contentResolver.query(
                Uri.parse("content://sms"),
                projection,
                null,
                null,
                "date DESC LIMIT 50"
            )
            cursor?.use { c ->
                val idIdx = c.getColumnIndexOrThrow("_id")
                val threadIdIdx = c.getColumnIndexOrThrow("thread_id")
                val addressIdx = c.getColumnIndexOrThrow("address")
                val bodyIdx = c.getColumnIndexOrThrow("body")
                val dateIdx = c.getColumnIndexOrThrow("date")
                val typeIdx = c.getColumnIndexOrThrow("type")
                val readIdx = c.getColumnIndexOrThrow("read")

                val smsList = mutableListOf<SmsMessage>()
                val threadMap = mutableMapOf<Long, Conversation>()

                while (c.moveToNext()) {
                    val id = c.getString(idIdx)
                    val threadId = c.getLong(threadIdIdx)
                    val address = c.getString(addressIdx) ?: "Unknown"
                    val body = c.getString(bodyIdx) ?: ""
                    val date = c.getLong(dateIdx)
                    val type = c.getInt(typeIdx)
                    val read = c.getInt(readIdx)

                    smsList.add(SmsMessage(id, threadId, address, body, date, type, read))

                    if (!threadMap.containsKey(threadId)) {
                        threadMap[threadId] = Conversation(
                            threadId = threadId,
                            recipientAddress = address,
                            recipientName = address,
                            lastMessageSnippet = body,
                            lastMessageDate = date,
                            unreadCount = if (read == 0 && type == 1) 1 else 0
                        )
                    } else if (read == 0 && type == 1) {
                        val existing = threadMap[threadId]!!
                        threadMap[threadId] = existing.copy(unreadCount = existing.unreadCount + 1)
                    }
                }

                if (smsList.isNotEmpty()) {
                    localMessages.value = smsList
                    localConversations.value = threadMap.values.toList().sortedByDescending { it.lastMessageDate }
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error reading native system SMS: ${e.message}")
        }
    }

    override suspend fun handleReceivedSms(
        sender: String,
        body: String,
        timestamp: Long,
        mediaType: String?,
        mediaUrl: String?,
        mediaDuration: String?,
        linkTitle: String?,
        linkSnippet: String?
    ) {
        handleReceivedSms(
            sender = sender,
            body = body,
            timestamp = timestamp,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            mediaDuration = mediaDuration,
            linkTitle = linkTitle,
            linkSnippet = linkSnippet,
            protocolType = "SMS"
        )
    }

    private suspend fun handleReceivedSms(
        sender: String,
        body: String,
        timestamp: Long,
        mediaType: String? = null,
        mediaUrl: String? = null,
        mediaDuration: String? = null,
        linkTitle: String? = null,
        linkSnippet: String? = null,
        protocolType: String = "SMS"
    ) = withContext(Dispatchers.IO) {
        var matchThreadId: Long = 101L
        val existing = localConversations.value.firstOrNull { it.recipientAddress == sender }
        if (existing != null) {
            matchThreadId = existing.threadId
        } else {
            matchThreadId = (100..99999).random().toLong()
            val newConv = Conversation(
                threadId = matchThreadId,
                recipientAddress = sender,
                recipientName = sender,
                lastMessageSnippet = if (body.isNotEmpty()) body else "[$mediaType Media Attachment]",
                lastMessageDate = timestamp,
                unreadCount = 1
            )
            localConversations.value = localConversations.value + newConv
        }

        val received = SmsMessage(
            id = "msg_rec_${timestamp}",
            threadId = matchThreadId,
            address = sender,
            body = body,
            date = timestamp,
            type = 1, // Incoming
            read = 0,
            protocolType = protocolType,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            mediaDuration = mediaDuration,
            linkTitle = linkTitle,
            linkSnippet = linkSnippet
        )

        localMessages.value = localMessages.value + received

        localConversations.value = localConversations.value.map { conv ->
            if (conv.threadId == matchThreadId) {
                conv.copy(
                    lastMessageSnippet = if (body.isNotEmpty()) body else "[$mediaType Media Attachment]",
                    lastMessageDate = timestamp,
                    unreadCount = conv.unreadCount + 1
                )
            } else {
                conv
            }
        }
    }

    override fun getDeviceContacts(): List<DeviceContact> {
        val list = mutableListOf<DeviceContact>()
        val hasContactsPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasContactsPermission) {
            try {
                val cursor = context.contentResolver.query(
                    android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null,
                    null,
                    android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
                )
                cursor?.use { c ->
                    val nameIdx = c.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val phoneIdx = c.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER)
                    while (c.moveToNext()) {
                        if (nameIdx >= 0 && phoneIdx >= 0) {
                            val name = c.getString(nameIdx) ?: ""
                            val phone = c.getString(phoneIdx) ?: ""
                            if (name.isNotEmpty() && phone.isNotEmpty()) {
                                list.add(DeviceContact(name, phone))
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("SmsRepository", "Error querying contacts: ${e.message}")
            }
        }
        
        // Supply mockup contacts as the default/mock base!
        if (list.isEmpty()) {
            list.addAll(
                listOf(
                    DeviceContact("Sundar Pichai", "+1234567890"),
                    DeviceContact("Tim Cook", "+1987654321"),
                    DeviceContact("Craig Federighi", "+1415234567"),
                    DeviceContact("Steve Jobs (Memorial)", "+1408996101"),
                    DeviceContact("Elon Musk", "+1510234567"),
                    DeviceContact("Marcus Brownlee", "+1201555019"),
                    DeviceContact("Linus Torvalds", "+1503555012"),
                    DeviceContact("Sam Altman", "+1415555018"),
                    DeviceContact("Bill Gates", "+1206555022")
                )
            )
        }
        return list.distinctBy { it.phone }
    }

    private fun hasSmsPermission(): Boolean {
        val read = ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_SMS)
        return read == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        @Volatile
        private var INSTANCE: SmsRepositoryImpl? = null

        fun getInstance(context: Context): SmsRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val instance = SmsRepositoryImpl(context.applicationContext, db)
                INSTANCE = instance
                instance
            }
        }
    }
}
