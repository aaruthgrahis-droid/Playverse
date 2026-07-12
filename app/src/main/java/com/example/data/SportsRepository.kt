package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class SportsRepository {

    // 1. Matches State
    private val _matches = MutableStateFlow<List<SportMatch>>(emptyList())
    val matches: StateFlow<List<SportMatch>> = _matches.asStateFlow()

    // 2. Teams State
    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    // 3. Ground Bookings State
    private val _bookings = MutableStateFlow<List<GroundBooking>>(emptyList())
    val bookings: StateFlow<List<GroundBooking>> = _bookings.asStateFlow()

    // 4. Leaderboard State
    private val _leaderboard = MutableStateFlow<List<PlayerLeaderboard>>(emptyList())
    val leaderboard: StateFlow<List<PlayerLeaderboard>> = _leaderboard.asStateFlow()

    // 5. Chat History State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // 6. Active Booked slots by user
    private val _userBookings = MutableStateFlow<List<String>>(emptyList())
    val userBookings: StateFlow<List<String>> = _userBookings.asStateFlow()

    init {
        loadInitialSeedData()
    }

    private fun loadInitialSeedData() {
        // Seed Matches
        _matches.value = listOf(
            SportMatch(
                id = 1,
                sport = "Football",
                teamA = "Red Gryphons",
                teamB = "Blue Bolts",
                scoreA = "2",
                scoreB = "1",
                statusText = "LIVE 64'",
                status = MatchStatus.LIVE,
                tournamentName = "Campus Super Cup 2026",
                sportIcon = "sports_soccer"
            ),
            SportMatch(
                id = 2,
                sport = "Basketball",
                teamA = "Green Gladiators",
                teamB = "Golden Eagles",
                scoreA = "0",
                scoreB = "0",
                statusText = "TODAY 18:30",
                status = MatchStatus.UPCOMING,
                tournamentName = "Hostel Arena Championship",
                sportIcon = "sports_basketball"
            ),
            SportMatch(
                id = 3,
                sport = "Cricket",
                teamA = "Red Gryphons",
                teamB = "Kings XI",
                scoreA = "154/3",
                scoreB = "151/8",
                statusText = "COMPLETED",
                status = MatchStatus.COMPLETED,
                tournamentName = "CCPL League Stage",
                sportIcon = "sports_cricket"
            ),
            SportMatch(
                id = 4,
                sport = "Volleyball",
                teamA = "Spike Queens",
                teamB = "Net Rulers",
                scoreA = "18",
                scoreB = "20",
                statusText = "LIVE Set 3",
                status = MatchStatus.LIVE,
                tournamentName = "Women's Inter-Year Series",
                sportIcon = "sports_volleyball"
            )
        )

        // Seed Teams
        _teams.value = listOf(
            Team(
                id = 1,
                name = "Red Gryphons",
                sport = "Cricket",
                captainName = "AARUTH GRAHIS A.S.",
                membersCount = 10,
                maxMembers = 15,
                rank = 1,
                description = "The reigning champions of the Campus Cricket Premier League. Built on aggressive batting and fast pacing.",
                isJoinable = true,
                logoAccent = "Red"
            ),
            Team(
                id = 2,
                name = "Blue Bolts",
                sport = "Football",
                captainName = "Vikram R.",
                membersCount = 14,
                maxMembers = 18,
                rank = 2,
                description = "Agile football squad with an aggressive tiki-taka short-pass playstyle. Known for supreme fitness.",
                isJoinable = true,
                logoAccent = "Blue"
            ),
            Team(
                id = 3,
                name = "Green Gladiators",
                sport = "Basketball",
                captainName = "Srinath M.",
                membersCount = 8,
                maxMembers = 10,
                rank = 3,
                description = "Defensive block wall legends dominating the indoor arena with clinical court coverage.",
                isJoinable = false,
                logoAccent = "Green"
            ),
            Team(
                id = 4,
                name = "Titan Tigers",
                sport = "Badminton",
                captainName = "Kavya S.",
                membersCount = 3,
                maxMembers = 4,
                rank = 5,
                description = "Campus badminton power players focusing on doubles tactics and rapid backhand smashes.",
                isJoinable = true,
                logoAccent = "Amber"
            )
        )

        // Seed Ground Bookings
        _bookings.value = listOf(
            GroundBooking(
                id = 1,
                name = "Main Football Turf",
                sport = "Football",
                availableSlots = listOf("16:00 - 17:00", "17:00 - 18:00", "19:00 - 20:00"),
                rating = 4.8f,
                location = "Sports Complex Sector A",
                price = "Free"
            ),
            GroundBooking(
                id = 2,
                name = "Indoor Arena - Court A",
                sport = "Basketball",
                availableSlots = listOf("18:00 - 19:00", "20:00 - 21:00"),
                rating = 4.9f,
                location = "Student Pavilion Fl 1",
                price = "Free"
            ),
            GroundBooking(
                id = 3,
                name = "Championship Clay Nets",
                sport = "Cricket",
                availableSlots = listOf("06:00 - 08:00", "15:00 - 17:00"),
                rating = 4.6f,
                location = "East Campus Fields",
                price = "Free"
            ),
            GroundBooking(
                id = 4,
                name = "Sports Complex - Court 2",
                sport = "Badminton",
                availableSlots = listOf("16:00 - 17:00"),
                rating = 4.7f,
                location = "Main Sports Block Fl 1",
                price = "Free"
            )
        )

        // Seed Leaderboard
        _leaderboard.value = listOf(
            PlayerLeaderboard(1, "AARUTH GRAHIS A.S.", "Red Gryphons", "Cricket", "340 pts", true),
            PlayerLeaderboard(2, "Rahul Dev", "Blue Bolts", "Football", "290 pts", true),
            PlayerLeaderboard(3, "Srinath M.", "Green Gladiators", "Basketball", "250 pts", false),
            PlayerLeaderboard(4, "Neha K.", "Spike Queens", "Volleyball", "215 pts", true),
            PlayerLeaderboard(5, "Amit Shah", "Kings XI", "Cricket", "195 pts", false)
        )

        // Seed Chat Messages with friendly coach welcome
        _chatMessages.value = listOf(
            ChatMessage(
                id = "1",
                content = "Welcome to PlayVerse, the Operating System for Campus Sports! I am your AI Sports Assistant. Ask me anything about tournament registrations, game bookings, or training drills!",
                sender = ChatSender.AI
            )
        )
    }

    // Interactive functions:
    fun joinTeam(teamId: Int) {
        _teams.value = _teams.value.map { team ->
            if (team.id == teamId && team.membersCount < team.maxMembers) {
                team.copy(
                    membersCount = team.membersCount + 1,
                    isJoinable = (team.membersCount + 1 < team.maxMembers)
                )
            } else team
        }
    }

    fun createTeam(name: String, sport: String, description: String, captain: String) {
        val nextId = (_teams.value.maxOfOrNull { it.id } ?: 0) + 1
        val newTeam = Team(
            id = nextId,
            name = name,
            sport = sport,
            captainName = captain,
            membersCount = 1,
            maxMembers = if (sport.lowercase().contains("football")) 18 else 11,
            rank = _teams.value.size + 1,
            description = description,
            isJoinable = true,
            logoAccent = when (sport.lowercase()) {
                "football" -> "Blue"
                "basketball" -> "Green"
                "cricket" -> "Red"
                else -> "Amber"
            }
        )
        _teams.value = _teams.value + newTeam
    }

    fun bookGroundSlot(groundId: Int, slot: String) {
        // Remove slot from available
        _bookings.value = _bookings.value.map { booking ->
            if (booking.id == groundId) {
                booking.copy(availableSlots = booking.availableSlots.filter { it != slot })
            } else booking
        }
        _userBookings.value = _userBookings.value + "$slot at ${getGroundById(groundId)?.name}"
    }

    private fun getGroundById(id: Int): GroundBooking? {
        return _bookings.value.find { it.id == id }
    }

    suspend fun sendChatMessage(userText: String, apiKey: String = "") {
        if (userText.isBlank()) return

        // 1. Add User Message
        val userMsgId = UUID.randomUUID().toString()
        _chatMessages.value = _chatMessages.value + ChatMessage(userMsgId, userText, ChatSender.USER)

        // 2. Add temporary Loading indicator in UI or show "Thinking..."
        val botLoadingMsgId = UUID.randomUUID().toString()
        _chatMessages.value = _chatMessages.value + ChatMessage(botLoadingMsgId, "▋ Thinking...", ChatSender.AI)

        // 3. Make real or fallback call
        val botResponse = try {
            if (apiKey.isNotBlank() && !apiKey.contains("sk-def")) {
                // Real Lyzr API request
                val request = LyzrChatRequest(
                    userId = "aaruthbiomath@gmail.com",
                    agentId = "6a530f04270fb031f22dc68f",
                    sessionId = "6a530f04270fb031f22dc68f-h51lxp8o",
                    message = userText
                )
                val response = LyzrNetworkClient.service.getChatResponse(apiKey, request)
                response.response ?: response.message ?: "I received your query but got an empty reply."
            } else {
                // Simulated intelligent sports-operating-system answers!
                simulateCoachResponse(userText)
            }
        } catch (e: Exception) {
            "I encountered a connectivity glitch, but as your campus sports OS assistant: " + simulateCoachResponse(userText)
        }

        // 4. Replace Loading with actual answer
        _chatMessages.value = _chatMessages.value.filter { it.id != botLoadingMsgId } + ChatMessage(
            id = UUID.randomUUID().toString(),
            content = botResponse,
            sender = ChatSender.AI
        )
    }

    private suspend fun simulateCoachResponse(query: String): String {
        delay(1200) // Beautiful smooth responsive feel
        val q = query.lowercase()
        return when {
            q.contains("hello") || q.contains("hi") || q.contains("hey") -> {
                "Hello athlete! Ready to dominate the campus sports scene? You can ask me to view turf bookings, check team standings, or coordinate matching scrimmages."
            }
            q.contains("booking") || q.contains("book") || q.contains("ground") || q.contains("turf") -> {
                "We have the Main Football Turf, Basketball Court A, and Championship Cricket Nets open. Tap on the 'Grounds' tab below to book an hourly slot instantly! It's completely free for students."
            }
            q.contains("gryphon") || q.contains("red") || q.contains("aaruth") -> {
                "The Red Gryphons are currently ranked #1 on campus under captain AARUTH GRAHIS A.S. They have 10/15 members active and dominate the CCPL League Stage!"
            }
            q.contains("join") || q.contains("team") || q.contains("create") -> {
                "You can join existing squads like Red Gryphons or Blue Bolts in the 'Teams' tab, or hit the Floating Action Button (FAB) on that screen to spin up a new team for your hostel!"
            }
            q.contains("tournament") || q.contains("bracket") || q.contains("leaderboard") -> {
                "Check out the 'Leaderboard' tab! Team Red Gryphons is leading with 340 points. Under matches, you can find active tournament scores updated in real-time."
            }
            else -> {
                "PlayVerse Campus Assistant: I've noted your interest in '$query'. In a real production deployment, this query is directly handled by the Lyzr.ai cognitive agent '6a530f04270fb031f22dc68f' to optimize campus sports scheduling and tactics!"
            }
        }
    }
}
