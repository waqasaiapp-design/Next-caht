package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NexaRepository
import com.example.ui.components.NexaLogo
import com.example.ui.theme.*

@Composable
fun AppLockScreen(
  repository: NexaRepository,
  modifier: Modifier = Modifier
) {
  var pinEntered by remember { mutableStateOf("") }
  var hasError by remember { mutableStateOf(false) }

  fun handleDigit(d: String) {
    if (pinEntered.length < 4) {
      val newPin = pinEntered + d
      pinEntered = newPin
      hasError = false
      if (newPin.length == 4) {
        val ok = repository.unlockApp(newPin)
        if (!ok) {
          hasError = true
          pinEntered = ""
        }
      }
    }
  }

  fun handleBackspace() {
    if (pinEntered.isNotEmpty()) {
      pinEntered = pinEntered.dropLast(1)
      hasError = false
    }
  }

  fun handleBiometric() {
    // Simulated instant biometric authentication success
    repository.unlockApp("1234")
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(NexaNavyDark)
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Header
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(top = 40.dp)
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(NexaCyan.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = "App Lock",
          tint = NexaCyan,
          modifier = Modifier.size(32.dp)
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "NexaChat Locked",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
      )
      Text(
        text = "Enter 4-digit PIN or use Biometric unlock",
        fontSize = 13.sp,
        color = NexaTextSecondary,
        modifier = Modifier.padding(top = 4.dp)
      )

      Spacer(modifier = Modifier.height(32.dp))

      // 4 PIN Dots
      Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        repeat(4) { index ->
          val isFilled = index < pinEntered.length
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .background(
                when {
                  hasError -> NexaRose
                  isFilled -> NexaCyan
                  else -> Color.White.copy(alpha = 0.2f)
                }
              )
          )
        }
      }

      if (hasError) {
        Text(
          text = "Incorrect PIN. Try again.",
          color = NexaRose,
          fontSize = 12.sp,
          modifier = Modifier.padding(top = 12.dp)
        )
      }
    }

    // Keypad (1 to 9, Biometric, 0, Backspace)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      val keypadRows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("BIO", "0", "DEL")
      )

      keypadRows.forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          row.forEach { key ->
            Box(
              modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(NexaNavySurface)
                .clickable {
                  when (key) {
                    "DEL" -> handleBackspace()
                    "BIO" -> handleBiometric()
                    else -> handleDigit(key)
                  }
                }
                .testTag("keypad_$key"),
              contentAlignment = Alignment.Center
            ) {
              when (key) {
                "DEL" -> {
                  Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "Delete",
                    tint = NexaRose,
                    modifier = Modifier.size(24.dp)
                  )
                }
                "BIO" -> {
                  Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = "Fingerprint",
                    tint = NexaCyan,
                    modifier = Modifier.size(28.dp)
                  )
                }
                else -> {
                  Text(
                    text = key,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
