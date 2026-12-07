
package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import com.example.storagelab.databinding.ActivitySettingsBinding
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var b: ActivitySettingsBinding
    private lateinit var settingsStore: SettingsStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(b.root)

        settingsStore = SettingsStore(this)

        // Save Username
        b.btnSaveUsername.setOnClickListener {

            val username = b.etUsername.text.toString().trim()

            if (username.isEmpty()) {
                Toast.makeText(this, "Enter username", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    settingsStore.saveUsername(username)

                    Toast.makeText(
                        this@SettingsActivity,
                        "Username saved!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Save Dark Mode
        b.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                settingsStore.saveDarkMode(isChecked)
            }
        }

        // Save Notifications
        b.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                settingsStore.saveNotifications(isChecked)
            }
        }

        // Load saved settings
        loadSettings()
    }

    private fun loadSettings() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    settingsStore.username.collect { username ->
                        if (b.etUsername.text.toString() != username) {
                            b.etUsername.setText(username)
                        }
                    }
                }

                launch {
                    settingsStore.darkMode.collect { enabled ->
                        if (b.switchDarkMode.isChecked != enabled) {
                            b.switchDarkMode.isChecked = enabled
                        }
                    }
                }

                launch {
                    settingsStore.notifications.collect { enabled ->
                        if (b.switchNotifications.isChecked != enabled) {
                            b.switchNotifications.isChecked = enabled
                        }
                    }
                }
            }
        }
    }
}
