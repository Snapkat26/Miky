package com.example.domain.model

data class Conversation(
    val threadId: Long,
    val recipientAddress: String,
    val recipientName: String,
    val lastMessageSnippet: String,
    val lastMessageDate: Long,
    val unreadCount: Int,
    val customTheme: ContactTheme? = null
)
