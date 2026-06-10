package com.example.placarbotao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.theme.PlacarBotaoTheme

class MainActivity : ComponentActivity() {
  companion object {
    val themeState = mutableStateOf("DARK_NEON")
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    val repository = AppRepository(this)
    themeState.value = repository.getAppTheme()

    setContent {
      val themeName by themeState
      
      PlacarBotaoTheme(themeName = themeName) { 
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { 
          MainNavigation() 
        } 
      }
    }
  }
}
