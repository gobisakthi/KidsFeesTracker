package com.personal.kidsfeestracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.personal.kidsfeestracker.ui.theme.PlumDark
import com.personal.kidsfeestracker.ui.theme.PlumPrimary
import com.personal.kidsfeestracker.ui.theme.RoseAccent
import com.personal.kidsfeestracker.ui.theme.RoseDeep

@Composable
fun PremiumHeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PlumPrimary, RoseAccent, RoseDeep, PlumDark),
                ),
            )
            .padding(20.dp),
    ) {
        Column(content = content)
    }
}

@Composable
fun PremiumGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
        content = { Column(Modifier.padding(18.dp), content = content) },
    )
}