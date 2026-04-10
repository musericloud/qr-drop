package com.musericloud.qrdrop.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.musericloud.qrdrop.models.Screen

@Composable
fun MainScreen() {
    var currentScreen by rememberSaveable { mutableStateOf(Screen.Generate) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen == Screen.Generate,
                    onClick = { currentScreen = Screen.Generate },
                    icon = { Icon(Icons.Default.QrCode, contentDescription = "Generate") },
                    label = { Text("Generate") },
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Scan,
                    onClick = { currentScreen = Screen.Scan },
                    icon = { Icon(Icons.Default.CameraAlt, contentDescription = "Scan") },
                    label = { Text("Scan") },
                )
            }
        }
    ) { innerPadding ->
        when (currentScreen) {
            Screen.Generate -> QRGeneratorScreen(modifier = Modifier.padding(innerPadding))
            Screen.Scan -> QRScannerScreen(modifier = Modifier.padding(innerPadding))
        }
    }
}
