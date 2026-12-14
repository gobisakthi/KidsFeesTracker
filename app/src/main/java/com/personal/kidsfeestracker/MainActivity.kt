package com.personal.kidsfeestracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.personal.kidsfeestracker.ui.KidsFeesAppRoot
import com.personal.kidsfeestracker.ui.theme.KidsFeesTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KidsFeesTrackerTheme {
                KidsFeesAppRoot(modifier = Modifier.fillMaxSize())
            }
        }
    }
}