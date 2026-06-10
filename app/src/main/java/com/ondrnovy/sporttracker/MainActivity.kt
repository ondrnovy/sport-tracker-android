package com.ondrnovy.sporttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ondrnovy.sporttracker.core.navigation.SportTrackerNavHost
import com.ondrnovy.sporttracker.core.ui.theme.SportTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SportTrackerTheme {
                SportTrackerNavHost()
            }
        }
    }
}
