package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MediaType
import com.example.model.Message
import com.example.model.MessageStatus
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
  message: Message,
  onLongClick: () -> Unit,
  onOpenViewOnce: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isOutgoing = message.isOutgoing
  val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
  val formattedTime = remember(message.timestamp) { timeFormat.format(Date(message.timestamp)) }

  val bubbleShape = if (isOutgoing) {
    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
  } else {
    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
  }

  val bubbleBg = if (isOutgoing) NexaBubbleOutgoing else NexaBubbleIncoming

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 3.dp),
    contentAlignment = if (isOutgoing) Alignment.CenterEnd else Alignment.CenterStart
  ) {
    Column(
      horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
    ) {
      Box(
        modifier = Modifier
          .widthIn(min = 80.dp, max = 300.dp)
          .clip(bubbleShape)
          .background(bubbleBg)
          .border(
            width = 0.5.dp,
            color = if (isOutgoing) NexaCyan.copy(alpha = 0.3f) else NexaNavyBorder,
            shape = bubbleShape
          )
          .combinedClickable(
            onClick = {
              if (message.isViewOnce && !message.isViewOnceOpened) {
                onOpenViewOnce()
              }
            },
            onLongClick = onLongClick
          )
          .padding(8.dp)
      ) {
        Column {
          // Quoted reply preview if replying to another message
          if (message.replyToText != null) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color.Black.copy(alpha = 0.25f),
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
            ) {
              Row(modifier = Modifier.padding(6.dp)) {
                Box(
                  modifier = Modifier
                    .width(3.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isOutgoing) NexaCyan else NexaPurple)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                  Text(
                    text = message.replyToSender ?: "Reply",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOutgoing) NexaCyan else NexaPurple
                  )
                  Text(
                    text = message.replyToText,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1
                  )
                }
              }
            }
          }

          // Pin marker inside bubble if pinned
          if (message.isPinned) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(bottom = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = "Pinned",
                tint = NexaCyan,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Pinned",
                fontSize = 10.sp,
                color = NexaCyan,
                fontWeight = FontWeight.Medium
              )
            }
          }

          // Content body based on type
          if (message.isDeletedForEveryone) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Block,
                contentDescription = null,
                tint = NexaTextMuted,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "This message was deleted",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = NexaTextMuted
              )
            }
          } else {
            when (message.mediaType) {
              MediaType.VOICE_NOTE -> {
                VoiceNotePlayer(
                  durationMs = message.mediaDurationMs,
                  isOutgoing = isOutgoing
                )
              }

              MediaType.DOCUMENT -> {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .padding(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(Color(0xFFEF4444).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Description,
                      contentDescription = "PDF",
                      tint = Color(0xFFEF4444),
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = message.mediaFileName ?: "Document.pdf",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Medium,
                      color = Color.White,
                      maxLines = 1
                    )
                    Text(
                      text = message.mediaFileSize ?: "1.8 MB",
                      fontSize = 11.sp,
                      color = NexaTextSecondary
                    )
                  }
                  Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Download",
                    tint = NexaCyan,
                    modifier = Modifier.size(20.dp)
                  )
                }
              }

              MediaType.LOCATION -> {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .padding(8.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.Place,
                      contentDescription = "Location",
                      tint = Color(0xFF3B82F6),
                      modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = message.locationName ?: "Live Location (Active)",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = Color.White
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Live sharing expires in 60 mins • Tap to track",
                    fontSize = 11.sp,
                    color = NexaTextSecondary
                  )
                }
              }

              MediaType.CONTACT -> {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .padding(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(NexaPurpleContainer),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Person,
                      contentDescription = "Contact",
                      tint = NexaPurpleLight,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = message.contactName ?: "Contact",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Medium,
                      color = Color.White
                    )
                    Text(
                      text = message.contactPhone ?: "",
                      fontSize = 11.sp,
                      color = NexaTextSecondary
                    )
                  }
                }
              }

              MediaType.IMAGE -> {
                if (message.isViewOnce) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(Color.Black.copy(alpha = 0.2f))
                      .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                          if (message.isViewOnceOpened) NexaTextMuted.copy(alpha = 0.3f)
                          else NexaCyan.copy(alpha = 0.2f)
                        ),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = if (message.isViewOnceOpened) Icons.Default.DoneAll else Icons.Default.Filter1,
                        contentDescription = "View Once",
                        tint = if (message.isViewOnceOpened) NexaTextMuted else NexaCyan,
                        modifier = Modifier.size(18.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = if (message.isViewOnceOpened) "Opened" else "Photo • View Once",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Medium,
                      color = if (message.isViewOnceOpened) NexaTextMuted else NexaCyan
                    )
                  }
                } else {
                  // Regular image container
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(160.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(Color(0xFF132030)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Image,
                      contentDescription = "Photo Preview",
                      tint = NexaCyan,
                      modifier = Modifier.size(48.dp)
                    )
                  }
                  if (message.text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = message.text,
                      fontSize = 14.sp,
                      color = Color.White
                    )
                  }
                }
              }

              MediaType.NONE -> {
                Text(
                  text = message.text,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                  color = Color.White
                )
              }

              else -> {
                Text(
                  text = message.text,
                  fontSize = 14.sp,
                  color = Color.White
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          // Bottom metadata row: timestamp, edited, starred, delivery status
          Row(
            modifier = Modifier.align(Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            if (message.isEdited) {
              Text(
                text = "edited",
                fontSize = 10.sp,
                fontStyle = FontStyle.Italic,
                color = NexaTextMuted
              )
            }
            if (message.isStarred) {
              Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Starred",
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(11.dp)
              )
            }
            Text(
              text = formattedTime,
              fontSize = 10.sp,
              color = Color.White.copy(alpha = 0.6f)
            )

            if (isOutgoing && !message.isDeletedForEveryone) {
              when (message.status) {
                MessageStatus.SENDING -> {
                  Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = "Sending",
                    tint = NexaTextMuted,
                    modifier = Modifier.size(11.dp)
                  )
                }
                MessageStatus.SENT -> {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Sent",
                    tint = NexaTextSecondary,
                    modifier = Modifier.size(13.dp)
                  )
                }
                MessageStatus.DELIVERED -> {
                  Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = "Delivered",
                    tint = NexaTextSecondary,
                    modifier = Modifier.size(14.dp)
                  )
                }
                MessageStatus.READ -> {
                  Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = "Read",
                    tint = NexaCyan,
                    modifier = Modifier.size(14.dp)
                  )
                }
              }
            }
          }
        }
      }

      // Reaction pill at the corner if any reactions exist
      if (message.reactions.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = NexaNavyCard,
          border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
          modifier = Modifier
            .offset(y = (-6).dp)
            .padding(horizontal = 6.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            message.reactions.forEach { (emoji, count) ->
              Text(text = emoji, fontSize = 12.sp)
              if (count > 1) {
                Text(
                  text = count.toString(),
                  fontSize = 10.sp,
                  color = NexaCyan,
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
