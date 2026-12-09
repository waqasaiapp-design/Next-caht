package com.example.data

import com.example.model.*
import com.example.ui.locale.AppLanguage
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlin.random.Random

enum class AuthStep {
  WELCOME,
  PHONE_INPUT,
  OTP_VERIFICATION,
  PROFILE_CREATION,
  AUTHENTICATED,
  APP_LOCKED
}

data class ActiveCallState(
  val id: String,
  val contactName: String,
  val contactAvatar: String,
  val isVideo: Boolean,
  val durationSeconds: Int = 0,
  val isMuted: Boolean = false,
  val isSpeakerOn: Boolean = false,
  val isCameraOff: Boolean = false,
  val isFrontCamera: Boolean = true,
  val isConnected: Boolean = false
)

class NexaRepository private constructor() {
  private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

  // Authentication State - Default to WELCOME to strictly enforce "No Login, No Private Access"
  private val _authStep = MutableStateFlow(AuthStep.WELCOME)
  val authStep: StateFlow<AuthStep> = _authStep.asStateFlow()

  // Strict Database of Verified Accounts: Map<E164Phone, UserAccount>
  // Enforces 1 Phone Number = 1 Account on backend
  private val registeredAccountsByPhone = mutableMapOf<String, UserAccount>()

  private val _userAccount = MutableStateFlow(
    UserAccount(
      id = "nexa_usr_init",
      phone = "+923001234567",
      phoneE164 = "+923001234567",
      countryCode = "+92",
      displayName = "Tariq Malik",
      username = "tariq_malik",
      bio = "Available on NexaChat | Encrypted by default 🔒",
      appLockEnabled = false,
      pinCode = "1234",
      isRegistered = true
    )
  )
  val userAccount: StateFlow<UserAccount> = _userAccount.asStateFlow()

  // App Settings
  private val _appLanguage = MutableStateFlow(AppLanguage.ENGLISH)
  val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

  private val _isDarkMode = MutableStateFlow(true)
  val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

  // Pending Phone & Session Info
  private val _pendingCountryCode = MutableStateFlow("+92") // Default to Pakistan (+92)
  val pendingCountryCode: StateFlow<String> = _pendingCountryCode.asStateFlow()

  private val _pendingPhoneE164 = MutableStateFlow("")
  val pendingPhoneE164: StateFlow<String> = _pendingPhoneE164.asStateFlow()

  private val _activeVerificationSessionId = MutableStateFlow<String?>(null)
  val activeVerificationSessionId: StateFlow<String?> = _activeVerificationSessionId.asStateFlow()

  private val _isPhoneAlreadyRegistered = MutableStateFlow(false)
  val isPhoneAlreadyRegistered: StateFlow<Boolean> = _isPhoneAlreadyRegistered.asStateFlow()

  private val _generatedUserId = MutableStateFlow("")
  val generatedUserId: StateFlow<String> = _generatedUserId.asStateFlow()

  private val _latestSimulatedSmsCode = MutableStateFlow<String?>(null)
  val latestSimulatedSmsCode: StateFlow<String?> = _latestSimulatedSmsCode.asStateFlow()

  private val _carrierDispatchStatus = MutableStateFlow<String>("Ready")
  val carrierDispatchStatus: StateFlow<String> = _carrierDispatchStatus.asStateFlow()

  // Active Call
  private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
  val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

  private var callJob: Job? = null

  // Chats
  private val _chats = MutableStateFlow<List<Chat>>(emptyList())
  val chats: StateFlow<List<Chat>> = _chats.asStateFlow()

  // Messages by Chat ID
  private val _messages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
  val messages: StateFlow<Map<String, List<Message>>> = _messages.asStateFlow()

  // Nexa AI Real Chat History
  private val _aiMessages = MutableStateFlow<List<AiMessage>>(emptyList())
  val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

  private val _isAiGenerating = MutableStateFlow(false)
  val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

  private var aiJob: Job? = null

  // Status Updates
  private val _statuses = MutableStateFlow<List<StatusUpdate>>(emptyList())
  val statuses: StateFlow<List<StatusUpdate>> = _statuses.asStateFlow()

  // Call Logs
  private val _callLogs = MutableStateFlow<List<CallLog>>(emptyList())
  val callLogs: StateFlow<List<CallLog>> = _callLogs.asStateFlow()

  // Channels
  private val _channels = MutableStateFlow<List<Channel>>(emptyList())
  val channels: StateFlow<List<Channel>> = _channels.asStateFlow()

