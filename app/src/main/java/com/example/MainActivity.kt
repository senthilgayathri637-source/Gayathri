package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.reachme.service.ReachMeNotifications
import com.example.reachme.ui.ReachMeApp
import com.example.ui.theme.ReachMeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReachMeNotifications.ensureChannels(this)
        enableEdgeToEdge()
        setContent {
            ReachMeTheme {
                ReachMeApp()
            }
        }
    }
}
