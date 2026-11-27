package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.audio.SynthAudioEngine
import com.example.game.data.GameSettingsSnapshot
import com.example.game.engine.GameSimulation
import com.example.game.engine.HudSnapshot
import com.example.game.engine.InputState
import com.example.game.engine.LevelGenerator
import com.example.game.engine.MatchOutcome
import com.example.game.model.AudioSettings
import com.example.game.model.ContentCatalog
import com.example.game.render.GameCanvasView
import com.example.ui.ActiveMatchConfig
import com.example.ui.theme.CyberDeep
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GamePlayScreen(
    matchConfig: ActiveMatchConfig,
    snapshot: GameSettingsSnapshot,
    audioEngine: SynthAudioEngine,
    onUpdateAudio: (AudioSettings) -> Unit,
    onVictoryRecorded: (stage: Int, stars: Int, score: Long, rings: Int, kills: Int, enemies: Set<Int>, isRandom: Boolean) -> Unit,
    onNextStage: (Int) -> Unit,
    onRetryStage: () -> Unit,
    onOpenArmory: () -> Unit,
    onExitToMenu: () -> Unit,
) {
    val progress = snapshot.progress
    val graphics = snapshot.graphics
    val hero = ContentCatalog.getHero(progress.selectedHeroId)
    val weapon = ContentCatalog.getWeapon(progress.selectedWeaponId)

    val simulation = remember(matchConfig) {
        val level = LevelGenerator.generate(
            stageNumber = matchConfig.stageNumber,
            hero = hero,
            weapon = weapon,
            heroLevel = progress.heroLevels[hero.id] ?: 1,
            weaponLevel = progress.weaponLevels[weapon.id] ?: 1,
            mutator = matchConfig.mutator,
            isRandomRun = matchConfig.isRandomRun,
            seed = matchConfig.seed,
        )
        GameSimulation(level = level, audioEngine = audioEngine)
    }

    val inputState = remember(matchConfig) { InputState() }
    var hud by remember(matchConfig) { mutableStateOf(simulation.buildHudSnapshot()) }
    var isPaused by remember(matchConfig) { mutableStateOf(false) }
    var victorySaved by remember(matchConfig) { mutableStateOf(false) }
    var activeWeaponIdx by remember(matchConfig) {
        mutableIntStateOf(
            progress.unlockedWeaponIds.toList().sorted().indexOf(progress.selectedWeaponId).coerceAtLeast(0),
        )
    }
    val unlockedWeapons = remember(progress.unlockedWeaponIds) {
        progress.unlockedWeaponIds.toList().sorted().map { ContentCatalog.getWeapon(it) }
    }

    DisposableEffect(audioEngine) {
        audioEngine.startBgmIfEnabled()
        onDispose {
            audioEngine.stopBgm()
        }
    }

    BackHandler {
        if (hud.outcome == MatchOutcome.PLAYING) {
            isPaused = !isPaused
        } else {
            onExitToMenu()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CyberVoid)) {
        val density = LocalDensity.current
        val viewportWidthVirtual = remember(maxWidth, maxHeight) {
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
            LevelGenerator.VIRTUAL_HEIGHT * (wPx / hPx)
        }

        // Fixed-FPS Paced Game Loop (30 / 60 / 120 FPS)
        LaunchedEffect(simulation, isPaused, graphics) {
            var lastNanos = 0L
            var hudAccum = 0f
            val minStepNs = (1_000_000_000L / graphics.fpsTarget.hz).coerceAtLeast(6_000_000L)

            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos == 0L) {
                        lastNanos = frameNanos
                        return@withFrameNanos
                    }
                    val elapsedNs = frameNanos - lastNanos
                    if (elapsedNs < minStepNs - 1_500_000L) {
                        return@withFrameNanos
                    }
                    lastNanos = frameNanos
                    val dt = (elapsedNs / 1_000_000_000f)

                    if (!isPaused && simulation.outcome == MatchOutcome.PLAYING) {
                        simulation.step(dt, inputState, graphics, viewportWidthVirtual)
                        hudAccum += dt
                        if (hudAccum >= 0.065f || simulation.outcome != MatchOutcome.PLAYING) {
                            hudAccum = 0f
                            val nextHud = simulation.buildHudSnapshot()
                            hud = nextHud
                            if (nextHud.outcome == MatchOutcome.VICTORY && !victorySaved) {
                                victorySaved = true
                                onVictoryRecorded(
                                    matchConfig.stageNumber,
                                    nextHud.starsEarned,
                                    nextHud.score,
                                    nextHud.ringsCollected,
                                    nextHud.kills,
                                    simulation.discoveredEnemyIds.toSet(),
                                    matchConfig.isRandomRun,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Hardware-Accelerated Game World Canvas
        GameCanvasView(simulation = simulation, graphics = graphics)

        // 2. Arcade HUD & Touch Controls (Anchored LTR so Left=Move, Right=Attack/Jump!)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                // Top-Left HUD (Modeled directly after the reference image: HP, SCORE, RINGS, TIME)
                ArcadeTopLeftHud(
                    hud = hud,
                    stageNumber = matchConfig.stageNumber,
                    stageName = simulation.level.stage.nameFa,
                    modifier = Modifier.align(Alignment.TopStart),
                )

                // Top-Center Boss Health Bar when active
                if (hud.bossName != null) {
                    BossHealthBar(
                        bossName = hud.bossName!!,
                        hp = hud.bossHp,
                        maxHp = hud.bossMaxHp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp),
                    )
                }

                // Top-Right Quick Controls (Progress, FPS, Mute, Pause)
                Row(
                    modifier = Modifier.align(Alignment.TopEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = CyberVoid.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = "${hud.fpsMeasured} FPS",
                            fontFamily = OrbitronFontFamily,
                            fontSize = 11.sp,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }

                    IconButton(
                        onClick = { onUpdateAudio(snapshot.audio.copy(isMuted = !snapshot.audio.isMuted)) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CyberVoid.copy(alpha = 0.72f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.4f), CircleShape),
                    ) {
                        Icon(
                            if (snapshot.audio.isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = "صدا",
                            tint = NeonCyan,
                        )
                    }

                    IconButton(
                        onClick = { isPaused = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CyberVoid.copy(alpha = 0.72f))
                            .border(1.dp, NeonMagenta.copy(alpha = 0.5f), CircleShape)
                            .testTag("pause_button"),
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = "توقف", tint = NeonMagenta)
                    }
                }

                // Bottom-Left: Lives Indicator (like reference image) + Movement Arrows
                Column(
                    modifier = Modifier.align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Hero Portrait + x3 LIVES badge
                    Surface(
                        color = CyberVoid.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(hero.armorSecondary).copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(hero.armorPrimary))
                                    .border(1.5.dp, Color(hero.visorColor), CircleShape),
                            )
                            Text(
                                text = "×${hud.lives} LIVES",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimary,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ArcadeHoldButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            label = "چپ",
                            accent = NeonCyan,
                            size = 64.dp,
                            testTag = "move_left_btn",
                            onPressChange = { pressed -> inputState.moveLeft = pressed },
                        )
                        ArcadeHoldButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            label = "راست",
                            accent = NeonCyan,
                            size = 64.dp,
                            testTag = "move_right_btn",
                            onPressChange = { pressed -> inputState.moveRight = pressed },
                        )
                    }
                }

                // Bottom-Right: Multi-touch Combat & Mobility Cluster
                Column(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (unlockedWeapons.size > 1) {
                            ArcadeTapButton(
                                icon = Icons.Filled.SwapHoriz,
                                label = "سلاح",
                                accent = NeonGold,
                                size = 50.dp,
                                testTag = "switch_weapon_btn",
                                onTap = {
                                    activeWeaponIdx = (activeWeaponIdx + 1) % unlockedWeapons.size
                                    val nextW = unlockedWeapons[activeWeaponIdx]
                                    simulation.switchWeapon(nextW, progress.weaponLevels[nextW.id] ?: 1)
                                },
                            )
                        }

                        ArcadeTapButton(
                            icon = Icons.Filled.AutoAwesome,
                            label = "${hud.overdrivePercent}%",
                            accent = if (hud.overdrivePercent >= 100) NeonMagenta else Color(0xFF455A64),
                            size = 54.dp,
                            testTag = "overdrive_btn",
                            onTap = { inputState.specialJustPressed = true },
                        )

                        ArcadeTapButton(
                            icon = Icons.Filled.FlashOn,
                            label = "داش",
                            accent = NeonOrange,
                            size = 56.dp,
                            testTag = "dash_btn",
                            onTap = { inputState.dashJustPressed = true },
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ArcadeHoldButton(
                            icon = Icons.Filled.Bolt,
                            label = "حمله",
                            accent = Color(simulation.activeWeapon.slashColor),
                            size = 72.dp,
                            testTag = "attack_btn",
                            onPressChange = { pressed ->
                                if (pressed) inputState.attackJustPressed = true
                                inputState.attackHeld = pressed
                            },
                        )

                        ArcadeHoldButton(
                            icon = Icons.Filled.KeyboardArrowUp,
                            label = "پرش",
                            accent = NeonGreen,
                            size = 68.dp,
                            testTag = "jump_btn",
                            onPressChange = { pressed ->
                                if (pressed) inputState.jumpJustPressed = true
                                inputState.jumpHeld = pressed
                            },
                        )
                    }
                }
            }
        }

        // 3. Modals (Pause, Victory, Game Over) in Persian RTL
        if (isPaused && hud.outcome == MatchOutcome.PLAYING) {
            GameOverlayModal(
                title = "توقف بازی",
                subtitle = "مرحله ${matchConfig.stageNumber}: ${simulation.level.stage.nameFa}",
                accent = NeonCyan,
            ) {
                Button(
                    onClick = { isPaused = false },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberVoid),
                ) {
                    Text("ادامه نبرد", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onRetryStage,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("شروع مجدد مرحله")
                }
                OutlinedButton(
                    onClick = onExitToMenu,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Text("خروج به منوی اصلی")
                }
            }
        }

        if (hud.outcome == MatchOutcome.VICTORY) {
            GameOverlayModal(
                title = "پیروزی درخشنده!",
                subtitle = "امتیاز: ${hud.score} • حلقه‌ها: +${hud.ringsCollected}",
                accent = NeonGold,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (idx < hud.starsEarned) NeonGold else TextSecondary.copy(alpha = 0.3f),
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
                if (matchConfig.stageNumber < 50 && !matchConfig.isRandomRun) {
                    Button(
                        onClick = { onNextStage(matchConfig.stageNumber + 1) },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = CyberVoid),
                    ) {
                        Text("مرحله بعدی (${matchConfig.stageNumber + 1})", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onOpenArmory,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Text("زرادخانه و ارتقا")
                }
                OutlinedButton(
                    onClick = onExitToMenu,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Text("بازگشت به منو")
                }
            }
        }

        if (hud.outcome == MatchOutcome.GAME_OVER) {
            GameOverlayModal(
                title = "شکست در مأموریت",
                subtitle = "امتیاز ثبت‌شده: ${hud.score} • دشمنان نابودشده: ${hud.kills}",
                accent = NeonCrimson,
            ) {
                Button(
                    onClick = onRetryStage,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberVoid),
                ) {
                    Text("تلاش دوباره", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenArmory,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Text("تقویت قهرمان و سلاح")
                }
                OutlinedButton(
                    onClick = onExitToMenu,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    Text("خروج به منو")
                }
            }
        }
    }
}

