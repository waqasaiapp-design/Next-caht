package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class AttachmentOption(
  val id: String,
  val title: String,
  val icon: ImageVector,
  val bgGradient: List<Color>
)

@Composable
fun AttachmentSheet(
  onSelectOption: (String) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  val options = listOf(
    AttachmentOption("document", "Document", Icons.Default.Description, listOf(Color(0xFF7F1D1D), Color(0xFFEF4444))),
    AttachmentOption("camera", "Camera", Icons.Default.PhotoCamera, listOf(Color(0xFF831843), Color(0xFFEC4899))),
    AttachmentOption("gallery", "Gallery", Icons.Default.Image, listOf(Color(0xFF4C1D95), Color(0xFFA855F7))),
    AttachmentOption("view_once", "View Once", Icons.Default.Filter1, listOf(Color(0xFF065F46), Color(0xFF10B981))),
    AttachmentOption("audio", "Audio", Icons.Default.Headphones, listOf(Color(0xFFB45309), Color(0xFFF59E0B))),
    AttachmentOption("location", "Location", Icons.Default.Place, listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))),
    AttachmentOption("contact", "Contact", Icons.Default.Person, listOf(Color(0xFF0F766E), Color(0xFF14B8A6)))
  )

  Surface(
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    color = NexaNavySurface,
    border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
      Box(
        modifier = Modifier
          .width(40.dp)
          .height(4.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(Color.White.copy(alpha = 0.2f))
          .align(Alignment.CenterHorizontally)
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Share Content",
        color = Color.White,
        fontSize = 18.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 16.dp)
      )

      // Grid of attachment choices
      val rows = options.chunked(4)
      rows.forEach { rowItems ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceAround
        ) {
          rowItems.forEach { opt ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .clickable {
                  onSelectOption(opt.id)
                  onDismiss()
                }
                .padding(4.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(54.dp)
                  .clip(CircleShape)
                  .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(opt.bgGradient)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = opt.icon,
                  contentDescription = opt.title,
                  tint = Color.White,
                  modifier = Modifier.size(24.dp)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = opt.title,
                fontSize = 12.sp,
                color = NexaTextSecondary
              )
            }
          }
        }
      }
    }
  }
}
