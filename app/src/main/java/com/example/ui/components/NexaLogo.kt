package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NexaCyan
import com.example.ui.theme.NexaPurple

@Composable
fun NexaLogo(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp
) {
  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.size(size)) {
      val w = this.size.width
      val h = this.size.height

      // Background rounded container
      val bgBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF0F2035), Color(0xFF1B1438)),
        start = Offset(0f, 0f),
        end = Offset(w, h)
      )
      drawRoundRect(
        brush = bgBrush,
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
      )

      // Gradient border
      val strokeBrush = Brush.sweepGradient(
        colors = listOf(NexaCyan, NexaPurple, NexaCyan),
        center = Offset(w / 2f, h / 2f)
      )
      drawRoundRect(
        brush = strokeBrush,
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.28f, w * 0.28f),
        style = Stroke(width = w * 0.045f)
      )

      // Dynamic "N" with speech bubble curve
      val nBrush = Brush.linearGradient(
        colors = listOf(NexaCyan, Color(0xFF8B5CF6), NexaPurple),
        start = Offset(w * 0.2f, h * 0.2f),
        end = Offset(w * 0.8f, h * 0.8f)
      )

      val path = Path().apply {
        // Left pillar of N
        moveTo(w * 0.28f, h * 0.72f)
        lineTo(w * 0.28f, h * 0.32f)

        // Diagonal arc across
        cubicTo(
          w * 0.35f, h * 0.28f,
          w * 0.65f, h * 0.72f,
          w * 0.72f, h * 0.68f
        )

        // Right pillar going up
        lineTo(w * 0.72f, h * 0.28f)
      }

      drawPath(
        path = path,
        brush = nBrush,
        style = Stroke(
          width = w * 0.11f,
          cap = StrokeCap.Round,
          join = StrokeJoin.Round
        )
      )

      // Glowing speech bubble tail/dot
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(NexaCyan, Color.Transparent),
          center = Offset(w * 0.75f, h * 0.78f),
          radius = w * 0.12f
        ),
        radius = w * 0.12f,
        center = Offset(w * 0.75f, h * 0.78f)
      )
      drawCircle(
        color = NexaCyan,
        radius = w * 0.055f,
        center = Offset(w * 0.75f, h * 0.78f)
      )
    }
  }
}
