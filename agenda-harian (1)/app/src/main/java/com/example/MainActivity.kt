package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.CatatanContent
import com.example.ui.CatatanScreen
import com.example.ui.CatatanUiState
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        CatatanScreen(modifier = Modifier.fillMaxSize())
      }
    }
  }
}

@Preview(showBackground = true, name = "MainActivityPreview")
@Composable
fun MainActivityPreview() {
  MyApplicationTheme {
    CatatanContent(
      state = CatatanUiState(isLoading = true),
      onEvent = {},
      modifier = Modifier.fillMaxSize(),
    )
  }
}
