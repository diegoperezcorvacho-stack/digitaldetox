package com.tuusuario.digitaldetox

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class DetoxMode {
    FOCUS, PREVIEW
}

@Composable
fun ModernModeSelector(
    selectedMode: DetoxMode,
    onModeSelected: (DetoxMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        tonalElevation = 2.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .padding(4.dp)
                .height(48.dp)
                .fillMaxWidth()
        ) {
            val scope = this
            val maxWidth = scope.maxWidth
            val indicatorWidth = maxWidth / 2
            val offset by animateDpAsState(
                targetValue = if (selectedMode == DetoxMode.FOCUS) 0.dp else indicatorWidth,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
                label = "indicatorOffset"
            )

            // Indicador deslizante (Cápsula)
            Box(
                modifier = Modifier
                    .offset(x = offset)
                    .width(indicatorWidth)
                    .fillMaxHeight()
                    .shadow(4.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                ModeItem(
                    text = stringResource(R.string.tab_home),
                    icon = Icons.Rounded.Timer,
                    isSelected = selectedMode == DetoxMode.FOCUS,
                    onClick = { onModeSelected(DetoxMode.FOCUS) },
                    modifier = Modifier.weight(1f)
                )
                ModeItem(
                    text = stringResource(R.string.tab_preview),
                    icon = Icons.Rounded.PlayArrow,
                    isSelected = selectedMode == DetoxMode.PREVIEW,
                    onClick = { onModeSelected(DetoxMode.PREVIEW) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ModeItem(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "contentColor"
    )

    Row(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
