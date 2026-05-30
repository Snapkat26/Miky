package com.example.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.SmsRepositoryImpl
import com.example.domain.model.BridgeConfig
import com.example.domain.model.ContactTheme
import com.example.domain.model.Conversation
import com.example.domain.model.SmsMessage
import com.example.domain.repository.DeviceContact
import com.example.domain.repository.SmsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SmsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SmsRepository = SmsRepositoryImpl.getInstance(application)

    // UI Navigation State
    private val _selectedThreadId = MutableStateFlow<Long?>(null)
    val selectedThreadId: StateFlow<Long?> = _selectedThreadId.asStateFlow()

    private val _selectedConversation = MutableStateFlow<Conversation?>(null)
    val selectedConversation: StateFlow<Conversation?> = _selectedConversation.asStateFlow()

    // Global Settings
    private val _isAmoledBlack = MutableStateFlow(true)
    val isAmoledBlack: StateFlow<Boolean> = _isAmoledBlack.asStateFlow()

    private val _globalFontFamily = MutableStateFlow("SansSerif")
    val globalFontFamily: StateFlow<String> = _globalFontFamily.asStateFlow()

    private val _globalFontWeight = MutableStateFlow("Normal")
    val globalFontWeight: StateFlow<String> = _globalFontWeight.asStateFlow()

    // Screen State
    private val _currentNavDestination = MutableStateFlow("conversations") // "conversations", "chat", "bridges", "settings"
    val currentNavDestination: StateFlow<String> = _currentNavDestination.asStateFlow()

    // Exposed Flows from Domain/Data
    val conversations: StateFlow<List<Conversation>> = repository.getConversationsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val bridgeConfigs: StateFlow<List<BridgeConfig>> = repository.getBridgeConfigsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeMessages: StateFlow<List<SmsMessage>> = _selectedThreadId
        .flatMapLatest { threadId ->
            if (threadId != null) {
                repository.getMessagesForThreadFlow(threadId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeContactTheme: StateFlow<ContactTheme?> = _selectedConversation
        .filterNotNull()
        .flatMapLatest { conv ->
            repository.getContactThemeFlow(conv.recipientAddress)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Reactive Device Contacts Flow
    private val _contactsTrigger = MutableStateFlow(0)
    val deviceContacts: StateFlow<List<DeviceContact>> = _contactsTrigger
        .map { repository.getDeviceContacts() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun refreshContacts() {
        _contactsTrigger.value++
    }

    fun navigateTo(destination: String) {
        _currentNavDestination.value = destination
    }

    fun selectConversation(conversation: Conversation?) {
        _selectedConversation.value = conversation
        _selectedThreadId.value = conversation?.threadId
        if (conversation != null) {
            _currentNavDestination.value = "chat"
        } else {
            _currentNavDestination.value = "conversations"
        }
    }

    fun sendMessage(body: String, protocol: String) {
        val conv = _selectedConversation.value ?: return
        viewModelScope.launch {
            repository.sendMessage(
                threadId = conv.threadId,
                recipient = conv.recipientAddress,
                body = body,
                protocol = protocol
            )
        }
    }

    fun sendMediaMessage(
        mediaType: String,
        mediaUrl: String?,
        body: String,
        duration: String? = null,
        linkTitle: String? = null,
        linkSnippet: String? = null,
        protocol: String = "SMS"
    ) {
        val conv = _selectedConversation.value ?: return
        viewModelScope.launch {
            repository.sendMediaMessage(
                threadId = conv.threadId,
                recipient = conv.recipientAddress,
                mediaType = mediaType,
                mediaUrl = mediaUrl,
                body = body,
                duration = duration,
                linkTitle = linkTitle,
                linkSnippet = linkSnippet,
                protocol = protocol
            )
        }
    }

    fun deleteMessage(id: String) {
        viewModelScope.launch {
            repository.deleteMessage(id)
        }
    }

    fun saveContactTheme(theme: ContactTheme) {
        viewModelScope.launch {
            repository.saveContactTheme(theme)
        }
    }

    fun saveBridgeConfig(config: BridgeConfig) {
        viewModelScope.launch {
            repository.updateBridgeConfig(config)
        }
    }

    fun toggleAmoledBlack(enabled: Boolean) {
        _isAmoledBlack.value = enabled
    }

    fun updateGlobalFont(family: String) {
        _globalFontFamily.value = family
    }

    fun updateGlobalFontWeight(weight: String) {
        _globalFontWeight.value = weight
    }

    fun simulateIncomingSms(sender: String, body: String) {
        viewModelScope.launch {
            repository.handleReceivedSms(sender, body, System.currentTimeMillis())
        }
    }

    fun deleteThread(threadId: Long) {
        viewModelScope.launch {
            repository.deleteThread(threadId)
            if (_selectedThreadId.value == threadId) {
                selectConversation(null)
            }
        }
    }

    fun createNewThread(number: String, name: String) {
        viewModelScope.launch {
            val threadId = (10000..99999).random().toLong()
            val newConv = Conversation(
                threadId = threadId,
                recipientAddress = number,
                recipientName = name.ifEmpty { number },
                lastMessageSnippet = "Thread initialized",
                lastMessageDate = System.currentTimeMillis(),
                unreadCount = 0
            )
            repository.handleReceivedSms(
                sender = number,
                body = "Hello there! I've initialized this thread with customized One UI formatting.",
                timestamp = System.currentTimeMillis()
            )
            selectConversation(newConv)
        }
    }

    fun syncWithSystem() {
        viewModelScope.launch {
            repository.syncSystemTelephony()
        }
    }
}
