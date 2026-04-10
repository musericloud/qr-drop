package com.musericloud.qrdrop.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.musericloud.qrdrop.services.ClipboardService
import com.musericloud.qrdrop.services.QRScannerService

@Composable
fun QRScannerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var scannedText by remember { mutableStateOf("") }
    var hasCopied by remember { mutableStateOf(false) }
    var scanGeneration by remember { mutableIntStateOf(0) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Scan QR Code",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (hasPermission) {
            CameraPreviewSection(
                isActive = scannedText.isEmpty(),
                scanGeneration = scanGeneration,
                onCodeScanned = { code ->
                    if (scannedText.isEmpty()) {
                        scannedText = code
                    }
                },
                modifier = Modifier.weight(1f),
            )
        } else {
            PermissionDeniedSection(
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.weight(1f),
            )
        }

        AnimatedVisibility(
            visible = scannedText.isNotEmpty(),
            enter = slideInVertically { it },
        ) {
            ResultSection(
                scannedText = scannedText,
                hasCopied = hasCopied,
                onCopy = {
                    ClipboardService.write(context, scannedText)
                    hasCopied = true
                },
                onRescan = {
                    scannedText = ""
                    hasCopied = false
                    scanGeneration++
                },
            )
        }
    }
}

@Composable
private fun CameraPreviewSection(
    isActive: Boolean,
    scanGeneration: Int,
    onCodeScanned: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner, scanGeneration) {
        QRScannerService.bindCamera(context, lifecycleOwner, previewView, onCodeScanned)
        onDispose { }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        if (isActive) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
            )
        }
    }
}

@Composable
private fun PermissionDeniedSection(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            Icons.Default.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Camera permission is required to scan QR codes",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onRequestPermission) {
            Text("Grant Permission")
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ResultSection(
    scannedText: String,
    hasCopied: Boolean,
    onCopy: () -> Unit,
    onRescan: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Scanned Text",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = scannedText)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onCopy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null)
            Text(
                text = if (hasCopied) " Copied!" else " Copy to Clipboard",
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        TextButton(
            onClick = onRescan,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Scan Again")
        }
    }
}
