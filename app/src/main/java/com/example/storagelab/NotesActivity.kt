
package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityNotesBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

class NotesActivity : AppCompatActivity() {

    private lateinit var b: ActivityNotesBinding
    private lateinit var dao: NoteDao

    private var notesJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityNotesBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Connect to Room Database
        dao = NotesDatabase.getDatabase(this).noteDao()

        // Save Note button
        b.btnSave.setOnClickListener {
            saveNote()
        }

        // Show All Notes button
        b.btnShowAll.setOnClickListener {
            observeNotes()
        }

        // Search button
        b.btnSearch.setOnClickListener {
            searchNotes()
        }


        b.btnEdit.setOnClickListener {
            editNote()
        }

        b.btnDelete.setOnClickListener {
            deleteNote()
        }


        // Display all notes when activity opens
        observeNotes()
    }

    private fun saveNote() {

        val title = b.etTitle.text.toString().trim()
        val content = b.etContent.text.toString().trim()

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(
                this,
                "Please enter title and content",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                dao.insert(
                    Note(
                        title = title,
                        content = content
                    )
                )
            }

            b.etTitle.text.clear()
            b.etContent.text.clear()

            Toast.makeText(
                this@NotesActivity,
                "Note saved successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeNotes() {
        showNotes(dao.getAllNotes())
    }


    private fun searchNotes() {

        val keyword = b.etSearch.text.toString().trim()

        showNotes(dao.searchNotes(keyword))
    }

    private fun showNotes(flow: Flow<List<Note>>) {

        notesJob?.cancel()

        notesJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                flow.collectLatest { notes ->
                    displayNotes(notes)
                }
            }
        }
    }


    private fun editNote() {

        val id = b.etNoteId.text.toString().toIntOrNull()

        if (id == null) {
            Toast.makeText(this, "Enter a valid Note ID", Toast.LENGTH_SHORT).show()
            return
        }

        val title = b.etTitle.text.toString().trim()
        val content = b.etContent.text.toString().trim()

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Enter new title and content", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                dao.update(
                    Note(
                        id = id,
                        title = title,
                        content = content
                    )
                )
            }

            b.etTitle.text.clear()
            b.etContent.text.clear()
            b.etNoteId.text.clear()

            Toast.makeText(
                this@NotesActivity,
                "Note updated!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun deleteNote() {

        val id = b.etNoteId.text.toString().toIntOrNull()

        if (id == null) {
            Toast.makeText(this, "Enter a valid Note ID", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {

            val note = withContext(Dispatchers.IO) {
                dao.getNoteById(id)
            }

            if (note == null) {
                Toast.makeText(
                    this@NotesActivity,
                    "Note not found",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            withContext(Dispatchers.IO) {
                dao.delete(note)
            }

            b.etNoteId.text.clear()

            Toast.makeText(
                this@NotesActivity,
                "Note deleted!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }



    private fun displayNotes(notes: List<Note>) {

        if (notes.isEmpty()) {
            b.tvNotes.text = "No notes found."
            return
        }

        val result = StringBuilder()

        for (note in notes) {
            result.append("ID: ${note.id}\n")
            result.append("Title: ${note.title}\n")
            result.append("Content: ${note.content}\n")
            result.append("----------------------\n")
        }

        b.tvNotes.text = result.toString()
    }


}
