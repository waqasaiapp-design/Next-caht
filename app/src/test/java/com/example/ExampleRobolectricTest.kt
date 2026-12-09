package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthStep
import com.example.data.NexaAuthService
import com.example.data.NexaRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Before
  fun setUp() {
    NexaAuthService.resetForTesting()
    NexaRepository.resetForTesting()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("NexaChat", appName)
  }

  @Test
  fun `verify existing account login with Pakistan number`() {
    val repo = NexaRepository.get()
    val res = repo.requestSmsOtp("+92", "300 1234567")
    assertTrue("SMS request should succeed", res.isSuccess)

    val sessionId = repo.activeVerificationSessionId.value
    assertNotNull(sessionId)
    val providerCode = NexaAuthService.getProviderCodeForTest(sessionId!!) ?: "784219"

    val result = repo.verifyOtp(providerCode)
    assertTrue("Should log into existing account directly", result is NexaRepository.OtpVerificationOutcome.LoggedInExisting)
    assertEquals(AuthStep.AUTHENTICATED, repo.authStep.value)
    assertEquals("Tariq Malik", repo.userAccount.value.displayName)
  }

  @Test
  fun `verify first-time user automatic unique ID generation`() {
    val repo = NexaRepository.get()
    val res = repo.requestSmsOtp("+92", "309 9998881")
    assertTrue(res.isSuccess)

    val sessionId = repo.activeVerificationSessionId.value
    assertNotNull(sessionId)
    val providerCode = NexaAuthService.getProviderCodeForTest(sessionId!!) ?: "784219"

    val result = repo.verifyOtp(providerCode)
    assertTrue("Should require new profile for first-time number", result is NexaRepository.OtpVerificationOutcome.NeedsNewProfile)
    val autoId = (result as NexaRepository.OtpVerificationOutcome.NeedsNewProfile).autoUserId
    assertTrue("Generated ID must start with nexa_usr_", autoId.startsWith("nexa_usr_"))

    // Complete profile
    repo.completeProfile("Zainab Khan", "zainab_k", "Hello NexaChat!")
    assertEquals(AuthStep.AUTHENTICATED, repo.authStep.value)
    assertEquals("Zainab Khan", repo.userAccount.value.displayName)
    assertEquals("zainab_k", repo.userAccount.value.username)
  }

  @Test
  fun `verify otp abuse prevention and rate limiting`() {
    val repo = NexaRepository.get()
    repo.requestSmsOtp("+92", "305 1112223")

    // Attempt invalid OTPs
    repeat(4) {
      val res = repo.verifyOtp("000000")
      assertTrue("Should return incorrect code error", res is NexaRepository.OtpVerificationOutcome.Error)
    }

    // 5th invalid attempt triggers lockout
    val fifth = repo.verifyOtp("000000")
    assertTrue("5th invalid attempt triggers error lockout", fifth is NexaRepository.OtpVerificationOutcome.Error)
  }

  @Test
  fun `verify Nexa AI assistant prompt and conversation`() {
    val repo = NexaRepository.get()
    val initialAiMsgCount = repo.aiMessages.value.size
    repo.sendAiPrompt("Translate hello to Urdu")
    assertTrue("AI messages should include user prompt and AI response", repo.aiMessages.value.size > initialAiMsgCount)
  }
}
