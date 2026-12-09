package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.NexaRepository
import com.example.model.StatusUpdate
import com.example.ui.theme.*

@Composable
fun StatusScreen(
  repository: NexaRepository,
  onOpenStatusViewer: (StatusUpdate) -> Unit,
  modifier: Modifier = Modifier
) {
  val statuses by repository.statuses.collectAsState()
  var showCreateStatusDialog by remember { mutableStateOf(false) }
  var newStatusText by remember { mutableStateOf("") }
  var selectedBgHex by remember { mutableLongStateOf(0xFF0A4753) }

  val myStatus = statuses.find { it.isMine }
  val contactStatuses = statuses.filterNot { it.isMine }

  val bgChoices = listOf(
    0xFF0A4753,
    0xFF3C096C,
    0xFF831843,
    0xFF1E3A8A,
    0xFF065F46
  )

  Scaffold(
    floatingActionButton = {
      Column(horizontalAlignment = Alignment.End) {
        // Text status pencil button
        FloatingActionButton(
          onClick = { showCreateStatusDialog = true },
          containerColor = NexaNavySurfaceVariant,
          contentColor = NexaCyan,
          modifier = Modifier
            .size(46.dp)
            .padding(bottom = 8.dp)
        ) {
          Icon(Icons.Default.Edit, contentDescription = "Add Text Status")
        }

        // Camera status button
        FloatingActionButton(
          onClick = {
            repository.postTextStatus("Moments from today 📸", 0xFF0A4753)
          },
          containerColor = NexaCyan,
          contentColor = NexaNavyDark
        ) {
          Icon(Icons.Default.PhotoCamera, contentDescription = "Add Photo Status")
        }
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
      // My Status Card
      item {
        Text(
          text = "Status Updates",
          color = Color.White,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              if (myStatus != null) {
                onOpenStatusViewer(myStatus)
              } else {
                showCreateStatusDialog = true
              }
            }
            .padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(modifier = Modifier.size(54.dp)) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(2.dp, if (myStatus != null) NexaCyan else Color.Transparent, CircleShape)
                .background(Brush.linearGradient(listOf(NexaCyanDark, NexaPurpleDark))),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Me",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
            }

            if (myStatus == null) {
              Box(
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(NexaCyan)
                  .align(Alignment.BottomEnd),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "Add Status",
                  tint = NexaNavyDark,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "My Status",
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 16.sp
            )
            Text(
              text = if (myStatus != null) "Viewed by ${myStatus.viewersCount} • Tap to view" else "Tap to add status update",
              color = NexaTextSecondary,
              fontSize = 13.sp
            )
          }

          IconButton(onClick = { showCreateStatusDialog = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = null, tint = NexaTextSecondary)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recent Updates Section Header
        Text(
          text = "Recent Updates (Disappears after 24 hours)",
          color = NexaCyan,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(vertical = 8.dp)
        )
      }

      items(contactStatuses, key = { it.id }) { status ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              repository.markStatusSeen(status.id)
              onOpenStatusViewer(status)
            }
            .padding(vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Status Ring: Cyan for unread, grey for viewed
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .border(
                width = 2.5.dp,
                color = if (status.isSeen) NexaTextMuted else NexaCyan,
                shape = CircleShape
              )
              .padding(3.dp)
          ) {
            if (status.userAvatar.isNotBlank()) {
              AsyncImage(
                model = status.userAvatar,
                contentDescription = status.userName,
                modifier = Modifier
                  .fillMaxSize()
                  .clip(CircleShape)
              )
            } else {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .clip(CircleShape)
                  .background(NexaNavySurfaceVariant),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = status.userName.take(1),
                  color = NexaCyan,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = status.userName,
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 15.sp
            )
            Text(
              text = status.textStatus ?: "Photo status",
              color = NexaTextSecondary,
              fontSize = 13.sp,
              maxLines = 1
            )
          }
        }
      }
    }
  }

  // Create Status Modal Dialog
  if (showCreateStatusDialog) {
    AlertDialog(
      onDismissRequest = { showCreateStatusDialog = false },
      title = { Text("Compose Status", color = Color.White) },
      text = {
        Column {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(140.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color(selectedBgHex))
              .padding(16.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = newStatusText.ifBlank { "Type your status here..." },
              color = Color.White,
              fontSize = 16.sp,
              fontWeight = FontWeight.Medium
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = newStatusText,
            onValueChange = { newStatusText = it },
            placeholder = { Text("Type a status update...") },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Color palette choices
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            bgChoices.forEach { hex ->
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(Color(hex))
                  .border(
                    width = if (selectedBgHex == hex) 2.dp else 0.dp,
                    color = Color.White,
                    shape = CircleShape
                  )
                  .clickable { selectedBgHex = hex }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newStatusText.isNotBlank()) {
              repository.postTextStatus(newStatusText, selectedBgHex)
              newStatusText = ""
              showCreateStatusDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Post", color = NexaNavyDark)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateStatusDialog = false }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }
}
