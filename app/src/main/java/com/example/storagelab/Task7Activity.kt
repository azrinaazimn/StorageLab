package com.example.storagelab

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.database.sqlite.SQLiteException
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class Task7Activity : AppCompatActivity() {

    private lateinit var helper: DbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task7)

        helper = DbHelper(this)

        val etId = findViewById<EditText>(R.id.etId)
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)

        val btnInsert = findViewById<Button>(R.id.btnInsert)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnList = findViewById<Button>(R.id.btnList)
        val btnSearchUnsafe = findViewById<Button>(R.id.btnSearchUnsafe)
        val btnSearchSafe = findViewById<Button>(R.id.btnSearchSafe)

        // INSERT
        btnInsert.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                showMessage("Please enter name and email")
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showMessage("Invalid email address")
                return@setOnClickListener
            }

            val db = helper.writableDatabase

            try {
                val cursor = db.rawQuery(
                    "SELECT id FROM students WHERE email = ?",
                    arrayOf(email)
                )

                val exists = cursor.use { it.moveToFirst() }

                if (exists) {
                    showMessage("Email already exists!")
                    return@setOnClickListener
                }

                val values = android.content.ContentValues().apply {
                    put("name", name)
                    put("email", email)
                }

                val result = db.insert("students", null, values)

                if (result != -1L) {
                    showMessage("Student inserted successfully!")
                    etName.text.clear()
                    etEmail.text.clear()
                    listStudents()
                } else {
                    showMessage("Insert failed")
                }

            } catch (e: SQLiteException) {
                showMessage("Error: ${e.message}")
            }
        }

        // UPDATE
        btnUpdate.setOnClickListener {
            val id = etId.text.toString().trim()
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
                showMessage("Enter ID, name and email")
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showMessage("Invalid email address")
                return@setOnClickListener
            }

            val db = helper.writableDatabase

            val values = android.content.ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            val rows = db.update(
                "students",
                values,
                "id = ?",
                arrayOf(id)
            )

            if (rows > 0) {
                showMessage("Student updated successfully!")
                listStudents()
            } else {
                showMessage("Student ID not found")
            }
        }

        // DELETE with confirmation
        btnDelete.setOnClickListener {
            val id = etId.text.toString().trim()

            if (id.isEmpty()) {
                showMessage("Please enter student ID")
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete student ID $id?")
                .setPositiveButton("Yes") { _, _ ->

                    val db = helper.writableDatabase

                    val rows = db.delete(
                        "students",
                        "id = ?",
                        arrayOf(id)
                    )

                    if (rows > 0) {
                        showMessage("Student deleted successfully!")
                        etId.text.clear()
                        listStudents()
                    } else {
                        showMessage("Student ID not found")
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }

        // LIST ALL STUDENTS
        btnList.setOnClickListener {
            listStudents()
        }

        // UNSAFE SEARCH
        btnSearchUnsafe.setOnClickListener {
            val name = etName.text.toString().trim()

            if (name.isEmpty()) {
                showMessage("Enter a name to search")
                return@setOnClickListener
            }

            try {
                val db = helper.readableDatabase

                val cursor = db.rawQuery(
                    "SELECT * FROM students WHERE name = '$name'",
                    null
                )

                displayResults(cursor)

            } catch (e: SQLiteException) {
                showMessage("Error: ${e.message}")
            }
        }

        // SAFE SEARCH
        btnSearchSafe.setOnClickListener {
            val name = etName.text.toString().trim()

            if (name.isEmpty()) {
                showMessage("Enter a name to search")
                return@setOnClickListener
            }

            try {
                val db = helper.readableDatabase

                val cursor = db.rawQuery(
                    "SELECT * FROM students WHERE name = ?",
                    arrayOf(name)
                )

                displayResults(cursor)

            } catch (e: SQLiteException) {
                showMessage("Error: ${e.message}")
            }
        }
    }

    // Display all students
    private fun listStudents() {
        try {
            val db = helper.readableDatabase

            val cursor = db.rawQuery(
                "SELECT * FROM students",
                null
            )

            displayResults(cursor)

        } catch (e: SQLiteException) {
            showMessage("Error: ${e.message}")
        }
    }

    // Display query results
    private fun displayResults(cursor: android.database.Cursor) {
        val output = StringBuilder()

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val id = it.getInt(it.getColumnIndexOrThrow("id"))
                    val name = it.getString(it.getColumnIndexOrThrow("name"))
                    val email = it.getString(it.getColumnIndexOrThrow("email"))

                    output.append("ID: $id\n")
                    output.append("Name: $name\n")
                    output.append("Email: $email\n\n")

                } while (it.moveToNext())
            } else {
                output.append("No students found.")
            }
        }

        findViewById<TextView>(R.id.tvOutput).text = output.toString()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
