package com.tuusuario.digitaldetox

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainMonitoringFragment : Fragment() {

    private lateinit var composeAvatarDashboard: ComposeView
    private lateinit var composeModeSelector: ComposeView
    private lateinit var composeMainAction: ComposeView

    private val avatarViewModel: AvatarViewModel by activityViewModels()
    private var currentMode = mutableStateOf(DetoxMode.FOCUS)
    private var secondsRemainingState = mutableStateOf(-1L)
    private var isMonitoringState = mutableStateOf(false)
    private var isPreviewState = mutableStateOf(false)
    private var showSuccessCardState = mutableStateOf(false)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            iniciarServicio()
        } else {
            Toast.makeText(requireContext(), getString(R.string.notification_permission_needed), Toast.LENGTH_SHORT).show()
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateLiveUI()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_main_monitoring, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        composeAvatarDashboard = view.findViewById(R.id.composeAvatarDashboard)
        composeModeSelector = view.findViewById(R.id.composeModeSelector)
        composeMainAction = view.findViewById(R.id.composeMainAction)

        setupAvatarDashboard()
        setupModeSelector()
        setupMainAction()
        scheduleReminder()
    }

    private fun setupAvatarDashboard() {
        composeAvatarDashboard.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AvatarDashboardCard(
                    viewModel = avatarViewModel,
                    onNavigateToSelector = {}
                )
            }
        }
    }

    private fun setupModeSelector() {
        composeModeSelector.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val mode by currentMode
                ModernModeSelector(
                    selectedMode = mode,
                    onModeSelected = { 
                        currentMode.value = it
                    }
                )
            }
        }
    }

    private fun setupMainAction() {
        composeMainAction.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MainActionContent()
            }
        }
    }

    @Composable
    private fun MainActionContent() {
        val secondsRemaining by secondsRemainingState
        val isMonitoring by isMonitoringState
        val isPreview by isPreviewState
        val mode by currentMode
        val showSuccessCard by showSuccessCardState

        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(visible = showSuccessCard) {
                SuccessCard()
            }

            Spacer(modifier = Modifier.height(32.dp))

            val displaySeconds = if (isMonitoring) secondsRemaining 
                                else (if (mode == DetoxMode.PREVIEW) 10L else 8 * 3600L)
            
            val totalSeconds = if (isMonitoring) (if (isPreview) 10 else 8 * 3600) 
                              else (if (mode == DetoxMode.PREVIEW) 10 else 8 * 3600)
            
            val progress = if (isMonitoring) (totalSeconds - displaySeconds).toFloat() / totalSeconds else 0f
            
            val subtitle = when {
                isMonitoring -> "Sesión en curso..."
                mode == DetoxMode.PREVIEW -> "Sesión de prueba"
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
                mode = mode,
                onClick = { 
                    if (!isMonitoring) checkPermissionsAndStart() 
                    else stopDetoxService()
                }
            )
        }
    }

    @Composable
    private fun SuccessCard() {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            tonalElevation = 4.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4ADE80),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.welcome_message),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4ADE80)
                    )
                    Text(
                        text = "¡Lograste completar tu meta de desconexión!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

    @Composable
    private fun MainButton(isMonitoring: Boolean, mode: DetoxMode, onClick: () -> Unit) {
        val buttonText = if (isMonitoring) "Detener" 
                        else if (mode == DetoxMode.PREVIEW) "Iniciar Práctica (10s)" 
                        else "Inicio"
        
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (isMonitoring) listOf(Color(0xFFFF5252), Color(0xFFFF1744))
                                     else listOf(MaterialTheme.colorScheme.primary, Color(0xFF4ADE80))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isMonitoring) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buttonText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    private fun scheduleReminder() {
        val workManager = WorkManager.getInstance(requireContext())
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        val delay = calendar.timeInMillis - System.currentTimeMillis()
        val reminderRequest = PeriodicWorkRequestBuilder<DetoxReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .addTag("detox_reminder")
            .build()
        workManager.enqueueUniquePeriodicWork(
            "detox_reminder_work",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )
    }

    private fun checkPermissionsAndStart() {
        val context = requireContext()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                iniciarServicio()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            iniciarServicio()
        }
    }

    private fun iniciarServicio() {
        val context = requireContext()
        val isPreview = currentMode.value == DetoxMode.PREVIEW
        val seconds = if (isPreview) 10L else 8 * 3600L
        val prefs = context.getSharedPreferences("DetoxPrefs", Context.MODE_PRIVATE)
        prefs.edit { 
            putLong("seconds_remaining", seconds)
            putBoolean("is_preview", isPreview)
        }
        val serviceIntent = Intent(context, DetoxService::class.java).apply {
            putExtra(DetoxService.EXTRA_IS_PREVIEW, isPreview)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
        Toast.makeText(context, getString(R.string.detox_started), Toast.LENGTH_SHORT).show()
    }

    private fun stopDetoxService() {
        val context = requireContext()
        val intent = Intent(context, DetoxService::class.java).apply {
            action = DetoxService.ACTION_STOP
        }
        context.startService(intent)
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateRunnable)
        checkLastSession()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun updateLiveUI() {
        val context = context ?: return
        val prefs = context.getSharedPreferences("DetoxPrefs", Context.MODE_PRIVATE)
        val secondsRemaining = prefs.getLong("seconds_remaining", -1L)
        val isPreview = prefs.getBoolean("is_preview", false)

        secondsRemainingState.value = secondsRemaining
        isMonitoringState.value = secondsRemaining >= 0
        isPreviewState.value = isPreview
    }

    private fun checkLastSession() {
        val context = context ?: return
        val prefs = context.getSharedPreferences("DetoxPrefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("detox_success_pending", false)) {
            avatarViewModel.completeDaySuccessfully()
            prefs.edit { putBoolean("detox_success_pending", false) }
            showSuccessCardState.value = true
            handler.postDelayed({ showSuccessCardState.value = false }, 8000)
        }
    }

    private fun formatTime(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
    }
}
