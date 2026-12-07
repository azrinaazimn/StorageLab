package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import com.example.storagelab.databinding.ActivityTask10Binding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class Task10Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask10Binding

    private val dao by lazy {
        AppDb.get(this).students()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Display students automatically using Flow
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.all().collect { students ->
                    displayStudents(students)
                }
            }
        }

        // INSERT
        b.btnInsert.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                showMessage("Please enter name and email")
            } else {
                lifecycleScope.launch {
                    dao.insert(
                        Student(name = name, email = email)
                    )

                    showMessage("Student inserted successfully")
                    b.etName.text.clear()
                    b.etEmail.text.clear()
                }
            }
        }

        // UPDATE
        b.btnUpdate.setOnClickListener {
            val idText = b.etId.text.toString().trim()
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (idText.isEmpty() || name.isEmpty() || email.isEmpty()) {
                showMessage("Enter ID, name and email")
            } else {
                lifecycleScope.launch {
                    val id = idText.toIntOrNull()

                    if (id == null) {
                        showMessage("Invalid student ID")
                        return@launch
                    }

                    val student = dao.all().first().find {
                        it.id == id
                    }

                    if (student == null) {
                        showMessage("Student not found")
                    } else {
                        dao.update(
                            Student(
                                id = id,
                                name = name,
                                email = email
                            )
                        )

                        showMessage("Student updated successfully")
                    }
                }
            }
        }

        // DELETE
        b.btnDelete.setOnClickListener {
            val idText = b.etId.text.toString().trim()

            if (idText.isEmpty()) {
                showMessage("Enter student ID")
            } else {
                lifecycleScope.launch {
                    val id = idText.toIntOrNull()

                    if (id == null) {
                        showMessage("Invalid student ID")
                        return@launch
                    }

                    val student = dao.all().first().find {
                        it.id == id
                    }

                    if (student == null) {
                        showMessage("Student not found")
                    } else {
                        dao.delete(student)
                        showMessage("Student deleted successfully")
                    }
                }
            }
        }

        // COUNT
        b.btnCountMain.setOnClickListener {
            lifecycleScope.launch {
                val total = dao.countNow()

                b.tvOutput.text = "Total Students: $total"
            }
        }

        // SEARCH
        b.btnSearch.setOnClickListener {
            val term = b.etSearch.text.toString().trim()

            lifecycleScope.launch {
                val students = dao.search(term).first()

                if (students.isEmpty()) {
                    b.tvOutput.text = "No students found."
                } else {
                    displayStudents(students)
                }
            }
        }
    }

    private fun displayStudents(students: List<Student>) {

        val result = StringBuilder()

        result.append("STUDENT LIST\n\n")

        if (students.isEmpty()) {
            result.append("No students available.")
        } else {
            for (student in students) {
                result.append("ID: ${student.id}\n")
                result.append("Name: ${student.name}\n")
                result.append("Email: ${student.email}\n")
                result.append("----------------------\n")
            }
        }

        b.tvOutput.text = result.toString()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
