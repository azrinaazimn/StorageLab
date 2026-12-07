package com.example.storagelab

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Student::class],
    version = 1,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {

    abstract fun students(): StudentDao

    companion object {

        @Volatile
        private var INSTANCE: AppDb? = null

        fun get(ctx: Context): AppDb {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    ctx.applicationContext,
                    AppDb::class.java,
                    "room_school.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
