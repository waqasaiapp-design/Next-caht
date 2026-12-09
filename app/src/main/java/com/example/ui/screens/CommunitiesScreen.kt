package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.NexaRepository
import com.example.model.Channel
import com.example.model.Community
import com.example.ui.theme.*

@Composable
fun CommunitiesScreen(
  repository: NexaRepository,
  onOpenChat: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val communities by repository.communities.collectAsState()
  val channels by repository.channels.collectAsState()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Communities, 1: Channels

  Scaffold(
    containerColor = NexaNavyDark,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      // Tab switcher
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = NexaNavySurface,
        contentColor = NexaCyan
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Communities", fontWeight = FontWeight.SemiBold) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Channels", fontWeight = FontWeight.SemiBold) }
        )
      }

      if (selectedTab == 0) {
        // Communities Tab
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp)
        ) {
          item {
            // New Community action card
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = NexaNavySurface,
              border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { /* new community */ }
                .padding(bottom = 16.dp)
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NexaCyan.copy(alpha = 0.15f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = NexaCyan,
                    modifier = Modifier.size(24.dp)
                  )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                  Text(
                    text = "New Community",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    text = "Organize related groups and send announcements",
                    color = NexaTextSecondary,
                    fontSize = 12.sp
                  )
                }
              }
            }

            Text(
              text = "YOUR COMMUNITIES",
              color = NexaCyan,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              modifier = Modifier.padding(vertical = 8.dp)
            )
          }

          items(communities, key = { it.id }) { com ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = NexaNavySurface,
              border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  if (com.avatar.isNotBlank()) {
                    AsyncImage(
                      model = com.avatar,
                      contentDescription = com.name,
                      modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                    )
                  } else {
                    Box(
                      modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NexaNavySurfaceVariant),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Default.Groups, null, tint = NexaCyan)
                    }
                  }

                  Spacer(modifier = Modifier.width(14.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = com.name,
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                      fontSize = 16.sp
                    )
                    Text(
                      text = "${com.groupsCount} groups • ${com.membersCount} members",
                      color = NexaTextSecondary,
                      fontSize = 12.sp
                    )
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                  text = com.description,
                  color = NexaTextSecondary,
                  fontSize = 13.sp,
                  lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Announcement channel row
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(NexaNavySurfaceVariant)
                    .clickable { onOpenChat(com.announcementChatId) }
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Announcements",
                    tint = NexaCyan,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "Announcements Channel",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                  )
                  Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = NexaTextSecondary
                  )
                }
              }
            }
          }
        }
      } else {
        // Channels Tab
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp)
        ) {
          item {
            Text(
              text = "Stay updated on topics you care about",
              color = Color.White,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(bottom = 12.dp)
            )
          }

          items(channels, key = { it.id }) { ch ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = NexaNavySurface,
              border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  if (ch.avatar.isNotBlank()) {
                    AsyncImage(
                      model = ch.avatar,
                      contentDescription = ch.name,
                      modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                    )
                  } else {
                    Box(
                      modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NexaNavySurfaceVariant),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Default.Public, null, tint = NexaCyan)
                    }
                  }

                  Spacer(modifier = Modifier.width(12.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = ch.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                      )
                      if (ch.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                          imageVector = Icons.Default.CheckCircle,
                          contentDescription = "Verified",
                          tint = NexaCyan,
                          modifier = Modifier.size(14.dp)
                        )
                      }
                    }
                    Text(
                      text = ch.followers,
                      color = NexaTextSecondary,
                      fontSize = 12.sp
                    )
                  }

                  Button(
                    onClick = { repository.toggleFollowChannel(ch.id) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (ch.isFollowing) NexaNavySurfaceVariant else NexaCyan
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                  ) {
                    Text(
                      text = if (ch.isFollowing) "Following" else "Follow",
                      color = if (ch.isFollowing) Color.White else NexaNavyDark,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                  text = ch.latestPost,
                  color = NexaTextSecondary,
                  fontSize = 13.sp,
                  lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                  text = ch.latestPostTime,
                  color = NexaTextMuted,
                  fontSize = 11.sp
                )
              }
            }
          }
        }
      }
    }
  }
}
