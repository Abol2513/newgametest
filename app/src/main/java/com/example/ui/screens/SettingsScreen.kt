package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.data.GameSettingsSnapshot
import com.example.game.model.AudioSettings
import com.example.game.model.FpsTarget
import com.example.game.model.GraphicsSettings
import com.example.game.model.ParticleQuality
import com.example.ui.theme.CyberDeep
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    snapshot: GameSettingsSnapshot,
    onUpdateGraphics: (GraphicsSettings) -> Unit,
    onUpdateAudio: (AudioSettings) -> Unit,
    onToggleInfiniteMoney: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
) {
    val gfx = snapshot.graphics
    val aud = snapshot.audio
    var showResetConfirm by remember { mutableStateOf(false) }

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
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = NeonCyan)
            }
            Spacer(Modifier.width(6.dp))
            Text("تنظیمات گرافیک، صدا و گیم‌پلی", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Graphics Panel
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                color = CyberSurface,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("تنظیمات گرافیک و FPS", style = MaterialTheme.typography.titleMedium, color = NeonCyan)

                    Text("سقف نرخ فریم (FPS Target)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FpsTarget.entries.forEach { target ->
                            FilterChip(
                                selected = gfx.fpsTarget == target,
                                onClick = { onUpdateGraphics(gfx.copy(fpsTarget = target)) },
                                label = { Text("${target.hz} FPS") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonCyan,
                                ),
                            )
                        }
                    }

                    Text("کیفیت ذرات و افکت انفجار", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ParticleQuality.entries.forEach { pq ->
                            FilterChip(
                                selected = gfx.particleQuality == pq,
                                onClick = { onUpdateGraphics(gfx.copy(particleQuality = pq)) },
                                label = { Text(pq.labelFa) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonMagenta.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonMagenta,
                                ),
                            )
                        }
                    }

                    SettingToggleRow(
                        label = "نورپردازی نئونی و هاله درخشش",
                        checked = gfx.neonGlowEnabled,
                        onCheckedChange = { onUpdateGraphics(gfx.copy(neonGlowEnabled = it)) },
                    )
                    SettingToggleRow(
                        label = "پس‌زمینه چندلایه پارالاکس",
                        checked = gfx.parallaxEnabled,
                        onCheckedChange = { onUpdateGraphics(gfx.copy(parallaxEnabled = it)) },
                    )
                    SettingToggleRow(
                        label = "لرزش دوربین هنگام ضربات سنگین",
                        checked = gfx.screenShakeEnabled,
                        onCheckedChange = { onUpdateGraphics(gfx.copy(screenShakeEnabled = it)) },
                    )
                }
            }

            // Audio + Gameplay Panel
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                color = CyberSurface,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.4f)),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("تنظیمات صدا و امکانات ویژه", style = MaterialTheme.typography.titleMedium, color = NeonMagenta)

                    SettingToggleRow(
                        label = "قطع کامل صدا (Mute)",
                        checked = aud.isMuted,
                        onCheckedChange = { onUpdateAudio(aud.copy(isMuted = it)) },
                    )
                    VolumeSliderRow(
                        label = "حجم صدای کل (${(aud.masterVolume * 100).toInt()}٪)",
                        value = aud.masterVolume,
                        onValueChange = { onUpdateAudio(aud.copy(masterVolume = it)) },
                    )
                    VolumeSliderRow(
                        label = "افکت‌های صوتی مبارزه (${(aud.sfxVolume * 100).toInt()}٪)",
                        value = aud.sfxVolume,
                        onValueChange = { onUpdateAudio(aud.copy(sfxVolume = it)) },
                    )
                    VolumeSliderRow(
                        label = "موسیقی سینث‌ویو پس‌زمینه (${(aud.bgmVolume * 100).toInt()}٪)",
                        value = aud.bgmVolume,
                        onValueChange = { onUpdateAudio(aud.copy(bgmVolume = it)) },
                    )

                    SettingToggleRow(
                        label = "فعال‌سازی پول بی‌نهایت (حالت آزاد)",
                        checked = snapshot.progress.infiniteMoneyEnabled,
                        accent = NeonGold,
                        testTag = "settings_infinite_money_switch",
                        onCheckedChange = onToggleInfiniteMoney,
                    )

                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCrimson),
                    ) {
                        Text("بازنشانی پیشرفت مراحل")
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("بازنشانی کامل پیشرفت؟") },
            text = { Text("تمام مراحل بازشده، قهرمانان و سلاح‌های ذخیره‌شده به حالت اولیه برمی‌گردند.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                ) {
                    Text("بله، بازنشانی شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("انصراف")
                }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    accent: Color = NeonCyan,
    testTag: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(checkedThumbColor = CyberVoid, checkedTrackColor = accent),
        )
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(thumbColor = NeonMagenta, activeTrackColor = NeonMagenta),
        )
    }
}
