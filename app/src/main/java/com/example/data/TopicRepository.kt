package com.example.data

import kotlinx.coroutines.flow.Flow

class TopicRepository(private val dao: TopicDao) {
    val allTopics: Flow<List<Topic>> = dao.getAllTopics()

    fun getPendingRevisions(endOfDay: Long): Flow<List<RevisionWithTopic>> = dao.getPendingRevisions(endOfDay)
    
    fun getUpcomingRevisions(endOfDay: Long): Flow<List<RevisionWithTopic>> = dao.getUpcomingRevisions(endOfDay)
    
    fun getMissedRevisions(startOfDay: Long): Flow<List<RevisionWithTopic>> = dao.getMissedRevisions(startOfDay)
    
    fun getAllRevisionsWithTopics(): Flow<List<RevisionWithTopic>> = dao.getAllRevisionsWithTopics()

    suspend fun getTopicById(id: Int): Topic? = dao.getTopicById(id)

    suspend fun insertTopicWithRevisions(topic: Topic, revisions: List<Revision>) {
        dao.insertTopicWithRevisions(topic, revisions)
    }

    suspend fun deleteTopicById(id: Int) {
        dao.deleteTopicById(id)
    }

    suspend fun updateRevision(revision: Revision) {
        dao.updateRevision(revision)
    }
}
