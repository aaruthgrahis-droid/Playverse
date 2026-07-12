package com.example.data

enum class MatchStatus {
    LIVE, UPCOMING, COMPLETED
}

data class SportMatch(
    val id: Int,
    val sport: String,
    val teamA: String,
    val teamB: String,
    val scoreA: String,
    val scoreB: String,
    val statusText: String,
    val status: MatchStatus,
    val tournamentName: String,
    val sportIcon: String
)

data class Team(
    val id: Int,
    val name: String,
    val sport: String,
    val captainName: String,
    val membersCount: Int,
    val maxMembers: Int,
    val rank: Int,
    val description: String,
    val isJoinable: Boolean,
    val logoAccent: String
)

data class GroundBooking(
    val id: Int,
    val name: String,
    val sport: String,
    val availableSlots: List<String>,
    val rating: Float,
    val location: String,
    val imageUrl: String = "",
    val price: String = "Free"
)

data class PlayerLeaderboard(
    val rank: Int,
    val name: String,
    val teamName: String,
    val sport: String,
    val points: String,
    val trendUp: Boolean
)

enum class ChatSender {
    USER, AI
}

data class ChatMessage(
    val id: String,
    val content: String,
    val sender: ChatSender,
    val timestamp: Long = System.currentTimeMillis()
)
