package com.example.storagelab

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DbHelper(ctx: Context) :
    SQLiteOpenHelper(ctx, "school.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        Log.d("LAB", "onCreate called")

        db.execSQL(
            "CREATE TABLE students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "email TEXT)"
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        Log.d("LAB", "onUpgrade $oldVersion -> $newVersion")

        db.execSQL("DROP TABLE IF EXISTS students")

        onCreate(db)
    }


    fun search(term: String): List<Student> {

        val list = mutableListOf<Student>()

        readableDatabase.query(
            "students",
            arrayOf("id", "name", "email"),
            "name LIKE ?",
            arrayOf("%$term%"),
            null,
            null,
            "name ASC"
        ).use { cursor ->

            val iId = cursor.getColumnIndexOrThrow("id")
            val iName = cursor.getColumnIndexOrThrow("name")
            val iEmail = cursor.getColumnIndexOrThrow("email")

            while (cursor.moveToNext()) {

                val student = Student(
                    cursor.getInt(iId),
                    cursor.getString(iName),
                    cursor.getString(iEmail)
                )

                list.add(student)
            }
        }

        return list
    }

}
