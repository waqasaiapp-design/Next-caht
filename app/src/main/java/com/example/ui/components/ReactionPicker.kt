package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Message
import com.example.ui.theme.NexaCyan
import com.example.ui.theme.NexaNavyBorder
import com.example.ui.theme.NexaNavyCard
import com.example.ui.theme.NexaRose

@Composable
fun MessageActionModal(
  message: Message,
  onReact: (String) -> Unit,
  onReply: () -> Unit,
  onStar: () -> Unit,
  onPin: () -> Unit,
  onCopy: () -> Unit,
  onEdit: () -> Unit,
  onDelete: (forEveryone: Boolean) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  val emojis = listOf("❤️", "👍", "😂", "😮", "😢", "🙏", "🔥", "🔒")

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
  ) {
    // Top Floating Reaction Emoji Bar
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = NexaNavyCard,
      border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
      tonalElevation = 8.dp,
      modifier = Modifier
        .align(Alignment.CenterHorizontally)
        .padding(bottom = 12.dp)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        emojis.forEach { emoji ->
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .clickable {
                onReact(emoji)
                onDismiss()
              },
            contentAlignment = Alignment.Center
          ) {
            Text(text = emoji, fontSize = 20.sp)
          }
        }
      }
    }

    // Action Menu list
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = NexaNavyCard,
      border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
      tonalElevation = 4.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(vertical = 4.dp)) {
        ActionMenuItem(
          icon = Icons.AutoMirrored.Filled.Reply,
          title = "Reply",
          tint = NexaCyan,
          onClick = {
            onReply()
            onDismiss()
          }
        )
        ActionMenuItem(
          icon = if (message.isStarred) Icons.Default.StarOutline else Icons.Default.Star,
          title = if (message.isStarred) "Unstar" else "Star",
          tint = Color(0xFFFBBF24),
          onClick = {
            onStar()
            onDismiss()
          }
        )
        ActionMenuItem(
          icon = Icons.Default.ContentCopy,
          title = "Copy Text",
          tint = Color.White,
          onClick = {
            onCopy()
            onDismiss()
          }
        )
        ActionMenuItem(
          icon = Icons.Default.PushPin,
          title = if (message.isPinned) "Unpin" else "Pin Message",
          tint = Color.White,
          onClick = {
            onPin()
            onDismiss()
          }
        )
        if (message.isOutgoing && !message.isDeletedForEveryone) {
          ActionMenuItem(
            icon = Icons.Default.Edit,
            title = "Edit Message",
            tint = NexaCyan,
            onClick = {
              onEdit()
              onDismiss()
            }
          )
          ActionMenuItem(
            icon = Icons.Default.DeleteForever,
            title = "Delete for Everyone",
            tint = NexaRose,
            onClick = {
              onDelete(true)
              onDismiss()
            }
          )
        }
        ActionMenuItem(
          icon = Icons.Default.Delete,
          title = "Delete for Me",
          tint = NexaRose.copy(alpha = 0.8f),
          onClick = {
            onDelete(false)
            onDismiss()
          }
        )
      }
    }
  }
}

@Composable
private fun ActionMenuItem(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  tint: Color,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = tint,
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(
      text = title,
      color = Color.White,
      fontSize = 15.sp
    )
  }
}