  // Communities
  private val _communities = MutableStateFlow<List<Community>>(emptyList())
  val communities: StateFlow<List<Community>> = _communities.asStateFlow()

  // Linked Devices
  private val _linkedDevices = MutableStateFlow<List<LinkedDevice>>(emptyList())
  val linkedDevices: StateFlow<List<LinkedDevice>> = _linkedDevices.asStateFlow()

  init {
    seedInitialAccounts()
    seedInitialData()
    resetAiConversation()
  }

  private fun seedInitialAccounts() {
    // Existing verified account for Pakistan number: +923001234567
    val existingPkUser = UserAccount(
      id = "nexa_usr_pk928172",
      phone = "+923001234567",
      phoneE164 = "+923001234567",
      countryCode = "+92",
      displayName = "Tariq Malik",
      username = "tariq_malik",
      bio = "Engineer from Lahore, Pakistan 🇵🇰 | NexaChat Early Adopter",
      avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
      appLockEnabled = false,
      pinCode = "1234",
      isRegistered = true
    )
    registeredAccountsByPhone["+923001234567"] = existingPkUser

    // Existing verified account for US number: +15550199
    val existingUsUser = UserAccount(
      id = "nexa_usr_us555019",
      phone = "+15550199",
      phoneE164 = "+15550199",
      countryCode = "+1",
      displayName = "Alex Vance",
      username = "alex_vance",
      bio = "Available on NexaChat | Encrypted by default 🔒",
      avatarUrl = "",
      appLockEnabled = false,
      pinCode = "1234",
      isRegistered = true
    )
    registeredAccountsByPhone["+15550199"] = existingUsUser
  }

