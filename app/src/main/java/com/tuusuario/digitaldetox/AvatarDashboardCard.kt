package com.tuusuario.digitaldetox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * AvatarDashboardCard muestra un resumen dinámico del progreso del usuario en la pantalla de Inicio.
 * Utiliza el estado compartido de AvatarViewModel para asegurar sincronización en tiempo real
 * con la pantalla de personalización.
 */
@Composable
fun AvatarDashboardCard(
    viewModel: AvatarViewModel,
    onNavigateToSelector: () -> Unit
) {
    // Recolectamos el estado del ViewModel compartido (Activity Scope)
    val uiState by viewModel.uiState.collectAsState()
    
    val currentAvatar = uiState.currentAvatar
    val currentFrame = uiState.currentFrame
    val currentBackground = uiState.currentBackground

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onNavigateToSelector() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual del Avatar: Sincronizado con ProfileHeroCard
            Box(contentAlignment = Alignment.BottomEnd) {
                // Contenedor con Fondo y Marco dinámico
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(colors = currentBackground.gradientColors)
                        )
                        .border(
                            width = currentFrame.borderWidth.div(2f),
                            color = currentFrame.borderColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Ícono del Avatar dinámico
                    Icon(
                        imageVector = currentAvatar.icon,
                        contentDescription = "Avatar: ${currentAvatar.name}",
                        modifier = Modifier.size(38.dp),
                        tint = currentAvatar.themeColor
                    )
                }
                
                // Badge de Nivel dinámico
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${uiState.level}",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información de Usuario y Progreso
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = uiState.avatarName.ifBlank { currentAvatar.name },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                
                Text(
                    text = uiState.currentTitle.name.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Barra de Progreso XP
                LinearProgressIndicator(
                    progress = { uiState.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Indicador de Racha (Visualización rápida)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Racha actual",
                    tint = Color(0xFFFF5722),
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "${uiState.rachaActual}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
