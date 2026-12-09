package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NexaRepository
import com.example.ui.theme.*

@Composable
fun NewChatDialog(
  repository: NexaRepository,
  onChatCreated: (String) -> Unit,
  onDismiss: () -> Unit
) {
  var isGroupMode by remember { mutableStateOf(false) }
  var nameInput by remember { mutableStateOf("") }
  var phoneInput by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (isGroupMode) "Create New Group" else "Start New Conversation",
        color = Color.White,
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceAround
        ) {
          FilterChip(
            selected = !isGroupMode,
            onClick = { isGroupMode = false },
            label = { Text("Direct Message") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NexaCyan,
              selectedLabelColor = NexaNavyDark
            )
          )
          FilterChip(
            selected = isGroupMode,
            onClick = { isGroupMode = true },
            label = { Text("Group Chat") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NexaCyan,
              selectedLabelColor = NexaNavyDark
            )
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it },
          label = { Text(if (isGroupMode) "Group Subject / Name" else "Contact Name") },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NexaCyan,
            unfocusedBorderColor = NexaNavyBorder,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
          ),
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (!isGroupMode) {
          OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it },
            label = { Text("Mobile Phone Number") },
            placeholder = { Text("+1 555-0100") },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
          )
        } else {
          Text(
            text = "Group encryption keys will be derived using Signal Sender Keys.",
            fontSize = 11.sp,
            color = NexaTextSecondary
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (nameInput.isNotBlank()) {
            val newId = repository.createChat(
              name = nameInput,
              phone = phoneInput.ifBlank { "+1 555-0155" },
              isGroup = isGroupMode
            )
            onChatCreated(newId)
            onDismiss()
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
      ) {
        Text("Create", color = NexaNavyDark, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = NexaTextSecondary)
      }
    },
    containerColor = NexaNavyCard
  )
}
