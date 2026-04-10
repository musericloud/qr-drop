package com.musericloud.qrdrop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.musericloud.qrdrop.ui.screens.MainScreen
import com.musericloud.qrdrop.ui.theme.QRDropTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QRDropTheme {
                MainScreen()
            }
        }
    }
}
