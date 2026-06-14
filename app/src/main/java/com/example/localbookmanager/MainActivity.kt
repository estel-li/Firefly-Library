package com.example.localbookmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.localbookmanager.ui.AppNavHost
import com.example.localbookmanager.ui.theme.LocalBookManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as LibraryApplication).appContainer
        setContent {
            LocalBookManagerTheme {
                AppNavHost(container = container)
            }
        }
    }
}
