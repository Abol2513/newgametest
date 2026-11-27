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
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.example.ui.theme.CyberDeep
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ArmoryShopScreen(
    progress: PlayerProgress,
    onToggleInfiniteMoney: (Boolean) -> Unit,
    onSelectOrUnlockHero: (Int) -> Unit,
    onUpgradeHero: (Int) -> Unit,
    onSelectOrUnlockWeapon: (Int) -> Unit,
    onUpgradeWeapon: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = 20 Heroes, 1 = 8 Weapons

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CyberVoid, CyberDeep)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        // Header with Back + Infinite Money Toggle + Balance
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("armory_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = NeonCyan)
                }
                Spacer(Modifier.width(6.dp))
                Text("زرادخانه و فروشگاه", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Toggleable Infinite Money Switch in Shop
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (progress.infiniteMoneyEnabled) NeonGold else NeonCyan.copy(alpha = 0.35f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.AllInclusive, contentDescription = "پول بی‌نهایت", tint = NeonGold, modifier = Modifier.size(18.dp))
                        Text("پول بی‌نهایت", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Switch(
                            checked = progress.infiniteMoneyEnabled,
                            onCheckedChange = onToggleInfiniteMoney,
                            modifier = Modifier.testTag("shop_infinite_money_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberVoid, checkedTrackColor = NeonGold),
                        )
                    }
                }

                // Current Balance
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonGold.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = if (progress.infiniteMoneyEnabled) "∞ حلقه" else "${progress.rings} حلقه",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = NeonGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CyberSurface,
            contentColor = NeonCyan,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("tab_heroes"),
                text = { Text("۲۰ قهرمان قابل بازی", fontWeight = FontWeight.Bold) },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("tab_weapons"),
                text = { Text("۸ سلاح پیشرفته", fontWeight = FontWeight.Bold) },
            )
        }

        Spacer(Modifier.height(10.dp))

        if (selectedTab == 0) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 230.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(ContentCatalog.heroes, key = { it.id }) { hero ->
                    val unlocked = hero.id in progress.unlockedHeroIds
                    val selected = hero.id == progress.selectedHeroId
                    val level = progress.heroLevels[hero.id] ?: 1
                    val upgradeCost = level * 120L
                    val armorCol = Color(hero.armorSecondary)

                    Surface(
                        color = CyberSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) NeonCyan else armorCol.copy(alpha = 0.4f),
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
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(hero.armorPrimary))
                                            .border(2.dp, Color(hero.visorColor), CircleShape),
                                    )
                                    Column {
                                        Text(hero.nameFa, style = MaterialTheme.typography.titleMedium, color = armorCol)
                                        Text(hero.roleFa, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                                if (unlocked) {
                                    Text("سطح $level", style = MaterialTheme.typography.labelLarge, color = NeonGold)
                                }
                            }

                            Text(
                                text = "ویژگی: ${hero.trait.titleFa} (${hero.trait.descFa})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                maxLines = 2,
                            )
                            Text(
                                text = "جان: ${hero.maxHp + (level - 1) * 12} • سرعت: ${hero.moveSpeed.toInt()} • پرش: ${hero.maxJumps}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonCyan,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onSelectOrUnlockHero(hero.id) },
                                    enabled = unlocked || progress.canAfford(hero.unlockCost),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .testTag("hero_action_${hero.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected) NeonGreen else if (unlocked) NeonCyan else NeonGold,
                                        contentColor = CyberVoid,
                                    ),
                                ) {
                                    if (selected) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("انتخاب‌شده")
                                    } else if (unlocked) {
                                        Text("انتخاب")
                                    } else {
                                        Text(if (progress.infiniteMoneyEnabled) "باز کردن رایگان" else "خرید (${hero.unlockCost})")
                                    }
                                }

                                if (unlocked && level < 10) {
                                    OutlinedButton(
                                        onClick = { onUpgradeHero(hero.id) },
                                        enabled = progress.canAfford(upgradeCost),
                                        modifier = Modifier.height(42.dp),
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "ارتقا", modifier = Modifier.size(16.dp))
                                        Text(if (progress.infiniteMoneyEnabled) "∞" else "$upgradeCost")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 230.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(ContentCatalog.weapons, key = { it.id }) { weapon ->
                    val unlocked = weapon.id in progress.unlockedWeaponIds
                    val selected = weapon.id == progress.selectedWeaponId
                    val level = progress.weaponLevels[weapon.id] ?: 1
                    val upgradeCost = level * 100L
                    val slashCol = Color(weapon.slashColor)

                    Surface(
                        color = CyberSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) NeonMagenta else slashCol.copy(alpha = 0.45f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(weapon.nameFa, style = MaterialTheme.typography.titleMedium, color = slashCol)
                                if (unlocked) Text("سطح $level", style = MaterialTheme.typography.labelLarge, color = NeonGold)
                            }
                            Text(weapon.descriptionFa, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 2)
                            Text(
                                text = "قدرت: ${(weapon.baseDamage * (1f + (level - 1) * 0.12f)).toInt()} • برد: ${weapon.reach.toInt()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonCyan,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onSelectOrUnlockWeapon(weapon.id) },
                                    enabled = unlocked || progress.canAfford(weapon.unlockCost),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .testTag("weapon_action_${weapon.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected) NeonGreen else if (unlocked) NeonMagenta else NeonGold,
                                        contentColor = CyberVoid,
                                    ),
                                ) {
                                    Text(
                                        when {
                                            selected -> "مجهز"
                                            unlocked -> "تجهیز"
                                            progress.infiniteMoneyEnabled -> "باز کردن رایگان"
                                            else -> "خرید (${weapon.unlockCost})"
                                        },
                                    )
                                }

                                if (unlocked && level < 10) {
                                    OutlinedButton(
                                        onClick = { onUpgradeWeapon(weapon.id) },
                                        enabled = progress.canAfford(upgradeCost),
                                        modifier = Modifier.height(42.dp),
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "ارتقا", modifier = Modifier.size(16.dp))
                                        Text(if (progress.infiniteMoneyEnabled) "∞" else "$upgradeCost")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
