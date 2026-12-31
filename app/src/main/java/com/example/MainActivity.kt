package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme

class MainActivity : ComponentActivity() {
  private lateinit var viewModel: CampusFitViewModel

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val repository = SharedPreferencesCampusFitRepository(applicationContext)
    val factory = CampusFitViewModel.Factory(repository = repository)
    viewModel = ViewModelProvider(this, factory)[CampusFitViewModel::class.java]

    setContent {
      CampusFitTheme {
        CampusFitApp(viewModel = viewModel)
      }
    }
  }
}
