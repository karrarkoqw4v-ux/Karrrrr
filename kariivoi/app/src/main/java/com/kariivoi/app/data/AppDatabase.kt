package com.kariivoi.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kariivoi.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UserEntity::class, PostEntity::class, MessageEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "karii_voi.db")
                .fallbackToDestructiveMigration()
                .build()
                .also { db ->
                    INSTANCE = db
                    seedIfEmpty(db)
                }
        }

        private fun seedIfEmpty(db: AppDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                if (db.postDao().count() == 0) {
                    db.postDao().insert(PostEntity(authorName = "Charlotte Ava", authorHandle = "@charlotte", imageRes = R.drawable.post_charlotte, caption = "Woman sitting in a sunflower field, holding a flower.", likeCount = 23500))
                    db.postDao().insert(PostEntity(authorName = "Charlotte Ava", authorHandle = "@charlotte", imageRes = R.drawable.post_pair, caption = "A moment worth remembering.", likeCount = 18900))
                }
            }
        }
    }
}
