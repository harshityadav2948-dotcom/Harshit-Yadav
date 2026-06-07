package com.example.data

import androidx.room.Embedded
import androidx.room.Relation

data class RevisionWithTopic(
    @Embedded val revision: Revision,
    @Relation(
        parentColumn = "topicId",
        entityColumn = "id"
    )
    val topic: Topic
)
