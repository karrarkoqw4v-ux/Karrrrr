package com.kariivoi.app.model

data class FeedPost(val id: Long, val user: String, val handle: String, val caption: String, val time: String, val likes: String, val comments: String, val accent: Long)
data class StoryItem(val name: String, val initials: String, val viewed: Boolean = false)
