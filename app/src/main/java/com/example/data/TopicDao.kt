package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics ORDER BY createdAt DESC")
    fun getAllTopics(): Flow<List<Topic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: Topic): Long
    
    @Query("SELECT * FROM topics WHERE id = :id")
    suspend fun getTopicById(id: Int): Topic?

    @Query("DELETE FROM topics WHERE id = :id")
    suspend fun deleteTopicById(id: Int)

    // Revisions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevisions(revisions: List<Revision>)
    
    @Update
    suspend fun updateRevision(revision: Revision)

    @Query("SELECT * FROM revisions WHERE isCompleted = 0 AND dueDate <= :endOfDay ORDER BY dueDate ASC")
    fun getPendingRevisions(endOfDay: Long): Flow<List<RevisionWithTopic>>

    @Query("SELECT * FROM revisions WHERE isCompleted = 0 AND dueDate > :endOfDay ORDER BY dueDate ASC")
    fun getUpcomingRevisions(endOfDay: Long): Flow<List<RevisionWithTopic>>

    @Query("SELECT * FROM revisions WHERE isCompleted = 0 AND dueDate < :startOfDay ORDER BY dueDate ASC")
    fun getMissedRevisions(startOfDay: Long): Flow<List<RevisionWithTopic>>
    
    @Query("SELECT * FROM revisions ORDER BY dueDate ASC")
    fun getAllRevisionsWithTopics(): Flow<List<RevisionWithTopic>>
    
    @Transaction
    suspend fun insertTopicWithRevisions(topic: Topic, revisions: List<Revision>) {
        val topicId = insertTopic(topic)
        val finalRevisions = revisions.map { it.copy(topicId = topicId.toInt()) }
        insertRevisions(finalRevisions)
    }
}
