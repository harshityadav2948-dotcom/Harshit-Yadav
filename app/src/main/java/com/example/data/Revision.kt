package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "revisions",
    foreignKeys = [
        ForeignKey(
            entity = Topic::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["topicId"])]
)
data class Revision(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicId: Int,
    val dueDate: Long,
    val revisionNumber: Int,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)
