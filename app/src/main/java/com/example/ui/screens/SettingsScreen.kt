package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.viewmodel.TopicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: TopicViewModel) {
    val currentSchedule by viewModel.currentSchedule.collectAsStateWithLifecycle()
    var scheduleInput by remember(currentSchedule) { mutableStateOf(currentSchedule) }
    var isSaved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
                colors = CardDefaults.cardColors(containerColor = NavySurfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Spaced Repetition Schedule", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Enter comma-separated days for reminders.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    
                    OutlinedTextField(
                        value = scheduleInput,
                        onValueChange = { 
                            scheduleInput = it
                            isSaved = false
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AmberPrimary,
                            unfocusedBorderColor = NavySecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = NavyDark,
                            unfocusedContainerColor = NavyDark
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("schedule_input"),
                        singleLine = true
                    )
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                            onClick = { 
                                viewModel.saveSchedule(scheduleInput)
                                isSaved = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = NavyDark),
                            modifier = Modifier.testTag("save_schedule_button")
                        ) {
                            Text("Save Schedule")
                        }
                        
                        OutlinedButton(
                            onClick = { 
                                scheduleInput = "1, 3, 7, 14"
                                viewModel.saveSchedule(scheduleInput)
                                isSaved = false
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberPrimary)
                        ) {
                            Text("Reset Default")
                        }
                    }
                    if (isSaved) {
                        Text("Schedule saved successfully!", color = SuccessGreen, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
                colors = CardDefaults.cardColors(containerColor = NavySurfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Notifications (Mock UI)", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Enable Revision Reminders", color = TextPrimary)
                        Switch(
                            checked = true,
                            onCheckedChange = { },
                            colors = SwitchDefaults.colors(checkedThumbColor = AmberPrimary, checkedTrackColor = AmberDark)
                        )
                    }
                }
            }
        }
    }
}