@Composable
private fun ArcadeTopLeftHud(
    hud: HudSnapshot,
    stageNumber: Int,
    stageName: String,
    modifier: Modifier = Modifier,
) {
    val hpFraction = (hud.hp.toFloat() / hud.maxHp.toFloat()).coerceIn(0f, 1f)
    val mins = hud.elapsedSeconds / 60
    val secs = hud.elapsedSeconds % 60
    val timeStr = "%02d:%02d".format(mins, secs)

    Surface(
        modifier = modifier,
        color = CyberVoid.copy(alpha = 0.72f),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            // HP Bar
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "HP",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = NeonCyan,
                )
                Box(
                    modifier = Modifier
                        .width(155.dp)
                        .height(13.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF0E1B2E))
                        .border(1.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(4.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(hpFraction)
                            .height(13.dp)
                            .background(Brush.horizontalGradient(listOf(NeonCyan, NeonGreen))),
                    )
                }
            }

            HudStatLine("SCORE", hud.score.toString(), NeonGold)
            HudStatLine("RINGS", hud.ringsCollected.toString(), NeonGold)
            HudStatLine("TIME", timeStr, NeonGold)

            Text(
                text = "مرحله $stageNumber • $stageName",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1,
            )

            if (hud.activeMutator.id != "none") {
                Text(
                    text = "مود: ${hud.activeMutator.titleFa}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(hud.activeMutator.badgeColor),
                )
            }
            if (hud.activePowerUp != null) {
                Text(
                    text = "${hud.activePowerUp.titleFa} (${hud.powerUpRemainingSec}ث)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(hud.activePowerUp.color),
                )
            }
        }
    }
}

