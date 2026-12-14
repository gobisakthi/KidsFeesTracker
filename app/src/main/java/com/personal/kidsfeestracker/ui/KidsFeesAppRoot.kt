package com.personal.kidsfeestracker.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.personal.kidsfeestracker.KidsFeesApplication
import com.personal.kidsfeestracker.ui.auth.AuthScreen
import com.personal.kidsfeestracker.ui.navigation.KidsFeesNavHost
import com.personal.kidsfeestracker.ui.pin.AppPinGate

@Composable
fun KidsFeesAppRoot(modifier: Modifier = Modifier) {
    var user by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    val app = LocalContext.current.applicationContext as KidsFeesApplication

    DisposableEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(user?.uid) {
        if (user != null) {
            app.container.cloudSyncCoordinator.onUserSignedIn()
        } else {
            app.container.cloudSyncCoordinator.onUserSignedOut()
        }
    }

    if (user == null) {
        AuthScreen()
    } else {
        AppPinGate(pinStore = app.container.pinStore) {
            KidsFeesNavHost(modifier = modifier.fillMaxSize())
        }
    }
}