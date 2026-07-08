package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Recording
import com.example.ui.theme.AccentGold
import com.example.ui.theme.RecordingRed
import com.example.ui.theme.SlateTextSecondary
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimelineScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val recordings by viewModel.filteredRecordings.collectAsState()
    val allTags by viewModel.allTags.collectAsState()
    
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTag by viewModel.selectedTag.collectAsState()
    val selectedMood by viewModel.selectedMood.collectAsState()
    val isFavoritesOnly by viewModel.isFavoritesOnly.collectAsState()

    var showFilters by remember { mutableStateOf(false) }
    var recordingToDelete by remember { mutableStateOf<Recording?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Search & Filter header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text("Search description, tags, reflections...", fontSize = 14.sp) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("timeline_search_input"),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { showFilters = !showFilters },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (showFilters || selectedTag != null || selectedMood != null || isFavoritesOnly)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.surface
                    )
                    .testTag("toggle_filters_button")
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Toggle Filter Options",
                    tint = if (showFilters || selectedTag != null || selectedMood != null || isFavoritesOnly)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Expandable filter options drawer
        AnimatedVisibility(visible = showFilters) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(
                        MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                // Favorites only toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.isFavoritesOnly.value = !isFavoritesOnly }
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = isFavoritesOnly,
                        onCheckedChange = { viewModel.isFavoritesOnly.value = it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Starred Reflection Journals Only",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mood Filters List
                Text(
                    text = "Filter by Mood",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val moods = listOf("😢", "😐", "🙂", "😊", "🤩")
                    moods.forEach { mood ->
                        val isSelected = selectedMood == mood
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                                    CircleShape
                                )
                                .clickable {
                                    viewModel.selectedMood.value = if (isSelected) null else mood
                                }
                                .testTag("filter_mood_$mood"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = mood, fontSize = 20.sp)
                        }
                    }
                }

                if (allTags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Filter by Tags",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allTags.forEach { tag ->
                            val isSelected = selectedTag == tag
                            InputChip(
                                selected = isSelected,
                                onClick = {
                                    viewModel.selectedTag.value = if (isSelected) null else tag
                                },
                                label = { Text(tag) },
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("filter_tag_$tag")
                            )
                        }
                    }
                }

                // Clear Filter triggers
                if (selectedTag != null || selectedMood != null || isFavoritesOnly) {
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = {
                            viewModel.selectedTag.value = null
                            viewModel.selectedMood.value = null
                            viewModel.isFavoritesOnly.value = false
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("clear_filters_button")
                    ) {
                        Text("Clear All Filters", color = RecordingRed)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Recording list
        if (recordings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Empty History",
                        tint = SlateTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your voice matches your journey.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty() || selectedTag != null || selectedMood != null || isFavoritesOnly)
                            "No voice journals match your current search parameters."
                        else "Speak your thoughts to start your reflective audio history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("recordings_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recordings, key = { it.id }) { recording ->
                    RecordingCardItem(
                        recording = recording,
                        viewModel = viewModel,
                        onDeleteClick = { recordingToDelete = recording }
                    )
                }
            }
        }
    }

    // Deletion confirmation Dialog
    recordingToDelete?.let { recording ->
        AlertDialog(
            onDismissRequest = { recordingToDelete = null },
            title = { Text("Delete voice journal?") },
            text = { Text("This recording will be deleted permanently from your device. You cannot undo this private action.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRecording(recording)
                        recordingToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = RecordingRed),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordingToDelete = null }) {
                    Text("Keep")
                }
            },
            modifier = Modifier.testTag("delete_dialog")
        )
    }
}

