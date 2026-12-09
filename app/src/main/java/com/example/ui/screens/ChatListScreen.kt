package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.NexaRepository
import com.example.model.Chat
import com.example.model.ChatType
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatListScreen(
  repository: NexaRepository,
  onOpenChat: (String) -> Unit,
  onOpenNewChatDialog: () -> Unit,
  modifier: Modifier = Modifier
) {
  val chats by repository.chats.collectAsState()
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf("All") }

  val filters = listOf("All", "Unread", "Groups", "Channels", "Archived")

  val filteredChats = remember(chats, searchQuery, selectedFilter) {
    chats.filter { chat ->
      val matchesSearch = chat.name.contains(searchQuery, ignoreCase = true) ||
          chat.lastMessage.contains(searchQuery, ignoreCase = true)
      val matchesFilter = when (selectedFilter) {
        "Unread" -> chat.unreadCount > 0
        "Groups" -> chat.type == ChatType.GROUP
        "Channels" -> chat.type == ChatType.CHANNEL
        "Archived" -> chat.isArchived
        else -> !chat.isArchived
      }
      matchesSearch && matchesFilter
    }
  }

  val pinnedChats = filteredChats.filter { it.isPinned }
  val regularChats = filteredChats.filterNot { it.isPinned }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = onOpenNewChatDialog,
        containerColor = NexaCyan,
        contentColor = NexaNavyDark,
        modifier = Modifier.testTag("fab_new_chat")
      ) {
        Icon(
          imageVector = Icons.Default.Chat,
          contentDescription = "New Chat",
          modifier = Modifier.size(24.dp)
        )
      }
    },
    containerColor = NexaNavyDark,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      // Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search chats, contacts, or messages...", color = NexaTextMuted, fontSize = 14.sp) },
        leadingIcon = {
          Icon(Icons.Default.Search, contentDescription = "Search", tint = NexaTextSecondary)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Close, contentDescription = "Clear", tint = NexaTextSecondary)
            }
          }
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = NexaCyan,
          unfocusedBorderColor = NexaNavyBorder,
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedContainerColor = NexaNavySurface,
          unfocusedContainerColor = NexaNavySurface
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .testTag("search_chats_input")
      )

      // Filter Chips Row
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(filters) { filter ->
          val isSelected = selectedFilter == filter
          FilterChip(
            selected = isSelected,
            onClick = { selectedFilter = filter },
            label = {
              Text(
                text = filter,
                color = if (isSelected) NexaNavyDark else NexaTextSecondary,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NexaCyan,
              containerColor = NexaNavySurfaceVariant
            ),
            border = FilterChipDefaults.filterChipBorder(
              borderColor = if (isSelected) NexaCyan else NexaNavyBorder,
              enabled = true,
              selected = isSelected
            )
          )
        }
      }

      // Chats List
      if (filteredChats.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.ChatBubbleOutline,
              contentDescription = null,
              tint = NexaTextMuted,
              modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No conversations found",
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 16.sp
            )
            Text(
              text = "Tap the + button to start a secure encrypted chat.",
              color = NexaTextSecondary,
              fontSize = 13.sp
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(vertical = 4.dp)
        ) {
          if (pinnedChats.isNotEmpty()) {
            item {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.PushPin,
                  contentDescription = null,
                  tint = NexaCyan,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "PINNED",
                  color = NexaCyan,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.sp
                )
              }
            }
            items(pinnedChats, key = { it.id }) { chat ->
              ChatItemRow(
                chat = chat,
                onClick = { onOpenChat(chat.id) },
                onTogglePin = { repository.togglePinChat(chat.id) },
                onToggleArchive = { repository.toggleArchiveChat(chat.id) },
                onToggleMute = { repository.toggleMuteChat(chat.id) },
                onMarkRead = { repository.markChatRead(chat.id) }
              )
            }
          }

          if (regularChats.isNotEmpty()) {
            if (pinnedChats.isNotEmpty()) {
              item {
                Text(
                  text = "ALL MESSAGES",
                  color = NexaTextMuted,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.sp,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
              }
            }
            items(regularChats, key = { it.id }) { chat ->
              ChatItemRow(
                chat = chat,
                onClick = { onOpenChat(chat.id) },
                onTogglePin = { repository.togglePinChat(chat.id) },
                onToggleArchive = { repository.toggleArchiveChat(chat.id) },
                onToggleMute = { repository.toggleMuteChat(chat.id) },
                onMarkRead = { repository.markChatRead(chat.id) }
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ChatItemRow(
  chat: Chat,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  onToggleArchive: () -> Unit,
  onToggleMute: () -> Unit,
  onMarkRead: () -> Unit
) {
  var showMenu by remember { mutableStateOf(false) }
  val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
  val formattedTime = remember(chat.lastMessageTimestamp) { timeFormat.format(Date(chat.lastMessageTimestamp)) }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("chat_item_${chat.id}")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Avatar with Online Badge or AI glowing gradient
      Box(modifier = Modifier.size(52.dp)) {
        if (chat.isAiAssistant) {
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(Brush.sweepGradient(listOf(NexaCyan, NexaPurple, NexaCyan)))
              .padding(2.5.dp),
            contentAlignment = Alignment.Center
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(NexaNavyDark),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Nexa AI",
                tint = NexaCyan,
                modifier = Modifier.size(26.dp)
              )
            }
          }
        } else if (chat.avatar.isNotBlank()) {
          AsyncImage(
            model = chat.avatar,
            contentDescription = chat.name,
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
          )
        } else {
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(
                  if (chat.type == ChatType.GROUP) listOf(NexaPurpleDark, Color(0xFF4C1D95))
                  else listOf(NexaCyanDark, NexaNavyCard)
                )
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (chat.type == ChatType.GROUP) Icons.Default.Group else Icons.Default.Person,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(26.dp)
            )
          }
        }

        if (chat.isOnline && !chat.isAiAssistant) {
          Box(
            modifier = Modifier
              .size(13.dp)
              .clip(CircleShape)
              .background(NexaGreen)
              .border(2.dp, NexaNavyDark, CircleShape)
              .align(Alignment.BottomEnd)
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      // Chat details
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false)) {
            Text(
              text = chat.name,
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 16.sp,
              maxLines = 1
            )
            if (chat.isAiAssistant) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = NexaCyanContainer
              ) {
                Text(
                  text = "AI",
                  color = NexaCyanLight,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
          }
          Text(
            text = formattedTime,
            color = if (chat.unreadCount > 0) NexaCyan else NexaTextSecondary,
            fontSize = 11.sp,
            fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
          )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (chat.isTyping) "typing..." else chat.lastMessage,
            color = if (chat.isTyping) NexaCyan else NexaTextSecondary,
            fontSize = 13.sp,
            maxLines = 1,
            fontWeight = if (chat.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f, fill = false)
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            if (chat.isMuted) {
              Icon(
                imageVector = Icons.Default.VolumeMute,
                contentDescription = "Muted",
                tint = NexaTextMuted,
                modifier = Modifier.size(14.dp)
              )
            }
            if (chat.isPinned) {
              Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = "Pinned",
                tint = NexaTextMuted,
                modifier = Modifier.size(13.dp)
              )
            }
            if (chat.unreadCount > 0) {
              Box(
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(NexaCyan),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = chat.unreadCount.toString(),
                  color = NexaNavyDark,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}
