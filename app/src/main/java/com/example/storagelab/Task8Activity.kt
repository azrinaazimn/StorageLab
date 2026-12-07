package com.example.storagelab

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.storagelab.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding

    private val helper by lazy {
        DbHelper(this)
    }

    private val db by lazy {
        helper.writableDatabase
    }

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    private fun seedIfEmpty() {

        val empty = db.rawQuery(
            "SELECT COUNT(*) FROM students",
            null
        ).use {
            it.moveToFirst() && it.getInt(0) == 0
        }

        if (!empty) return

        val students = listOf(
            "Bart" to "bart@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com",
            "Ralph" to "ralph@fox.com"
        )

        students.forEach { (name, email) ->

            val values = android.content.ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            db.insert("students", null, values)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        seedIfEmpty()

        // STEP 2: Standard Cursor Loop
        b.btnLoop.setOnClickListener {

            b.tvOutput.text = ""

            val cursor = db.rawQuery(
                "SELECT id, email FROM students",
                null
            )

            cursor.use {

                if (it.moveToFirst()) {

                    do {
                        val id = it.getInt(
                            it.getColumnIndexOrThrow("id")
                        )

                        val email = it.getString(
                            it.getColumnIndexOrThrow("email")
                        )

                        show("$id: $email")

                    } while (it.moveToNext())

                } else {
                    show("No rows")
                }
            }
        }

        // STEP 3: Trace Cursor Position
        b.btnTrace.setOnClickListener {

            b.tvOutput.text = ""

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                show(
                    "count=${c.count} pos=${c.position} " +
                            "beforeFirst=${c.isBeforeFirst}"
                )

                show(
                    "moveToFirst=${c.moveToFirst()} " +
                            "pos=${c.position} isFirst=${c.isFirst}"
                )

                show(
                    "moveToLast=${c.moveToLast()} " +
                            "pos=${c.position} isLast=${c.isLast}"
                )

                if (c.moveToPosition(2)) {
                    show(
                        "moveToPosition(2)=true " +
                                "email=${c.getString(1)}"
                    )
                } else {
                    show("Cannot move to position 2")
                }

                show(
                    "moveToPosition(99)=" +
                            "${c.moveToPosition(99)} pos=${c.position}"
                )

                show("column 0 name = ${c.getColumnName(0)}")
            }
        }

        // STEP 4: Deliberately Cause Errors
        b.btnCrash.setOnClickListener {

            b.tvOutput.text = ""

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                try {
                    show(c.getString(1))

                } catch (e: Exception) {
                    show(
                        "${e.javaClass.simpleName}: ${e.message}"
                    )
                }

                try {
                    c.getColumnIndexOrThrow("nama")

                } catch (e: Exception) {
                    show(
                        "${e.javaClass.simpleName}: ${e.message}"
                    )
                }
            }
        }

        // STEP 5: Search and Convert to Student Objects
        b.btnSearch.setOnClickListener {

            b.tvOutput.text = ""

            val term = b.etSearch.text.toString().trim()

            val students = helper.search(term)

            val studentNames = students.map {
                "${it.name} (${it.email})"
            }

            if (students.isEmpty()) {

                show("No results")
                show("Count: 0")

            } else {

                show("Count: ${students.size}")

            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                studentNames
            )

            b.lvStudents.adapter = adapter
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
