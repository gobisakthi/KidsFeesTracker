package com.personal.kidsfeestracker.ui.di

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.personal.kidsfeestracker.KidsFeesApplication
import com.personal.kidsfeestracker.di.KidsFeesViewModelFactory

@Composable
fun kidsFeesViewModelFactory(): KidsFeesViewModelFactory {
    val app = LocalContext.current.applicationContext as KidsFeesApplication
    return app.viewModelFactory
}