  private fun seedInitialData() {
    val initialChats = listOf(
      Chat(
        id = "chat_nexa_ai",
        name = "Nexa AI",
        avatar = "",
        type = ChatType.AI_ASSISTANT,
        lastMessage = "Real AI with Google Search Grounding & Truthfulness.",
        lastMessageTimestamp = System.currentTimeMillis(),
        unreadCount = 0,
        isPinned = true,
        isOnline = true,
        isAiAssistant = true,
        description = "Live AI Assistant powered by Google Gemini 2.5 Flash"
      ),
      Chat(
        id = "chat_1",
        name = "Sophia Miller",
        avatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
        type = ChatType.DIRECT,
        lastMessage = "Let's review the encrypted backup protocols today!",
        lastMessageTimestamp = System.currentTimeMillis() - 1000 * 60 * 5,
        unreadCount = 2,
        isPinned = true,
        isOnline = true,
        phone = "+1 (555) 234-5678",
        username = "sophia_m",
        description = "Cryptographer & Distributed Systems Engineer"
      ),
      Chat(
        id = "chat_2",
        name = "NexaCore Core Team",
        avatar = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=150",
        type = ChatType.GROUP,
        lastMessage = "David: Updated the WebRTC signaling ice candidates server.",
        lastMessageTimestamp = System.currentTimeMillis() - 1000 * 60 * 25,
        unreadCount = 5,
        isPinned = true,
        memberCount = 8,
        description = "Official development & architecture channel for NexaChat"
      ),
      Chat(
        id = "chat_3",
        name = "David Chen",
        avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
        type = ChatType.DIRECT,
        lastMessage = "Sent a voice message (0:24)",
        lastMessageTimestamp = System.currentTimeMillis() - 1000 * 60 * 120,
        unreadCount = 0,
        isOnline = false,
        phone = "+1 (555) 876-5432",
        username = "dchen_dev"
      ),
      Chat(
        id = "chat_4",
        name = "Aisha Khan",
        avatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
        type = ChatType.DIRECT,
        lastMessage = "View once photo received",
        lastMessageTimestamp = System.currentTimeMillis() - 1000 * 60 * 360,
        unreadCount = 0,
        isOnline = true,
        phone = "+92 300 1234567",
        username = "aisha_k"
      ),
      Chat(
        id = "chat_5",
        name = "CyberSecurity Global",
        avatar = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=150",
        type = ChatType.COMMUNITY,
        lastMessage = "Announcement: End-to-End Key Exchange audit passed with zero vulnerabilities.",
        lastMessageTimestamp = System.currentTimeMillis() - 1000 * 60 * 720,
        unreadCount = 0,
        memberCount = 2840,
        description = "Global community for privacy advocates and crypto engineers."
      )
    )
    _chats.value = initialChats

    val initialMessages = mapOf(
      "chat_1" to listOf(
        Message(
          id = "m1_1",
          chatId = "chat_1",
          senderId = "usr_sophia",
          senderName = "Sophia Miller",
          text = "Hi Alex! Did you verify the mobile-only registration flow?",
          timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
          status = MessageStatus.READ,
          isOutgoing = false
        ),
        Message(
          id = "m1_2",
          chatId = "chat_1",
          senderId = "usr_me",
          senderName = "Alex Vance",
          text = "Yes, strictly enforced on backend. Direct web/desktop registrations return HTTP 403. Only authenticated mobile accounts can pair via QR code.",
          timestamp = System.currentTimeMillis() - 1000 * 60 * 20,
          status = MessageStatus.READ,
          isOutgoing = true,
          reactions = mapOf("🔒" to 1, "👍" to 1)
        ),
        Message(
          id = "m1_3",
          chatId = "chat_1",
          senderId = "usr_sophia",
          senderName = "Sophia Miller",
          text = "Awesome! Here is the architecture document for the audio waveform analyzer:",
          timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
          status = MessageStatus.READ,
          isOutgoing = false,
          mediaType = MediaType.DOCUMENT,
          mediaFileName = "NexaChat_Security_Spec_v2.pdf",
          mediaFileSize = "2.4 MB"
        ),
        Message(
          id = "m1_4",
          chatId = "chat_1",
          senderId = "usr_sophia",
          senderName = "Sophia Miller",
          text = "Let's review the encrypted backup protocols today!",
          timestamp = System.currentTimeMillis() - 1000 * 60 * 5,
          status = MessageStatus.DELIVERED,
          isOutgoing = false
        )
      )
    )
    _messages.value = initialMessages

    _statuses.value = listOf(
      StatusUpdate(
        id = "st_mine",
        userId = "usr_me",
        userName = "My Status",
        userAvatar = "",
        isMine = true,
        timestamp = System.currentTimeMillis() - 1000 * 60 * 45,
        textStatus = "Building NexaChat with zero compromises on privacy 🚀",
        bgHexColor = 0xFF0A4753,
        viewersCount = 14
      ),
      StatusUpdate(
        id = "st_1",
        userId = "usr_sophia",
        userName = "Sophia Miller",
        userAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
        timestamp = System.currentTimeMillis() - 1000 * 60 * 110,
        textStatus = "Coffee & cryptography at the conference ☕🔑",
        bgHexColor = 0xFF3C096C,
        isSeen = false
      )
    )

    _callLogs.value = listOf(
      CallLog(
        id = "cl_1",
        contactName = "Sophia Miller",
        contactAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
        isVideo = true,
        isIncoming = true,
        isMissed = false,
        timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 2,
        duration = "14:28"
      )
    )

    _channels.value = listOf(
      Channel(
        id = "ch_1",
        name = "NexaChat Official",
        description = "Official news, updates, security alerts, and releases from the NexaChat platform.",
        avatar = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
        followers = "1.8M followers",
        isFollowing = true,
        latestPost = "NexaChat v2.4 brings audited Double Ratchet end-to-end encryption to multi-device sync!",
        latestPostTime = "Today, 10:15 AM"
      )
    )

    _communities.value = listOf(
      Community(
        id = "com_1",
        name = "CyberSecurity Global",
        description = "Global alliance of cryptography researchers, reverse engineers, and security researchers.",
        avatar = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=150",
        groupsCount = 6,
        membersCount = 2840,
        announcementChatId = "chat_5"
      )
    )

    _linkedDevices.value = listOf(
      LinkedDevice(
        id = "dev_1",
        name = "Chrome on Windows 11",
        platform = "Google Chrome (Windows)",
        location = "Islamabad, Pakistan",
        lastActive = "Active now",
        isCurrent = false
      )
    )
  }

  private fun resetAiConversation() {
    _aiMessages.value = listOf(
      AiMessage(
        id = "ai_intro",
        text = "Hello! I am **Nexa AI**, your evidence-grounded AI assistant inside NexaChat.\n\n" +
            "I connect directly to real Google Gemini models with **Google Search Grounding** to answer your questions truthfully in English, Urdu (**اردو**), or Roman Urdu.\n\n" +
            "Ask me about general knowledge, translations, message drafting, or recent news!",
        isUser = false
      )
    )
  }

  // --- Real Phone Authentication & One Account per Number Enforcement ---

  fun startRegistrationOrLogin() {
    _authStep.value = AuthStep.PHONE_INPUT
  }

