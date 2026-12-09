package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NexaCyan
import com.example.ui.theme.NexaPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun VoiceNotePlayer(
  durationMs: Long,
  isOutgoing: Boolean,
  modifier: Modifier = Modifier
) {
  var isPlaying by remember { mutableStateOf(false) }
  var playbackProgress by remember { mutableFloatStateOf(0f) }
  var playbackSpeed by remember { mutableStateOf("1x") }

  val totalSeconds = (durationMs / 1000).coerceAtLeast(1)

  // Simulation of audio playback
  LaunchedEffect(isPlaying, playbackSpeed) {
    if (isPlaying) {
      val speedMultiplier = when (playbackSpeed) {
        "1.5x" -> 1.5f
        "2x" -> 2.0f
        else -> 1.0f
      }
      val stepMs = 100L
      val stepFraction = (stepMs / (durationMs.toFloat() / speedMultiplier))
      while (isActive && isPlaying) {
        delay(stepMs)
        playbackProgress += stepFraction
        if (playbackProgress >= 1f) {
          playbackProgress = 0f
          isPlaying = false
        }
      }
    }
  }

  // Pre-calculated bar heights for the waveform
  val waveformBars = remember {
    listOf(0.3f, 0.6f, 0.9f, 0.4f, 0.8f, 1.0f, 0.5f, 0.7f, 0.9f, 0.3f, 0.7f, 0.5f, 0.8f, 0.4f, 0.6f, 0.9f, 0.3f, 0.7f, 0.5f, 0.4f)
  }

  Row(
    modifier = modifier
      .padding(vertical = 4.dp)
      .fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Play/Pause circular button
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(if (isOutgoing) NexaCyan else NexaPurple)
        .clickable { isPlaying = !isPlaying },
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
        contentDescription = if (isPlaying) "Pause" else "Play",
        tint = Color(0xFF090E17),
        modifier = Modifier.size(22.dp)
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    // Waveform & duration
    Column(modifier = Modifier.weight(1f)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        waveformBars.forEachIndexed { index, heightRatio ->
          val barProgress = index.toFloat() / waveformBars.size.toFloat()
          val isPlayed = barProgress <= playbackProgress
          val barColor = if (isPlayed) {
            if (isOutgoing) NexaCyan else NexaPurple
          } else {
            Color.White.copy(alpha = 0.35f)
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height((24 * heightRatio).dp)
              .clip(RoundedCornerShape(2.dp))
              .background(barColor)
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val currentSec = (playbackProgress * totalSeconds).toInt()
        Text(
          text = String.format("%02d:%02d", currentSec / 60, currentSec % 60),
          fontSize = 11.sp,
          color = Color.White.copy(alpha = 0.75f)
        )
        Text(
          text = String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60),
          fontSize = 11.sp,
          color = Color.White.copy(alpha = 0.5f)
        )
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    // Speed toggle pill button
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(Color.White.copy(alpha = 0.12f))
        .clickable {
          playbackSpeed = when (playbackSpeed) {
            "1x" -> "1.5x"
            "1.5x" -> "2x"
            else -> "1x"
          }
        }
        .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
      Text(
        text = playbackSpeed,
        fontSize = 11.sp,
        color = NexaCyan
      )
    }
  }
}
