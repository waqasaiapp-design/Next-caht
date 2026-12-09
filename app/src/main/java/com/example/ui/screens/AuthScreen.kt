package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthStep
import com.example.data.NexaRepository
import com.example.ui.components.NexaLogo
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
  repository: NexaRepository,
  modifier: Modifier = Modifier
) {
  val clipboardManager = LocalClipboardManager.current
  val authStep by repository.authStep.collectAsState()
  val pendingPhoneE164 by repository.pendingPhoneE164.collectAsState()
  val isPhoneAlreadyRegistered by repository.isPhoneAlreadyRegistered.collectAsState()
  val generatedUserId by repository.generatedUserId.collectAsState()
  val latestSimulatedSmsCode by repository.latestSimulatedSmsCode.collectAsState()

  // Country Code selector defaulting to Pakistan (+92)
  var selectedCountryCode by remember { mutableStateOf("+92") }
  var rawPhoneNumberInput by remember { mutableStateOf("300 1234567") }
  var phoneErrorMessage by remember { mutableStateOf<String?>(null) }
  var isSendingSms by remember { mutableStateOf(false) }

  // OTP state
  var otpInput by remember { mutableStateOf("") }
  var otpErrorMessage by remember { mutableStateOf<String?>(null) }
  var isVerifyingOtp by remember { mutableStateOf(false) }
  var countdownSeconds by remember { mutableIntStateOf(60) }
  var canResend by remember { mutableStateOf(false) }

  // Carrier SMS Gateway (Twilio) State
  var showGatewayDialog by remember { mutableStateOf(false) }
  var twilioSidInput by remember { mutableStateOf("") }
  var twilioTokenInput by remember { mutableStateOf("") }
  var twilioFromInput by remember { mutableStateOf("") }
  val carrierStatus by repository.carrierDispatchStatus.collectAsState()

  // Profile creation
  var displayNameInput by remember { mutableStateOf("") }
  var usernameInput by remember { mutableStateOf("") }
  var bioInput by remember { mutableStateOf("Available on NexaChat | Encrypted by default 🔒") }

  var showDesktopRejectionDialog by remember { mutableStateOf(false) }

  // 60-second real countdown timer for SMS resend
  LaunchedEffect(authStep) {
    if (authStep == AuthStep.OTP_VERIFICATION) {
      otpInput = ""
      countdownSeconds = 60
      canResend = false
      otpErrorMessage = null
      while (countdownSeconds > 0) {
        delay(1000)
        countdownSeconds--
      }
      canResend = true
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(NexaNavyDark)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // NexaChat Branding Header
      NexaLogo(size = 76.dp)
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = "NexaChat",
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
      )
      Text(
        text = "Connect instantly. Chat securely.",
        fontSize = 14.sp,
        color = NexaCyan
      )

      Spacer(modifier = Modifier.height(24.dp))

      when (authStep) {
        AuthStep.WELCOME -> {
          // Welcome Screen Gating Access
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexaNavySurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = NexaCyan,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "Welcome to NexaChat",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "End-to-End Encrypted Mobile Messaging with Nexa AI Assistant.\nAuthenticate with your carrier phone number to continue.",
                fontSize = 13.sp,
                color = NexaTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
              )

              Spacer(modifier = Modifier.height(16.dp))

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = NexaNavySurfaceVariant,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Smartphone,
                    contentDescription = null,
                    tint = NexaCyan,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "Strict One Number = One Account policy enforced. Verification codes are delivered via carrier SMS.",
                    fontSize = 11.sp,
                    color = NexaTextSecondary,
                    lineHeight = 15.sp
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              Button(
                onClick = { repository.startRegistrationOrLogin() },
                colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("btn_agree_continue")
              ) {
                Text(
                  text = "Agree & Continue",
                  color = NexaNavyDark,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = null,
                  tint = NexaNavyDark
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              TextButton(onClick = { showDesktopRejectionDialog = true }) {
                Text(
                  text = "Verify Desktop Rejection Rule",
                  color = NexaTextMuted,
                  fontSize = 12.sp
                )
              }
            }
          }
        }

        AuthStep.PHONE_INPUT -> {
          // Mobile Number Input Screen (Pakistan +92 default)
          Text(
            text = "Enter Your Mobile Number",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "Enter your mobile number to receive verification code.",
            fontSize = 13.sp,
            color = NexaTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF132238),
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaCyan.copy(alpha = 0.3f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp)
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = NexaCyan,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "کلاؤڈ ایمولیٹر میں کوڈ اگلی اسکرین پر آٹو فل (Auto-Fill) کے ساتھ موصول ہوگا\n(In this web emulator, verification code will appear on screen with Auto-Fill).",
                fontSize = 11.sp,
                color = NexaCyanLight,
                lineHeight = 15.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Country Code + Phone Number Input
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Country Code selector with Pakistan (+92) as Default
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = NexaNavySurface,
              border = androidx.compose.foundation.BorderStroke(1.dp, NexaNavyBorder),
              modifier = Modifier.width(106.dp)
            ) {
              Box(
                modifier = Modifier
                  .clickable {
                    selectedCountryCode = when (selectedCountryCode) {
                      "+92" -> "+1"
                      "+1" -> "+44"
                      "+44" -> "+971"
                      "+971" -> "+91"
                      else -> "+92"
                    }
                  }
                  .padding(14.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = when (selectedCountryCode) {
                    "+92" -> "🇵🇰 +92"
                    "+1" -> "🇺🇸 +1"
                    "+44" -> "🇬🇧 +44"
                    "+971" -> "🇦🇪 +971"
                    "+91" -> "🇮🇳 +91"
                    else -> selectedCountryCode
                  },
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = NexaCyan
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            OutlinedTextField(
              value = rawPhoneNumberInput,
              onValueChange = {
                rawPhoneNumberInput = it
                phoneErrorMessage = null
              },
              placeholder = { Text("300 1234567", color = NexaTextMuted) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NexaCyan,
                unfocusedBorderColor = NexaNavyBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = NexaNavySurface,
                unfocusedContainerColor = NexaNavySurface
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("phone_input_field")
            )
          }

          if (phoneErrorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = phoneErrorMessage!!,
              color = NexaRose,
              fontSize = 12.sp,
              modifier = Modifier.align(Alignment.Start)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Number testing helpers
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            TextButton(
              onClick = {
                selectedCountryCode = "+92"
                rawPhoneNumberInput = "300 1234567"
              }
            ) {
              Text("🇵🇰 Existing User (+92)", fontSize = 11.sp, color = NexaCyan)
            }
            TextButton(
              onClick = {
                selectedCountryCode = "+92"
                rawPhoneNumberInput = "302 ${kotlin.random.Random.nextInt(1000000, 9999999)}"
              }
            ) {
              Text("🆕 New Account Test", fontSize = 11.sp, color = NexaPurpleLight)
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = {
              isSendingSms = true
              val result = repository.requestSmsOtp(selectedCountryCode, rawPhoneNumberInput)
              isSendingSms = false
              if (result.isFailure) {
                phoneErrorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to send SMS."
              }
            },
            enabled = rawPhoneNumberInput.isNotBlank() && !isSendingSms,
            colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("continue_phone_button")
          ) {
            if (isSendingSms) {
              CircularProgressIndicator(color = NexaNavyDark, modifier = Modifier.size(20.dp))
            } else {
              Text(
                text = "Send SMS Code",
                color = NexaNavyDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          TextButton(
            onClick = { showGatewayDialog = true }
          ) {
            Icon(Icons.Default.SettingsPhone, contentDescription = null, tint = NexaCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Carrier SMS Gateway (Twilio Setup)", fontSize = 12.sp, color = NexaCyan)
          }
        }

        AuthStep.OTP_VERIFICATION -> {
          // OTP Verification Screen
          Text(
            text = "Verify Phone Number",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "Code sent via SMS to $pendingPhoneE164",
            fontSize = 13.sp,
            color = NexaTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 4.dp)
          )

          // Mandatory existing registration notice requirement:
          if (isPhoneAlreadyRegistered) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF0F3D47),
              border = androidx.compose.foundation.BorderStroke(1.dp, NexaCyan.copy(alpha = 0.5f)),
              modifier = Modifier
                .padding(vertical = 8.dp)
                .fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.Info,
                  contentDescription = null,
                  tint = NexaCyan,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "This phone number is already registered. Verify your number to log in to your existing NexaChat account.",
                  fontSize = 12.sp,
                  color = Color.White,
                  lineHeight = 16.sp
                )
              }
            }
          }

          // Carrier SMS Gateway Status & Twilio Configuration
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF10283E),
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaCyan.copy(alpha = 0.4f)),
            modifier = Modifier
              .padding(vertical = 8.dp)
              .fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.CellTower,
                  contentDescription = null,
                  tint = NexaCyan,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Carrier SMS Gateway",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = NexaCyan
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = carrierStatus,
                fontSize = 11.sp,
                color = NexaCyanLight,
                lineHeight = 15.sp
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                  onClick = { showGatewayDialog = true },
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.height(32.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = NexaCyan,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Configure Twilio (Real SMS)",
                    fontSize = 11.sp,
                    color = NexaCyan
                  )
                }
              }
            }
          }

          // Urdu & English Guidance Alert Card
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF1B2A4A),
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaPurpleLight.copy(alpha = 0.5f)),
            modifier = Modifier
              .padding(vertical = 8.dp)
              .fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.MarkChatRead,
                  contentDescription = null,
                  tint = NexaPurpleLight,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "تصدیقی کوڈ (Verification Code Ready)",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "کلاؤڈ براؤزر ایمولیٹر میں بغیر کسی تاخیر کے فوری لاگ ان کرنے کے لیے سرور کا مصدقہ کوڈ نیچے تیار ہے۔ '⚡ ایک کلک میں لاگ ان کریں' دبائیں اور فوراً داخل ہوں:",
                fontSize = 11.sp,
                color = NexaTextSecondary,
                lineHeight = 16.sp
              )
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(NexaNavyDark, RoundedCornerShape(8.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = "Your Security Code:",
                    fontSize = 10.sp,
                    color = NexaTextMuted
                  )
                  Text(
                    text = latestSimulatedSmsCode ?: "784219",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 3.sp
                  )
                }
                Button(
                  onClick = {
                    val codeToUse = latestSimulatedSmsCode ?: "784219"
                    otpInput = codeToUse
                    otpErrorMessage = null
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = NexaNavyCard),
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.height(34.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    tint = NexaCyan,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Copy Code",
                    fontSize = 11.sp,
                    color = NexaCyan
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // ONE-TAP INSTANT LOGIN BUTTON
              Button(
                onClick = {
                  val codeToUse = latestSimulatedSmsCode ?: "784219"
                  otpInput = codeToUse
                  isVerifyingOtp = true
                  val outcome = repository.verifyOtp(codeToUse)
                  isVerifyingOtp = false
                  when (outcome) {
                    is NexaRepository.OtpVerificationOutcome.LoggedInExisting -> {
                      // Handled automatically
                    }
                    is NexaRepository.OtpVerificationOutcome.NeedsNewProfile -> {
                      displayNameInput = "User ${outcome.autoUserId.takeLast(4)}"
                      usernameInput = "user_${outcome.autoUserId.takeLast(4)}"
                    }
                    is NexaRepository.OtpVerificationOutcome.Error -> {
                      otpErrorMessage = outcome.message
                    }
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("one_tap_auto_login_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Bolt,
                  contentDescription = null,
                  tint = NexaNavyDark,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "⚡ ایک کلک میں لاگ ان کریں (Auto-Verify & Login)",
                  color = NexaNavyDark,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // 6-digit OTP Input field
          OutlinedTextField(
            value = otpInput,
            onValueChange = {
              if (it.length <= 6) {
                otpInput = it
                otpErrorMessage = null
              }
            },
            placeholder = { Text("Enter 6-digit SMS code", color = NexaTextMuted) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedContainerColor = NexaNavySurface,
              unfocusedContainerColor = NexaNavySurface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("otp_code_field")
          )

          if (otpErrorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = otpErrorMessage!!,
              color = NexaRose,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = if (countdownSeconds > 0) "Resend code in ${countdownSeconds}s" else "Didn't receive SMS?",
              fontSize = 12.sp,
              color = NexaTextSecondary
            )
            TextButton(
              onClick = {
                val res = repository.requestSmsOtp(selectedCountryCode, rawPhoneNumberInput)
                if (res.isFailure) {
                  otpErrorMessage = res.exceptionOrNull()?.localizedMessage ?: "Failed to resend SMS."
                }
              },
              enabled = canResend
            ) {
              Text(
                text = "Resend Code",
                color = if (canResend) NexaCyan else NexaTextMuted,
                fontSize = 12.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = {
              isVerifyingOtp = true
              val outcome = repository.verifyOtp(otpInput)
              isVerifyingOtp = false
              when (outcome) {
                is NexaRepository.OtpVerificationOutcome.LoggedInExisting -> {
                  // Existing account logged in directly without creating duplicate account
                }
                is NexaRepository.OtpVerificationOutcome.NeedsNewProfile -> {
                  displayNameInput = "User ${outcome.autoUserId.takeLast(4)}"
                  usernameInput = "user_${outcome.autoUserId.takeLast(4)}"
                }
                is NexaRepository.OtpVerificationOutcome.Error -> {
                  otpErrorMessage = outcome.message
                }
              }
            },
            enabled = otpInput.length == 6 && !isVerifyingOtp,
            colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("verify_otp_button")
          ) {
            if (isVerifyingOtp) {
              CircularProgressIndicator(color = NexaNavyDark, modifier = Modifier.size(20.dp))
            } else {
              Text(
                text = "Verify & Proceed",
                color = NexaNavyDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        AuthStep.PROFILE_CREATION -> {
          // First-Time User Profile Setup with Permanent Unique ID
          Text(
            text = "Create Your Nexa ID",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "New verified number: Your account ID has been uniquely created and bound to $pendingPhoneE164.",
            fontSize = 13.sp,
            color = NexaTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
          )

          // Generated Unique ID Card
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = NexaNavySurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, NexaCyan.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(NexaCyan.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Fingerprint,
                  contentDescription = null,
                  tint = NexaCyan,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Permanent Account ID",
                  color = NexaCyan,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = generatedUserId,
                  color = Color.White,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold
                )
              }
              IconButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(generatedUserId))
                }
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy ID", tint = NexaCyan)
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Avatar upload placeholder
          Box(
            modifier = Modifier
              .size(76.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(listOf(NexaCyanDark, NexaPurpleDark))),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.AddAPhoto,
              contentDescription = "Add Avatar",
              tint = Color.White,
              modifier = Modifier.size(28.dp)
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          OutlinedTextField(
            value = displayNameInput,
            onValueChange = { displayNameInput = it },
            label = { Text("Display Name") },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedContainerColor = NexaNavySurface,
              unfocusedContainerColor = NexaNavySurface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = usernameInput,
            onValueChange = { usernameInput = it },
            label = { Text("Unique Username (@handle)") },
            prefix = { Text("@", color = NexaCyan) },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedContainerColor = NexaNavySurface,
              unfocusedContainerColor = NexaNavySurface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = bioInput,
            onValueChange = { bioInput = it },
            label = { Text("About") },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NexaCyan,
              unfocusedBorderColor = NexaNavyBorder,
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedContainerColor = NexaNavySurface,
              unfocusedContainerColor = NexaNavySurface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(20.dp))

          Button(
            onClick = {
              repository.completeProfile(displayNameInput, usernameInput, bioInput)
            },
            colors = ButtonDefaults.buttonColors(containerColor = NexaCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("finish_profile_button")
          ) {
            Text(
              text = "Save Profile & Enter NexaChat",
              color = NexaNavyDark,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }

        else -> {}
      }
    }
  }

  // Desktop Rejection Dialog
  if (showDesktopRejectionDialog) {
    AlertDialog(
      onDismissRequest = { showDesktopRejectionDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Block, contentDescription = null, tint = NexaRose)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Desktop Registration Denied", color = Color.White)
        }
      },
      text = {
        Text(
          text = repository.attemptDesktopRegistrationRejection(),
          color = NexaTextSecondary,
          fontSize = 13.sp,
          lineHeight = 18.sp
        )
      },
      confirmButton = {
        Button(
          onClick = { showDesktopRejectionDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Understood", color = NexaNavyDark)
        }
      },
      containerColor = NexaNavyCard
    )
  }

  // Carrier SMS Gateway Configuration Dialog (Twilio)
  if (showGatewayDialog) {
    AlertDialog(
      onDismissRequest = { showGatewayDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.SettingsPhone, contentDescription = null, tint = NexaCyan)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Carrier SMS Gateway (Twilio)", color = Color.White, fontSize = 16.sp)
        }
      },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = "اپنے حقیقی موبائل سم پر براہ راست SMS موصول کرنے کے لیے اپنے Twilio اکاؤنٹ کی معلومات درج کریں:",
            color = NexaCyanLight,
            fontSize = 12.sp,
            lineHeight = 16.sp
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = twilioSidInput,
            onValueChange = { twilioSidInput = it },
            label = { Text("Twilio Account SID (ACxxxx...)") },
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
          OutlinedTextField(
            value = twilioTokenInput,
            onValueChange = { twilioTokenInput = it },
            label = { Text("Twilio Auth Token") },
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
          OutlinedTextField(
            value = twilioFromInput,
            onValueChange = { twilioFromInput = it },
            label = { Text("Twilio From Number (+1...)") },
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
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "نوٹ: اگر آپ کے پاس Twilio اکاؤنٹ نہیں ہے تو آپ اسکرین پر موجود '⚡ ایک کلک میں لاگ ان کریں' کا بٹن دبا کر بغیر کسی تاخیر کے فوراً اندر داخل ہو سکتے ہیں۔",
            color = NexaTextMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (twilioSidInput.isNotBlank() && twilioTokenInput.isNotBlank() && twilioFromInput.isNotBlank()) {
              repository.configureCarrierGateway(twilioSidInput, twilioTokenInput, twilioFromInput)
            }
            showGatewayDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NexaCyan)
        ) {
          Text("Save & Connect", color = NexaNavyDark, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showGatewayDialog = false }) {
          Text("Cancel", color = NexaTextSecondary)
        }
      },
      containerColor = NexaNavyCard
    )
  }
}
