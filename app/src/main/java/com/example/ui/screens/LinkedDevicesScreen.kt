package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NexaRepository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedDevicesScreen(
  repository: NexaRepository,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val linkedDevices by repository.linkedDevices.collectAsState()
  var showPairingDialog by remember { mutableStateOf(false) }
  var pairingCodeInput by remember { mutableStateOf("NEXA-9281") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Linked Devices", color = Color.White, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = NexaNavySurface)
      )
    },
    containerColor = NexaNavyDark,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      item {
        // Laptop / Web graphic icon
        Box(
          modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(NexaCyan.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.LaptopMac,
            contentDescription = null,
            tint = NexaCyan,
            modifier = Modifier.size(54.dp)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Use NexaChat on other devices",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "Open web.nexachat.com or desktop app on your computer, then scan the QR code to securely link your end-to-end encrypted session.",
          fontSize = 13.sp,
          color = NexaTextSecondary,
          textAlign = TextAlign.Center,
          lineHeight = 18.sp,
          modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Link Device Button
        Button(
          onClick = { showPairingDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = NexaNavyDark)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Link a Device",
            color = NexaNavyDark,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mobile Only Policy Card
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = NexaNavySurfaceVariant,
          border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = NexaPurpleLight)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Desktop clients can ONLY link to an existing verified mobile account. Web registration is permanently blocked by security policy.",
              fontSize = 11.sp,
              color = NexaTextSecondary,
              lineHeight = 15.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "DEVICE STATUS (${linkedDevices.size})",
            color = NexaCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
          )
          if (linkedDevices.isNotEmpty()) {
            TextButton(onClick = { repository.logoutAllDevices() }) {
              Text("Log out from all", color = NexaRose, fontSize = 12.sp)
            }
          }
        }
      }

      if (linkedDevices.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("No other devices currently active", color = NexaTextMuted, fontSize = 13.sp)
          }
        }
      } else {
        items(linkedDevices, key = { it.id }) { dev ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = NexaNavySurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 6.dp)
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(NexaNavySurfaceVariant),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (dev.platform.contains("Windows") || dev.platform.contains("Chrome")) Icons.Default.Computer else Icons.Default.LaptopMac,
                  contentDescription = null,
                  tint = NexaCyan,
                  modifier = Modifier.size(22.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = dev.name,
                  color = Color.White,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp
                )
                Text(
                  text = "${dev.platform} • ${dev.lastActive}",
                  color = NexaTextSecondary,
                  fontSize = 12.sp
                )
                Text(
                  text = dev.location,
                  color = NexaTextMuted,
                  fontSize = 11.sp
                )
              }

              IconButton(onClick = { repository.revokeDevice(dev.id) }) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Revoke device",
                  tint = NexaRose
                )
              }
            }
          }
        }
      }
    }
  }

  // QR Code / Pairing Code Dialog
  if (showPairingDialog) {
    AlertDialog(
      onDismissRequest = { showPairingDialog = false },
      title = { Text("Scan QR Code to Link", color = Color.White) },
      text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(180.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White)
              .padding(12.dp),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.QrCode2,
              contentDescription = "QR Code",
              tint = NexaNavyDark,
              modifier = Modifier.size(150.dp)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Or enter 8-digit linking code shown on your computer screen:",
            fontSize = 12.sp,
            color = NexaTextSecondary,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = pairingCodeInput,
            onValueChange = { pairingCodeInput = it },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            repository.linkDeviceWithCode(pairingCodeInput)
            showPairingDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Approve Device", color = NexaNavyDark)
        }
      },
      dismissButton = {
        TextButton(onClick = { showPairingDialog = false }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }
}
