package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.model.ContentCatalog
import com.example.game.model.PlayerProgress
import com.example.ui.theme.CyberDeep
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BestiaryScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CyberVoid, CyberDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("bestiary_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = NeonCyan)
                }
                Spacer(Modifier.width(6.dp))
                Text("دایره‌المعارف ۳۰ دشمن و باس‌ها", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Text(
                text = "شناسایی‌شده: ${progress.discoveredEnemyIds.size} از ۳۰",
                style = MaterialTheme.typography.bodyMedium,
                color = NeonGold,
            )
        }

        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 235.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(ContentCatalog.enemies, key = { it.id }) { enemy ->
                val accent = Color(enemy.accentColor)
                val eye = Color(enemy.eyeColor)
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (enemy.isBoss) 1.6.dp else 1.dp,
                        if (enemy.isBoss) NeonMagenta else accent.copy(alpha = 0.45f),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(enemy.bodyColor))
                                        .border(2.dp, eye, CircleShape),
                                )
                                Column {
                                    Text(enemy.nameFa, style = MaterialTheme.typography.titleMedium, color = if (enemy.isBoss) NeonMagenta else TextPrimary)
                                    Text(enemy.categoryFa, style = MaterialTheme.typography.bodyMedium, color = NeonCyan)
                                }
                            }
                            if (enemy.isBoss) {
                                Icon(Icons.Filled.Warning, contentDescription = "باس", tint = NeonMagenta, modifier = Modifier.size(18.dp))
                            }
                        }

                        Text(enemy.loreFa, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 2)
                        Text(
                            text = "جان: ${enemy.maxHp.toInt()} • آسیب: ${enemy.damage} • پاداش: ${enemy.rewardRings} حلقه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonGold,
                        )
                    }
                }
            }
        }
    }
}
