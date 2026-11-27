package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.GameViewModel
import com.example.ui.screens.ArmoryShopScreen
import com.example.ui.screens.BestiaryScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StageSelectScreen
import com.example.ui.theme.InfiniteRealmsTheme

object AppRoutes {
    const val MENU = "menu"
    const val STAGES = "stages"
    const val ARMORY = "armory"
    const val SETTINGS = "settings"
    const val BESTIARY = "bestiary"
    const val PLAY = "play"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        setContent {
            InfiniteRealmsTheme {
                val vm: GameViewModel = viewModel()
                val snapshot by vm.settingsSnapshot.collectAsStateWithLifecycle()
                val activeMatch by vm.activeMatch.collectAsStateWithLifecycle()
                val selectedMutator by vm.selectedMutatorForPlay.collectAsStateWithLifecycle()
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = AppRoutes.MENU) {
                    composable(AppRoutes.MENU) {
                        MainMenuScreen(
                            snapshot = snapshot,
                            onContinuePlay = {
                                vm.launchStage(snapshot.progress.highestUnlockedStage)
                                navController.navigate(AppRoutes.PLAY)
                            },
                            onOpenStages = { navController.navigate(AppRoutes.STAGES) },
                            onOpenArmory = { navController.navigate(AppRoutes.ARMORY) },
                            onStartRandomRun = {
                                vm.launchRandomRun()
                                navController.navigate(AppRoutes.PLAY)
                            },
                            onOpenBestiary = { navController.navigate(AppRoutes.BESTIARY) },
                            onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        )
                    }

                    composable(AppRoutes.STAGES) {
                        StageSelectScreen(
                            progress = snapshot.progress,
                            selectedMutator = selectedMutator,
                            onSelectMutator = vm::setPreselectedMutator,
                            onLaunchStage = { stageNum ->
                                vm.launchStage(stageNum)
                                navController.navigate(AppRoutes.PLAY)
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(AppRoutes.ARMORY) {
                        ArmoryShopScreen(
                            progress = snapshot.progress,
                            onToggleInfiniteMoney = vm::setInfiniteMoney,
                            onSelectOrUnlockHero = vm::selectOrUnlockHero,
                            onUpgradeHero = vm::upgradeHero,
                            onSelectOrUnlockWeapon = vm::selectOrUnlockWeapon,
                            onUpgradeWeapon = vm::upgradeWeapon,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            snapshot = snapshot,
                            onUpdateGraphics = vm::updateGraphics,
                            onUpdateAudio = vm::updateAudio,
                            onToggleInfiniteMoney = vm::setInfiniteMoney,
                            onResetProgress = vm::resetAllProgress,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(AppRoutes.BESTIARY) {
                        BestiaryScreen(
                            progress = snapshot.progress,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(AppRoutes.PLAY) {
                        val match = activeMatch
                        if (match != null) {
                            GamePlayScreen(
                                matchConfig = match,
                                snapshot = snapshot,
                                audioEngine = vm.audioEngine,
                                onUpdateAudio = vm::updateAudio,
                                onVictoryRecorded = vm::recordVictory,
                                onNextStage = { next -> vm.launchStage(next) },
                                onRetryStage = {
                                    if (match.isRandomRun) vm.launchRandomRun()
                                    else vm.launchStage(match.stageNumber, match.mutator)
                                },
                                onOpenArmory = {
                                    navController.navigate(AppRoutes.ARMORY) {
                                        popUpTo(AppRoutes.MENU)
                                    }
                                },
                                onExitToMenu = {
                                    navController.popBackStack(AppRoutes.MENU, inclusive = false)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
