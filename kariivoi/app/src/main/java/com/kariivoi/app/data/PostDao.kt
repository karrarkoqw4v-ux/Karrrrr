package com.kariivoi.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Insert suspend fun insert(post: PostEntity): Long
    @Update suspend fun update(post: PostEntity)
    @Query("SELECT * FROM posts ORDER BY createdAt DESC") fun observeAll(): Flow<List<PostEntity>>
    @Query("SELECT COUNT(*) FROM posts") suspend fun count(): Int
}
