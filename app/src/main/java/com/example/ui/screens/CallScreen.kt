package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ActiveCallState
import com.example.data.NexaRepository
import com.example.ui.theme.*

@Composable
fun CallScreen(
  callState: ActiveCallState,
  repository: NexaRepository,
  modifier: Modifier = Modifier
) {
  BackHandler {
    repository.endCall()
  }

  // Pulsating animation for voice call audio avatar
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scale"
  )

  val durationFormatted = remember(callState.durationSeconds) {
    val mins = callState.durationSeconds / 60
    val secs = callState.durationSeconds % 60
    String.format("%02d:%02d", mins, secs)
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(NexaNavyDark)
  ) {
    if (callState.isVideo && !callState.isCameraOff) {
      // Simulated Video Call remote video stream
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(listOf(Color(0xFF0F1E2E), Color(0xFF070C14)))
          ),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(120.dp)
              .clip(CircleShape)
              .border(2.dp, NexaCyan, CircleShape)
          ) {
            if (callState.contactAvatar.isNotBlank()) {
              AsyncImage(
                model = callState.contactAvatar,
                contentDescription = callState.contactName,
                modifier = Modifier.fillMaxSize()
              )
            } else {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(NexaCyanContainer),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = callState.contactName.take(1),
                  fontSize = 42.sp,
                  color = NexaCyan
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Remote Camera Feed (HD 1080p)",
            color = NexaTextSecondary,
            fontSize = 12.sp
          )
        }

        // Local Camera PiP thumbnail in upper right corner
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF1B283A),
          border = androidx.compose.foundation.BorderStroke(2.dp, NexaPurple),
          tonalElevation = 8.dp,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 48.dp, end = 20.dp)
            .width(100.dp)
            .height(140.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "You",
                tint = NexaPurpleLight,
                modifier = Modifier.size(36.dp)
              )
              Text(
                text = if (callState.isFrontCamera) "Front" else "Back",
                color = NexaPurpleLight,
                fontSize = 10.sp
              )
            }
          }
        }
      }
    } else {
      // Voice Call UI (or Video call with camera off)
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Pulsating glowing avatar
        Box(
          modifier = Modifier
            .size(160.dp)
            .scale(if (callState.isConnected) pulseScale else 1f)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                listOf(NexaCyan.copy(alpha = 0.25f), Color.Transparent)
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Box(
            modifier = Modifier
              .size(120.dp)
              .clip(CircleShape)
              .border(3.dp, NexaCyan, CircleShape)
          ) {
            if (callState.contactAvatar.isNotBlank()) {
              AsyncImage(
                model = callState.contactAvatar,
                contentDescription = callState.contactName,
                modifier = Modifier.fillMaxSize()
              )
            } else {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(NexaCyanContainer),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = callState.contactName.take(1),
                  fontSize = 44.sp,
                  fontWeight = FontWeight.Bold,
                  color = NexaCyan
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
          text = callState.contactName,
          fontSize = 26.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = if (callState.isConnected) durationFormatted else "Ringing...",
          fontSize = 16.sp,
          color = if (callState.isConnected) NexaCyan else NexaTextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Security encryption tag
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = NexaNavySurfaceVariant,
          modifier = Modifier.padding(horizontal = 24.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = null,
              tint = NexaCyan,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "End-to-End Encrypted WebRTC HD",
              fontSize = 11.sp,
              color = NexaCyan
            )
          }
        }
      }
    }

    // Top Bar overlay with back and call info
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 40.dp, start = 16.dp, end = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(onClick = { repository.endCall() }) {
        Icon(
          imageVector = Icons.Default.KeyboardArrowDown,
          contentDescription = "Minimize",
          tint = Color.White,
          modifier = Modifier.size(32.dp)
        )
      }

      Text(
        text = if (callState.isVideo) "NexaChat Video" else "NexaChat Voice",
        color = Color.White,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
      )

      IconButton(onClick = { /* add participant */ }) {
        Icon(
          imageVector = Icons.Default.PersonAdd,
          contentDescription = "Add Participant",
          tint = NexaCyan
        )
      }
    }

    // Bottom Call Controls Bar
    Surface(
      shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
      color = NexaNavySurface.copy(alpha = 0.95f),
      border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Speaker toggle
        IconButton(
          onClick = { repository.toggleSpeakerCall() },
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (callState.isSpeakerOn) NexaCyan else NexaNavySurfaceVariant)
        ) {
          Icon(
            imageVector = if (callState.isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
            contentDescription = "Speaker",
            tint = if (callState.isSpeakerOn) NexaNavyDark else Color.White
          )
        }

        // Mic mute toggle
        IconButton(
          onClick = { repository.toggleMuteCall() },
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (callState.isMuted) NexaRose else NexaNavySurfaceVariant)
        ) {
          Icon(
            imageVector = if (callState.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = "Mute",
            tint = Color.White
          )
        }

        // Camera toggle (or switch camera if video)
        if (callState.isVideo) {
          IconButton(
            onClick = { repository.switchCameraCall() },
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(NexaNavySurfaceVariant)
          ) {
            Icon(
              imageVector = Icons.Default.FlipCameraAndroid,
              contentDescription = "Switch Camera",
              tint = Color.White
            )
          }

          IconButton(
            onClick = { repository.toggleCameraCall() },
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(if (callState.isCameraOff) NexaRose else NexaNavySurfaceVariant)
          ) {
            Icon(
              imageVector = if (callState.isCameraOff) Icons.Default.VideocamOff else Icons.Default.Videocam,
              contentDescription = "Toggle Video",
              tint = Color.White
            )
          }
        }

        // End Call Button (Big Red button)
        IconButton(
          onClick = { repository.endCall() },
          modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(NexaRose)
            .testTag("btn_end_call")
        ) {
          Icon(
            imageVector = Icons.Default.CallEnd,
            contentDescription = "End Call",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
          )
        }
      }
    }
  }
}
