package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessage
import com.example.data.GroundBooking
import com.example.data.PlayerLeaderboard
import com.example.data.SportMatch
import com.example.data.SportsRepository
import com.example.data.Team
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PlayVerseScreen {
    WELCOME,
    DASHBOARD,
    TEAMS,
    GROUNDS,
    LEADERBOARD,
    AI_ASSISTANT,
    PROFILE
}

class SportsViewModel(
    private val repository: SportsRepository = SportsRepository()
) : ViewModel() {

    // Current Screen Tab state
    private val _currentScreen = MutableStateFlow(PlayVerseScreen.WELCOME)
    val currentScreen: StateFlow<PlayVerseScreen> = _currentScreen.asStateFlow()

    // Lyzr API Key state (Can be configured in App UI by the user or pre-loaded)
    private val _lyzrApiKey = MutableStateFlow("sk-def•••••••••••••••••••••••••••••••••••••")
    val lyzrApiKey: StateFlow<String> = _lyzrApiKey.asStateFlow()

    // Reactive Data from Repository
    val matches: StateFlow<List<SportMatch>> = repository.matches
    val teams: StateFlow<List<Team>> = repository.teams
    val bookings: StateFlow<List<GroundBooking>> = repository.bookings
    val leaderboard: StateFlow<List<PlayerLeaderboard>> = repository.leaderboard
    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
    val userBookings: StateFlow<List<String>> = repository.userBookings

    // Selected items for detail bottom-sheets or overlay views
    private val _selectedTeam = MutableStateFlow<Team?>(null)
    val selectedTeam: StateFlow<Team?> = _selectedTeam.asStateFlow()

    private val _selectedGround = MutableStateFlow<GroundBooking?>(null)
    val selectedGround: StateFlow<GroundBooking?> = _selectedGround.asStateFlow()

    fun switchScreen(screen: PlayVerseScreen) {
        _currentScreen.value = screen
    }

    fun setLyzrApiKey(key: String) {
        _lyzrApiKey.value = key
    }

    fun joinTeam(teamId: Int) {
        viewModelScope.launch {
            repository.joinTeam(teamId)
            // Update selected team if open
            val current = _selectedTeam.value
            if (current != null && current.id == teamId) {
                _selectedTeam.value = repository.teams.value.find { it.id == teamId }
            }
        }
    }

    fun createNewTeam(name: String, sport: String, description: String, captain: String) {
        viewModelScope.launch {
            repository.createTeam(name, sport, description, captain)
        }
    }

    fun bookGroundSlot(groundId: Int, slot: String) {
        viewModelScope.launch {
            repository.bookGroundSlot(groundId, slot)
            // Update selected ground details if open
            val current = _selectedGround.value
            if (current != null && current.id == groundId) {
                _selectedGround.value = repository.bookings.value.find { it.id == groundId }
            }
        }
    }

    fun sendChatMessage(text: String) {
        viewModelScope.launch {
            repository.sendChatMessage(text, _lyzrApiKey.value)
        }
    }

    fun selectTeam(team: Team?) {
        _selectedTeam.value = team
    }

    fun selectGround(ground: GroundBooking?) {
        _selectedGround.value = ground
    }
}
