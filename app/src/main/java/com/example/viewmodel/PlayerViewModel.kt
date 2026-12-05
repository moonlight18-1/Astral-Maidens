package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameFirestoreRepository
import com.example.domain.BattleEngine
import com.example.domain.BattleState
import com.example.domain.GachaSessionOutcome
import com.example.model.BannerType
import com.example.model.BattleLogRecord
import com.example.model.EventShopItem
import com.example.model.OwnedHeroineCard
import com.example.model.SeasonalMilestone
import com.example.model.StageDefinition
import com.example.model.StaticGameCatalog
import com.example.model.UpgradeAction
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GameUiState {
    data object Loading : GameUiState
    data class Ready(
        val profile: UserProfile,
        val cards: List<OwnedHeroineCard>,
        val battleLogs: List<BattleLogRecord>
    ) : GameUiState
    data class Error(val message: String) : GameUiState
}

class PlayerViewModel(
    private val repository: GameFirestoreRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _lastGachaOutcome = MutableStateFlow<GachaSessionOutcome?>(null)
    val lastGachaOutcome: StateFlow<GachaSessionOutcome?> = _lastGachaOutcome.asStateFlow()

    private val _activeBattle = MutableStateFlow<BattleState?>(null)
    val activeBattle: StateFlow<BattleState?> = _activeBattle.asStateFlow()

    private var battleLoopJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureStarterProfile(currentUserId, initialDisplayName)
                .onFailure { err ->
                    _toastMessage.value = err.localizedMessage ?: "Không thể khởi tạo dữ liệu người chơi."
                }
        }
    }

    val uiState: StateFlow<GameUiState> = combine(
        repository.observeProfile(currentUserId),
        repository.observeCards(currentUserId),
        repository.observeBattleLogs(currentUserId)
    ) { profile, cards, logs ->
        if (profile == null) {
            GameUiState.Loading
        } else {
            GameUiState.Ready(profile = profile, cards = cards, battleLogs = logs)
        }
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing player state", rootError)
            emit(GameUiState.Error(rootError.message ?: "Không thể đồng bộ dữ liệu đám mây."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = GameUiState.Loading
        )

    fun clearToast() {
        _toastMessage.value = null
    }

    fun dismissGachaOutcome() {
        _lastGachaOutcome.value = null
    }

    fun toggleSquadMember(heroineId: String) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        val current = ready.profile.squadCardIds.toMutableList()
        if (heroineId in current) {
            if (current.size <= 1) {
                _toastMessage.value = "Đội hình cần ít nhất 1 nữ tướng!"
                return
            }
            current.remove(heroineId)
        } else {
            if (current.size >= 4) {
                _toastMessage.value = "Đội hình tối đa 4 tướng. Hãy bỏ bớt 1 tướng trước."
                return
            }
            current.add(heroineId)
        }
        viewModelScope.launch {
            repository.updateSquad(currentUserId, current)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Lỗi cập nhật đội hình." }
        }
    }

    fun toggleFavorite(card: OwnedHeroineCard) {
        viewModelScope.launch {
            repository.toggleFavorite(currentUserId, card.heroineId, !card.favorite)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Không thể đánh dấu yêu thích." }
        }
    }

    fun summon(bannerType: BannerType, count: Int) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            val cardsById = ready.cards.associateBy { it.heroineId }
            repository.performGachaPull(
                userId = currentUserId,
                bannerType = bannerType,
                pullCount = count,
                profile = ready.profile,
                existingCards = cardsById
            ).onSuccess { outcome ->
                _lastGachaOutcome.value = outcome
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Triệu hồi thất bại."
            }
            _isBusy.value = false
        }
    }

    fun upgradeHeroine(card: OwnedHeroineCard, action: UpgradeAction) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.upgradeCard(
                userId = currentUserId,
                profile = ready.profile,
                card = card,
                action = action
            ).onSuccess {
                _toastMessage.value = "Nâng cấp thành công!"
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Không đủ tài nguyên."
            }
            _isBusy.value = false
        }
    }

    fun claimMilestone(milestone: SeasonalMilestone) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.claimSeasonalMilestone(currentUserId, ready.profile, milestone)
                .onSuccess { _toastMessage.value = "Đã nhận thưởng ${milestone.title}!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Chưa thể nhận mốc này." }
            _isBusy.value = false
        }
    }

    fun buyEventShopItem(item: EventShopItem) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            val cardsById = ready.cards.associateBy { it.heroineId }
            repository.purchaseEventShopItem(currentUserId, ready.profile, item, cardsById)
                .onSuccess { _toastMessage.value = "Đổi thành công ${item.title}!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Không đủ Huy Hiệu Trăng." }
            _isBusy.value = false
        }
    }

    fun startBattle(stage: StageDefinition) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        val cardsById = ready.cards.associateBy { it.heroineId }
        val squadPairs = ready.profile.squadCardIds
            .mapNotNull { id -> cardsById[id]?.let { StaticGameCatalog.heroineById(id) to it } }
            .ifEmpty {
                ready.cards.take(4).map { StaticGameCatalog.heroineById(it.heroineId) to it }
            }

        if (squadPairs.isEmpty()) {
            _toastMessage.value = "Đội hình trống! Hãy chọn ít nhất 1 nữ tướng."
            return
        }

        battleLoopJob?.cancel()
        _activeBattle.value = BattleEngine.createInitialBattle(stage, squadPairs)
        scheduleAutomationIfNeeded()
    }

    fun selectBattleTarget(enemyId: String) {
        val current = _activeBattle.value ?: return
        if (current.enemies.any { it.id == enemyId && it.isAlive }) {
            _activeBattle.value = current.copy(selectedTargetId = enemyId)
        }
    }

    fun usePlayerSkill(slot: Int) {
        val current = _activeBattle.value ?: return
        if (!current.isPlayerTurn || current.isFinished) return
        val next = BattleEngine.executePlayerSkill(current, slot)
        _activeBattle.value = next
        if (next.isFinished && next.isVictory) {
            persistVictory(next.stage)
        } else {
            scheduleAutomationIfNeeded()
        }
    }

    fun toggleAutoBattle() {
        val current = _activeBattle.value ?: return
        _activeBattle.value = current.copy(isAutoBattle = !current.isAutoBattle)
        scheduleAutomationIfNeeded()
    }

    fun toggleSpeed() {
        val current = _activeBattle.value ?: return
        _activeBattle.value = current.copy(speedMultiplier = if (current.speedMultiplier == 1) 2 else 1)
    }

    fun exitBattle() {
        battleLoopJob?.cancel()
        _activeBattle.value = null
    }

    private fun scheduleAutomationIfNeeded() {
        battleLoopJob?.cancel()
        val state = _activeBattle.value ?: return
        if (state.isFinished) return
        if (state.isPlayerTurn && !state.isAutoBattle) return

        battleLoopJob = viewModelScope.launch {
            while (true) {
                val current = _activeBattle.value ?: break
                if (current.isFinished) break
                val stepDelay = if (current.speedMultiplier == 2) 380L else 720L
                delay(stepDelay)
                val latest = _activeBattle.value ?: break
                if (latest.isFinished) break

                val updated = if (!latest.isPlayerTurn) {
                    BattleEngine.executeEnemyTurn(latest)
                } else if (latest.isAutoBattle) {
                    val slot = BattleEngine.chooseAutoPlayerSkillSlot(latest)
                    BattleEngine.executePlayerSkill(latest, slot)
                } else {
                    break
                }

                _activeBattle.value = updated
                if (updated.isFinished && updated.isVictory) {
                    persistVictory(updated.stage)
                    break
                }
                if (updated.isPlayerTurn && !updated.isAutoBattle) {
                    break
                }
            }
        }
    }

    private fun persistVictory(stage: StageDefinition) {
        val ready = uiState.value as? GameUiState.Ready ?: return
        viewModelScope.launch {
            repository.recordBattleVictory(currentUserId, ready.profile, stage)
                .onFailure { err ->
                    _toastMessage.value = err.localizedMessage ?: "Không thể lưu thưởng trận đấu."
                }
        }
    }

    private companion object {
        const val TAG = "PlayerVM"
    }
}
