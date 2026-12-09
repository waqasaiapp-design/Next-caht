package com.example.model

enum class MessageStatus {
  SENDING,
  SENT,
  DELIVERED,
  READ
}

enum class MediaType {
  NONE,
  IMAGE,
  VIDEO,
  VOICE_NOTE,
  DOCUMENT,
  LOCATION,
  CONTACT
}

enum class ChatType {
  DIRECT,
  GROUP,
  COMMUNITY,
  CHANNEL,
  AI_ASSISTANT
}

data class GroundingSource(
  val title: String,
  val url: String
)

data class AiMessage(
  val id: String,
  val text: String,
  val isUser: Boolean,
  val timestamp: Long = System.currentTimeMillis(),
  val isLoading: Boolean = false,
  val isError: Boolean = false,
  val errorMessage: String? = null,
  val isSearchGrounded: Boolean = false,
  val sources: List<GroundingSource> = emptyList()
)

data class Message(
  val id: String,
  val chatId: String,
  val senderId: String,
  val senderName: String,
  val text: String,
  val timestamp: Long,
  val status: MessageStatus = MessageStatus.SENT,
  val isOutgoing: Boolean = false,
  val replyToId: String? = null,
  val replyToText: String? = null,
  val replyToSender: String? = null,
  val isStarred: Boolean = false,
  val isPinned: Boolean = false,
  val isEdited: Boolean = false,
  val isDeletedForEveryone: Boolean = false,
  val reactions: Map<String, Int> = emptyMap(),
  val mediaType: MediaType = MediaType.NONE,
  val mediaUrl: String? = null,
  val mediaCaption: String? = null,
  val mediaDurationMs: Long = 0L,
  val mediaFileName: String? = null,
  val mediaFileSize: String? = null,
  val isViewOnce: Boolean = false,
  val isViewOnceOpened: Boolean = false,
  val locationName: String? = null,
  val contactName: String? = null,
  val contactPhone: String? = null
)

data class Chat(
  val id: String,
  val name: String,
  val avatar: String,
  val type: ChatType = ChatType.DIRECT,
  val lastMessage: String,
  val lastMessageTimestamp: Long,
  val unreadCount: Int = 0,
  val isPinned: Boolean = false,
  val isArchived: Boolean = false,
  val isMuted: Boolean = false,
  val isOnline: Boolean = false,
  val isTyping: Boolean = false,
  val disappearingDurationSeconds: Long = 0L,
  val memberCount: Int = 2,
  val description: String = "",
  val phone: String = "",
  val username: String = "",
  val isAiAssistant: Boolean = false
)

data class StatusUpdate(
  val id: String,
  val userId: String,
  val userName: String,
  val userAvatar: String,
  val isMine: Boolean = false,
  val timestamp: Long,
  val mediaUrl: String? = null,
  val textStatus: String? = null,
  val bgHexColor: Long = 0xFF0A4753,
  val viewersCount: Int = 0,
  val isSeen: Boolean = false
)

data class CallLog(
  val id: String,
  val contactName: String,
  val contactAvatar: String,
  val isVideo: Boolean,
  val isIncoming: Boolean,
  val isMissed: Boolean,
  val timestamp: Long,
  val duration: String
)

data class LinkedDevice(
  val id: String,
  val name: String,
  val platform: String,
  val location: String,
  val lastActive: String,
  val isCurrent: Boolean = false
)

data class Community(
  val id: String,
  val name: String,
  val description: String,
  val avatar: String,
  val groupsCount: Int,
  val membersCount: Int,
  val announcementChatId: String
)

data class Channel(
  val id: String,
  val name: String,
  val description: String,
  val avatar: String,
  val followers: String,
  val isVerified: Boolean = true,
  val isFollowing: Boolean = false,
  val latestPost: String,
  val latestPostTime: String
)

data class UserAccount(
  val id: String = "nexa_usr_init",
  val phone: String = "+923001234567",
  val phoneE164: String = "+923001234567",
  val countryCode: String = "+92",
  val displayName: String = "Tariq Malik",
  val username: String = "tariq_malik",
  val bio: String = "Available on NexaChat | Encrypted by default 🔒",
  val avatarUrl: String = "",
  val pinCode: String = "1234",
  val appLockEnabled: Boolean = false,
  val readReceipts: Boolean = true,
  val lastSeenAudience: String = "Everyone",
  val profilePhotoAudience: String = "Everyone",
  val statusAudience: String = "My Contacts",
  val twoStepVerification: Boolean = true,
  val isRegistered: Boolean = true,
  val verifiedAt: Long = System.currentTimeMillis()
)
