package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.NexaRepository
import com.example.model.MediaType
import com.example.model.Message
import com.example.ui.components.AttachmentSheet
import com.example.ui.components.MessageActionModal
import com.example.ui.components.MessageBubble
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatConversationScreen(
  chatId: String,
  repository: NexaRepository,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val coroutineScope = rememberCoroutineScope()

  val chats by repository.chats.collectAsState()
  val allMessages by repository.messages.collectAsState()
  val chat = chats.find { it.id == chatId }
  val messageList = allMessages[chatId].orEmpty()

  val listState = rememberLazyListState()

  var inputText by remember { mutableStateOf("") }
  var replyingToMessage by remember { mutableStateOf<Message?>(null) }
  var selectedMessageForAction by remember { mutableStateOf<Message?>(null) }
  var showAttachmentSheet by remember { mutableStateOf(false) }
  var showMoreMenu by remember { mutableStateOf(false) }
  var showDisappearingDialog by remember { mutableStateOf(false) }
  var showViewOnceDialog by remember { mutableStateOf<Message?>(null) }
  var editingMessage by remember { mutableStateOf<Message?>(null) }
  var editTextFieldValue by remember { mutableStateOf("") }

  // Audio recording simulation state
  var isRecordingVoiceNote by remember { mutableStateOf(false) }
  var recordingSeconds by remember { mutableIntStateOf(0) }

  LaunchedEffect(isRecordingVoiceNote) {
    if (isRecordingVoiceNote) {
      recordingSeconds = 0
      while (isActive && isRecordingVoiceNote) {
        delay(1000)
        recordingSeconds++
      }
    }
  }

  // Scroll to bottom when message list changes
  LaunchedEffect(messageList.size) {
    if (messageList.isNotEmpty()) {
      listState.animateScrollToItem(messageList.size - 1)
    }
  }

  val pinnedMessage = messageList.find { it.isPinned }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { /* view contact info */ }
          ) {
            Box(modifier = Modifier.size(40.dp)) {
              if (chat?.avatar?.isNotBlank() == true) {
                AsyncImage(
                  model = chat.avatar,
                  contentDescription = chat.name,
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NexaCyanDark, NexaPurpleDark))),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = chat?.name?.take(1) ?: "N",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
              if (chat?.isOnline == true) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(NexaGreen)
                    .border(1.5.dp, NexaNavySurface, CircleShape)
                    .align(Alignment.BottomEnd)
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Text(
                text = chat?.name ?: "Chat",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1
              )
              Text(
                text = when {
                  chat?.isTyping == true -> "typing..."
                  chat?.isOnline == true -> "online"
                  else -> "End-to-End Encrypted"
                },
                fontSize = 11.sp,
                color = if (chat?.isTyping == true) NexaCyan else NexaTextSecondary
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White
            )
          }
        },
        actions = {
          // Voice Call Action
          IconButton(
            onClick = {
              repository.startCall(chat?.name ?: "Contact", chat?.avatar ?: "", false)
            },
            modifier = Modifier.testTag("action_voice_call")
          ) {
            Icon(
              imageVector = Icons.Default.Call,
              contentDescription = "Voice Call",
              tint = NexaCyan
            )
          }

          // Video Call Action
          IconButton(
            onClick = {
              repository.startCall(chat?.name ?: "Contact", chat?.avatar ?: "", true)
            },
            modifier = Modifier.testTag("action_video_call")
          ) {
            Icon(
              imageVector = Icons.Default.Videocam,
              contentDescription = "Video Call",
              tint = NexaCyan
            )
          }

          // More Options Menu
          Box {
            IconButton(onClick = { showMoreMenu = true }) {
              Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More Options",
                tint = Color.White
              )
            }
            DropdownMenu(
              expanded = showMoreMenu,
              onDismissRequest = { showMoreMenu = false },
              modifier = Modifier.background(NexaNavyCard)
            ) {
              DropdownMenuItem(
                text = { Text("Disappearing Messages", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.Timer, null, tint = NexaCyan) },
                onClick = {
                  showMoreMenu = false
                  showDisappearingDialog = true
                }
              )
              DropdownMenuItem(
                text = { Text("Clear Chat History", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.DeleteSweep, null, tint = NexaRose) },
                onClick = {
                  showMoreMenu = false
                  repository.clearChatHistory(chatId)
                }
              )
              DropdownMenuItem(
                text = { Text("Mute Notifications", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.NotificationsOff, null, tint = Color.White) },
                onClick = {
                  showMoreMenu = false
                  repository.toggleMuteChat(chatId)
                }
              )
              DropdownMenuItem(
                text = { Text("Block Contact", color = NexaRose) },
                leadingIcon = { Icon(Icons.Default.Block, null, tint = NexaRose) },
                onClick = {
                  showMoreMenu = false
                  Toast.makeText(context, "Contact Blocked", Toast.LENGTH_SHORT).show()
                }
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = NexaNavySurface)
      )
    },
    containerColor = NexaNavyDark,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      // Pinned message banner if active
      if (pinnedMessage != null) {
        Surface(
          color = NexaNavySurfaceVariant,
          border = androidx.compose.foundation.BorderStroke(0.5.dp, NexaCyan.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.PushPin,
              contentDescription = null,
              tint = NexaCyan,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Pinned: ${pinnedMessage.senderName}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = NexaCyan
              )
              Text(
                text = pinnedMessage.text,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1
              )
            }
            IconButton(
              onClick = { repository.togglePinMessage(chatId, pinnedMessage.id) },
              modifier = Modifier.size(24.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Unpin",
                tint = NexaTextSecondary,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      // Chat Messages LazyColumn
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
      ) {
        // Top Security Shield Notice
        item {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF131D2A),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 8.dp)
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Encrypted",
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Messages and calls are end-to-end encrypted. No one outside of this chat, not even NexaChat, can read or listen to them.",
                fontSize = 11.sp,
                color = Color(0xFFFDE68A),
                lineHeight = 15.sp
              )
            }
          }
        }

        items(messageList, key = { it.id }) { msg ->
          MessageBubble(
            message = msg,
            onLongClick = { selectedMessageForAction = msg },
            onOpenViewOnce = { showViewOnceDialog = msg }
          )
        }
      }

      // Replying-to Preview Bar
      if (replyingToMessage != null) {
        Surface(
          color = NexaNavySurfaceVariant,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .width(3.dp)
                .height(32.dp)
                .background(NexaCyan)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Replying to ${replyingToMessage?.senderName}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = NexaCyan
              )
              Text(
                text = replyingToMessage?.text ?: "",
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1
              )
            }
            IconButton(
              onClick = { replyingToMessage = null },
              modifier = Modifier.size(24.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Cancel reply",
                tint = NexaTextSecondary,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      // Bottom Composer Row
      if (isRecordingVoiceNote) {
        // Voice Note Recording In-Progress Banner
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(NexaNavySurface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(12.dp)
              .clip(CircleShape)
              .background(NexaRose)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = String.format("%02d:%02d", recordingSeconds / 60, recordingSeconds % 60),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
          Spacer(modifier = Modifier.weight(1f))
          TextButton(
            onClick = {
              isRecordingVoiceNote = false
              recordingSeconds = 0
            }
          ) {
            Text("Cancel", color = NexaRose)
          }
          IconButton(
            onClick = {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.VOICE_NOTE,
                durationMs = (recordingSeconds * 1000L).coerceAtLeast(3000L)
              )
              isRecordingVoiceNote = false
              recordingSeconds = 0
            }
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(NexaCyan),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send Voice Note",
                tint = NexaNavyDark,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      } else {
        // Standard Text & Media Composer
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(NexaNavySurface)
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Emoji Button
          IconButton(
            onClick = {
              inputText += "😊"
            }
          ) {
            Icon(
              imageVector = Icons.Default.SentimentSatisfiedAlt,
              contentDescription = "Emojis",
              tint = NexaTextSecondary
            )
          }

          // Attachment Paperclip
          IconButton(
            onClick = { showAttachmentSheet = true },
            modifier = Modifier.testTag("btn_attachments")
          ) {
            Icon(
              imageVector = Icons.Default.AttachFile,
              contentDescription = "Attach",
              tint = NexaCyan
            )
          }

          // Text Field
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("Type a message...", color = NexaTextMuted, fontSize = 14.sp) },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Color.Transparent,
              unfocusedBorderColor = Color.Transparent,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedContainerColor = NexaNavySurfaceVariant,
              unfocusedContainerColor = NexaNavySurfaceVariant
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 44.dp, max = 120.dp)
              .testTag("chat_input_field")
          )

          Spacer(modifier = Modifier.width(6.dp))

          // Send or Voice Note Record button
          if (inputText.isNotBlank()) {
            IconButton(
              onClick = {
                val toSend = inputText
                inputText = ""
                val rep = replyingToMessage
                replyingToMessage = null
                repository.sendMessage(chatId, toSend, rep)
              },
              modifier = Modifier.testTag("btn_send_message")
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(NexaCyan),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send",
                  tint = NexaNavyDark,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          } else {
            IconButton(
              onClick = {
                isRecordingVoiceNote = true
              },
              modifier = Modifier.testTag("btn_record_voice_note")
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(NexaPurple),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Mic,
                  contentDescription = "Record Voice Note",
                  tint = Color.White,
                  modifier = Modifier.size(22.dp)
                )
              }
            }
          }
        }
      }
    }
  }

  // Attachment Sheet Modal
  if (showAttachmentSheet) {
    ModalBottomSheet(
      onDismissRequest = { showAttachmentSheet = false },
      containerColor = NexaNavySurface
    ) {
      AttachmentSheet(
        onSelectOption = { option ->
          when (option) {
            "document" -> {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.DOCUMENT,
                fileName = "Project_Whitepaper_Q4.pdf",
                fileSize = "3.8 MB"
              )
            }
            "camera", "gallery" -> {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.IMAGE,
                caption = "Shared photo from camera"
              )
            }
            "view_once" -> {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.IMAGE,
                caption = "Confidential biometric scan",
                isViewOnce = true
              )
            }
            "audio" -> {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.VOICE_NOTE,
                durationMs = 18000L
              )
            }
            "location" -> {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.LOCATION,
                locationName = "Live Location • 40.7128° N, 74.0060° W"
              )
            }
            "contact" -> {
              repository.sendMediaMessage(
                chatId = chatId,
                mediaType = MediaType.CONTACT,
                contactName = "Sarah Connor",
                contactPhone = "+1 555-0182"
              )
            }
          }
        },
        onDismiss = { showAttachmentSheet = false }
      )
    }
  }

  // Contextual Long-Press Message Modal
  if (selectedMessageForAction != null) {
    val msg = selectedMessageForAction!!
    ModalBottomSheet(
      onDismissRequest = { selectedMessageForAction = null },
      containerColor = Color.Transparent
    ) {
      MessageActionModal(
        message = msg,
        onReact = { emoji -> repository.reactToMessage(chatId, msg.id, emoji) },
        onReply = { replyingToMessage = msg },
        onStar = { repository.toggleStarMessage(chatId, msg.id) },
        onPin = { repository.togglePinMessage(chatId, msg.id) },
        onCopy = {
          clipboardManager.setText(AnnotatedString(msg.text))
          Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        },
        onEdit = {
          editTextFieldValue = msg.text
          editingMessage = msg
        },
        onDelete = { forEveryone ->
          repository.deleteMessage(chatId, msg.id, forEveryone)
        },
        onDismiss = { selectedMessageForAction = null }
      )
    }
  }

  // Edit Message Dialog
  if (editingMessage != null) {
    AlertDialog(
      onDismissRequest = { editingMessage = null },
      title = { Text("Edit Message", color = Color.White) },
      text = {
        OutlinedTextField(
          value = editTextFieldValue,
          onValueChange = { editTextFieldValue = it },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NexaCyan,
            unfocusedBorderColor = NexaNavyBorder,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
          ),
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(
          onClick = {
            repository.editMessage(chatId, editingMessage!!.id, editTextFieldValue)
            editingMessage = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Save", color = NexaNavyDark)
        }
      },
      dismissButton = {
        TextButton(onClick = { editingMessage = null }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }

  // Disappearing Messages Configuration Dialog
  if (showDisappearingDialog) {
    val durations = listOf(
      "Off" to 0L,
      "24 Hours" to 86400L,
      "7 Days" to 604800L,
      "90 Days" to 7776000L
    )
    AlertDialog(
      onDismissRequest = { showDisappearingDialog = false },
      title = { Text("Disappearing Messages", color = Color.White) },
      text = {
        Column {
          Text(
            text = "For more privacy and storage, new messages will disappear from this chat for everyone after the chosen period.",
            fontSize = 12.sp,
            color = NexaTextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
          )
          durations.forEach { (label, durationSec) ->
            val isSelected = chat?.disappearingDurationSeconds == durationSec
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  repository.setDisappearingMessages(chatId, durationSec)
                  showDisappearingDialog = false
                }
                .padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = isSelected,
                onClick = {
                  repository.setDisappearingMessages(chatId, durationSec)
                  showDisappearingDialog = false
                },
                colors = RadioButtonDefaults.colors(selectedColor = NexaCyan)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = label, color = Color.White, fontSize = 14.sp)
            }
          }
        }
      },
      confirmButton = {},
      containerColor = NexaNavyCard
    )
  }

  // View Once Photo Reveal Dialog
  if (showViewOnceDialog != null) {
    val vMsg = showViewOnceDialog!!
    AlertDialog(
      onDismissRequest = {
        repository.openViewOnce(chatId, vMsg.id)
        showViewOnceDialog = null
      },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Filter1,
            contentDescription = null,
            tint = NexaCyan
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("View Once Photo", color = Color.White)
        }
      },
      text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(200.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFF0C1929)),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                tint = NexaCyan,
                modifier = Modifier.size(54.dp)
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = vMsg.mediaCaption ?: "Encrypted View-Once Asset",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "This media will disappear after you close this viewer.",
            fontSize = 12.sp,
            color = NexaTextSecondary
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            repository.openViewOnce(chatId, vMsg.id)
            showViewOnceDialog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Done", color = NexaNavyDark)
        }
      },
      containerColor = NexaNavyCard
    )
  }
}
