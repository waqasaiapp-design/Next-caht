package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthStep
import com.example.data.NexaRepository
import com.example.model.StatusUpdate
import com.example.ui.components.NexaLogo
import com.example.ui.locale.NexaStrings
import com.example.ui.theme.*

enum class AppSubScreen {
  MAIN,
  CHAT_CONVERSATION,
  LINKED_DEVICES,
  SETTINGS,
  AI_ASSISTANT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
  repository: NexaRepository,
  modifier: Modifier = Modifier
) {
  val authStep by repository.authStep.collectAsState()
  val activeCall by repository.activeCall.collectAsState()
  val language by repository.appLanguage.collectAsState()
  val chats by repository.chats.collectAsState()

  val totalUnread = chats.filterNot { it.isAiAssistant }.sumOf { it.unreadCount }

  var currentSubScreen by remember { mutableStateOf(AppSubScreen.MAIN) }
  var currentChatId by remember { mutableStateOf<String?>(null) }
  var activeStatusViewer by remember { mutableStateOf<StatusUpdate?>(null) }
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Chats, 1: Updates, 2: Communities, 3: Calls
  var showTopMenu by remember { mutableStateOf(false) }
  var showNewChatDialog by remember { mutableStateOf(false) }

  val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

  CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    // Check if App is Locked or Unauthenticated (Strict "No Account, No Access" Enforcement)
    when (authStep) {
      AuthStep.APP_LOCKED -> {
        AppLockScreen(repository = repository)
        return@CompositionLocalProvider
      }
      AuthStep.WELCOME,
      AuthStep.PHONE_INPUT,
      AuthStep.OTP_VERIFICATION,
      AuthStep.PROFILE_CREATION -> {
        AuthScreen(repository = repository)
        return@CompositionLocalProvider
      }
      AuthStep.AUTHENTICATED -> {
        // Authenticated user: Proceed to main application
      }
    }

    // Active Call Overlay (takes precedence if call is ongoing)
    if (activeCall != null) {
      CallScreen(callState = activeCall!!, repository = repository)
      return@CompositionLocalProvider
    }

    // Fullscreen Status Story Viewer
    if (activeStatusViewer != null) {
      StatusViewerScreen(
        status = activeStatusViewer!!,
        onDismiss = { activeStatusViewer = null },
        onReply = { replyMsg ->
          val contactChat = chats.find { it.name == activeStatusViewer?.userName }
          if (contactChat != null) {
            repository.sendMessage(contactChat.id, "Replied to status: $replyMsg")
          }
        }
      )
      return@CompositionLocalProvider
    }

    // Main Navigation Routing
    when (currentSubScreen) {
      AppSubScreen.AI_ASSISTANT -> {
        NexaAiScreen(
          repository = repository,
          onBack = { currentSubScreen = AppSubScreen.MAIN }
        )
      }

      AppSubScreen.CHAT_CONVERSATION -> {
        currentChatId?.let { cid ->
          ChatConversationScreen(
            chatId = cid,
            repository = repository,
            onBack = {
              currentSubScreen = AppSubScreen.MAIN
              currentChatId = null
            }
          )
        }
      }

      AppSubScreen.LINKED_DEVICES -> {
        LinkedDevicesScreen(
          repository = repository,
          onBack = { currentSubScreen = AppSubScreen.MAIN }
        )
      }

      AppSubScreen.SETTINGS -> {
        SettingsScreen(
          repository = repository,
          onBack = { currentSubScreen = AppSubScreen.MAIN },
          onOpenLinkedDevices = { currentSubScreen = AppSubScreen.LINKED_DEVICES }
        )
      }

      AppSubScreen.MAIN -> {
        Scaffold(
          topBar = {
            TopAppBar(
              title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  NexaLogo(size = 32.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = NexaStrings.get("app_name", language),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                  )
                }
              },
              actions = {
                // Meta AI-style glowing gradient ring button for Nexa AI
                IconButton(
                  onClick = { currentSubScreen = AppSubScreen.AI_ASSISTANT },
                  modifier = Modifier.testTag("btn_top_nexa_ai")
                ) {
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(Brush.sweepGradient(listOf(NexaCyan, NexaPurple, NexaCyan)))
                      .padding(2.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Box(
                      modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(NexaNavyDark),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Nexa AI Assistant",
                        tint = NexaCyan,
                        modifier = Modifier.size(15.dp)
                      )
                    }
                  }
                }

                // Camera Action
                IconButton(onClick = {
                  repository.postTextStatus("Quick camera capture 📸", 0xFF0A4753)
                }) {
                  Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Camera",
                    tint = NexaCyan
                  )
                }

                // More Options Menu
                Box {
                  IconButton(onClick = { showTopMenu = true }) {
                    Icon(
                      imageVector = Icons.Default.MoreVert,
                      contentDescription = "More",
                      tint = Color.White
                    )
                  }
                  DropdownMenu(
                    expanded = showTopMenu,
                    onDismissRequest = { showTopMenu = false },
                    modifier = Modifier.background(NexaNavyCard)
                  ) {
                    DropdownMenuItem(
                      text = { Text("Nexa AI Assistant", color = NexaCyanLight) },
                      leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = NexaCyan) },
                      onClick = {
                        showTopMenu = false
                        currentSubScreen = AppSubScreen.AI_ASSISTANT
                      }
                    )
                    DropdownMenuItem(
                      text = { Text(NexaStrings.get("new_group", language), color = Color.White) },
                      leadingIcon = { Icon(Icons.Default.GroupAdd, null, tint = NexaCyan) },
                      onClick = {
                        showTopMenu = false
                        showNewChatDialog = true
                      }
                    )
                    DropdownMenuItem(
                      text = { Text(NexaStrings.get("linked_devices", language), color = Color.White) },
                      leadingIcon = { Icon(Icons.Default.Devices, null, tint = NexaCyan) },
                      onClick = {
                        showTopMenu = false
                        currentSubScreen = AppSubScreen.LINKED_DEVICES
                      }
                    )
                    DropdownMenuItem(
                      text = { Text(NexaStrings.get("settings", language), color = Color.White) },
                      leadingIcon = { Icon(Icons.Default.Settings, null, tint = Color.White) },
                      onClick = {
                        showTopMenu = false
                        currentSubScreen = AppSubScreen.SETTINGS
                      }
                    )
                  }
                }
              },
              colors = TopAppBarDefaults.topAppBarColors(containerColor = NexaNavySurface)
            )
          },
          bottomBar = {
            NavigationBar(
              containerColor = NexaNavySurface,
              contentColor = Color.White,
              tonalElevation = 8.dp
            ) {
              // Tab 0: Chats
              NavigationBarItem(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                icon = {
                  BadgedBox(
                    badge = {
                      if (totalUnread > 0) {
                        Badge(containerColor = NexaCyan, contentColor = NexaNavyDark) {
                          Text(totalUnread.toString(), fontWeight = FontWeight.Bold)
                        }
                      }
                    }
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.Chat,
                      contentDescription = NexaStrings.get("chats", language)
                    )
                  }
                },
                label = { Text(NexaStrings.get("chats", language), fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = NexaNavyDark,
                  selectedTextColor = NexaCyan,
                  indicatorColor = NexaCyan,
                  unselectedIconColor = NexaTextSecondary,
                  unselectedTextColor = NexaTextSecondary
                )
              )

              // Tab 1: Updates / Status
              NavigationBarItem(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                icon = {
                  Icon(
                    imageVector = Icons.Default.DonutLarge,
                    contentDescription = NexaStrings.get("updates", language)
                  )
                },
                label = { Text(NexaStrings.get("updates", language), fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = NexaNavyDark,
                  selectedTextColor = NexaCyan,
                  indicatorColor = NexaCyan,
                  unselectedIconColor = NexaTextSecondary,
                  unselectedTextColor = NexaTextSecondary
                )
              )

              // Tab 2: Communities
              NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                icon = {
                  Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = NexaStrings.get("communities", language)
                  )
                },
                label = { Text(NexaStrings.get("communities", language), fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = NexaNavyDark,
                  selectedTextColor = NexaCyan,
                  indicatorColor = NexaCyan,
                  unselectedIconColor = NexaTextSecondary,
                  unselectedTextColor = NexaTextSecondary
                )
              )

              // Tab 3: Calls
              NavigationBarItem(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                icon = {
                  Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = NexaStrings.get("calls", language)
                  )
                },
                label = { Text(NexaStrings.get("calls", language), fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = NexaNavyDark,
                  selectedTextColor = NexaCyan,
                  indicatorColor = NexaCyan,
                  unselectedIconColor = NexaTextSecondary,
                  unselectedTextColor = NexaTextSecondary
                )
              )
            }
          },
          containerColor = NexaNavyDark,
          modifier = modifier.fillMaxSize()
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
          ) {
            when (selectedTab) {
              0 -> ChatListScreen(
                repository = repository,
                onOpenChat = { id ->
                  if (id == "chat_nexa_ai") {
                    currentSubScreen = AppSubScreen.AI_ASSISTANT
                  } else {
                    currentChatId = id
                    currentSubScreen = AppSubScreen.CHAT_CONVERSATION
                  }
                },
                onOpenNewChatDialog = { showNewChatDialog = true }
              )
              1 -> StatusScreen(
                repository = repository,
                onOpenStatusViewer = { status -> activeStatusViewer = status }
              )
              2 -> CommunitiesScreen(
                repository = repository,
                onOpenChat = { id ->
                  currentChatId = id
                  currentSubScreen = AppSubScreen.CHAT_CONVERSATION
                }
              )
              3 -> CallsTabScreen(
                repository = repository,
                onStartCall = { name, avatar, isVideo ->
                  repository.startCall(name, avatar, isVideo)
                }
              )
            }
          }
        }
      }
    }

    if (showNewChatDialog) {
      NewChatDialog(
        repository = repository,
        onChatCreated = { newChatId ->
          currentChatId = newChatId
          currentSubScreen = AppSubScreen.CHAT_CONVERSATION
        },
        onDismiss = { showNewChatDialog = false }
      )
    }
  }
}