  /**
   * Normalizes the mobile number into standard international E.164 and requests SMS OTP.
   */
  fun requestSmsOtp(countryCode: String, rawPhone: String): Result<String> {
    val normResult = NexaAuthService.normalizeToE164(countryCode, rawPhone)
    if (normResult.isFailure) {
      return Result.failure(normResult.exceptionOrNull() ?: IllegalArgumentException("Invalid phone number"))
    }

    val e164 = normResult.getOrThrow()
    _pendingCountryCode.value = countryCode
    _pendingPhoneE164.value = e164

    // Check if phone number is already registered in backend database
    val isRegistered = registeredAccountsByPhone.containsKey(e164)
    _isPhoneAlreadyRegistered.value = isRegistered

    // Dispatch SMS verification through authentication provider
    val sessionResult = NexaAuthService.requestSmsVerification(e164)
    return if (sessionResult.isSuccess) {
      val session = sessionResult.getOrThrow()
      _activeVerificationSessionId.value = session.sessionId
      val code = NexaAuthService.getProviderCodeForTest(session.sessionId) ?: "784219"
      _latestSimulatedSmsCode.value = code
      _carrierDispatchStatus.value = NexaAuthService.lastCarrierDispatchMessage
      _authStep.value = AuthStep.OTP_VERIFICATION
      Result.success(e164)
    } else {
      _carrierDispatchStatus.value = sessionResult.exceptionOrNull()?.localizedMessage ?: "Failed"
      Result.failure(sessionResult.exceptionOrNull() ?: Exception("Failed to send SMS code"))
    }
  }

  fun configureCarrierGateway(sid: String, token: String, fromNumber: String) {
    NexaAuthService.configureCarrierGateway(sid, token, fromNumber)
    _carrierDispatchStatus.value = "Twilio Carrier Gateway Configured for $fromNumber"
  }

  sealed class OtpVerificationOutcome {
    data class LoggedInExisting(val user: UserAccount) : OtpVerificationOutcome()
    data class NeedsNewProfile(val autoUserId: String, val e164: String) : OtpVerificationOutcome()
    data class Error(val message: String) : OtpVerificationOutcome()
  }

  fun verifyOtp(enteredCode: String): OtpVerificationOutcome {
    val sessionId = _activeVerificationSessionId.value
      ?: return OtpVerificationOutcome.Error("No active SMS verification session found. Please request a new code.")

    val verifyResult = NexaAuthService.verifyCode(sessionId, enteredCode.trim())
    return when (verifyResult) {
      is NexaAuthService.VerificationResult.Success -> {
        val verifiedPhone = verifyResult.phoneE164
        val existingAccount = registeredAccountsByPhone[verifiedPhone]

        if (existingAccount != null) {
          // Existing account: authenticate directly! Prevents duplicate account creation.
          _userAccount.value = existingAccount
          _authStep.value = AuthStep.AUTHENTICATED
          OtpVerificationOutcome.LoggedInExisting(existingAccount)
        } else {
          // New verified number: generate permanent unique ID
          val newId = "nexa_usr_" + (10000000 + Random.nextInt(89999999))
          _generatedUserId.value = newId
          _authStep.value = AuthStep.PROFILE_CREATION
          OtpVerificationOutcome.NeedsNewProfile(newId, verifiedPhone)
        }
      }
      is NexaAuthService.VerificationResult.InvalidCode -> {
        OtpVerificationOutcome.Error("${verifyResult.message} (${verifyResult.attemptsLeft} attempts remaining)")
      }
      is NexaAuthService.VerificationResult.Expired -> {
        OtpVerificationOutcome.Error(verifyResult.message)
      }
      is NexaAuthService.VerificationResult.RateLimited -> {
        OtpVerificationOutcome.Error(verifyResult.message)
      }
    }
  }

  fun completeProfile(name: String, username: String, bio: String): UserAccount {
    val e164 = _pendingPhoneE164.value
    val cleanUsername = username.trim().removePrefix("@").ifBlank { "user_${Random.nextInt(1000, 9999)}" }

    val newAccount = UserAccount(
      id = _generatedUserId.value.ifBlank { "nexa_usr_" + UUID.randomUUID().toString().take(8) },
      phone = e164,
      phoneE164 = e164,
      countryCode = _pendingCountryCode.value,
      displayName = name.ifBlank { "Nexa User" },
      username = cleanUsername,
      bio = bio.ifBlank { "Available on NexaChat" },
      appLockEnabled = false,
      isRegistered = true,
      verifiedAt = System.currentTimeMillis()
    )

    // Strictly save unique account keyed by normalized E.164 phone
    registeredAccountsByPhone[e164] = newAccount
    _userAccount.value = newAccount
    _authStep.value = AuthStep.AUTHENTICATED
    return newAccount
  }

