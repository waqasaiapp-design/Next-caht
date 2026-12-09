package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NexaRepository
import com.example.model.AiMessage
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexaAiScreen(
  repository: NexaRepository,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val aiMessages by repository.aiMessages.collectAsState()
  val isGenerating by repository.isAiGenerating.collectAsState()

  var inputPrompt by remember { mutableStateOf("") }
  var showClearConfirm by remember { mutableStateOf(false) }
  var showApiKeyDialog by remember { mutableStateOf(false) }
  var apiKeyInput by remember { mutableStateOf(repository.getActiveGeminiApiKey() ?: "") }

  val listState = rememberLazyListState()

  // Auto-scroll to bottom on new message
  LaunchedEffect(aiMessages.size, isGenerating) {
    if (aiMessages.isNotEmpty()) {
      listState.animateScrollToItem(aiMessages.size - 1)
    }
  }

  val suggestedPrompts = listOf(
    "✍️ Draft a message",
    "🌐 Translate to Urdu (ترجمہ)",
    "💡 Explain in simple words",
    "📝 Summarize long text",
    "💼 Professional email draft",
    "🔒 Explain End-to-End Encryption"
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            // Glowing Holographic AI Orb
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                  Brush.sweepGradient(listOf(NexaCyan, NexaPurple, NexaCyan))
                )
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
                  contentDescription = "Nexa AI",
                  tint = NexaCyan,
                  modifier = Modifier.size(20.dp)
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "Nexa AI",
                  color = Color.White,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = NexaCyanContainer
                ) {
                  Text(
                    text = "Gemini",
                    color = NexaCyanLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text(
                text = if (isGenerating) "Generating response..." else "Connected • Powered by Google Gemini",
                color = if (isGenerating) NexaCyan else NexaTextSecondary,
                fontSize = 11.sp
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White
            )
          }
        },
        actions = {
          IconButton(onClick = { showApiKeyDialog = true }) {
            Icon(
              imageVector = Icons.Default.VpnKey,
              contentDescription = "Gemini API Key",
              tint = if (repository.getActiveGeminiApiKey() != null) NexaCyan else NexaTextSecondary
            )
          }
          IconButton(onClick = { showClearConfirm = true }) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = "Clear Chat",
              tint = NexaTextSecondary
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = NexaNavySurface)
      )
    },
    containerColor = NexaNavyDark,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      // Privacy Disclosure Banner
      Surface(
        color = Color(0xFF0F1E2E),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, NexaCyan.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = NexaCyan,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Privacy Shield: Private peer chats are never sent to AI. Only messages you type here are analyzed by Nexa AI.",
            fontSize = 11.sp,
            color = NexaCyanLight,
            lineHeight = 15.sp
          )
        }
      }

      // Live Gemini API Key Status Banner
      if (repository.getActiveGeminiApiKey() == null) {
        Surface(
          color = Color(0xFF14243B),
          border = androidx.compose.foundation.BorderStroke(0.8.dp, NexaCyan.copy(alpha = 0.4f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp)
        ) {
          Row(
            modifier = Modifier
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Default.VpnKey, contentDescription = null, tint = NexaCyan, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "لائیو گوگل سرچ کے لیے Gemini API Key شامل کریں",
                fontSize = 11.sp,
                color = NexaCyanLight,
                maxLines = 1
              )
            }
            TextButton(
              onClick = { showApiKeyDialog = true },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
              modifier = Modifier.height(28.dp)
            ) {
              Text("سیٹ اپ (Key)", color = NexaCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // Messages List
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
      ) {
        items(aiMessages, key = { it.id }) { msg ->
          AiMessageBubble(
            message = msg,
            onCopy = {
              clipboardManager.setText(AnnotatedString(msg.text))
              Toast.makeText(context, "Copied AI response", Toast.LENGTH_SHORT).show()
            },
            onRegenerate = {
              repository.regenerateLastAiResponse()
            },
            onConfigureKey = {
              showApiKeyDialog = true
            }
          )
        }
      }

      // Suggested Prompts Row
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(suggestedPrompts) { prompt ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexaNavySurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
            modifier = Modifier.clickable {
              inputPrompt = prompt.replace(Regex("^[\\p{So}\\p{Sk}]+\\s*"), "")
            }
          ) {
            Text(
              text = prompt,
              color = Color.White,
              fontSize = 12.sp,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }
      }

      // Stop generating indicator button if active
      if (isGenerating) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.Center
        ) {
          Button(
            onClick = { repository.stopAiGenerating() },
            colors = ButtonDefaults.buttonColors(containerColor = NexaNavySurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaRose),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            modifier = Modifier.height(34.dp)
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, tint = NexaRose, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Stop Generating", color = NexaRose, fontSize = 12.sp)
          }
        }
      }

      // Bottom Input Composer
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(NexaNavySurface)
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Attachment/Image helper
        IconButton(
          onClick = {
            inputPrompt = "Explain this document: "
          }
        ) {
          Icon(
            imageVector = Icons.Default.AddPhotoAlternate,
            contentDescription = "Attach image or document",
            tint = NexaCyan
          )
        }

        // Text input field
        OutlinedTextField(
          value = inputPrompt,
          onValueChange = { inputPrompt = it },
          placeholder = { Text("Ask Nexa AI anything (English / اردو)...", color = NexaTextMuted, fontSize = 13.sp) },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = NexaNavySurfaceVariant,
            unfocusedContainerColor = NexaNavySurfaceVariant
          ),
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 44.dp, max = 120.dp)
            .testTag("ai_prompt_input")
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Send Button
        IconButton(
          onClick = {
            if (inputPrompt.isNotBlank() && !isGenerating) {
              val p = inputPrompt
              inputPrompt = ""
              repository.sendAiPrompt(p)
            }
          },
          enabled = inputPrompt.isNotBlank() && !isGenerating,
          modifier = Modifier.testTag("btn_send_ai_prompt")
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(if (inputPrompt.isNotBlank() && !isGenerating) NexaCyan else NexaNavySurfaceVariant),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Send",
              tint = if (inputPrompt.isNotBlank() && !isGenerating) NexaNavyDark else NexaTextMuted,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }
    }
  }

  // Clear Confirmation Dialog
  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text("Clear Nexa AI Chat?", color = Color.White) },
      text = {
        Text("This will clear the conversation history with Nexa AI. Your private peer chats remain untouched.", color = NexaTextSecondary)
      },
      confirmButton = {
        Button(
          onClick = {
            repository.clearAiHistory()
            showClearConfirm = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaRose)
        ) {
          Text("Clear", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }

  // Gemini API Key Setup Dialog
  if (showApiKeyDialog) {
    AlertDialog(
      onDismissRequest = { showApiKeyDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.VpnKey, contentDescription = null, tint = NexaCyan)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Gemini API Key Setup", color = Color.White, fontSize = 16.sp)
        }
      },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = "لائیو گوگل سرچ اور کلاؤڈ ماڈل کے لیے اپنا مفت Gemini API Key شامل کریں:",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 16.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "1. aistudio.google.com/app/apikey کھولیں\n2. 'Create API Key' دبا کر کی (Key) کاپی کریں\n3. نیچے باکس میں پیسٹ کر کے 'Save & Activate' دبائیں",
            color = NexaTextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = apiKeyInput,
            onValueChange = { apiKeyInput = it },
            placeholder = { Text("AIzaSy...", color = NexaTextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedContainerColor = NexaNavyDark,
              unfocusedContainerColor = NexaNavyDark
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "💡 اگر آپ کے پاس ابھی API Key نہیں ہے، تب بھی Nexa AI بغیر کسی رکاوٹ کے آپ کے پیغامات، اردو ترجمہ اور ڈرافٹس کے جوابات دیتا رہے گا۔",
            color = NexaCyanLight,
            fontSize = 10.sp,
            lineHeight = 14.sp
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (apiKeyInput.isNotBlank()) {
              repository.setGeminiApiKey(apiKeyInput.trim())
              Toast.makeText(context, "Gemini API Key activated!", Toast.LENGTH_SHORT).show()
            }
            showApiKeyDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Save & Activate", color = NexaNavyDark, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showApiKeyDialog = false }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }
}

@Composable
private fun AiMessageBubble(
  message: AiMessage,
  onCopy: () -> Unit,
  onRegenerate: () -> Unit,
  onConfigureKey: () -> Unit = {}
) {
  val isUser = message.isUser

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
  ) {
    Column(
      horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
      modifier = Modifier.widthIn(max = 320.dp)
    ) {
      Surface(
        shape = if (isUser) {
          RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
        } else {
          RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
        },
        color = if (isUser) NexaBubbleOutgoing else if (message.isError) Color(0xFF2A151D) else NexaNavyCard,
        border = androidx.compose.foundation.BorderStroke(
          0.5.dp,
          if (isUser) NexaCyan.copy(alpha = 0.4f) else if (message.isError) NexaRose.copy(alpha = 0.6f) else NexaPurple.copy(alpha = 0.4f)
        ),
        tonalElevation = 2.dp
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          if (!isUser) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(bottom = 6.dp)
            ) {
              Icon(
                imageVector = if (message.isError) Icons.Default.ErrorOutline else Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (message.isError) NexaRose else NexaCyan,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (message.isError) "Nexa AI Notice" else "Nexa AI",
                color = if (message.isError) NexaRose else NexaCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          if (message.isLoading) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.padding(vertical = 4.dp)
            ) {
              CircularProgressIndicator(
                color = NexaCyan,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = "Thinking & analyzing...",
                color = NexaTextSecondary,
                fontSize = 13.sp
              )
            }
          } else {
            Text(
              text = message.text,
              color = Color.White,
              fontSize = 14.sp,
              lineHeight = 20.sp
            )
          }

          if (message.isError) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onConfigureKey,
              colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(32.dp)
            ) {
              Icon(Icons.Default.VpnKey, contentDescription = null, tint = NexaNavyDark, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("سیٹ اپ Gemini API Key", fontSize = 11.sp, color = NexaNavyDark, fontWeight = FontWeight.Bold)
            }
          }

          // Bottom Action bar for AI responses
          if (!isUser && !message.isLoading) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(onClick = onCopy, modifier = Modifier.size(24.dp)) {
                Icon(
                  imageVector = Icons.Default.ContentCopy,
                  contentDescription = "Copy",
                  tint = NexaTextSecondary,
                  modifier = Modifier.size(14.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              IconButton(onClick = onRegenerate, modifier = Modifier.size(24.dp)) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Regenerate",
                  tint = NexaTextSecondary,
                  modifier = Modifier.size(14.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
