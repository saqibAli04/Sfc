package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.WorldCupRepository
import com.example.data.MatchPrediction
import com.example.data.LeaderboardMember
import com.example.data.TriviaQuestion
import com.example.data.StandingsTeam
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorldCupViewModel(private val repository: WorldCupRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    val predictionsState: StateFlow<List<MatchPrediction>> = repository.predictionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val leaderboardState: StateFlow<List<LeaderboardMember>> = repository.leaderboardFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val triviaState: StateFlow<List<TriviaQuestion>> = repository.triviaFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val standingsState: StateFlow<List<StandingsTeam>> = repository.standingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun makePrediction(matchId: Int, choice: String) {
        viewModelScope.launch {
            repository.savePrediction(matchId, choice)
        }
    }

    fun submitTriviaAnswer(id: Int, choice: String) {
        viewModelScope.launch {
            repository.answerTrivia(id, choice)
        }
    }

    fun resetTrivia() {
        viewModelScope.launch {
            repository.resetTrivia()
        }
    }

    fun addLeaderboardMember(name: String, predictionPoints: Int, triviaPoints: Int) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.addLeaderboardMember(name, predictionPoints, triviaPoints)
            }
        }
    }

    fun updateLeaderboardGuesses(memberId: Int, predictionPoints: Int) {
        viewModelScope.launch {
            repository.updateLeaderboardGuesses(memberId, predictionPoints)
        }
    }

    fun updateLeaderboardTrivia(memberId: Int, triviaPoints: Int) {
        viewModelScope.launch {
            repository.updateLeaderboardTrivia(memberId, triviaPoints)
        }
    }

    fun removeMember(memberId: Int) {
        viewModelScope.launch {
            repository.deleteMember(memberId)
        }
    }

    fun updateTeamStats(teamId: Int, wins: Int, draws: Int, losses: Int, gf: Int, ga: Int) {
        viewModelScope.launch {
            repository.updateTeamPoints(teamId, wins, draws, losses, gf, ga)
        }
    }
}

class WorldCupViewModelFactory(private val repository: WorldCupRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorldCupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorldCupViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
