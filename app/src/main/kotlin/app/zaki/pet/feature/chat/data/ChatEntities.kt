package app.zaki.pet.feature.chat.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.zaki.pet.feature.chat.domain.ChatMessage
import app.zaki.pet.feature.chat.domain.ChatRole
import app.zaki.pet.feature.chat.domain.ChatSource

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val text: String,
    val createdAtMillis: Long,
    val source: String,
    val provider: String?,
    val reported: Boolean
) {
    fun toDomain(): ChatMessage = ChatMessage(
        id = id,
        role = ChatRole.entries.firstOrNull { entry -> entry.name == role } ?: ChatRole.ZAKI,
        text = text,
        createdAtMillis = createdAtMillis,
        source = ChatSource.entries.firstOrNull { entry -> entry.name == source } ?: ChatSource.CLASSIC_MODE,
        provider = provider,
        reported = reported
    )
}

@Entity(tableName = "ai_daily_usage")
data class AiDailyUsageEntity(@PrimaryKey val epochDay: Long, val smartChatCount: Int)
