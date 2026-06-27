package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NearbyUserEntity
import com.example.data.local.UserProfileEntity
import com.example.data.remote.GeminiHelper
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ChatRepository(application)

    // Auth & Navigation States
    private val _isLoggedIn = MutableStateFlow(true) // Start pre-logged in for quick preview, but can toggle in profile
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _showOnboarding = MutableStateFlow(false)
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()

    // Offline / Mesh Simulation Mode
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // Active Chat details
    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    // AI Features States
    private val _smartReplies = MutableStateFlow<List<String>>(listOf("Awesome!", "Got it, thanks!", "Talk to you soon"))
    val smartReplies: StateFlow<List<String>> = _smartReplies.asStateFlow()

    private val _activeSummary = MutableStateFlow<String?>(null)
    val activeSummary: StateFlow<String?> = _activeSummary.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _translationMap = MutableStateFlow<Map<String, String>>(emptyMap()) // messageId -> translatedText
    val translationMap: StateFlow<Map<String, String>> = _translationMap.asStateFlow()

    private val _spamScamWarnings = MutableStateFlow<Map<String, String>>(emptyMap()) // messageId -> warningReason
    val spamScamWarnings: StateFlow<Map<String, String>> = _spamScamWarnings.asStateFlow()

    // Chatbot Assistant history
    private val _chatbotHistory = MutableStateFlow<List<Pair<String, Boolean>>>(listOf(
        Pair("Hello! I am your LinkChat AI Assistant. Ask me to rewrite your message, compose a formal email, scan for spam, or explain nearby mesh networking!", false)
    ))
    val chatbotHistory: StateFlow<List<Pair<String, Boolean>>> = _chatbotHistory.asStateFlow()

    // Admin Panel Analytics
    private val _adminBannedUsers = MutableStateFlow<Set<String>>(emptySet())
    val adminBannedUsers: StateFlow<Set<String>> = _adminBannedUsers.asStateFlow()

    private val _adminAdmobEnabled = MutableStateFlow(true)
    val adminAdmobEnabled: StateFlow<Boolean> = _adminAdmobEnabled.asStateFlow()

    private val _aiUsageCount = MutableStateFlow(12)
    val aiUsageCount: StateFlow<Int> = _aiUsageCount.asStateFlow()

    private val _spamCount = MutableStateFlow(2)
    val spamCount: StateFlow<Int> = _spamCount.asStateFlow()

    // Calling simulation states
    private val _activeCallType = MutableStateFlow<String?>(null) // null, "VOICE", "VIDEO"
    val activeCallType: StateFlow<String?> = _activeCallType.asStateFlow()

    private val _activeCallName = MutableStateFlow("")
    val activeCallName: StateFlow<String> = _activeCallName.asStateFlow()

    // Expose Data from Repository
    val chats: StateFlow<List<ChatEntity>> = repository.chatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nearbyUsers: StateFlow<List<NearbyUserEntity>> = repository.nearbyUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Reactive messages list for current active chat
    val activeMessages: StateFlow<List<MessageEntity>> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId != null) {
                repository.getMessagesFlow(chatId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun login(email: String, name: String) {
        viewModelScope.launch {
            _isLoggedIn.value = true
            val current = repository.getUserProfile() ?: UserProfileEntity()
            repository.saveUserProfile(current.copy(email = email, name = name, isLoggedIn = true))
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoggedIn.value = false
            val current = repository.getUserProfile() ?: UserProfileEntity()
            repository.saveUserProfile(current.copy(isLoggedIn = false))
        }
    }

    fun skipOnboarding() {
        _showOnboarding.value = false
    }

    fun startOnboarding() {
        _showOnboarding.value = true
    }

    suspend fun getChatById(chatId: String): ChatEntity? {
        return repository.getChatById(chatId)
    }

    fun selectChat(chatId: String?) {
        _activeChatId.value = chatId
        _activeSummary.value = null
        _translationMap.value = emptyMap()
        if (chatId != null) {
            triggerSmartReplies(chatId)
        }
    }

    fun toggleOfflineMode() {
        viewModelScope.launch {
            val newMode = !_isOfflineMode.value
            _isOfflineMode.value = newMode
            if (!newMode) {
                // When coming back online, auto sync offline messages
                repository.syncOfflineMessages()
                // Clear nearby list to simulate disconnection
                repository.clearAllNearby()
            } else {
                // Discover nearby users automatically in offline mode
                startNearbyScan()
            }
        }
    }

    fun startNearbyScan() {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            repository.startNearbyDiscovery()
            kotlinx.coroutines.delay(2000)
            _isScanning.value = false
        }
    }

    fun sendMessage(text: String, mediaType: String? = null, mediaUrl: String? = null, replyToId: String? = null) {
        val chatId = _activeChatId.value ?: return
        viewModelScope.launch {
            val profile = repository.getUserProfile()
            val senderName = profile?.name ?: "Sarah Miller"
            repository.sendMessage(
                chatId = chatId,
                senderId = "me",
                senderName = senderName,
                text = text,
                mediaType = mediaType,
                mediaUrl = mediaUrl,
                isOffline = _isOfflineMode.value,
                replyToId = replyToId
            )
            triggerSmartReplies(chatId)
        }
    }

    // AI Actions
    private fun triggerSmartReplies(chatId: String) {
        viewModelScope.launch {
            val msgs = activeMessages.value.takeLast(3).map { "${it.senderName}: ${it.text}" }
            if (msgs.isNotEmpty()) {
                val replies = GeminiHelper.generateSmartReplies(msgs)
                _smartReplies.value = replies
            } else {
                _smartReplies.value = listOf("Hey!", "Hello", "How's it going?")
            }
        }
    }

    fun correctMessageGrammar(text: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val corrected = GeminiHelper.correctGrammar(text)
            _aiUsageCount.value += 1
            _isAiLoading.value = false
            onResult(corrected)
        }
    }

    fun rephraseMessage(text: String, tone: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val rewritten = GeminiHelper.rewriteMessage(text, tone)
            _aiUsageCount.value += 1
            _isAiLoading.value = false
            onResult(rewritten)
        }
    }

    fun translateMessage(messageId: String, text: String, lang: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val translated = GeminiHelper.translateMessage(text, lang)
            _translationMap.value = _translationMap.value + (messageId to translated)
            _aiUsageCount.value += 1
            _isAiLoading.value = false
        }
    }

    fun detectSpamScam(messageId: String, text: String) {
        viewModelScope.launch {
            val (isSpam, reason) = GeminiHelper.checkSpamScam(text)
            if (isSpam) {
                _spamScamWarnings.value = _spamScamWarnings.value + (messageId to reason)
                _spamCount.value += 1
            }
        }
    }

    fun summarizeActiveChat() {
        val chatId = _activeChatId.value ?: return
        viewModelScope.launch {
            _isAiLoading.value = true
            val recentMsgs = activeMessages.value.takeLast(10).map { Pair(it.senderName, it.text) }
            if (recentMsgs.isNotEmpty()) {
                val summary = GeminiHelper.summarizeChat(recentMsgs)
                _activeSummary.value = summary
                _aiUsageCount.value += 1
            } else {
                _activeSummary.value = "No messages to summarize yet."
            }
            _isAiLoading.value = false
        }
    }

    fun askAiAssistant(question: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val currentHistory = _chatbotHistory.value
            _chatbotHistory.value = currentHistory + Pair(question, true)
            
            val response = GeminiHelper.askAssistant(question, currentHistory)
            
            _chatbotHistory.value = _chatbotHistory.value + Pair(response, false)
            _aiUsageCount.value += 1
            _isAiLoading.value = false
        }
    }

    fun clearAssistantChat() {
        _chatbotHistory.value = listOf(
            Pair("Hello! I am your LinkChat AI Assistant. Ask me to rewrite your message, compose a formal email, scan for spam, or explain nearby mesh networking!", false)
        )
    }

    fun deleteMessageById(msgId: String) {
        viewModelScope.launch {
            repository.deleteMessage(msgId)
        }
    }

    fun addEmojiReaction(msgId: String, emoji: String) {
        viewModelScope.launch {
            repository.addReaction(msgId, emoji)
        }
    }

    fun toggleStar(msgId: String) {
        viewModelScope.launch {
            repository.toggleStarMessage(msgId)
        }
    }

    // Call triggers
    fun initiateCall(name: String, type: String) {
        _activeCallName.value = name
        _activeCallType.value = type
    }

    fun endCall() {
        _activeCallType.value = null
        _activeCallName.value = ""
    }

    // Profile actions
    fun updateProfile(name: String, username: String, bio: String) {
        viewModelScope.launch {
            val current = repository.getUserProfile() ?: UserProfileEntity()
            repository.saveUserProfile(current.copy(name = name, username = username, bio = bio))
        }
    }

    fun buyPremium() {
        viewModelScope.launch {
            val current = repository.getUserProfile() ?: UserProfileEntity()
            repository.saveUserProfile(current.copy(isPremium = true))
        }
    }

    // Admin Panel Actions
    fun toggleUserBan(userId: String) {
        val currentBanned = _adminBannedUsers.value.toMutableSet()
        if (currentBanned.contains(userId)) {
            currentBanned.remove(userId)
        } else {
            currentBanned.add(userId)
        }
        _adminBannedUsers.value = currentBanned
    }

    fun toggleAdmob(enabled: Boolean) {
        _adminAdmobEnabled.value = enabled
    }
}
