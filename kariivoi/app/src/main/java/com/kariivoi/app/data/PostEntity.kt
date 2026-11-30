package com.kariivoi.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorHandle: String,
    val imageRes: Int? = null,
    val imagePath: String? = null,
    val caption: String,
    val liked: Boolean = false,
    val likeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
