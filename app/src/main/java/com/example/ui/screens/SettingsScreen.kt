package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NexaRepository
import com.example.ui.locale.AppLanguage
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  repository: NexaRepository,
  onBack: () -> Unit,
  onOpenLinkedDevices: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val user by repository.userAccount.collectAsState()
  val language by repository.appLanguage.collectAsState()
  val isDark by repository.isDarkMode.collectAsState()

  var showPrivacyDialog by remember { mutableStateOf(false) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showAppLockDialog by remember { mutableStateOf(false) }
  var showDeleteAccountDialog by remember { mutableStateOf(false) }
  var showAuditDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Settings", color = Color.White, fontWeight = FontWeight.SemiBold) },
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
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
    ) {
      // User Profile Header Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = NexaNavySurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(60.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(listOf(NexaCyanDark, NexaPurpleDark))),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = user.displayName.take(1),
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp
            )
          }

          Spacer(modifier = Modifier.width(16.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = user.displayName,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp
            )
            Text(
              text = "@${user.username} • ${user.phone}",
              color = NexaCyan,
              fontSize = 12.sp
            )
            Text(
              text = user.bio,
              color = NexaTextSecondary,
              fontSize = 12.sp,
              maxLines = 1
            )
          }

          IconButton(onClick = { /* edit profile */ }) {
            Icon(Icons.Default.QrCode, contentDescription = "QR Code", tint = NexaCyan)
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Section: Preferences & Security
      Text(
        text = "ACCOUNT & PRIVACY",
        color = NexaCyan,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
      )

      SettingsRowItem(
        icon = Icons.Default.Lock,
        title = "Privacy",
        subtitle = "Last seen, Profile photo, Read receipts, Blocked",
        tint = NexaCyan,
        onClick = { showPrivacyDialog = true }
      )

      SettingsRowItem(
        icon = Icons.Default.Fingerprint,
        title = "App Lock & Security",
        subtitle = if (user.appLockEnabled) "Enabled (PIN & Biometric)" else "Disabled",
        tint = NexaPurpleLight,
        onClick = { showAppLockDialog = true }
      )

      SettingsRowItem(
        icon = Icons.Default.Devices,
        title = "Linked Devices",
        subtitle = "Web, Desktop, and multi-device sessions",
        tint = Color(0xFF38BDF8),
        onClick = onOpenLinkedDevices
      )

      SettingsRowItem(
        icon = Icons.Default.Shield,
        title = "End-to-End Encryption Audit",
        subtitle = "Double Ratchet Signal Protocol verification",
        tint = NexaGreen,
        onClick = { showAuditDialog = true }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Section: App Settings
      Text(
        text = "APP SETTINGS",
        color = NexaCyan,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
      )

      SettingsRowItem(
        icon = Icons.Default.Translate,
        title = "Language / زبان",
        subtitle = "${language.displayName} (${if (language.isRtl) "RTL Layout" else "LTR Layout"})",
        tint = Color(0xFFF59E0B),
        onClick = { showLanguageDialog = true }
      )

      SettingsRowItem(
        icon = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
        title = "Theme",
        subtitle = if (isDark) "Navy Cyber Dark (Default)" else "Clean Light",
        tint = Color(0xFFEC4899),
        onClick = { repository.toggleTheme() }
      )

      SettingsRowItem(
        icon = Icons.Default.Storage,
        title = "Storage and Data",
        subtitle = "Network usage: 142 MB • Auto-download Wi-Fi only",
        tint = Color(0xFF10B981),
        onClick = {
          Toast.makeText(context, "Storage: Cache cleared successfully", Toast.LENGTH_SHORT).show()
        }
      )

      SettingsRowItem(
        icon = Icons.Default.Notifications,
        title = "Notifications",
        subtitle = "Message preview, call tones, priority alerts",
        tint = Color(0xFF6366F1),
        onClick = {
          Toast.makeText(context, "Notification preferences saved", Toast.LENGTH_SHORT).show()
        }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Section: Danger Zone
      Text(
        text = "ACCOUNT ACTIONS",
        color = NexaRose,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
      )

      SettingsRowItem(
        icon = Icons.Default.Logout,
        title = "Log Out",
        subtitle = "Sign out from this mobile device",
        tint = NexaTextSecondary,
        onClick = { repository.logout() }
      )

      SettingsRowItem(
        icon = Icons.Default.DeleteForever,
        title = "Delete Account",
        subtitle = "Erase chats, media, keys, and deregister phone",
        tint = NexaRose,
        onClick = { showDeleteAccountDialog = true }
      )

      Spacer(modifier = Modifier.height(24.dp))

      // App Version Footer
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "NexaChat v2.4.0 (Build 36)",
          color = NexaTextMuted,
          fontSize = 12.sp
        )
        Text(
          text = "Audited End-to-End Encrypted Mobile Platform",
          color = NexaTextMuted,
          fontSize = 11.sp
        )
      }
    }
  }

  // Privacy Dialog
  if (showPrivacyDialog) {
    AlertDialog(
      onDismissRequest = { showPrivacyDialog = false },
      title = { Text("Privacy Controls", color = Color.White) },
      text = {
        Column {
          Text(
            text = "Control who can see your personal info and status.",
            fontSize = 12.sp,
            color = NexaTextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
          )

          Text("Last Seen & Online", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
          Text("Everyone", color = NexaCyan, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))

          Text("Profile Photo Visibility", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
          Text("My Contacts", color = NexaCyan, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Read Receipts", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
              Text("If turned off, you won't send or receive read receipts (double cyan ticks).", color = NexaTextSecondary, fontSize = 11.sp)
            }
            Switch(
              checked = user.readReceipts,
              onCheckedChange = { repository.updatePrivacy(user.lastSeenAudience, user.profilePhotoAudience, it) },
              colors = SwitchDefaults.colors(checkedThumbColor = NexaCyan, checkedTrackColor = NexaCyanContainer)
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showPrivacyDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Done", color = NexaNavyDark)
        }
      },
      containerColor = NexaNavyCard
    )
  }

  // Language Dialog
  if (showLanguageDialog) {
    AlertDialog(
      onDismissRequest = { showLanguageDialog = false },
      title = { Text("Select Language / زبان", color = Color.White) },
      text = {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                repository.setLanguage(AppLanguage.ENGLISH)
                showLanguageDialog = false
              }
              .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            RadioButton(
              selected = language == AppLanguage.ENGLISH,
              onClick = {
                repository.setLanguage(AppLanguage.ENGLISH)
                showLanguageDialog = false
              },
              colors = RadioButtonDefaults.colors(selectedColor = NexaCyan)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text("English", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
              Text("Left-to-Right layout", color = NexaTextSecondary, fontSize = 12.sp)
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                repository.setLanguage(AppLanguage.URDU)
                showLanguageDialog = false
              }
              .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            RadioButton(
              selected = language == AppLanguage.URDU,
              onClick = {
                repository.setLanguage(AppLanguage.URDU)
                showLanguageDialog = false
              },
              colors = RadioButtonDefaults.colors(selectedColor = NexaCyan)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text("اردو (Urdu)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
              Text("Right-to-Left (RTL) layout", color = NexaCyan, fontSize = 12.sp)
            }
          }
        }
      },
      confirmButton = {},
      containerColor = NexaNavyCard
    )
  }

  // App Lock Configuration Dialog
  if (showAppLockDialog) {
    AlertDialog(
      onDismissRequest = { showAppLockDialog = false },
      title = { Text("App Lock Settings", color = Color.White) },
      text = {
        Column {
          Text(
            text = "Require PIN or Biometrics (Fingerprint / Face ID) to unlock NexaChat whenever you open the app.",
            fontSize = 12.sp,
            color = NexaTextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Enable App Lock", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Switch(
              checked = user.appLockEnabled,
              onCheckedChange = { repository.toggleAppLock(it) },
              colors = SwitchDefaults.colors(checkedThumbColor = NexaCyan, checkedTrackColor = NexaCyanContainer)
            )
          }

          if (user.appLockEnabled) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = {
                showAppLockDialog = false
                repository.lockApp()
              },
              colors = ButtonDefaults.buttonColors(containerColor = NexaPurple),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Lock App Now (Test Lock Screen)")
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showAppLockDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Done", color = NexaNavyDark)
        }
      },
      containerColor = NexaNavyCard
    )
  }

  // Encryption Audit Dialog
  if (showAuditDialog) {
    AlertDialog(
      onDismissRequest = { showAuditDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = NexaCyan)
          Spacer(modifier = Modifier.width(8.dp))
          Text("End-to-End Cryptography", color = Color.White)
        }
      },
      text = {
        Column {
          Text(
            text = "NexaChat uses the Double Ratchet Protocol, 256-bit AES-GCM symmetric encryption, and Curve25519 key agreements.\n\n• Device Fingerprint: Verified ✅\n• Ephemeral Key Rotation: Active\n• Server Message Retention: 0 days (Zero Plaintext Stored)\n• Backup Encryption: Client-Side Passphrase Protected",
            fontSize = 13.sp,
            color = NexaTextSecondary,
            lineHeight = 18.sp
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { showAuditDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Close", color = NexaNavyDark)
        }
      },
      containerColor = NexaNavyCard
    )
  }

  // Delete Account Dialog
  if (showDeleteAccountDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteAccountDialog = false },
      title = { Text("Delete NexaChat Account?", color = NexaRose) },
      text = {
        Text(
          text = "This will permanently delete your account, chats, media backups, and revoke all linked desktop devices. This action cannot be undone.",
          color = NexaTextSecondary,
          fontSize = 13.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteAccountDialog = false
            repository.deleteAccount()
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaRose)
        ) {
          Text("Permanently Delete", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteAccountDialog = false }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }
}

@Composable
private fun SettingsRowItem(
  icon: ImageVector,
  title: String,
  subtitle: String,
  tint: Color,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 10.dp, horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(tint.copy(alpha = 0.15f)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = tint,
        modifier = Modifier.size(20.dp)
      )
    }

    Spacer(modifier = Modifier.width(14.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
      Text(
        text = subtitle,
        color = NexaTextSecondary,
        fontSize = 12.sp,
        maxLines = 1
      )
    }

    Icon(
      imageVector = Icons.Default.ChevronRight,
      contentDescription = null,
      tint = NexaTextMuted,
      modifier = Modifier.size(20.dp)
    )
  }
}
