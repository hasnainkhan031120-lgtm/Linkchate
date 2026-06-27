package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // DIRECT, GROUP, CHANNEL, COMMUNITY
    val avatarUrl: String,
    val bio: String,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val lastMessageText: String = "",
    val lastMessageTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // SENDING, SENT, DELIVERED, SEEN
    val isStarred: Boolean = false,
    val isEdited: Boolean = false,
    val replyToId: String? = null,
    val reactions: String = "", // e.g. "👍,❤️"
    val mediaType: String? = null, // IMAGE, VIDEO, VOICE, LOCATION, CONTACT, DOCUMENT
    val mediaUrl: String? = null,
    val isOffline: Boolean = false
)

@Entity(tableName = "nearby_users")
data class NearbyUserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarUrl: String,
    val distanceMeters: Double,
    val connectionType: String, // BLUETOOTH, WIFI_DIRECT
    val lastSeen: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "me",
    val name: String = "Guest User",
    val username: String = "guest_user",
    val email: String = "",
    val phone: String = "",
    val bio: String = "Hey there! I am using LinkChat AI.",
    val avatarUrl: String = "",
    val isLoggedIn: Boolean = false,
    val isPremium: Boolean = false
)