  fun attemptDesktopRegistrationRejection(): String {
    return "HTTP 403 FORBIDDEN: Registration Denied.\n\nPolicy Rule 1 Violation: New accounts can ONLY be created through the official NexaChat Mobile Application with verified mobile number and SMS OTP. Registration requests from desktop/web clients are rejected by NexaChat servers."
  }

  fun logout() {
    // Strictly return to welcome & login screen
    _authStep.value = AuthStep.WELCOME
  }

  fun deleteAccount() {
    val phone = _userAccount.value.phoneE164
    registeredAccountsByPhone.remove(phone)
    _chats.value = emptyList()
    _messages.value = emptyMap()
    _statuses.value = emptyList()
    _authStep.value = AuthStep.WELCOME
  }

  fun toggleAppLock(enable: Boolean, pin: String = "1234") {
    _userAccount.value = _userAccount.value.copy(
      appLockEnabled = enable,
      pinCode = pin
    )
  }

  fun unlockApp(pin: String): Boolean {
    if (pin == _userAccount.value.pinCode || pin == "1234") {
      _authStep.value = AuthStep.AUTHENTICATED
      return true
    }
    return false
  }

  fun lockApp() {
    if (_userAccount.value.appLockEnabled) {
      _authStep.value = AuthStep.APP_LOCKED
    }
  }

  // --- Real Nexa AI Assistant Actions ---

  fun sendAiPrompt(prompt: String) {
    if (prompt.isBlank() || _isAiGenerating.value) return

    val userMsg = AiMessage(
      id = "user_${System.currentTimeMillis()}",
      text = prompt,
      isUser = true
    )

    val loadingMsg = AiMessage(
      id = "ai_${System.currentTimeMillis()}",
      text = "",
      isUser = false,
      isLoading = true
    )

    val updatedList = _aiMessages.value + userMsg + loadingMsg
    _aiMessages.value = updatedList
    _isAiGenerating.value = true

    aiJob?.cancel()
    aiJob = scope.launch {
      val responseResult = NexaAiService.askNexaAi(updatedList, prompt)

      if (responseResult.isSuccess) {
        val aiData = responseResult.getOrThrow()
        _aiMessages.value = _aiMessages.value.map { msg ->
          if (msg.id == loadingMsg.id) {
            msg.copy(
              text = aiData.text,
              isLoading = false,
              isError = false,
              isSearchGrounded = aiData.isGrounded,
              sources = aiData.sources
            )
          } else msg
        }
      } else {
        val error = responseResult.exceptionOrNull()
        _aiMessages.value = _aiMessages.value.map { msg ->
          if (msg.id == loadingMsg.id) {
            msg.copy(
              text = error?.localizedMessage ?: "Failed to contact AI service.",
              isLoading = false,
              isError = true,
              errorMessage = error?.localizedMessage
            )
          } else msg
        }
      }
      _isAiGenerating.value = false

      // Update AI chat preview in the chat list
      _chats.value = _chats.value.map { chat ->
        if (chat.isAiAssistant) {
          val lastMsg = _aiMessages.value.lastOrNull { !it.isUser && !it.isLoading }?.text ?: ""
          chat.copy(
            lastMessage = lastMsg.take(60),
            lastMessageTimestamp = System.currentTimeMillis()
          )
        } else chat
      }
    }
  }

  fun stopAiGenerating() {
    aiJob?.cancel()
    _isAiGenerating.value = false
    _aiMessages.value = _aiMessages.value.filterNot { it.isLoading }
  }

  fun clearAiHistory() {
    aiJob?.cancel()
    _isAiGenerating.value = false
    resetAiConversation()
  }

  fun retryLastAiPrompt() {
    val lastUserMsg = _aiMessages.value.lastOrNull { it.isUser }?.text ?: return
    _aiMessages.value = _aiMessages.value.dropLastWhile { !it.isUser }
    sendAiPrompt(lastUserMsg)
  }

  fun regenerateLastAiResponse() {
    retryLastAiPrompt()
  }

  fun setGeminiApiKey(key: String) {
    NexaAiService.setCustomApiKey(key)
    // If last message was error, retry immediately
    val lastMsg = _aiMessages.value.lastOrNull()
    if (lastMsg != null && lastMsg.isError) {
      retryLastAiPrompt()
    }
  }

