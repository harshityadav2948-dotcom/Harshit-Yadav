package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.viewmodel.TopicViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: TopicViewModel) {
    val allRevisions by viewModel.allRevisionsWithTopics.collectAsStateWithLifecycle()
    
    // Group revisions by date string
    val grouped = allRevisions.groupBy {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it.revision.dueDate))
    }.toSortedMap()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar Schedule", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = AmberPrimary
                )
            )
        },
        containerColor = NavyDark
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            grouped.forEach { (dateStr, items) ->
                item {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(items) { r ->
                    FilterChip(
                        selected = r.revision.isCompleted,
                        onClick = {},
                        label = { Text("${r.topic.subject} - ${r.topic.name} (Rev ${r.revision.revisionNumber})") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NavySurfaceVariant,
                            labelColor = TextPrimary,
                            selectedContainerColor = SuccessGreen.copy(alpha = 0.2f),
                            selectedLabelColor = SuccessGreen
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                        border = null
                    )
                }
            }
            if (grouped.isEmpty()) {
                item {
                    Text("No scheduled revisions.", color = TextSecondary)
                }
            }
        }
    }
}
