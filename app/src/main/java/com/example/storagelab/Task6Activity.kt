package com.example.storagelab

import android.os.Bundle
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import androidx.appcompat.app.AppCompatActivity

class Task6Activity : AppCompatActivity() {

    private lateinit var db: SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task6)

        // Create Database and Table
        findViewById<android.widget.Button>(R.id.btnCreate)
            .setOnClickListener {
                createDatabase()
            }

        // Insert Student Data
        findViewById<android.widget.Button>(R.id.btnInsert)
            .setOnClickListener {
                insertData()
            }

        // Count Students
        findViewById<android.widget.Button>(R.id.btnCount)
            .setOnClickListener {
                countStudents()
            }

        // Test Bad SQL
        findViewById<android.widget.Button>(R.id.btnBad)
            .setOnClickListener {
                testBadSQL()
            }

        // Drop Table
        findViewById<android.widget.Button>(R.id.btnDrop)
            .setOnClickListener {
                dropTable()
            }
    }

    private fun createDatabase() {
        try {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, " +
                        "email TEXT)"
            )

            show("Database 'school' and table 'students' created successfully!")

        } catch (e: SQLiteException) {
            show("Error: ${e.message}")
        }
    }

    private fun insertData() {
        try {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)

            db.beginTransaction()

            try {
                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Bart", "bart@email.com")
                )

                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Milhouse", "milhouse@email.com")
                )

                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Lisa", "lisa@email.com")
                )

                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Ralph", "ralph@email.com")
                )

                db.setTransactionSuccessful()

                show("4 students inserted successfully!")

            } finally {
                db.endTransaction()
            }

        } catch (e: SQLiteException) {
            show("Error: ${e.message}")
        }
    }

    private fun countStudents() {
        try {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)

            val cursor = db.rawQuery(
                "SELECT COUNT(*) FROM students",
                null
            )

            cursor.use {
                if (it.moveToFirst()) {
                    val total = it.getInt(0)
                    show("Total students: $total")
                }
            }

        } catch (e: SQLiteException) {
            show("Database Error: ${e.message}")
        }
    }

    private fun testBadSQL() {
        try {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)

            // Intentionally incorrect SQL
            db.execSQL("CREATE TABLE x (id INTEGER)")

            show("SQL executed successfully")

        } catch (e: SQLiteException) {
            show("SQLiteException caught!\n${e.message}")
        }
    }

    private fun dropTable() {
        try {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)

            db.execSQL("DROP TABLE IF EXISTS students")

            show("Students table dropped successfully!")

        } catch (e: SQLiteException) {
            show("Error: ${e.message}")
        }
    }

    private fun show(message: String) {
        findViewById<android.widget.TextView>(R.id.tvOutput).text = message
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }
        super.onDestroy()
    }
}
