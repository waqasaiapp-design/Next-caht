package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.NexaRepository
import com.example.model.CallLog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CallsTabScreen(
  repository: NexaRepository,
  onStartCall: (name: String, avatar: String, isVideo: Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  val callLogs by repository.callLogs.collectAsState()
  val timeFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          onStartCall("Sophia Miller", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", false)
        },
        containerColor = NexaCyan,
        contentColor = NexaNavyDark
      ) {
        Icon(Icons.Default.Call, contentDescription = "New Call")
      }
    },
    containerColor = NexaNavyDark,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(16.dp)
    ) {
      item {
        // Create Call Link Card
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = NexaNavySurface,
          border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { /* create call link */ }
            .padding(bottom = 16.dp)
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(NexaCyan.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Link,
                contentDescription = null,
                tint = NexaCyan,
                modifier = Modifier.size(24.dp)
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = "Create Call Link",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = "Share an encrypted link for your Nexa call",
                color = NexaTextSecondary,
                fontSize = 12.sp
              )
            }
          }
        }

        Text(
          text = "Recent Calls",
          color = NexaCyan,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp,
          modifier = Modifier.padding(vertical = 8.dp)
        )
      }

      if (callLogs.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(40.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("No call history yet", color = NexaTextSecondary)
          }
        }
      } else {
        items(callLogs, key = { it.id }) { log ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                onStartCall(log.contactName, log.contactAvatar, log.isVideo)
              }
              .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Contact Avatar
            Box(modifier = Modifier.size(48.dp)) {
              if (log.contactAvatar.isNotBlank()) {
                AsyncImage(
                  model = log.contactAvatar,
                  contentDescription = log.contactName,
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NexaNavySurfaceVariant),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = log.contactName.take(1),
                    color = NexaCyan,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = log.contactName,
                color = if (log.isMissed) NexaRose else Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = if (log.isIncoming) Icons.AutoMirrored.Filled.CallReceived else Icons.AutoMirrored.Filled.CallMade,
                  contentDescription = null,
                  tint = if (log.isMissed) NexaRose else NexaGreen,
                  modifier = Modifier.size(13.dp)
                )
                Text(
                  text = "${timeFormat.format(Date(log.timestamp))} • ${log.duration}",
                  color = NexaTextSecondary,
                  fontSize = 12.sp
                )
              }
            }

            IconButton(
              onClick = {
                onStartCall(log.contactName, log.contactAvatar, log.isVideo)
              }
            ) {
              Icon(
                imageVector = if (log.isVideo) Icons.Default.Videocam else Icons.Default.Call,
                contentDescription = "Call Back",
                tint = NexaCyan
              )
            }
          }
        }
      }
    }
  }
}
