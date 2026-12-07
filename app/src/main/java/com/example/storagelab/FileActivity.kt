
package com.example.storagelab

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.storagelab.databinding.ActivityFileBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class FileActivity : AppCompatActivity() {

    private lateinit var b: ActivityFileBinding

    private val fileName = "campus_note.txt"

    // Photo Picker
    private val photoPicker =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->

            if (uri != null) {
                b.ivSelectedPhoto.setImageURI(uri)
                b.ivSelectedPhoto.visibility = android.view.View.VISIBLE
                showMessage("Photo selected successfully!")
            }
        }

    // SAF: Import file
    private val openFile =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {
                importFile(uri)
            }
        }

    // SAF: Export file
    private val createFile =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri: Uri? ->

            if (uri != null) {
                exportFile(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityFileBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Save Internal File
        b.btnSaveFile.setOnClickListener {
            saveInternalFile()
        }

        // Read Internal File
        b.btnReadFile.setOnClickListener {
            readInternalFile()
        }

        // Delete Internal File
        b.btnDeleteFile.setOnClickListener {
            deleteInternalFile()
        }

        // Photo Picker
        b.btnPickPhoto.setOnClickListener {
            photoPicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // Import using SAF
        b.btnImportSaf.setOnClickListener {
            openFile.launch(arrayOf("text/plain"))
        }

        // Export using SAF
        b.btnExportSaf.setOnClickListener {
            createFile.launch(fileName)
        }
    }

    // STEP 1: Save Internal File
    private fun saveInternalFile() {

        val content = b.etFileContent.text.toString()

        if (content.isBlank()) {
            showMessage("Please enter some content.")
            return
        }

        lifecycleScope.launch {

            try {
                withContext(Dispatchers.IO) {
                    openFileOutput(fileName, MODE_PRIVATE).use {
                        it.write(content.toByteArray())
                    }
                }

                showMessage("File saved successfully!")

            } catch (e: Exception) {
                showMessage("Save error: ${e.message}")
            }
        }
    }

    // STEP 2: Read Internal File
    private fun readInternalFile() {

        lifecycleScope.launch {

            try {
                val content = withContext(Dispatchers.IO) {
                    openFileInput(fileName).bufferedReader().use {
                        it.readText()
                    }
                }

                b.etFileContent.setText(content)
                showMessage("File read successfully!")

            } catch (e: Exception) {
                showMessage("Read error: ${e.message}")
            }
        }
    }

    // STEP 3: Delete Internal File
    private fun deleteInternalFile() {

        lifecycleScope.launch {

            val deleted = withContext(Dispatchers.IO) {
                File(filesDir, fileName).delete()
            }

            if (deleted) {
                b.etFileContent.text.clear()
                showMessage("File deleted successfully!")
            } else {
                showMessage("File not found or could not be deleted.")
            }
        }
    }

    // STEP 4: Import using SAF
    private fun importFile(uri: Uri) {

        lifecycleScope.launch {

            try {
                val content = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        it.readText()
                    } ?: ""
                }

                b.etFileContent.setText(content)
                showMessage("File imported successfully!")

            } catch (e: Exception) {
                showMessage("Import error: ${e.message}")
            }
        }
    }

    // STEP 5: Export using SAF
    private fun exportFile(uri: Uri) {

        lifecycleScope.launch {

            try {
                val content = b.etFileContent.text.toString()

                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(content)
                    } ?: throw Exception("Cannot open output file")
                }

                showMessage("File exported successfully!")

            } catch (e: Exception) {
                showMessage("Export error: ${e.message}")
            }
        }
    }

    // Display message
    private fun showMessage(message: String) {

        b.tvFileOutput.text = message

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
