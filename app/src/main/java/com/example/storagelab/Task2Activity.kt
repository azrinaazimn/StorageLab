package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    // Display output on screen and Logcat
    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // 1. WRITE FILE
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_PRIVATE).use {
                it.write(text.toByteArray())
            }

            show("Written: $text")
        }

        // 2. READ FILE
        b.btnRead.setOnClickListener {
            try {
                val text = openFileInput("note.txt")
                    .bufferedReader().use { it.readText() }

                show("Read: $text")

            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // 3. FILE INFORMATION
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // 4. CACHE STORAGE
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt")
                .writeText("temporary data")

            show("Written to cacheDir")
        }

        // 5. EXTERNAL APP-SPECIFIC STORAGE
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED
            ) {
                val dir = getExternalFilesDir(null)

                if (dir != null) {
                    File(dir, "ext.txt")
                        .writeText("external app-specific data")

                    show("Written to: ${dir.absolutePath}")
                } else {
                    show("External directory unavailable")
                }

            } else {
                show("External storage is not available")
            }
        }

        // 6. READ RAW FILE
        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }
    }
}
