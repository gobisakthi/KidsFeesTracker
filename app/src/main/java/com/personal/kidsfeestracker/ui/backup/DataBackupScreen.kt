package com.personal.kidsfeestracker.ui.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.personal.kidsfeestracker.KidsFeesApplication
import com.personal.kidsfeestracker.ui.auth.AuthViewModel
import com.personal.kidsfeestracker.ui.pin.PinSettingsSection
import com.personal.kidsfeestracker.ui.components.PremiumGlassCard
import com.personal.kidsfeestracker.ui.di.kidsFeesViewModelFactory
import com.personal.kidsfeestracker.ui.theme.PlumPrimary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataBackupScreen(
    viewModel: DataBackupViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val authViewModel: AuthViewModel = viewModel(factory = kidsFeesViewModelFactory())
    val signedInEmail = FirebaseAuth.getInstance().currentUser?.email
    val context = LocalContext.current
    val pinStore = (context.applicationContext as KidsFeesApplication).container.pinStore
    var pendingImport by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportTo { json ->
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Could not write file.")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) pendingImport = uri }

    if (pendingImport != null) {
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Replace all data?") },
            text = { Text("Import replaces every kid and fee on this device. Export first if you need a backup.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingImport!!
                        pendingImport = null
                        viewModel.importFrom {
                            withContext(Dispatchers.IO) {
                                context.contentResolver.openInputStream(uri)?.use {
                                    it.readBytes().toString(Charsets.UTF_8)
                                } ?: error("Could not read file.")
                            }
                        }
                    },
                ) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Export / import", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            PremiumGlassCard {
                Text(
                    "Save kids and all fee payments to a JSON file. On another phone, install this app and import the file.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(16.dp))
            PremiumGlassCard {
                Text("Cloud sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    signedInEmail?.let { "Signed in as $it. Edits sync automatically across your devices." }
                        ?: "Sign in from the app start screen to sync across devices.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { viewModel.clearMessages(); viewModel.pullFromCloudNow() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isBusy && signedInEmail != null,
            ) { Text("Pull latest from cloud") }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { viewModel.clearMessages(); viewModel.syncToCloudNow() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isBusy && signedInEmail != null,
            ) { Text("Push to cloud now") }
            if (signedInEmail != null) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { authViewModel.signOut() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isBusy,
                ) { Text("Sign out") }
            }
            Spacer(Modifier.height(16.dp))
            PinSettingsSection(pinStore)
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    viewModel.clearMessages()
                    val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                    exportLauncher.launch("KidsFeesTracker-backup-$date.json")
                },
                enabled = !uiState.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Export data") }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    viewModel.clearMessages()
                    importLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                },
                enabled = !uiState.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Import data") }
            uiState.message?.let {
                Spacer(Modifier.height(16.dp))
                Text(it, color = PlumPrimary)
            }
            uiState.errorMessage?.let {
                Spacer(Modifier.height(16.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}