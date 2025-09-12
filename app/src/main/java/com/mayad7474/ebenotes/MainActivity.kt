package com.mayad7474.ebenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mayad7474.ebenotes.navigation.RootNavigation
import com.mayad7474.ebenotes.ui.theme.EBENotesTheme
import com.mayad7474.theme.rememberWindowSizeClass
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val window = rememberWindowSizeClass()
            EBENotesTheme(windowSizeClass = window) {
                RootNavigation()
            }
        }
    }
}