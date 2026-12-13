package com.personal.kidsfeestracker.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.kidsfeestracker.ui.components.PremiumGlassCard
import com.personal.kidsfeestracker.ui.components.PremiumHeroCard
import com.personal.kidsfeestracker.ui.theme.CoralGold
import com.personal.kidsfeestracker.ui.theme.OnHero
import com.personal.kidsfeestracker.util.formatInrMinor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddKid: () -> Unit,
    onKidClick: (Long) -> Unit,
    onBackup: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Kids fees", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onBackup) {
                        Icon(Icons.Outlined.SyncAlt, contentDescription = "Export or import")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddKid,
                containerColor = CoralGold,
                contentColor = Color(0xFF422006),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add kid")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PremiumHeroCard {
                    Text("Total fees paid", color = OnHero.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatInrMinor(state.grandTotalFeesMinor),
                        color = OnHero,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Including interest (all children)", color = OnHero.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatInrMinor(state.grandTotalIncludingInterestMinor),
                        color = OnHero,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "${state.kids.size} child(ren) · interest ${formatInrMinor(state.grandTotalInterestMinor)}",
                        color = OnHero.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            if (state.kids.isEmpty()) {
                item {
                    PremiumGlassCard {
                        Text(
                            "No kids yet. Tap + to add a child, then open them to record fees.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(state.kids, key = { it.kid.id }) { row ->
                    PremiumGlassCard(
                        modifier = Modifier.clickable { onKidClick(row.kid.id) },
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    row.kid.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    "${row.paymentCount} payment(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    formatInrMinor(row.totalIncludingInterestMinor),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    "fees ${formatInrMinor(row.totalFeesMinor)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}