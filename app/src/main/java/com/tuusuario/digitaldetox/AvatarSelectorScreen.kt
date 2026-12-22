package com.tuusuario.digitaldetox

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.ui.tooling.preview.Preview

@Composable
fun AvatarSelectorScreen(
    modifier: Modifier = Modifier,
    viewModel: AvatarViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    AvatarSelectorContent(
        state = state,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
        onNameChange = { viewModel.updateAvatarName(it) },
        onAvatarSelected = { viewModel.selectAvatar(it) },
        onFrameSelected = { viewModel.selectFrame(it) },
        onBackgroundSelected = { viewModel.selectBackground(it) },
        onTitleSelected = { viewModel.selectTitle(it) },
        onSave = { viewModel.saveAvatarPreferences() },
        onClearSnackbar = { viewModel.clearSnackbarMessage() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarSelectorContent(
    state: AvatarState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onNameChange: (String) -> Unit,
    onAvatarSelected: (String) -> Unit,
    onFrameSelected: (AvatarFrame) -> Unit,
    onBackgroundSelected: (AvatarBackground) -> Unit,
    onTitleSelected: (String) -> Unit,
    onSave: () -> Unit,
    onClearSnackbar: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val currentAvatar = remember(state.selectedAvatarId) {
        AvatarDefaults.getById(state.selectedAvatarId)
    }

    var showSheet by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf("icon") }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(state.isSaved, state.snackbarMessage) {
        if (state.isSaved && state.snackbarMessage.isNotEmpty()) {
            snackbarHostState.showSnackbar(state.snackbarMessage)
            onClearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Hero Card: Perfil Principal (Clickable)
            ProfileHeroCard(
                avatar = currentAvatar,
                state = state,
                onIconClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeSection = "icon"
                    showSheet = true
                },
                onFrameClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeSection = "frame"
                    showSheet = true
                },
                onBackgroundClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeSection = "background"
                    showSheet = true
                },
                onTitleClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeSection = "title"
                    showSheet = true
                }
            )

            // 2. Edición de Nombre
            AvatarNameInput(
                name = state.avatarName,
                onNameChange = onNameChange
            )

            Spacer(modifier = Modifier.weight(1f))

            // 5. Botón Guardar
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (activeSection == "icon") {
                    SectionTitle(title = "Elige tu Icono")
                    AvatarRowSection(
                        selectedId = state.selectedAvatarId,
                        onAvatarSelected = {
                            onAvatarSelected(it)
                            // Opcional: Cerrar al seleccionar
                        }
                    )
                } else if (activeSection == "frame") {
                    SectionTitle(title = "Marcos de Prestigio")
                    FrameSelectorSection(
                        selectedFrameId = state.selectedFrameId,
                        userLevel = state.level,
                        onFrameSelected = {
                            onFrameSelected(it)
                        }
                    )
                } else if (activeSection == "title") {
                    SectionTitle(title = "Títulos Legendarios")
                    TitleSelectorSection(
                        selectedTitleId = state.selectedTitleId,
                        userLevel = state.level,
                        onTitleSelected = {
                            onTitleSelected(it)
                        }
                    )
                } else {
                    SectionTitle(title = "Ambientes Relajantes")
                    BackgroundSelectorSection(
                        selectedBackgroundId = state.selectedBackgroundId,
                        userLevel = state.level,
                        onBackgroundSelected = {
                            onBackgroundSelected(it)
                        }
                    )
                }
                
                Button(
                    onClick = { showSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Listo")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AvatarSelectorPreview() {
    DigitalDetoxTheme(darkTheme = true) {
        AvatarSelectorContent(
            state = AvatarState(
                avatarName = "Prototipo Zen",
                diasCompletados = 7,
                rachaActual = 5,
                escudosDisponibles = 2
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNameChange = {},
            onAvatarSelected = {},
            onFrameSelected = {},
            onBackgroundSelected = {},
            onTitleSelected = {},
            onSave = {},
            onClearSnackbar = {}
        )
    }
}


@Composable
private fun ProfileHeroCard(
    avatar: AvatarOption,
    state: AvatarState,
    onIconClick: () -> Unit,
    onFrameClick: () -> Unit,
    onBackgroundClick: () -> Unit,
    onTitleClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "XPProgress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onBackgroundClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar con Badge de Nivel
            Box(contentAlignment = Alignment.BottomEnd) {
                // Marco Cliqueable
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = state.currentBackground.gradientColors
                            )
                        )
                        .border(
                            width = state.currentFrame.borderWidth,
                            color = state.currentFrame.borderColor,
                            shape = CircleShape
                        )
                        .clickable { onFrameClick() },
                    contentAlignment = Alignment.Center
                ) {
                    // Icono Cliqueable
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .clickable { onIconClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = avatar.icon,
                            contentDescription = "Avatar actual: ${avatar.name}",
                            tint = avatar.themeColor,
                            modifier = Modifier.size(64.dp)
                        )
                        
                        // Indicador de edición sutil
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 8.dp, y = 8.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = 2.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar ícono de avatar",
                                modifier = Modifier.padding(4.dp).size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                // Badge de Nivel
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${state.level}",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Toca para personalizar",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Nombre y Rango
            Text(
                text = state.avatarName.ifBlank { avatar.name },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Surface(
                onClick = onTitleClick,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                Text(
                    text = state.currentTitle.name.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Métricas Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricItem(label = "Nivel", value = "${state.level}", icon = Icons.Default.Star, contentDescription = "Nivel del jugador")
                MetricItem(label = "Racha", value = "${state.rachaActual} d", icon = Icons.Default.LocalFireDepartment, contentDescription = "Racha de días")
                MetricItem(label = "Escudos", value = "${state.escudosDisponibles}/3", icon = Icons.Default.Shield, contentDescription = "Escudos disponibles")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // XP Progress
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nivel ${state.level}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${state.xpInCurrentLevel} / ${state.xpRequiredForNextLevel} XP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun AvatarNameInput(name: String, onNameChange: (String) -> Unit) {
    OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 20) onNameChange(it) },
        label = { Text("Nombre de Usuario") },
        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}

@Composable
private fun AvatarRowSection(
    selectedId: String,
    onAvatarSelected: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AvatarDefaults.AVATAR_LIST) { avatar ->
                val isSelected = avatar.id == selectedId
                Card(
                    modifier = Modifier
                        .width(110.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAvatarSelected(avatar.id)
                        }
                        .scale(if (isSelected) 1.05f else 1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = avatar.icon,
                            contentDescription = "Seleccionar Icono ${avatar.name}",
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else avatar.themeColor,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = avatar.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        HorizontalScrollIndicator(listState = listState)
    }
}

@Composable
private fun FrameSelectorSection(
    selectedFrameId: String,
    userLevel: Int,
    onFrameSelected: (AvatarFrame) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AvatarFrameDefaults.FRAME_LIST) { frame ->
                val isUnlocked = userLevel >= frame.minLevelRequired
                val isSelected = frame.id == selectedFrameId

                Card(
                    modifier = Modifier
                        .width(100.dp)
                        .clickable(enabled = isUnlocked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFrameSelected(frame)
                        }
                        .scale(if (isSelected) 1.05f else 1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(
                                        frame.borderWidth,
                                        if (isUnlocked) frame.borderColor else Color.Gray,
                                        CircleShape
                                    )
                            )
                            if (!isUnlocked) Icon(
                                Icons.Default.Lock,
                                contentDescription = "Marco bloqueado",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = frame.name,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        HorizontalScrollIndicator(listState = listState)
    }
}

@Composable
private fun BackgroundSelectorSection(
    selectedBackgroundId: String,
    userLevel: Int,
    onBackgroundSelected: (AvatarBackground) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AvatarBackgroundDefaults.BACKGROUND_LIST) { bg ->
                val isUnlocked = userLevel >= bg.minLevelRequired
                val isSelected = bg.id == selectedBackgroundId

                Card(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable(enabled = isUnlocked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBackgroundSelected(bg)
                        }
                        .scale(if (isSelected) 1.05f else 1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp, 40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(bg.gradientColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isUnlocked) Icon(
                                Icons.Default.Lock,
                                contentDescription = "Fondo bloqueado",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Gray.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = bg.name,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        HorizontalScrollIndicator(listState = listState)
    }
}

@Composable
private fun TitleSelectorSection(
    selectedTitleId: String,
    userLevel: Int,
    onTitleSelected: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AvatarTitleDefaults.TITLES) { title ->
                val isUnlocked = userLevel >= title.requiredLevel
                val isSelected = title.id == selectedTitleId

                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .clickable(enabled = isUnlocked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTitleSelected(title.id)
                        }
                        .scale(if (isSelected) 1.05f else 1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                         else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (!isUnlocked) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Título bloqueado",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Nivel ${title.requiredLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Título desbloqueado",
                                modifier = Modifier.size(20.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = title.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            minLines = 2
                        )
                    }
                }
            }
        }
        HorizontalScrollIndicator(listState = listState)
    }
}

@Composable
fun HorizontalScrollIndicator(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val scrollProgress by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf 0f

            val totalItems = layoutInfo.totalItemsCount
            val firstItem = visibleItems.first()
            
            // Optimization: Use fixed item size from the first visible item 
            // instead of iterating through all visible items.
            val itemSize = firstItem.size.toFloat()
            val totalWidth = itemSize * totalItems
            val viewportWidth = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).toFloat()
            
            val maxScroll = (totalWidth - viewportWidth).coerceAtLeast(1f)
            val currentScroll = (listState.firstVisibleItemIndex * itemSize) + listState.firstVisibleItemScrollOffset

            (currentScroll / maxScroll).coerceIn(0f, 1f)
        }
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    val thumbColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .width(64.dp)
            .height(6.dp)
    ) {
        val trackWidth = size.width
        val trackHeight = size.height
        val thumbWidth = trackWidth * 0.3f

        // Draw track
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(trackHeight / 2)
        )

        // Draw thumb
        val thumbX = scrollProgress * (trackWidth - thumbWidth)
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(x = thumbX, y = 0f),
            size = Size(width = thumbWidth, height = trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2)
        )
    }
}

// Factory para asegurar que el ViewModel use la misma instancia si es necesario
class AvatarViewModelFactory(private val application: android.app.Application) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return AvatarViewModel(application) as T
    }
}
