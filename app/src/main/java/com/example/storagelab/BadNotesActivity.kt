
package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class BadNotesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bad_notes)

        val title = "Android"
        val text = "My Android Notes"

        lifecycleScope.launch {

            val result = withContext(Dispatchers.IO) {

                val helper = DbHelper(this@BadNotesActivity)

                try {
                    val db = helper.readableDatabase

                    val rows = db.rawQuery(
                        "SELECT id, title FROM students WHERE name = ?",
                        arrayOf(title)
                    ).use { cursor ->

                        buildList {
                            while (cursor.moveToNext()) {
                                add(cursor.getString(1))
                            }
                        }
                    }

                    val file = File(filesDir, "notes.txt")
                    file.writeText(text)

                    rows

                } finally {
                    helper.close()
                }
            }

            Toast.makeText(
                this@BadNotesActivity,
                "${result.size} notes found",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
