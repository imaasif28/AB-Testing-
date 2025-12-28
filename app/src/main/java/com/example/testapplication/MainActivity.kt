package com.example.testapplication

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.Debug
import android.os.PersistableBundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.FragmentManager
import androidx.navigation.fragment.NavHostFragment
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings


class MainActivity : AppCompatActivity() {
    private lateinit var welcomeTextView: TextView
    private lateinit var featureButton: AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        /*if (savedInstanceState != null) {
            // Restore state if necessary

        } else {
            initialize()

        }*/

        welcomeTextView = findViewById(R.id.welcomeTextView) // Replace with your actual IDs
        featureButton = findViewById(R.id.featureButton)     // Replace with your actual IDs

        val remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600 // Fetch interval for production
            // Use 0 for development to fetch frequently
            // minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0 else 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)

        // Set default values (important for when the app starts without network or for initial values)
        // You can define these in an XML resource file (e.g., res/xml/remote_config_defaults.xml)
        // and pass it to setDefaultsAsync
        val defaults = mapOf(
            "welcome_message" to "Hello from default!",
            "new_feature_enabled" to false,
            "button_text" to "Click Me (Default)"
        )
        remoteConfig.setDefaultsAsync(defaults)

        fetchAndActivateRemoteConfig()


    }

    private fun fetchAndActivateRemoteConfig() {
        val remoteConfig = Firebase.remoteConfig
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d("RemoteConfig", "Config params updated: $updated")
                    applyRemoteConfigValues()
                } else {
                    Log.e("RemoteConfig", "Fetch failed")
                    // Fallback to default or cached values if fetch fails
                    applyRemoteConfigValues()
                }
            }
    }

    private fun applyRemoteConfigValues() {
        val remoteConfig = Firebase.remoteConfig

        // Get the values from Remote Config
        val welcomeMessage = remoteConfig.getString("welcome_message")
        val isNewFeatureEnabled = remoteConfig.getBoolean("new_feature_enabled")
        val buttonText = remoteConfig.getString("button_text")

        // Apply the values to your UI or app logic
        welcomeTextView.text = welcomeMessage
        featureButton.text = buttonText

        if (isNewFeatureEnabled) {
            featureButton.visibility = View.VISIBLE
            // Logic to enable or show the new feature
        } else {
            featureButton.visibility = View.GONE
            // Logic to disable or hide the new feature
        }

        Log.d("RemoteConfig", "Welcome Message: $welcomeMessage")
        Log.d("RemoteConfig", "New Feature Enabled: $isNewFeatureEnabled")
        Log.d("RemoteConfig", "Button Text: $buttonText")
    }

    private fun initialize() {
        if (detectDebugger()) Toast.makeText(this, "detectDebugger true", Toast.LENGTH_SHORT).show()
        if (isDebuggable(this)) Toast.makeText(this, "isDebuggable true", Toast.LENGTH_SHORT).show()
    }

    private fun isDebuggable(context: Context): Boolean {
        return context.applicationContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE !== 0
    }

    private fun detectDebugger(): Boolean {
        return Debug.isDebuggerConnected()
    }
}