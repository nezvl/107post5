package com.neva107.a107post5

import android.content.Context

@Database(entities = [Post::class], version = 1, exportSchema = false)
abstract class DatabasePost : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {
        @Volatile
        private var INSTANCE: DatabasePost? = null

        fun getDatabase(context: Context): DatabasePost {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabasePost::class.java,
                    "db_post"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
