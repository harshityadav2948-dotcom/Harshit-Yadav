package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.viewmodel.TopicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: TopicViewModel) {
    val allRevisions by viewModel.allRevisionsWithTopics.collectAsStateWithLifecycle()
    val allTopics by viewModel.allTopics.collectAsStateWithLifecycle()
    
    val totalTopics = allTopics.size
    val totalRevisions = allRevisions.size
    val completedRevisions = allRevisions.count { it.revision.isCompleted }
    val pendingRevisions = totalRevisions - completedRevisions
    val completionPercentage = if (totalRevisions == 0) 0 else (completedRevisions * 100) / totalRevisions

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = AmberPrimary
                )
            )
        },
        containerColor = NavyDark
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard("Total Topics", totalTopics.toString())
            StatCard("Completion Rate", "$completionPercentage%")
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f)) { StatCard("Completed", completedRevisions.toString(), SuccessGreen) }
                Box(modifier = Modifier.weight(1f)) { StatCard("Pending", pendingRevisions.toString(), WarningYellow) }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, valueColor: androidx.compose.ui.graphics.Color = AmberPrimary) {
    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.displayMedium, color = valueColor, fontWeight = FontWeight.Bold)
        }
    }
}
