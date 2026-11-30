package com.kariivoi.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val peerName: String,
    val peerAvatarRes: Int,
    val mine: Boolean,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)
