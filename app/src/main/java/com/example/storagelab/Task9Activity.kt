package com.example.storagelab

import android.os.Bundle
import android.database.sqlite.SQLiteDatabase
import android.database.SQLException
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding

    private lateinit var db: SQLiteDatabase

    private val databaseName = "import_demo"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        db = openOrCreateDatabase(
            databaseName,
            MODE_PRIVATE,
            null
        )

        // IMPORT BUTTON
        b.btnImport.setOnClickListener {

            try {
                db.beginTransaction()

                val count = importSql(
                    db,
                    R.raw.school_seed
                )

                db.setTransactionSuccessful()

                show("$count statements executed successfully!")

            } catch (e: SQLException) {

                show("Import cancelled: ${e.message}")

            } catch (e: Exception) {

                show("Error: ${e.message}")

            } finally {

                db.endTransaction()
            }
        }

        // LIST BUTTON
        b.btnList.setOnClickListener {

            try {
                db.rawQuery(
                    "SELECT code, title, credit FROM courses",
                    null
                ).use { cursor ->

                    b.tvOutput.text = ""
                    show("--- ${cursor.count} courses ---")

                    while (cursor.moveToNext()) {

                        val code = cursor.getString(0)
                        val title = cursor.getString(1)
                        val credit = cursor.getInt(2)

                        show("$code | $title | $credit credits")
                    }
                }

            } catch (e: SQLException) {

                show("Database Error: ${e.message}")
            }
        }

        // RESET BUTTON
        b.btnReset.setOnClickListener {

            try {
                db.close()

                deleteDatabase(databaseName)

                db = openOrCreateDatabase(
                    databaseName,
                    MODE_PRIVATE,
                    null
                )

                db.beginTransaction()

                val count = importSql(
                    db,
                    R.raw.school_seed
                )

                db.setTransactionSuccessful()

                show("Database reset successfully!")
                show("$count statements imported.")

            } catch (e: Exception) {

                show("Reset failed: ${e.message}")

            } finally {

                if (db.inTransaction()) {
                    db.endTransaction()
                }
            }
        }
    }

    // IMPORT SQL FILE
    private fun importSql(
        db: SQLiteDatabase,
        resId: Int
    ): Int {

        var count = 0
        val query = StringBuilder()

        Scanner(resources.openRawResource(resId)).use { scan ->

            while (scan.hasNextLine()) {

                val line = scan.nextLine().trim()

                // Ignore blank lines and comments
                if (line.isBlank() || line.startsWith("--")) {
                    continue
                }

                query.append(line).append("\n")

                if (query.toString().trim().endsWith(";")) {

                    db.execSQL(query.toString())

                    count++

                    query.setLength(0)
                }
            }
        }

        return count
    }

    private fun show(message: String) {
        b.tvOutput.append("$message\n")
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }

        super.onDestroy()
    }
}
