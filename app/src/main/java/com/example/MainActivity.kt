package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.JanSewaApp
import com.example.ui.theme.JanSewaTheme
import com.example.ui.viewmodel.BillingViewModel
import com.example.ui.viewmodel.JanSewaViewModel
import com.example.ui.viewmodel.JanSewaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as JanSewaApplication
        val factory = JanSewaViewModelFactory(app.repository, app.preferencesRepository)

        setContent {
            val mainViewModel: JanSewaViewModel = viewModel(factory = factory)
            val billingViewModel: BillingViewModel = viewModel(factory = factory)

            JanSewaTheme {
                JanSewaApp(
                    viewModel = mainViewModel,
                    billingViewModel = billingViewModel
                )
            }
        }
    }
}