@Composable
private fun HudStatLine(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.width(185.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
        Text(value, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
    }
}

@Composable
private fun BossHealthBar(bossName: String, hp: Int, maxHp: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.width(300.dp),
        color = CyberVoid.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonMagenta),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(bossName, style = MaterialTheme.typography.labelLarge, color = NeonMagenta)
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (hp.toFloat() / maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = NeonCrimson,
                trackColor = CyberSurface,
            )
        }
    }
}

@Composable
private fun ArcadeHoldButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    size: Dp,
    testTag: String,
    onPressChange: (Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (pressed) accent.copy(alpha = 0.42f) else CyberVoid.copy(alpha = 0.70f))
            .border(2.dp, accent.copy(alpha = if (pressed) 1f else 0.72f), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressChange(false)
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(size * 0.44f))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontSize = 10.sp, color = TextPrimary)
        }
    }
}

@Composable
private fun ArcadeTapButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    size: Dp,
    testTag: String,
    onTap: () -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (pressed) accent.copy(alpha = 0.42f) else CyberVoid.copy(alpha = 0.70f))
            .border(1.8.dp, accent.copy(alpha = 0.8f), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onTap()
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(size * 0.40f))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontSize = 9.sp, color = TextPrimary)
        }
    }
}

@Composable
private fun GameOverlayModal(
    title: String,
    subtitle: String,
    accent: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.width(340.dp),
            color = CyberDeep,
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, accent),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = accent)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                content()
            }
        }
    }
}
