package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Recording
import com.example.ui.theme.AuroraPrimary
import com.example.ui.theme.AuroraSecondary
import com.example.ui.theme.SlateTextSecondary
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InsightsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val recordings by viewModel.recordings.collectAsState()
    val monthlyGroups by viewModel.monthlyRecordings.collectAsState()
    val activePlayingId by viewModel.activePlayingId.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    // Map to keep track of which months are expanded
    val expandedMonths = remember { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overall Dashboard title
        item {
            Text(
                text = "Self-Reflection Dashboard",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Understanding yourself through voice trends and time.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Stats highlights grid
        item {
            StatsGridSection(recordings = recordings)
        }

        // Mood Trends visual breakdown
        item {
            MoodTrendsCard(recordings = recordings)
        }

        // Chronological Monthly Review explorer
        item {
            Text(
                text = "Monthly Review & Archives",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            Text(
                text = "Listen to your complete journal journey month-by-month.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (monthlyGroups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "No Monthly archives",
                            tint = SlateTextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Archives accumulate as you speak.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(monthlyGroups.keys.toList()) { monthName ->
                val isExpanded = expandedMonths[monthName] ?: false
                val monthRecordings = monthlyGroups[monthName] ?: emptyList()

                MonthlyGroupItem(
                    monthName = monthName,
                    recordings = monthRecordings,
                    isExpanded = isExpanded,
                    onToggleExpand = { expandedMonths[monthName] = !isExpanded },
                    activePlayingId = activePlayingId,
                    isPlaying = isPlaying,
                    onPlayClick = { recording -> viewModel.togglePlayback(recording) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StatsGridSection(recordings: List<Recording>) {
    val totalSpokenSeconds = recordings.sumOf { it.durationSeconds }
    val totalSpokenText = if (totalSpokenSeconds < 60) {
        "$totalSpokenSeconds sec"
    } else {
        "${totalSpokenSeconds / 60} min"
    }

    val starredCount = recordings.count { it.isFavorite }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            title = "Reflections",
            value = "${recordings.size}",
            icon = Icons.Default.GraphicEq,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "Time Spoken",
            value = totalSpokenText,
            icon = Icons.Default.CalendarMonth,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "Starred",
            value = "$starredCount",
            icon = Icons.Default.Favorite,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = SlateTextSecondary
            )
        }
    }
}

@Composable
fun MoodTrendsCard(recordings: List<Recording>) {
    val moodsList = listOf("🤩", "😊", "🙂", "😐", "😢")
    val moodCounts = remember(recordings) {
        val counts = mutableMapOf<String, Int>()
        moodsList.forEach { counts[it] = 0 }
        recordings.forEach { recording ->
            if (recording.mood.isNotEmpty()) {
                counts[recording.mood] = (counts[recording.mood] ?: 0) + 1
            }
        }
        counts
    }

    val maxCount = moodCounts.values.maxOrNull() ?: 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Your Mood Trends",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Mood distributions recorded with your voice entries.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                moodsList.forEach { mood ->
                    val count = moodCounts[mood] ?: 0
                    val fraction = if (recordings.isEmpty()) 0f else count.toFloat() / recordings.size.toFloat()
                    val barWidthFraction = if (maxCount > 0) count.toFloat() / maxCount.toFloat() else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mood,
                            fontSize = 24.sp,
                            modifier = Modifier.width(36.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Custom horizontal indicator bar
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.background)
                        ) {
                            if (count > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barWidthFraction.coerceIn(0.02f, 1f))
                                        .height(10.dp)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    AuroraSecondary
                                                )
                                            ),
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "$count (${String.format("%.0f", fraction * 100)}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (count > 0) MaterialTheme.colorScheme.onBackground else SlateTextSecondary,
                            fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.width(48.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyGroupItem(
    monthName: String,
    recordings: List<Recording>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    activePlayingId: Int?,
    isPlaying: Boolean,
    onPlayClick: (Recording) -> Unit
) {
    val monthSpokenMins = recordings.sumOf { it.durationSeconds } / 60

    val mostCommonMood = remember(recordings) {
        recordings
            .filter { it.mood.isNotEmpty() }
            .groupBy { it.mood }
            .maxByOrNull { it.value.size }?.key ?: ""
    }

    val sdf = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("monthly_group_$monthName"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Month Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = monthName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${recordings.size} voice reflections | $monthSpokenMins min",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateTextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mostCommonMood.isNotEmpty()) {
                        Text(
                            text = mostCommonMood,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse month" else "Expand month",
                        tint = SlateTextSecondary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Brief Growth review encouragement
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Play recordings sequentially. Notice how your voice, pacing, and thoughts evolved from the start of the month.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateTextSecondary,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mini chronological entries list
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recordings.reversed().forEach { recording ->
                            val isPlayingThis = activePlayingId == recording.id && isPlaying
                            val entryDate = sdf.format(Date(recording.timestamp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (activePlayingId == recording.id) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                        else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (activePlayingId == recording.id) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onPlayClick(recording) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini play control button
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isPlayingThis) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Quick Play",
                                        tint = if (isPlayingThis) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = recording.title,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$entryDate | ${recording.mood}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateTextSecondary
                                    )
                                }

                                val durationMins = recording.durationSeconds / 60
                                val durationSecs = recording.durationSeconds % 60
                                Text(
                                    text = String.format("%02d:%02d", durationMins, durationSecs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
