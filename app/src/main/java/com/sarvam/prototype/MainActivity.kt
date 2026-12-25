package com.sarvam.prototype

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sarvam.prototype.ui.LaunchScreen
import com.sarvam.prototype.ui.theme.SarvamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SarvamTheme {
                LaunchScreen()
            }
        }
    }
}
