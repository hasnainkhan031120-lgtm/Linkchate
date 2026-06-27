package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NearbyUserEntity
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class ChatRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val chatDao = db.chatDao()
    private val messageDao = db.messageDao()
    private val nearbyUserDao = db.nearbyUserDao()
    private val userProfileDao = db.userProfileDao()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    init {
        // Pre-populate data if database is empty
        repositoryScope.launch {
            checkAndPrepopulate()
        }
    }

    val chatsFlow: Flow<List<ChatEntity>> = chatDao.getAllChatsFlow()
    val nearbyUsersFlow: Flow<List<NearbyUserEntity>> = nearbyUserDao.getNearbyUsersFlow()
    val userProfileFlow: Flow<UserProfileEntity?> = userProfileDao.getUserProfileFlow()

    fun getMessagesFlow(chatId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChatFlow(chatId)
    }

    suspend fun getChatById(chatId: String): ChatEntity? = withContext(Dispatchers.IO) {
        chatDao.getChatById(chatId)
    }

    suspend fun getUserProfile(): UserProfileEntity? = withContext(Dispatchers.IO) {
        userProfileDao.getUserProfile() ?: UserProfileEntity()
    }

    suspend fun saveUserProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        userProfileDao.insertUserProfile(profile)
    }

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        text: String,
        mediaType: String? = null,
        mediaUrl: String? = null,
        isOffline: Boolean = false,
        replyToId: String? = null
    ): MessageEntity = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val message = MessageEntity(
            id = id,
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            text = text,
            timestamp = System.currentTimeMillis(),
            status = if (isOffline) "SENDING" else "SENT",
            isStarred = false,
            isEdited = false,
            replyToId = replyToId,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            isOffline = isOffline
        )

        // Insert message
        messageDao.insertMessage(message)

        // Update chat's last message info
        val chat = chatDao.getChatById(chatId)
        if (chat != null) {
            val updatedChat = chat.copy(
                lastMessageText = if (mediaType != null) "[$mediaType] $text" else text,
                lastMessageTime = message.timestamp
            )
            chatDao.updateChat(updatedChat)
        }

        // Simulating Delivered and Seen ticks for online mode
        if (!isOffline) {
            simulateMessageDelivery(id)
        }

        message
    }

    private fun simulateMessageDelivery(messageId: String) {
        repositoryScope.launch {
            kotlinx.coroutines.delay(1000)
            val msg = messageDao.getMessageById(messageId)
            if (msg != null) {
                messageDao.insertMessage(msg.copy(status = "DELIVERED"))
                kotlinx.coroutines.delay(1500)
                val msgDelivered = messageDao.getMessageById(messageId)
                if (msgDelivered != null) {
                    messageDao.insertMessage(msgDelivered.copy(status = "SEEN"))
                }
            }
        }
    }

    // Update message (reactions, edits, starring, deletion)
    suspend fun updateMessage(message: MessageEntity) = withContext(Dispatchers.IO) {
        messageDao.insertMessage(message)
    }

    suspend fun deleteMessage(messageId: String) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId)
        if (msg != null) {
            messageDao.deleteMessageById(messageId)
            // Update last message in chat if this was the last message
            val messagesFlow = messageDao.getUnsyncedOfflineMessages() // Mock query or update
            val chat = chatDao.getChatById(msg.chatId)
            if (chat != null && chat.lastMessageText == msg.text) {
                chatDao.updateChat(chat.copy(lastMessageText = "Message deleted", lastMessageTime = System.currentTimeMillis()))
            }
        }
    }

    suspend fun addReaction(messageId: String, reaction: String) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId)
        if (msg != null) {
            val currentReactions = if (msg.reactions.isEmpty()) listOf() else msg.reactions.split(",")
            val updatedReactions = if (currentReactions.contains(reaction)) {
                currentReactions.filter { it != reaction }
            } else {
                currentReactions + reaction
            }
            messageDao.insertMessage(msg.copy(reactions = updatedReactions.joinToString(",")))
        }
    }

    suspend fun toggleStarMessage(messageId: String) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId)
        if (msg != null) {
            messageDao.insertMessage(msg.copy(isStarred = !msg.isStarred))
        }
    }

    suspend fun searchMessages(query: String): List<MessageEntity> = withContext(Dispatchers.IO) {
        messageDao.searchMessages(query)
    }

    // Nearby simulation actions
    suspend fun startNearbyDiscovery() = withContext(Dispatchers.IO) {
        nearbyUserDao.clearAllNearby()
        
        val users = listOf(
            NearbyUserEntity("nb_ethan", "Ethan Hunt", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", 2.4, "BLUETOOTH"),
            NearbyUserEntity("nb_chloe", "Chloe Frazer", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150", 11.2, "WIFI_DIRECT"),
            NearbyUserEntity("nb_marcus", "Marcus Vance", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150", 24.8, "BLUETOOTH")
        )
        
        users.forEach {
            nearbyUserDao.insertNearbyUser(it)
            // Create a chat for nearby user if it doesn't exist
            if (chatDao.getChatById(it.id) == null) {
                chatDao.insertChat(
                    ChatEntity(
                        id = it.id,
                        name = it.name,
                        type = "DIRECT",
                        avatarUrl = it.avatarUrl,
                        bio = "Nearby ${it.connectionType} User",
                        lastMessageText = "Discovered nearby via ${it.connectionType}",
                        lastMessageTime = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun clearAllNearby() = withContext(Dispatchers.IO) {
        nearbyUserDao.clearAllNearby()
    }

    suspend fun syncOfflineMessages() = withContext(Dispatchers.IO) {
        val unsynced = messageDao.getUnsyncedOfflineMessages()
        unsynced.forEach { msg ->
            // Change status from SENDING to SEEN (simulate sync)
            val updatedMsg = msg.copy(isOffline = false, status = "SEEN")
            messageDao.insertMessage(updatedMsg)
        }
    }

    private suspend fun checkAndPrepopulate() {
        val chatCount = db.openHelper.readableDatabase.compileStatement("SELECT COUNT(*) FROM chats").simpleQueryForLong()
        if (chatCount == 0L) {
            // Populate current user profile
            val initialProfile = UserProfileEntity(
                id = "me",
                name = "Sarah Miller",
                username = "sarah_miller",
                email = "sarah.miller@example.com",
                phone = "+1 555-0199",
                bio = "AI enthusiast & tech lover 💻🤖",
                isLoggedIn = true,
                isPremium = false
            )
            userProfileDao.insertUserProfile(initialProfile)

            // Populate Chats
            val chats = listOf(
                ChatEntity(
                    id = "chat_alex",
                    name = "Alex Rivera",
                    type = "DIRECT",
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                    bio = "UX Designer @ Google | Coffee Lover ☕️",
                    isPinned = true,
                    lastMessageText = "Awesome, see you there at 12:30. Oh, can you check if that new AI project of yours is ready?",
                    lastMessageTime = System.currentTimeMillis() - 1800000
                ),
                ChatEntity(
                    id = "chat_hackathon",
                    name = "AI Hackathon Group",
                    type = "GROUP",
                    avatarUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=150",
                    bio = "Team building the future of AI. Go LinkChat!",
                    isPinned = false,
                    lastMessageText = "Sarah, can you summarize our key features so we can put them in the intro slide?",
                    lastMessageTime = System.currentTimeMillis() - 3600000
                ),
                ChatEntity(
                    id = "chat_channel",
                    name = "Tech Insider",
                    type = "CHANNEL",
                    avatarUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=150",
                    bio = "The latest news in AI, software development, and modern hardware.",
                    isPinned = false,
                    lastMessageText = "📢 BREAKING: The new Gemini 3.5 model has been announced, boasting 10x lower latency!",
                    lastMessageTime = System.currentTimeMillis() - 10800000
                ),
                ChatEntity(
                    id = "chat_community",
                    name = "LinkChat Developers",
                    type = "COMMUNITY",
                    avatarUrl = "https://images.unsplash.com/photo-1531482615713-2afd69097998?w=150",
                    bio = "Sub-group of core app developers. Open-source, hybrid connectivity.",
                    isPinned = false,
                    lastMessageText = "Welcome to the LinkChat Developer Community! Post your issues, feature requests...",
                    lastMessageTime = System.currentTimeMillis() - 18000000
                )
            )
            chatDao.insertChats(chats)

            // Populate Messages for Chat Alex
            val alexMessages = listOf(
                MessageEntity(
                    id = "msg_alex_1",
                    chatId = "chat_alex",
                    senderId = "chat_alex",
                    senderName = "Alex Rivera",
                    text = "Hey Sarah! Are we still on for lunch today?",
                    timestamp = System.currentTimeMillis() - 3600000,
                    status = "SEEN"
                ),
                MessageEntity(
                    id = "msg_alex_2",
                    chatId = "chat_alex",
                    senderId = "me",
                    senderName = "Sarah Miller",
                    text = "Yeah, definitely! Let's meet at the usual Italian cafe.",
                    timestamp = System.currentTimeMillis() - 2700000,
                    status = "SEEN"
                ),
                MessageEntity(
                    id = "msg_alex_3",
                    chatId = "chat_alex",
                    senderId = "chat_alex",
                    senderName = "Alex Rivera",
                    text = "Awesome, see you there at 12:30. Oh, can you check if that new AI project of yours is ready? I'd love to see it!",
                    timestamp = System.currentTimeMillis() - 1800000,
                    status = "SEEN"
                )
            )
            alexMessages.forEach { messageDao.insertMessage(it) }

            // Populate Messages for Chat Hackathon
            val hackathonMessages = listOf(
                MessageEntity(
                    id = "msg_hack_1",
                    chatId = "chat_hackathon",
                    senderId = "user_dave",
                    senderName = "Dave Vance",
                    text = "Guys, we need to finalize our pitch deck. The submission deadline is in 4 hours!",
                    timestamp = System.currentTimeMillis() - 7200000,
                    status = "SEEN"
                ),
                MessageEntity(
                    id = "msg_hack_2",
                    chatId = "chat_hackathon",
                    senderId = "user_priya",
                    senderName = "Priya Patel",
                    text = "I've completed the architectural diagram. It's looking really clean and covers the hybrid Wi-Fi Direct and Bluetooth offline sync architecture.",
                    timestamp = System.currentTimeMillis() - 5400000,
                    status = "SEEN"
                ),
                MessageEntity(
                    id = "msg_hack_3",
                    chatId = "chat_hackathon",
                    senderId = "user_dave",
                    senderName = "Dave Vance",
                    text = "Excellent. Let's do a quick call to rehearse. Sarah, can you summarize our key features so we can put them in the intro slide?",
                    timestamp = System.currentTimeMillis() - 3600000,
                    status = "SEEN"
                )
            )
            hackathonMessages.forEach { messageDao.insertMessage(it) }

            // Populate Message for Channel
            val channelMessages = listOf(
                MessageEntity(
                    id = "msg_chan_1",
                    chatId = "chat_channel",
                    senderId = "chat_channel",
                    senderName = "Tech Insider",
                    text = "📢 BREAKING: The new Gemini 3.5 model has been announced, boasting 10x lower latency and highly precise multimodal reasoning! Developers can start prototyping immediately via Google AI Studio with incredibly streamlined SDKs.",
                    timestamp = System.currentTimeMillis() - 10800000,
                    status = "SENT"
                )
            )
            channelMessages.forEach { messageDao.insertMessage(it) }

            // Populate Message for Community
            val communityMessages = listOf(
                MessageEntity(
                    id = "msg_comm_1",
                    chatId = "chat_community",
                    senderId = "admin",
                    senderName = "System Moderator",
                    text = "Welcome to the LinkChat Developer Community! Post your issues, feature requests, and share your custom extensions here. Let's build the future of hybrid offline/online communication together!",
                    timestamp = System.currentTimeMillis() - 18000000,
                    status = "SENT"
                )
            )
            communityMessages.forEach { messageDao.insertMessage(it) }
        }
    }
}
