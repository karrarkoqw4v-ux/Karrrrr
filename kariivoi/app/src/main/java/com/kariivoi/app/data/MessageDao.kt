package com.kariivoi.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert suspend fun insert(message: MessageEntity): Long
    @Query("SELECT * FROM messages WHERE peerName = :peer ORDER BY createdAt ASC") fun observeThread(peer: String): Flow<List<MessageEntity>>
    @Query("SELECT * FROM messages WHERE peerName IN (:peers) ORDER BY createdAt DESC") fun observeAllThreads(peers: List<String>): Flow<List<MessageEntity>>
}
