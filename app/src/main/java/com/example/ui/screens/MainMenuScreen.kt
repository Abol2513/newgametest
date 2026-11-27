package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.GameSettingsSnapshot
import com.example.game.model.ContentCatalog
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
import kotlin.math.sin

@Composable
fun MainMenuScreen(
    snapshot: GameSettingsSnapshot,
    onContinuePlay: () -> Unit,
    onOpenStages: () -> Unit,
    onOpenArmory: () -> Unit,
    onStartRandomRun: () -> Unit,
    onOpenBestiary: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val progress = snapshot.progress
    val hero = ContentCatalog.getHero(progress.selectedHeroId)
    val weapon = ContentCatalog.getWeapon(progress.selectedWeaponId)
    val heroLevel = progress.heroLevels[hero.id] ?: 1

    val infiniteTransition = rememberInfiniteTransition(label = "menu_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CyberVoid, Color(0xFF0A1B2E), CyberDeep))),
    ) {
        // Animated Cyberpunk Neon Grid & Waterfall Rings Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0..8) {
                val x = (w / 8f) * i
                drawLine(NeonCyan.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, h), strokeWidth = 2f)
            }
            for (j in 0..5) {
                val y = (h / 5f) * j
                drawLine(NeonMagenta.copy(alpha = 0.07f), Offset(0f, y), Offset(w, y), strokeWidth = 2f)
            }
            // Floating Golden Ring Halo Accent
            val cx = w * 0.72f
            val cy = h * 0.45f + sin(pulse) * 8f
            drawCircle(NeonCyan.copy(alpha = 0.14f), 110f, Offset(cx, cy))
            drawCircle(NeonGold.copy(alpha = 0.25f), 74f, Offset(cx, cy))
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Right / Start Column (in RTL, this appears on the right): Title & Menu Actions
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header & Currency Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "ویرانه‌های سایبری: قلمروهای بی‌نهایت",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "۵۰ مرحله • ۱۰ مپ • ۳۰ دشمن • ۲۰ قهرمان • ۸ سلاح",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan,
                        )
                    }

                    // Rings / Infinite Money Badge
                    Surface(
                        color = CyberSurface.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonGold.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .border(2.5.dp, NeonGold, CircleShape),
                            )
                            Text(
                                text = if (progress.infiniteMoneyEnabled) "∞ بی‌نهایت" else progress.rings.toString(),
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = NeonGold,
                            )
                        }
                    }
                }

                // Primary Action Button: Play Stage
                Button(
                    onClick = onContinuePlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_continue_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberVoid),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "شروع بازی", modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ورود به مرحله ${progress.highestUnlockedStage} از ۵۰",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Secondary Action Grid (2x2 + Settings)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MenuTileButton(
                            title = "نقشه ۵۰ مرحله",
                            subtitle = "۱۰ زیست‌بوم و باس",
                            icon = Icons.Filled.Map,
                            accent = NeonCyan,
                            testTag = "stages_menu_button",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenStages,
                        )
                        MenuTileButton(
                            title = "زرادخانه و فروشگاه",
                            subtitle = "۲۰ قهرمان • ۸ سلاح",
                            icon = Icons.Filled.Shield,
                            accent = NeonMagenta,
                            testTag = "armory_menu_button",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenArmory,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MenuTileButton(
                            title = "یورش تصادفی",
                            subtitle = "مودیفایر و پاداش رندوم",
                            icon = Icons.Filled.Casino,
                            accent = NeonGold,
                            testTag = "random_run_button",
                            modifier = Modifier.weight(1f),
                            onClick = onStartRandomRun,
                        )
                        MenuTileButton(
                            title = "دایره‌المعارف ۳۰ دشمن",
                            subtitle = "اطلاعات باس‌ها و ربات‌ها",
                            icon = Icons.Filled.MenuBook,
                            accent = NeonGreen,
                            testTag = "bestiary_menu_button",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenBestiary,
                        )
                        MenuTileButton(
                            title = "تنظیمات",
                            subtitle = "گرافیک، صدا، پول ∞",
                            icon = Icons.Filled.Settings,
                            accent = Color(0xFF82B1FF),
                            testTag = "settings_menu_button",
                            modifier = Modifier.weight(0.95f),
                            onClick = onOpenSettings,
                        )
                    }
                }
            }

            // Left / End Column: Selected Hero & Weapon Showcase Card
            Surface(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(),
                color = CyberSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(hero.armorSecondary).copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = hero.nameFa,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(hero.armorSecondary),
                            )
                            Text(
                                text = "سطح $heroLevel • ${hero.trait.titleFa}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(hero.armorPrimary))
                                .border(2.dp, Color(hero.visorColor), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color(hero.visorColor))
                        }
                    }

                    // Active Weapon Box
                    Surface(
                        color = CyberVoid.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(weapon.slashColor).copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(weapon.slashColor))
                            Column {
                                Text(
                                    text = weapon.nameFa,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(weapon.slashColor),
                                )
                                Text(
                                    text = "قدرت: ${weapon.baseDamage.toInt()} • سطح ${progress.weaponLevels[weapon.id] ?: 1}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }

                    // Stats Summary
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatMiniRow("جان پایه", "${hero.maxHp + (heroLevel - 1) * 12}", NeonGreen)
                        StatMiniRow("سرعت", "${hero.moveSpeed.toInt()}", NeonCyan)
                        StatMiniRow("دشمنان نابودشده", "${progress.totalKills}", NeonMagenta)
                        StatMiniRow("نرخ فریم هدف", snapshot.graphics.fpsTarget.labelFa, NeonGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTileButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = CyberSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(verticalArrangement = Arrangement.Center) {
                Text(text = title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun StatMiniRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = color)
    }
}