@Composable
fun RecordingCardItem(
    recording: Recording,
    viewModel: MainViewModel,
    onDeleteClick: () -> Unit
) {
    val activePlayingId by viewModel.activePlayingId.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val playbackPositionMs by viewModel.playbackPositionMs.collectAsState()
    val playbackDurationMs by viewModel.playbackDurationMs.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()

    val activeReflectionId by viewModel.activeReflectionId.collectAsState()
    val tempReflectionText by viewModel.tempReflectionText.collectAsState()

    val isExpanded = activePlayingId == recording.id
    val isCurrentlyPlayingThis = isExpanded && isPlaying

    val sdf = remember { SimpleDateFormat("MMMM d, yyyy 'at' h:mm a", Locale.getDefault()) }
    val dateText = remember(recording.timestamp) { sdf.format(Date(recording.timestamp)) }

    val formattedDuration = remember(recording.durationSeconds) {
        val mins = recording.durationSeconds / 60
        val secs = recording.durationSeconds % 60
        String.format("%02d:%02d", mins, secs)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("recording_item_${recording.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .clickable { viewModel.togglePlayback(recording) }
                .padding(16.dp)
        ) {
            // Header Row: Mood, Title, and Star/Favorite trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (recording.mood.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = recording.mood, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recording.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateTextSecondary
                    )
                }

                // Favorite (star) Button
                IconButton(
                    onClick = { viewModel.toggleFavorite(recording) },
                    modifier = Modifier.testTag("star_button_${recording.id}")
                ) {
                    Icon(
                        imageVector = if (recording.isFavorite) Icons.Default.Star else Icons.Default.FavoriteBorder,
                        contentDescription = "Star this reflection",
                        tint = if (recording.isFavorite) AccentGold else SlateTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tag list
            if (recording.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    recording.getTagsList().take(if (isExpanded) 10 else 3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (!isExpanded && recording.getTagsList().size > 3) {
                        Text(
                            text = "+${recording.getTagsList().size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateTextSecondary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }

            // Duration and Expand info when collapsed
            if (!isExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Duration: $formattedDuration",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )
                    Text(
                        text = "Tap to listen & reflect",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Expanded view containing progress bar, Speed Controller, and Reflection Notes
            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                Spacer(modifier = Modifier.height(16.dp))

                // Playback Slider / Scrubber
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val currentSec = playbackPositionMs / 1000
                    val currentMins = currentSec / 60
                    val currentRemainingSecs = currentSec % 60
                    Text(
                        text = String.format("%02d:%02d", currentMins, currentRemainingSecs),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary,
                        modifier = Modifier.width(36.dp)
                    )

                    Slider(
                        value = playbackPositionMs.toFloat(),
                        onValueChange = { viewModel.seekPlaybackTo(it.toLong()) },
                        valueRange = 0f..(if (playbackDurationMs > 0) playbackDurationMs.toFloat() else 100f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("playback_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        )
                    )

                    val totalSec = playbackDurationMs / 1000
                    val totalMins = totalSec / 60
                    val totalRemainingSecs = totalSec % 60
                    Text(
                        text = String.format("%02d:%02d", totalMins, totalRemainingSecs),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Audio Playback action controller
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Playback Speed controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val speeds = listOf(1.0f, 1.25f, 1.5f)
                        speeds.forEach { speed ->
                            val isSelected = Math.abs(playbackSpeed - speed) < 0.05f
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.background
                                    )
                                    .clickable { viewModel.setPlaybackSpeed(speed) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("speed_${speed}x"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${speed}x",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }

                    // Main Play/Pause in expanded item
                    IconButton(
                        onClick = { viewModel.togglePlayback(recording) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isCurrentlyPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isCurrentlyPlayingThis) "Pause journal" else "Play journal",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    // Deletion trigger
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag("delete_item_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete this recording",
                            tint = RecordingRed.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                Spacer(modifier = Modifier.height(16.dp))

                // Reflection Notes section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Dialogue with your Past Self",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (activeReflectionId != recording.id) {
                            IconButton(
                                onClick = { viewModel.startReflectionEditing(recording) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("edit_reflection_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit reflection notes",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (activeReflectionId == recording.id) {
                        // Editable Input
                        OutlinedTextField(
                            value = tempReflectionText,
                            onValueChange = { viewModel.tempReflectionText.value = it },
                            placeholder = { Text("How do you feel about these words today? Did anything surprise you?", fontSize = 13.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_input_${recording.id}"),
                            shape = RoundedCornerShape(8.dp),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { viewModel.cancelReflectionEditing() },
                                modifier = Modifier.testTag("cancel_reflection_button")
                            ) {
                                Text("Cancel", color = SlateTextSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.saveReflectionNotes(recording) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("save_reflection_button")
                            ) {
                                Text("Save Reflection")
                            }
                        }
                    } else {
                        // Read-Only view of reflections
                        if (recording.reflectionNotes.isNotEmpty()) {
                            Text(
                                text = recording.reflectionNotes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 20.sp
                            )
                        } else {
                            Text(
                                text = "Listen back and capture how your thoughts or feelings have shifted since this moment. Documenting your changing perspective is key to growth.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
