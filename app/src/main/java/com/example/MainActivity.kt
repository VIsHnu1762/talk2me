package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.RecordScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SophisticatedNavBar
import com.example.ui.theme.Talk2MeTheme
import com.example.viewmodel.MainViewModel

enum class TalkTab {
    TIMELINE, RECORD, INSIGHTS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Talk2MeTheme {
                val viewModel: MainViewModel = viewModel()
                var currentTab by remember { mutableStateOf(TalkTab.RECORD) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        TalkNavigationBar(
                            selectedTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Custom Brand Header (Safe status bar margin)
                        BrandHeader()

                        // Smooth crossfade transition between views
                        Crossfade(
                            targetState = currentTab,
                            modifier = Modifier.weight(1f),
                            label = "screen_transition"
                        ) { tab ->
                            when (tab) {
                                TalkTab.TIMELINE -> TimelineScreen(viewModel = viewModel)
                                TalkTab.RECORD -> RecordScreen(viewModel = viewModel)
                                TalkTab.INSIGHTS -> InsightsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrandHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Talk2Me",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "100% Local & Private",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "It's just you talking to you",
            style = MaterialTheme.typography.labelMedium,
            color = SlateTextSecondary
        )
    }
}

@Composable
fun TalkNavigationBar(
    selectedTab: TalkTab,
    onTabSelected: (TalkTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("bottom_nav_bar"),
        containerColor = SophisticatedNavBar,
        tonalElevation = 8.dp
    ) {
        val navBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onSecondary,
            selectedTextColor = MaterialTheme.colorScheme.onBackground,
            indicatorColor = MaterialTheme.colorScheme.secondary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )

        NavigationBarItem(
            selected = selectedTab == TalkTab.TIMELINE,
            onClick = { onTabSelected(TalkTab.TIMELINE) },
            icon = {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "Reflections Timeline"
                )
            },
            label = { Text("Journal") },
            colors = navBarItemColors,
            modifier = Modifier.testTag("nav_tab_timeline")
        )

        NavigationBarItem(
            selected = selectedTab == TalkTab.RECORD,
            onClick = { onTabSelected(TalkTab.RECORD) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "New Voice Recording"
                )
            },
            label = { Text("Record") },
            colors = navBarItemColors,
            modifier = Modifier.testTag("nav_tab_record")
        )

        NavigationBarItem(
            selected = selectedTab == TalkTab.INSIGHTS,
            onClick = { onTabSelected(TalkTab.INSIGHTS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Mood,
                    contentDescription = "Mood & Monthly Insights"
                )
            },
            label = { Text("Insights") },
            colors = navBarItemColors,
            modifier = Modifier.testTag("nav_tab_insights")
        )
    }
}
