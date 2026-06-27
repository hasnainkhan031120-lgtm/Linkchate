package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTime DESC")
    fun getAllChatsFlow(): Flow<List<ChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChats(chats: List<ChatEntity>)

    @Update
    suspend fun updateChat(chat: ChatEntity)

    @Query("DELETE FROM chats WHERE id = :id")
    suspend fun deleteChatById(id: String)

    @Query("SELECT * FROM chats WHERE id = :id")
    suspend fun getChatById(id: String): ChatEntity?
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChatFlow(chatId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessageById(id: String)

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessageById(id: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE isOffline = 1")
    suspend fun getUnsyncedOfflineMessages(): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE text LIKE '%' || :query || '%'")
    suspend fun searchMessages(query: String): List<MessageEntity>
}

@Dao
interface NearbyUserDao {
    @Query("SELECT * FROM nearby_users ORDER BY distanceMeters ASC")
    fun getNearbyUsersFlow(): Flow<List<NearbyUserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNearbyUser(user: NearbyUserEntity)

    @Query("DELETE FROM nearby_users WHERE id = :id")
    suspend fun deleteNearbyUser(id: String)

    @Query("DELETE FROM nearby_users")
    suspend fun clearAllNearby()
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 'me'")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM user_profile WHERE id = 'me'")
    suspend fun getUserProfile(): UserProfileEntity?
}