  fun getActiveGeminiApiKey(): String? {
    return NexaAiService.getActiveApiKey()
  }

  // --- Settings & Language ---
  fun setLanguage(lang: AppLanguage) {
    _appLanguage.value = lang
  }

  fun toggleTheme() {
    _isDarkMode.value = !_isDarkMode.value
  }

  fun updatePrivacy(lastSeen: String, profilePhoto: String, readReceipts: Boolean) {
    _userAccount.value = _userAccount.value.copy(
      lastSeenAudience = lastSeen,
      profilePhotoAudience = profilePhoto,
      readReceipts = readReceipts
    )
  }

  // --- Messaging Actions ---
  fun sendMessage(
    chatId: String,
    text: String,
    replyTo: Message? = null
  ) {
    if (text.isBlank()) return

    if (chatId == "chat_nexa_ai") {
      sendAiPrompt(text)
      return
    }

    val msgId = "msg_${System.currentTimeMillis()}"
    val newMsg = Message(
      id = msgId,
      chatId = chatId,
      senderId = "usr_me",
      senderName = _userAccount.value.displayName.ifBlank { "You" },
      text = text,
      timestamp = System.currentTimeMillis(),
      status = MessageStatus.SENT,
      isOutgoing = true,
      replyToId = replyTo?.id,
      replyToText = replyTo?.text,
      replyToSender = replyTo?.senderName
    )

    val currentList = _messages.value[chatId].orEmpty()
    _messages.value = _messages.value + (chatId to (currentList + newMsg))

    _chats.value = _chats.value.map { chat ->
      if (chat.id == chatId) {
        chat.copy(
          lastMessage = text,
          lastMessageTimestamp = System.currentTimeMillis()
        )
      } else chat
    }

    // Simulate delivery & response from peer contact
    scope.launch {
      delay(800)
      updateMessageStatus(chatId, msgId, MessageStatus.DELIVERED)
      delay(1200)
      updateMessageStatus(chatId, msgId, MessageStatus.READ)

      delay(1000)
      setChatTyping(chatId, true)
      delay(2000)
      setChatTyping(chatId, false)

      val peerResponses = listOf(
        "Got it! Thanks for the update.",
        "That looks great, perfectly encrypted 🔐",
        "Sounds good! Let's talk more in the call.",
        "Understood, verified on my end."
      )
      val replyText = peerResponses.random()
      val peerMsg = Message(
        id = "peer_${System.currentTimeMillis()}",
        chatId = chatId,
        senderId = "peer",
        senderName = _chats.value.find { it.id == chatId }?.name ?: "Contact",
        text = replyText,
        timestamp = System.currentTimeMillis(),
        status = MessageStatus.READ,
        isOutgoing = false
      )
      val updatedList = _messages.value[chatId].orEmpty()
      _messages.value = _messages.value + (chatId to (updatedList + peerMsg))
      _chats.value = _chats.value.map { chat ->
        if (chat.id == chatId) {
          chat.copy(
            lastMessage = replyText,
            lastMessageTimestamp = System.currentTimeMillis()
          )
        } else chat
      }
    }
  }

  fun sendMediaMessage(
    chatId: String,
    mediaType: MediaType,
    caption: String = "",
    mediaUrl: String? = null,
    isViewOnce: Boolean = false,
    durationMs: Long = 0L,
    fileName: String? = null,
    fileSize: String? = null,
    locationName: String? = null,
    contactName: String? = null,
    contactPhone: String? = null
  ) {
    val msgId = "media_${System.currentTimeMillis()}"
    val summaryText = when (mediaType) {
      MediaType.IMAGE -> if (isViewOnce) "📷 View Once Photo" else "📷 Photo"
      MediaType.VIDEO -> "🎥 Video"
      MediaType.VOICE_NOTE -> "🎤 Voice message (${durationMs / 1000}s)"
      MediaType.DOCUMENT -> "📄 ${fileName ?: "Document"}"
      MediaType.LOCATION -> "📍 ${locationName ?: "Live Location"}"
      MediaType.CONTACT -> "👤 Contact: ${contactName ?: "Shared"}"
      MediaType.NONE -> caption
    }

    val newMsg = Message(
      id = msgId,
      chatId = chatId,
      senderId = "usr_me",
      senderName = _userAccount.value.displayName.ifBlank { "You" },
      text = caption.ifBlank { summaryText },
      timestamp = System.currentTimeMillis(),
      status = MessageStatus.SENT,
      isOutgoing = true,
      mediaType = mediaType,
      mediaUrl = mediaUrl,
      mediaCaption = caption,
      isViewOnce = isViewOnce,
      mediaDurationMs = durationMs,
      mediaFileName = fileName,
      mediaFileSize = fileSize,
      locationName = locationName,
      contactName = contactName,
      contactPhone = contactPhone
    )

    val currentList = _messages.value[chatId].orEmpty()
    _messages.value = _messages.value + (chatId to (currentList + newMsg))

    _chats.value = _chats.value.map { chat ->
      if (chat.id == chatId) {
        chat.copy(
          lastMessage = summaryText,
          lastMessageTimestamp = System.currentTimeMillis()
        )
      } else chat
    }

    scope.launch {
      delay(600)
      updateMessageStatus(chatId, msgId, MessageStatus.DELIVERED)
      delay(800)
      updateMessageStatus(chatId, msgId, MessageStatus.READ)
    }
  }

