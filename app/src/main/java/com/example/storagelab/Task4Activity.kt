package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    // Access SharedPreferences file
    private val prefs by lazy {
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    // Display output
    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 2: SAVE USING APPLY
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            prefs.edit()
                .putString("name", name)
                .putInt("age", age)
                .putBoolean("dark", true)
                .apply()

            show("Saved (apply): $name, $age")
        }

        // STEP 5: SAVE USING COMMIT
        b.btnCommit.setOnClickListener {

            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()

            show("commit succeeded = $ok")
        }

        // STEP 2 & 6: LOAD DATA
        b.btnLoad.setOnClickListener {

            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)
            val city = prefs.getString("city", "None")

            show("Loaded: name=$name, age=$age")
            show("City = $city")

            // Display all keys and values
            prefs.all.forEach { (k, v) ->
                show("$k = $v (${v?.javaClass?.simpleName})")
            }
        }

        // MODIFICATION A: CLEAR ALL DATA
        b.btnClear.setOnClickListener {

            prefs.edit()
                .clear()
                .apply()

            show("All preferences cleared")
        }

        // MODIFICATION A: REMOVE AGE
        // For testing, you can temporarily use this listener
        // on another button if you add one to XML.
    }
}
