package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Revision
import com.example.data.RevisionWithTopic
import com.example.data.SettingsManager
import com.example.data.Topic
import com.example.data.TopicRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class TopicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TopicRepository
    private val settingsManager = SettingsManager(application)
    
    val currentSchedule: StateFlow<String> = settingsManager.scheduleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "1, 3, 7, 14"
    )

    init {
        val dao = AppDatabase.getDatabase(application).topicDao()
        repository = TopicRepository(dao)
    }

    val allTopics = repository.allTopics.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allRevisionsWithTopics = repository.getAllRevisionsWithTopics().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun currentStartOfDay(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun currentEndOfDay(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    // Dynamic flows based on current time
    val pendingRevisions = repository.getPendingRevisions(currentEndOfDay()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val upcomingRevisions = repository.getUpcomingRevisions(currentEndOfDay()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val missedRevisions = repository.getMissedRevisions(currentStartOfDay()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveSchedule(scheduleStr: String) {
        viewModelScope.launch {
            settingsManager.saveSchedule(scheduleStr)
        }
    }

    fun addTopicWithSchedule(name: String, subject: String, notes: String) {
        viewModelScope.launch {
            val intervals = currentSchedule.value.split(",").mapNotNull { it.trim().toIntOrNull() }
            if (intervals.isEmpty()) return@launch

            val topic = Topic(name = name, subject = subject, notes = notes, createdAt = System.currentTimeMillis())
            
            val revisions = intervals.mapIndexed { index, days ->
                val dueDate = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, days)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                Revision(
                    topicId = 0, // Assigned correctly in repository transaction
                    dueDate = dueDate,
                    revisionNumber = index + 1
                )
            }
            repository.insertTopicWithRevisions(topic, revisions)
        }
    }

    fun markRevisionComplete(revision: Revision) {
        viewModelScope.launch {
            val updated = revision.copy(isCompleted = true, completedAt = System.currentTimeMillis())
            repository.updateRevision(updated)
        }
    }
}
