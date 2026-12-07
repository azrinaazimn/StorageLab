
package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Create Preferences DataStore
private val Context.dataStore by preferencesDataStore(
    name = "settings"
)

// Define DataStore Keys
object Keys {
    val NAME = stringPreferencesKey("name")
    val AGE = intPreferencesKey("age")
    val DARK = booleanPreferencesKey("dark_mode")
}

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    private fun show(message: String) {
        b.tvOutput.append("$message\n")
        Log.d("TASK5", message)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 1: Save Data
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            val dark = b.swDark.isChecked

            lifecycleScope.launch {

                dataStore.edit { settings ->
                    settings[Keys.NAME] = name
                    settings[Keys.AGE] = age
                    settings[Keys.DARK] = dark
                }

                show("Data saved successfully!")
            }
        }

        // STEP 2: Read Data Once
        b.btnRead.setOnClickListener {

            lifecycleScope.launch {

                val settings = dataStore.data.first()

                val name = settings[Keys.NAME] ?: ""
                val age = settings[Keys.AGE] ?: 0
                val dark = settings[Keys.DARK] ?: false

                b.etName.setText(name)
                b.etAge.setText(age.toString())
                b.swDark.isChecked = dark

                show("Name: $name")
                show("Age: $age")
                show("Dark Mode: $dark")
            }
        }

        // STEP 3: Live Data Observation
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data
                    .map { settings ->
                        Triple(
                            settings[Keys.NAME] ?: "",
                            settings[Keys.AGE] ?: 0,
                            settings[Keys.DARK] ?: false
                        )
                    }
                    .collect { data ->

                        val (name, age, dark) = data

                        b.tvLive.text =
                            "Name: $name\nAge: $age\nDark Mode: $dark"

                        Log.d(
                            "TASK5",
                            "Live Update: $name, $age, $dark"
                        )
                    }
            }
        }
    }
}
