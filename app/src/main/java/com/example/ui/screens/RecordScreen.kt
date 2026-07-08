package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RecordingRed
import com.example.ui.theme.SlateTextSecondary
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.RecordingState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RecordScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val recordingState by viewModel.recordingState.collectAsState()
    val amplitude by viewModel.recordingAmplitude.collectAsState()
    val durationSeconds by viewModel.recordingDurationSeconds.collectAsState()

    val permissionState = rememberPermissionState(
        permission = android.Manifest.permission.RECORD_AUDIO
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (recordingState) {
            RecordingState.IDLE -> {
                IdleRecordView(
                    isPermissionGranted = permissionState.status.isGranted,
                    onRequestPermission = { permissionState.launchPermissionRequest() },
                    onStartRecording = { viewModel.startRecording() }
                )
            }
            RecordingState.RECORDING -> {
                ActiveRecordView(
                    durationSeconds = durationSeconds,
                    amplitude = amplitude,
                    onStopRecording = { viewModel.stopRecording() },
                    onDiscardRecording = { viewModel.discardRecording() }
                )
            }
            RecordingState.SAVE_FORM -> {
                SaveFormView(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun IdleRecordView(
    isPermissionGranted: Boolean,
    onRequestPermission: () -> Unit,
    onStartRecording: () -> Unit
) {
    Text(
        text = "Speak Freely",
        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center
    )
    
    Spacer(modifier = Modifier.height(12.dp))
    
    Text(
        text = "No AI analysis. No cloud storage.\nJust you talking to you.",
        style = MaterialTheme.typography.bodyLarge,
        color = SlateTextSecondary,
        textAlign = TextAlign.Center,
        lineHeight = 24.sp
    )

    Spacer(modifier = Modifier.height(64.dp))

    // Pulse animation for idle button
    val infiniteTransition = rememberInfiniteTransition(label = "idle_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val buttonColor = MaterialTheme.colorScheme.primary

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(180.dp)
    ) {
        // Soft aura background
        Canvas(
            modifier = Modifier
                .size(150.dp * pulseScale)
                .testTag("record_aura")
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(buttonColor.copy(alpha = 0.2f), Color.Transparent),
                    center = center,
                    radius = size.width / 2
                )
            )
        }

        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .clickable {
                    if (isPermissionGranted) {
                        onStartRecording()
                    } else {
                        onRequestPermission()
                    }
                }
                .testTag("start_record_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Start Voice Recording",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(48.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(48.dp))

    if (!isPermissionGranted) {
        Button(
            onClick = onRequestPermission,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.testTag("grant_permission_button")
        ) {
            Text("Grant Microphone Access")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Microphone access is required to record your reflections locally.",
            style = MaterialTheme.typography.labelSmall,
            color = SlateTextSecondary,
            textAlign = TextAlign.Center
        )
    } else {
        Text(
            text = "Tap to start recording",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = SlateTextSecondary
        )
    }
}

@Composable
fun ActiveRecordView(
    durationSeconds: Long,
    amplitude: Float,
    onStopRecording: () -> Unit,
    onDiscardRecording: () -> Unit
) {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    val timerText = String.format("%02d:%02d", minutes, seconds)

    Text(
        text = "Recording Journal...",
        style = MaterialTheme.typography.titleMedium,
        color = RecordingRed,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Big Timer
    Text(
        text = timerText,
        style = MaterialTheme.typography.displayMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 64.sp
        ),
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(48.dp))

    // Dynamic Waveform visualizer
    val barCount = 15
    val waveHeights = remember { mutableStateListOf<Float>().apply { repeat(barCount) { add(0.1f) } } }
    
    // Smoothly interpolate heights using amplitude
    val targetAmp = if (amplitude < 0.05f) 0.05f else amplitude
    
    // Draw a responsive amplitude rings/bar visualizer
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val spacing = 16f
            val barWidth = 14f
            val totalWidth = barCount * barWidth + (barCount - 1) * spacing
            val startX = (width - totalWidth) / 2

            for (i in 0 until barCount) {
                // Generate a randomized scaling based on current amplitude for visual flavor
                val factor = (0.3f + 0.7f * Math.sin(i.toDouble() * 0.5 + System.currentTimeMillis() * 0.02).toFloat().coerceIn(0f, 1f))
                val barHeight = (height * targetAmp * factor).coerceIn(10f, height)
                
                val x = startX + i * (barWidth + spacing)
                val y = (height - barHeight) / 2

                drawRoundRect(
                    color = RecordingRed.copy(alpha = 0.8f),
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(64.dp))

    // Control buttons: Discard & Stop
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Discard button
        IconButton(
            onClick = onDiscardRecording,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), CircleShape)
                .testTag("discard_button")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Discard recording",
                tint = RecordingRed
            )
        }

        // Stop/Save Button
        IconButton(
            onClick = onStopRecording,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(RecordingRed)
                .testTag("stop_record_button")
        ) {
            Icon(
                imageVector = Icons.Default.Stop,
                contentDescription = "Stop and save recording",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
fun SaveFormView(
    viewModel: MainViewModel
) {
    val tempTitle by viewModel.tempTitle.collectAsState()
    val tempTags by viewModel.tempTags.collectAsState()
    val tempMood by viewModel.tempMood.collectAsState()

    val scrollState = rememberScrollState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Preserve this Moment",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Describe your reflection so you can find it later.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Short Description Field
            OutlinedTextField(
                value = tempTitle,
                onValueChange = { viewModel.tempTitle.value = it },
                label = { Text("What was on your mind?") },
                placeholder = { Text("e.g., Morning walk clarity, work stress, career win") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("description_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tags Field
            OutlinedTextField(
                value = tempTags,
                onValueChange = { viewModel.tempTags.value = it },
                label = { Text("Tags (comma separated)") },
                placeholder = { Text("e.g., work, win, breakthroughs, family") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tags_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mood Selector
            Text(
                text = "How did you feel when speaking?",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            val moodsList = listOf(
                "😢" to "Sad",
                "😐" to "Neutral",
                "🙂" to "Okay",
                "😊" to "Good",
                "🤩" to "Inspired"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                moodsList.forEach { (emoji, label) ->
                    val isSelected = tempMood == emoji
                    val scale by animateFloatAsState(if (isSelected) 1.25f else 1.0f)
                    val cardColor by animateColorAsState(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else Color.Transparent
                    )
                    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardColor)
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable { viewModel.tempMood.value = emoji }
                            .padding(vertical = 8.dp)
                            .testTag("mood_emoji_$emoji")
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 28.sp,
                            modifier = Modifier
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else SlateTextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action Row: Discard & Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cancel/Discard button
                Button(
                    onClick = { viewModel.discardRecording() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cancel_save_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = RecordingRed
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RecordingRed.copy(alpha = 0.5f))
                ) {
                    Text("Discard")
                }

                // Save button
                Button(
                    onClick = { viewModel.saveRecording() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_confirm_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Save Recording"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save")
                }
            }
        }
    }
}
