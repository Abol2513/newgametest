package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.model.ContentCatalog
import com.example.game.model.PlayerProgress
import com.example.game.model.StageMutator
import com.example.ui.theme.CyberDeep
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StageSelectScreen(
    progress: PlayerProgress,
    selectedMutator: StageMutator,
    onSelectMutator: (StageMutator) -> Unit,
    onLaunchStage: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var selectedBiomeId by remember { mutableIntStateOf(0) } // 0 = All 50 stages

    val visibleStages = remember(selectedBiomeId) {
        if (selectedBiomeId == 0) ContentCatalog.stages
        else ContentCatalog.stages.filter { it.biomeId == selectedBiomeId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CyberVoid, CyberDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("stages_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = NeonCyan)
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text("نقشه ۵۰ مرحله در ۱۰ زیست‌بوم", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("مراحل باز: ${progress.highestUnlockedStage} از ۵۰", style = MaterialTheme.typography.bodyMedium, color = NeonCyan)
                }
            }

            // Mutator Picker Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(StageMutator.entries) { mut ->
                    val selected = mut == selectedMutator
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMutator(mut) },
                        label = { Text(mut.titleFa, style = MaterialTheme.typography.bodyMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(mut.badgeColor).copy(alpha = 0.25f),
                            selectedLabelColor = Color(mut.badgeColor),
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Biome Filter Tabs (10 Maps + All)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            item {
                BiomeTabChip(
                    label = "همه (۵۰)",
                    accent = NeonCyan,
                    selected = selectedBiomeId == 0,
                    onClick = { selectedBiomeId = 0 },
                )
            }
            items(ContentCatalog.biomes) { biome ->
                BiomeTabChip(
                    label = "${biome.id}. ${biome.nameFa}",
                    accent = Color(biome.neonPrimaryColor),
                    selected = selectedBiomeId == biome.id,
                    onClick = { selectedBiomeId = biome.id },
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Stages Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(visibleStages, key = { it.stageNumber }) { stage ->
                val biome = ContentCatalog.getBiome(stage.biomeId)
                val unlocked = progress.infiniteMoneyEnabled || stage.stageNumber <= progress.highestUnlockedStage
                val stars = progress.stageStars[stage.stageNumber] ?: 0
                val neonColor = Color(biome.neonPrimaryColor)

                Surface(
                    modifier = Modifier
                        .height(104.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = unlocked) { onLaunchStage(stage.stageNumber) }
                        .testTag("stage_card_${stage.stageNumber}"),
                    color = if (unlocked) CyberSurface else CyberSurface.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (stage.isBossStage) 2.dp else 1.dp,
                        color = when {
                            !unlocked -> TextMuted.copy(alpha = 0.25f)
                            stage.isBossStage -> NeonMagenta
                            else -> neonColor.copy(alpha = 0.5f)
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "مرحله ${stage.stageNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) neonColor else TextMuted,
                            )
                            if (!unlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = TextMuted, modifier = Modifier.size(16.dp))
                            } else if (stage.isBossStage) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = "باس", tint = NeonMagenta, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("باس", style = MaterialTheme.typography.bodyMedium, color = NeonMagenta)
                                }
                            }
                        }

                        Text(
                            text = stage.nameFa,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (unlocked) TextPrimary else TextMuted,
                            maxLines = 2,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row {
                                repeat(3) { idx ->
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = if (idx < stars) NeonGold else TextMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            Text(
                                text = "+${stage.completionBonusRings} حلقه",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BiomeTabChip(
    label: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else CyberSurface)
            .border(1.dp, if (selected) accent else TextMuted.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) accent else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
