package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.data.RevisionWithTopic
import com.example.ui.theme.*
import com.example.viewmodel.TopicViewModel
import com.example.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: TopicViewModel, navController: NavController) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Today", "Upcoming", "Missed", "All Topics")
    
    val pending by viewModel.pendingRevisions.collectAsStateWithLifecycle()
    val upcoming by viewModel.upcomingRevisions.collectAsStateWithLifecycle()
    val missed by viewModel.missedRevisions.collectAsStateWithLifecycle()
    val allRevisions by viewModel.allRevisionsWithTopics.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Revision Tracker", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = AmberPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.Add.route) },
                containerColor = AmberPrimary,
                contentColor = NavyDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .size(64.dp)
                    .testTag("add_topic_fab")
            ) {
                Icon(Icons.Filled.Add, "Add Topic", modifier = Modifier.size(32.dp))
            }
        },
        containerColor = NavyDark
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = NavyDark,
                contentColor = AmberPrimary,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = AmberPrimary
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, color = if (selectedTabIndex == index) AmberPrimary else TextPrimary) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                when (selectedTabIndex) {
                    0 -> RevisionList(pending, "All done for today!", viewModel::markRevisionComplete)
                    1 -> RevisionList(upcoming, "No upcoming revisions.", null)
                    2 -> RevisionList(missed, "Great job! No missed revisions.", viewModel::markRevisionComplete)
                    3 -> RevisionList(allRevisions, "No topics added yet.", null)
                }
            }
        }
    }
}

@Composable
fun RevisionList(
    revisions: List<RevisionWithTopic>,
    emptyMessage: String,
    onComplete: ((com.example.data.Revision) -> Unit)?
) {
    if (revisions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(emptyMessage, style = MaterialTheme.typography.titleMedium, color = TextSecondary)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(revisions) { item ->
                RevisionCard(item, onComplete)
            }
        }
    }
}

@Composable
fun RevisionCard(
    item: RevisionWithTopic,
    onComplete: ((com.example.data.Revision) -> Unit)?
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
        modifier = Modifier.fillMaxWidth().testTag("revision_card")
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.topic.subject,
                        style = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = androidx.compose.ui.graphics.Color(0xFF60A5FA), // Blue-400 equivalent for subject tag
                        modifier = Modifier
                            .background(androidx.compose.ui.graphics.Color(0xFF3B82F6).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "REV #${item.revision.revisionNumber}",
                        style = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                        color = TextTertiary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.topic.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(item.revision.dueDate))
                Text(
                    text = "Due: $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.revision.dueDate < System.currentTimeMillis() && !item.revision.isCompleted) ErrorRed else TextSecondary
                )
            }
            
            if (onComplete != null && !item.revision.isCompleted) {
                IconButton(
                    onClick = { onComplete(item.revision) },
                    modifier = Modifier
                        .size(48.dp)
                        .background(NavyDark, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Mark Complete",
                        tint = AmberPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else if (item.revision.isCompleted) {
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(48.dp)
                        .background(AmberPrimary, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Completed",
                        tint = NavyDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
