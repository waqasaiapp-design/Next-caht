package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.NexaRepository
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.NexaChatTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val repository = NexaRepository.get()

    setContent {
      val isDarkMode by repository.isDarkMode.collectAsState()

      NexaChatTheme(darkTheme = isDarkMode) {
        MainAppScreen(
          repository = repository,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
