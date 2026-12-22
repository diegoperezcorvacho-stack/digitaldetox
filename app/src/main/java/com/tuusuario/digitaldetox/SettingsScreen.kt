package com.tuusuario.digitaldetox

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Configuración del Sistema",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Tarjeta de Sonido
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Nivel del sonido", fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "${settings.soundLevel}%",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                Slider(
                    value = settings.soundLevel.toFloat(),
                    onValueChange = { viewModel.updateSoundLevel(it.toInt()) },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }
        }

        // Tarjeta de Modo de Monitoreo (Estricto vs Flexible)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Modo de Monitoreo", fontWeight = FontWeight.SemiBold)
                
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !settings.isStrictMode,
                        onClick = { viewModel.toggleStrictMode(false) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Flexible (🛡️)")
                    }
                    SegmentedButton(
                        selected = settings.isStrictMode,
                        onClick = { viewModel.toggleStrictMode(true) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("Estricto")
                    }
                }
                
                Text(
                    text = if (settings.isStrictMode) 
                        "El monitoreo se detiene al instante si desbloqueas el celular." 
                    else 
                        "Tienes 30 segundos para volver a bloquear si tienes escudos. Se consume 1 escudo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tarjeta de Modo Oscuro con Switch Personalizado
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Aspecto visual", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (settings.isDarkMode) "Modo Oscuro" else "Modo Claro",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SunMoonSwitch(
                    isDarkMode = settings.isDarkMode,
                    onToggle = { viewModel.toggleDarkMode(it) }
                )
            }
        }
    }
}

@Composable
fun SunMoonSwitch(
    isDarkMode: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val switchWidth = 72.dp
    val switchHeight = 36.dp
    val thumbSize = 28.dp
    val padding = 4.dp

    val backgroundColor by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFFDE68A),
        animationSpec = tween(durationMillis = 500),
        label = "BgColor"
    )

    val thumbOffset by animateDpAsState(
        targetValue = if (isDarkMode) (switchWidth - thumbSize - padding) else padding,
        animationSpec = tween(durationMillis = 500),
        label = "ThumbOffset"
    )

    Box(
        modifier = Modifier
            .size(width = switchWidth, height = switchHeight)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onToggle(!isDarkMode) }
            .padding(padding),
        contentAlignment = Alignment.CenterStart
    ) {
        // Iconos de fondo (opcionales para mayor claridad)
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (!isDarkMode) Color(0xFFD97706) else Color(0xFF475569)
            )
            Icon(
                imageVector = Icons.Rounded.DarkMode,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isDarkMode) Color(0xFFF1F5F9) else Color(0xFFF59E0B).copy(alpha = 0.3f)
            )
        }

        // Pulgar deslizante
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .clip(CircleShape)
                .background(Color.White)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.WbSunny,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF59E0B)
            )
        }
    }
}
