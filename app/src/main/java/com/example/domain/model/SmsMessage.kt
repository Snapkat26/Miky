package com.example.domain.model

data class SmsMessage(
    val id: String,
    val threadId: Long,
    val address: String,
    val body: String,
    val date: Long,
    val type: Int, // 1 = Inbox/Incoming, 2 = Sent/Outgoing
    val read: Int, // 0 = Unread, 1 = Read
    val protocolType: String = "SMS", // "SMS", "RCS", "iMessage"
    val bridgeStatus: String? = null, // "DELIVERED", "PENDING", "FAILED"
    val mediaUrl: String? = null,
    val mediaType: String? = null, // "IMAGE", "VIDEO", "AUDIO", "LINK", "DELETED"
    val mediaDuration: String? = null,
    val linkTitle: String? = null,
    val linkSnippet: String? = null
) {
    val isIncoming: Boolean get() = type == 1
}
