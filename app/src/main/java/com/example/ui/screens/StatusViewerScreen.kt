package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.StatusUpdate
import com.example.ui.theme.NexaCyan
import com.example.ui.theme.NexaNavyDark

@Composable
fun StatusViewerScreen(
  status: StatusUpdate,
  onDismiss: () -> Unit,
  onReply: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onDismiss() }

  val progress = remember { Animatable(0f) }
  var isPaused by remember { mutableStateOf(false) }
  var replyText by remember { mutableStateOf("") }

  LaunchedEffect(isPaused) {
    if (!isPaused) {
      progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(
          durationMillis = ((1f - progress.value) * 5000).toInt(),
          easing = LinearEasing
        )
      )
      if (progress.value >= 1f) {
        onDismiss()
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(status.bgHexColor))
      .pointerInput(Unit) {
        detectTapGestures(
          onPress = {
            isPaused = true
            tryAwaitRelease()
            isPaused = false
          },
          onTap = {
            onDismiss()
          }
        )
      }
  ) {
    // Top Story Progress Bar & User Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 40.dp, start = 16.dp, end = 16.dp)
        .align(Alignment.TopCenter)
    ) {
      // Linear Progress Indicator
      LinearProgressIndicator(
        progress = { progress.value },
        modifier = Modifier
          .fillMaxWidth()
          .height(3.dp)
          .clip(RoundedCornerShape(2.dp)),
        color = Color.White,
        trackColor = Color.White.copy(alpha = 0.3f),
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (status.userAvatar.isNotBlank()) {
          AsyncImage(
            model = status.userAvatar,
            contentDescription = status.userName,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
          )
        } else {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = status.userName.take(1),
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = status.userName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
          Text(
            text = "Today at 12:45 PM",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 11.sp
          )
        }

        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = Color.White
          )
        }
      }
    }

    // Centered Content Text
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 32.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = status.textStatus ?: "Photo Status",
        color = Color.White,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 36.sp
      )
    }

    // Bottom Reply Bar or Viewers Count
    Surface(
      color = Color.Black.copy(alpha = 0.45f),
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomCenter)
        .padding(16.dp),
      shape = RoundedCornerShape(24.dp)
    ) {
      if (status.isMine) {
        Row(
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.RemoveRedEye,
            contentDescription = "Viewers",
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Viewed by ${status.viewersCount} contacts",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
          )
        }
      } else {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = replyText,
            onValueChange = { replyText = it },
            placeholder = { Text("Reply to status...", color = Color.White.copy(alpha = 0.6f)) },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Color.Transparent,
              unfocusedBorderColor = Color.Transparent,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White
            ),
            modifier = Modifier.weight(1f)
          )
          if (replyText.isNotBlank()) {
            IconButton(
              onClick = {
                onReply(replyText)
                onDismiss()
              }
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send Reply",
                tint = NexaCyan
              )
            }
          }
        }
      }
    }
  }
}
