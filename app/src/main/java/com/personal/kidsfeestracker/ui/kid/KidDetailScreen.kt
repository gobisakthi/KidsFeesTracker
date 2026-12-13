package com.personal.kidsfeestracker.ui.kid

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.personal.kidsfeestracker.ui.components.FeesByClassPieChart
import com.personal.kidsfeestracker.ui.components.PremiumGlassCard
import com.personal.kidsfeestracker.ui.components.PremiumHeroCard
import com.personal.kidsfeestracker.ui.theme.CoralGold
import com.personal.kidsfeestracker.ui.theme.OnHero
import com.personal.kidsfeestracker.ui.theme.RoseAccent
import com.personal.kidsfeestracker.ui.theme.GainGreen
import com.personal.kidsfeestracker.util.formatAnnualRateFromBasisPoints
import com.personal.kidsfeestracker.util.formatInrMinor
import com.personal.kidsfeestracker.util.formatMonthYear
import com.personal.kidsfeestracker.util.formatSignedChangeMinor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KidDetailScreen(
    viewModel: KidDetailViewModel,
    onNavigateBack: () -> Unit,
    onEditKid: () -> Unit,
    onAddFee: () -> Unit,
    onEditFee: (Long) -> Unit,
    onDeleteFee: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(state.kidName.ifEmpty { "Fees" }, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onEditKid) { Text("Edit") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddFee,
                containerColor = CoralGold,
                contentColor = Color(0xFF422006),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add fee payment")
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
                    Text(
                        "Interest rate (editable in Edit)",
                        color = OnHero.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Text(
                        formatAnnualRateFromBasisPoints(state.annualRateBasisPoints) + " p.a. · compounded yearly",
                        color = OnHero.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Total fees paid", color = OnHero.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatInrMinor(state.totalFeesMinor),
                        color = OnHero,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Including accrued interest", color = OnHero.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatInrMinor(state.totalIncludingInterestMinor),
                        color = OnHero,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Interest till ${state.asOfDate}: ${formatInrMinor(state.accruedInterestMinor)}",
                        color = OnHero.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    if (state.estimatedDailyInterestMinor > 0L) {
                        Text(
                            formatSignedChangeMinor(state.estimatedDailyInterestMinor) + " est. interest per day",
                            color = GainGreen.copy(alpha = 0.95f),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
            if (state.classSlices.isNotEmpty()) {
                item {
                    PremiumGlassCard {
                        Text(
                            "Fees by class",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Share of amount paid per class",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        FeesByClassPieChart(slices = state.classSlices)
                    }
                }
            }
            item {
                Text("Payment history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            if (state.fees.isEmpty()) {
                item {
                    PremiumGlassCard {
                        Text(
                            "No fees yet. Tap + to add school, class, month, year, and amount.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(state.fees, key = { it.id }) { fee ->
                    PremiumGlassCard {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    formatMonthYear(fee.year, fee.month),
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                if (fee.schoolName.isNotBlank()) {
                                    Text(fee.schoolName, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    "Class ${fee.schoolClass}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseAccent,
                                )
                                Text(
                                    formatInrMinor(fee.amountMinor),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            IconButton(onClick = { onEditFee(fee.id) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { onDeleteFee(fee.id) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}