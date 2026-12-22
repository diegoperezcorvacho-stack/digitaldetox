package com.tuusuario.digitaldetox

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeScreen(
    avatarViewModel: AvatarViewModel = viewModel(),
    onCelebrate: (CelebrationType) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    var secondsRemaining by remember { mutableStateOf(-1L) }
    var isMonitoring by remember { mutableStateOf(false) }
    var isPreview by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf(DetoxMode.FOCUS) }
    var showSuccessCard by remember { mutableStateOf(false) }

    // Launcher for permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            iniciarServicio(context, selectedMode == DetoxMode.PREVIEW)
        } else {
            Toast.makeText(context, context.getString(R.string.notification_permission_needed), Toast.LENGTH_SHORT).show()
        }
    }

    // Effect to update UI state every second
    LaunchedEffect(Unit) {
        while (true) {
            val prefs = context.getSharedPreferences("DetoxPrefs", Context.MODE_PRIVATE)
            val remaining = prefs.getLong("seconds_remaining", -1L)
            val preview = prefs.getBoolean("is_preview", false)
            
            secondsRemaining = remaining
            isMonitoring = remaining >= 0
            isPreview = preview

            val avatarState = avatarViewModel.uiState.value

            // Check for success or failure
            if (prefs.getBoolean("detox_success_pending", false)) {
                avatarViewModel.completeDaySuccessfully()
                prefs.edit { putBoolean("detox_success_pending", false) }
                showSuccessCard = true
                onCelebrate(CelebrationType.SessionComplete())
            } else if (prefs.getBoolean("detox_failure_pending", false)) {
                avatarViewModel.failDay()
                prefs.edit { putBoolean("detox_failure_pending", false) }
            }

            // Check for level up celebration (triggered by completeDaySuccessfully if level increases)
            if (avatarState.levelUpPending) {
                onCelebrate(CelebrationType.LevelUp(avatarState.level))
                avatarViewModel.clearSnackbarMessage() // This resets levelUpPending
            }

            delay(500)
        }
    }

    // Hide success card after delay
    LaunchedEffect(showSuccessCard) {
        if (showSuccessCard) {
            delay(8000)
            showSuccessCard = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AvatarDashboardCard(
            viewModel = avatarViewModel,
            onNavigateToSelector = { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                // Se maneja vía Drawer en MainActivity, pero agregamos haptics al clic
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        ModernModeSelector(
            selectedMode = selectedMode,
            onModeSelected = { 
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedMode = it 
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedVisibility(visible = showSuccessCard) {
            SuccessCard()
        }

        Spacer(modifier = Modifier.height(24.dp))

        val displaySeconds = if (isMonitoring) secondsRemaining 
                            else (if (selectedMode == DetoxMode.PREVIEW) 10L else 8 * 3600L)
        
        val totalSeconds = if (isMonitoring) (if (isPreview) 10 else 8 * 3600) 
                          else (if (selectedMode == DetoxMode.PREVIEW) 10 else 8 * 3600)
        
        val progress = if (isMonitoring) (totalSeconds - displaySeconds).toFloat() / totalSeconds else 0f
        
        val subtitle = when {
            isMonitoring -> "Sesión en curso..."
            selectedMode == DetoxMode.PREVIEW -> "Sesión de prueba"
            else -> "Listo para iniciar"
        }

        ModernTimer(
            timeStr = formatTime(displaySeconds.toInt()),
            progress = progress,
            subtitle = subtitle
        )

        Spacer(modifier = Modifier.height(48.dp))

        MainButton(
            isMonitoring = isMonitoring,
            mode = selectedMode,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if (!isMonitoring) {
                    checkAndStart(context, permissionLauncher, selectedMode)
                } else {
                    stopService(context)
                }
            }
        )
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun SuccessCard() {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("¡Felicidades!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Completaste tu sesión con éxito.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun MainButton(isMonitoring: Boolean, mode: DetoxMode, onClick: () -> Unit) {
    val buttonText = if (isMonitoring) "Detener" 
                    else if (mode == DetoxMode.PREVIEW) "Iniciar Práctica (10s)" 
                    else "Iniciar Desconexión"
    
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(0.85f).height(64.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (isMonitoring) listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                                 else listOf(MaterialTheme.colorScheme.primary, Color(0xFF10B981))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (isMonitoring) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text(buttonText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }
    }
}

private fun checkAndStart(context: Context, launcher: androidx.activity.result.ActivityResultLauncher<String>, mode: DetoxMode) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            iniciarServicio(context, mode == DetoxMode.PREVIEW)
        } else {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    } else {
        iniciarServicio(context, mode == DetoxMode.PREVIEW)
    }
}

private fun iniciarServicio(context: Context, isPreview: Boolean) {
    val seconds = if (isPreview) 10L else 8 * 3600L
    context.getSharedPreferences("DetoxPrefs", Context.MODE_PRIVATE).edit { 
        putLong("seconds_remaining", seconds)
        putBoolean("is_preview", isPreview)
    }
    val intent = Intent(context, DetoxService::class.java).apply {
        putExtra(DetoxService.EXTRA_IS_PREVIEW, isPreview)
    }
    ContextCompat.startForegroundService(context, intent)
}

private fun stopService(context: Context) {
    val intent = Intent(context, DetoxService::class.java).apply {
        action = DetoxService.ACTION_STOP
    }
    context.startService(intent)
}

private fun formatTime(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
}
