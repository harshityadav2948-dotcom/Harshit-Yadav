package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.ui.theme.*
import com.example.viewmodel.TopicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTopicScreen(viewModel: TopicViewModel, navController: NavController) {
    var topicName by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("Physics") }
    var customSubject by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val isCustom = selectedSubject == "Custom"
    
    val currentSchedule by viewModel.currentSchedule.collectAsStateWithLifecycle()
    
    val subjects = listOf("Physics", "Chemistry", "Biology", "English", "Custom")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Topic") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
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
            OutlinedTextField(
                value = topicName,
                onValueChange = { topicName = it },
                label = { Text("Topic Name", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberPrimary,
                    unfocusedBorderColor = NavySecondary,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = NavySurfaceVariant,
                    unfocusedContainerColor = NavySurfaceVariant
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("topic_name_input"),
                singleLine = true
            )

            Text("Subject", color = TextPrimary, fontWeight = FontWeight.Bold)
            
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjects.forEach { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberPrimary,
                            selectedLabelColor = NavyDark,
                            containerColor = NavySurfaceVariant,
                            labelColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = null
                    )
                }
            }

            if (isCustom) {
                OutlinedTextField(
                    value = customSubject,
                    onValueChange = { customSubject = it },
                    label = { Text("Custom Subject", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberPrimary,
                        unfocusedBorderColor = NavySecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = NavySurfaceVariant,
                        unfocusedContainerColor = NavySurfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("custom_subject_input"),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberPrimary,
                    unfocusedBorderColor = NavySecondary,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = NavySurfaceVariant,
                    unfocusedContainerColor = NavySurfaceVariant
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(100.dp).testTag("notes_input")
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Upcoming Schedule Preview", color = TextPrimary, fontWeight = FontWeight.Bold)
            Text("Based on your settings: $currentSchedule days", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (topicName.isNotBlank()) {
                        val finalSubject = if (isCustom) customSubject else selectedSubject
                        viewModel.addTopicWithSchedule(topicName, finalSubject.ifBlank { "Uncategorized" }, notes)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("submit_topic_button"),
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = NavyDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Add Topic + Create Schedule", fontWeight = FontWeight.Bold)
            }
        }
    }
}