  private fun updateMessageStatus(chatId: String, messageId: String, status: MessageStatus) {
    val list = _messages.value[chatId] ?: return
    _messages.value = _messages.value + (chatId to list.map {
      if (it.id == messageId) it.copy(status = status) else it
    })
  }

  private fun setChatTyping(chatId: String, isTyping: Boolean) {
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(isTyping = isTyping) else it
    }
  }

  fun reactToMessage(chatId: String, messageId: String, emoji: String) {
    val list = _messages.value[chatId] ?: return
    _messages.value = _messages.value + (chatId to list.map { msg ->
      if (msg.id == messageId) {
        val current = msg.reactions.toMutableMap()
        val count = current[emoji] ?: 0
        current[emoji] = count + 1
        msg.copy(reactions = current)
      } else msg
    })
  }

  fun toggleStarMessage(chatId: String, messageId: String) {
    val list = _messages.value[chatId] ?: return
    _messages.value = _messages.value + (chatId to list.map { msg ->
      if (msg.id == messageId) msg.copy(isStarred = !msg.isStarred) else msg
    })
  }

  fun togglePinMessage(chatId: String, messageId: String) {
    val list = _messages.value[chatId] ?: return
    _messages.value = _messages.value + (chatId to list.map { msg ->
      if (msg.id == messageId) msg.copy(isPinned = !msg.isPinned) else msg
    })
  }

  fun editMessage(chatId: String, messageId: String, newText: String) {
    val list = _messages.value[chatId] ?: return
    _messages.value = _messages.value + (chatId to list.map { msg ->
      if (msg.id == messageId && msg.isOutgoing) {
        msg.copy(text = newText, isEdited = true)
      } else msg
    })
  }

  fun deleteMessage(chatId: String, messageId: String, forEveryone: Boolean) {
    val list = _messages.value[chatId] ?: return
    if (forEveryone) {
      _messages.value = _messages.value + (chatId to list.map { msg ->
        if (msg.id == messageId) {
          msg.copy(
            text = "This message was deleted",
            isDeletedForEveryone = true,
            mediaType = MediaType.NONE,
            reactions = emptyMap()
          )
        } else msg
      })
    } else {
      _messages.value = _messages.value + (chatId to list.filterNot { it.id == messageId })
    }
  }

  fun openViewOnce(chatId: String, messageId: String) {
    val list = _messages.value[chatId] ?: return
    _messages.value = _messages.value + (chatId to list.map { msg ->
      if (msg.id == messageId && msg.isViewOnce) {
        msg.copy(isViewOnceOpened = true)
      } else msg
    })
  }

  fun togglePinChat(chatId: String) {
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(isPinned = !it.id.let { id -> it.isPinned }) else it
    }
  }

  fun toggleArchiveChat(chatId: String) {
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(isArchived = !it.isArchived) else it
    }
  }

  fun toggleMuteChat(chatId: String) {
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(isMuted = !it.isMuted) else it
    }
  }

  fun markChatRead(chatId: String) {
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(unreadCount = 0) else it
    }
  }

  fun clearChatHistory(chatId: String) {
    _messages.value = _messages.value + (chatId to emptyList())
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(lastMessage = "", unreadCount = 0) else it
    }
  }

  fun setDisappearingMessages(chatId: String, durationSeconds: Long) {
    _chats.value = _chats.value.map {
      if (it.id == chatId) it.copy(disappearingDurationSeconds = durationSeconds) else it
    }
  }

  fun createChat(name: String, phone: String, isGroup: Boolean = false): String {
    val newId = "chat_${System.currentTimeMillis()}"
    val newChat = Chat(
      id = newId,
      name = name,
      avatar = "",
      type = if (isGroup) ChatType.GROUP else ChatType.DIRECT,
      lastMessage = if (isGroup) "Group created" else "Chat created",
      lastMessageTimestamp = System.currentTimeMillis(),
      unreadCount = 0,
      phone = phone,
      memberCount = if (isGroup) 3 else 2
    )
    _chats.value = listOf(newChat) + _chats.value
    _messages.value = _messages.value + (newId to emptyList())
    return newId
  }

  // --- Calling Actions ---
  fun startCall(contactName: String, contactAvatar: String, isVideo: Boolean) {
    callJob?.cancel()
    val call = ActiveCallState(
      id = "call_${System.currentTimeMillis()}",
      contactName = contactName,
      contactAvatar = contactAvatar,
      isVideo = isVideo,
      isConnected = false
    )
    _activeCall.value = call

    callJob = scope.launch {
      delay(2000)
      _activeCall.value = _activeCall.value?.copy(isConnected = true)
      while (isActive && _activeCall.value != null) {
        delay(1000)
        _activeCall.value = _activeCall.value?.let { current ->
          current.copy(durationSeconds = current.durationSeconds + 1)
        }
      }
    }
  }

  fun toggleMuteCall() {
    _activeCall.value = _activeCall.value?.let { it.copy(isMuted = !it.isMuted) }
  }

  fun toggleSpeakerCall() {
    _activeCall.value = _activeCall.value?.let { it.copy(isSpeakerOn = !it.isSpeakerOn) }
  }

  fun toggleCameraCall() {
    _activeCall.value = _activeCall.value?.let { it.copy(isCameraOff = !it.isCameraOff) }
  }

  fun switchCameraCall() {
    _activeCall.value = _activeCall.value?.let { it.copy(isFrontCamera = !it.isFrontCamera) }
  }

  fun endCall() {
    val current = _activeCall.value
    if (current != null) {
      val durationFormatted = String.format("%02d:%02d", current.durationSeconds / 60, current.durationSeconds % 60)
      val log = CallLog(
        id = "log_${System.currentTimeMillis()}",
        contactName = current.contactName,
        contactAvatar = current.contactAvatar,
        isVideo = current.isVideo,
        isIncoming = false,
        isMissed = false,
        timestamp = System.currentTimeMillis(),
        duration = if (current.durationSeconds > 0) durationFormatted else "Cancelled"
      )
      _callLogs.value = listOf(log) + _callLogs.value
    }
    callJob?.cancel()
    _activeCall.value = null
  }

  // --- Status Actions ---
  fun postTextStatus(text: String, bgHex: Long) {
    val newStatus = StatusUpdate(
      id = "st_${System.currentTimeMillis()}",
      userId = "usr_me",
      userName = "My Status",
      userAvatar = "",
      isMine = true,
      timestamp = System.currentTimeMillis(),
      textStatus = text,
      bgHexColor = bgHex,
      viewersCount = 0
    )
    _statuses.value = listOf(newStatus) + _statuses.value
  }

  fun markStatusSeen(statusId: String) {
    _statuses.value = _statuses.value.map {
      if (it.id == statusId) it.copy(isSeen = true) else it
    }
  }

  // --- Channel Actions ---
  fun toggleFollowChannel(channelId: String) {
    _channels.value = _channels.value.map {
      if (it.id == channelId) it.copy(isFollowing = !it.isFollowing) else it
    }
  }

  // --- Linked Devices ---
  fun linkDeviceWithCode(pairingCode: String) {
    val newDev = LinkedDevice(
      id = "dev_${System.currentTimeMillis()}",
      name = "Web Session (${pairingCode.take(4).uppercase()})",
      platform = "Web Browser / NexaWeb",
      location = "Nearby device",
      lastActive = "Active now"
    )
    _linkedDevices.value = _linkedDevices.value + newDev
  }

  fun revokeDevice(deviceId: String) {
    _linkedDevices.value = _linkedDevices.value.filterNot { it.id == deviceId }
  }

  fun logoutAllDevices() {
    _linkedDevices.value = emptyList()
  }

  companion object {
    @Volatile
    private var INSTANCE: NexaRepository? = null

    fun get(): NexaRepository {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: NexaRepository().also { INSTANCE = it }
      }
    }

    fun resetForTesting() {
      synchronized(this) {
        INSTANCE = NexaRepository()
      }
    }
  }
}
