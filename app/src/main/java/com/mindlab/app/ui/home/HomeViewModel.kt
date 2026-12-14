package com.mindlab.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindlab.app.MindLabApp
import com.mindlab.app.data.HomeStats
import com.mindlab.app.domain.Achievement
import com.mindlab.app.domain.AchievementBank
import com.mindlab.app.domain.ChallengeStatus
import com.mindlab.app.domain.DailyChallenges
import com.mindlab.app.domain.Snapshot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as MindLabApp).container
    private val resultsFlow = container.repository.results

    val stats: StateFlow<HomeStats?> = container.repository.homeStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val challenges: StateFlow<List<ChallengeStatus>> = resultsFlow
        .map { DailyChallenges.status(LocalDate.now(), it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Logros recién desbloqueados que aún no se han enseñado al usuario. */
    val newAchievements: StateFlow<List<Achievement>> = combine(
        resultsFlow,
        container.settings.announced,
        container.settings.achievementsInitialized
    ) { results, announced, initialized ->
        if (!initialized) {
            emptyList<Achievement>()
        } else {
            val unlocked = AchievementBank.unlockedIds(Snapshot(results))
            AchievementBank.all.filter { it.id in unlocked && it.id !in announced }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val claiming = mutableSetOf<String>()

    init {
        // Primera vez con logros: los ya conseguidos se marcan como vistos para no avisar de golpe.
        viewModelScope.launch {
            if (!container.settings.achievementsInitialized.first()) {
                val unlocked = AchievementBank.unlockedIds(Snapshot(resultsFlow.first()))
                container.settings.markAnnounced(unlocked)
                container.settings.setAchievementsInitialized()
            }
        }
        // Registra el bonus de XP de los retos diarios completados (una sola vez por reto).
        viewModelScope.launch {
            resultsFlow.collect { results ->
                val pending = DailyChallenges.status(LocalDate.now(), results).filter { it.done && !it.claimed }
                for (challenge in pending) {
                    if (claiming.add(challenge.id)) {
                        container.repository.record(DailyChallenges.bonusResult(challenge))
                    }
                }
            }
        }
    }

    fun markAnnounced(ids: Set<String>) {
        viewModelScope.launch { container.settings.markAnnounced(ids) }
    }
}
