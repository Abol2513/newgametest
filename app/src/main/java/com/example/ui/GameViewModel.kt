package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SynthAudioEngine
import com.example.game.data.GameRepository
import com.example.game.data.GameSettingsSnapshot
import com.example.game.model.AudioSettings
import com.example.game.model.ContentCatalog
import com.example.game.model.GraphicsSettings
import com.example.game.model.StageMutator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ActiveMatchConfig(
    val stageNumber: Int,
    val mutator: StageMutator,
    val isRandomRun: Boolean,
    val seed: Int,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    val audioEngine = SynthAudioEngine()

    val settingsSnapshot: StateFlow<GameSettingsSnapshot> = repository.snapshotFlow
        .onEach { snap ->
            audioEngine.updateSettings(snap.audio)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GameSettingsSnapshot(),
        )

    private val _activeMatch = MutableStateFlow<ActiveMatchConfig?>(null)
    val activeMatch: StateFlow<ActiveMatchConfig?> = _activeMatch.asStateFlow()

    private val _selectedMutatorForPlay = MutableStateFlow(StageMutator.NONE)
    val selectedMutatorForPlay: StateFlow<StageMutator> = _selectedMutatorForPlay.asStateFlow()

    fun setInfiniteMoney(enabled: Boolean) {
        viewModelScope.launch { repository.setInfiniteMoney(enabled) }
    }

    fun updateGraphics(settings: GraphicsSettings) {
        viewModelScope.launch { repository.updateGraphics(settings) }
    }

    fun updateAudio(settings: AudioSettings) {
        audioEngine.updateSettings(settings)
        viewModelScope.launch { repository.updateAudio(settings) }
    }

    fun selectOrUnlockHero(heroId: Int) {
        viewModelScope.launch { repository.unlockOrSelectHero(heroId) }
    }

    fun upgradeHero(heroId: Int) {
        viewModelScope.launch { repository.upgradeHero(heroId) }
    }

    fun selectOrUnlockWeapon(weaponId: Int) {
        viewModelScope.launch { repository.unlockOrSelectWeapon(weaponId) }
    }

    fun upgradeWeapon(weaponId: Int) {
        viewModelScope.launch { repository.upgradeWeapon(weaponId) }
    }

    fun setPreselectedMutator(mutator: StageMutator) {
        _selectedMutatorForPlay.value = mutator
    }

    fun launchStage(stageNumber: Int, mutator: StageMutator = _selectedMutatorForPlay.value) {
        _activeMatch.value = ActiveMatchConfig(
            stageNumber = stageNumber.coerceIn(1, 50),
            mutator = mutator,
            isRandomRun = false,
            seed = stageNumber * 7919,
        )
    }

    fun launchRandomRun() {
        val snap = settingsSnapshot.value
        val maxUnlocked = snap.progress.highestUnlockedStage.coerceAtLeast(3)
        val stageNum = Random.nextInt(1, maxUnlocked + 1)
        val mutator = ContentCatalog.rollRandomMutator(Random.nextInt(1, 10000))
        _activeMatch.value = ActiveMatchConfig(
            stageNumber = stageNum,
            mutator = mutator,
            isRandomRun = true,
            seed = Random.nextInt(1000, 999999),
        )
    }

    fun recordVictory(
        stageNumber: Int,
        stars: Int,
        score: Long,
        ringsEarned: Int,
        kills: Int,
        discoveredEnemies: Set<Int>,
        isRandomRun: Boolean,
    ) {
        viewModelScope.launch {
            repository.recordStageCompletion(
                stageNumber = stageNumber,
                starsEarned = stars,
                score = score,
                ringsEarned = ringsEarned,
                kills = kills,
                discoveredEnemies = discoveredEnemies,
                isRandomRun = isRandomRun,
            )
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
