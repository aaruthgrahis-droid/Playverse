package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun PlayVerseApp(viewModel: SportsViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val lyzrApiKey by viewModel.lyzrApiKey.collectAsStateWithLifecycle()
    
    // Bottom navigation items
    val tabs = listOf(
        NavigationItem(PlayVerseScreen.DASHBOARD, "Dashboard", Icons.Rounded.Home),
        NavigationItem(PlayVerseScreen.TEAMS, "Teams", Icons.Rounded.Groups),
        NavigationItem(PlayVerseScreen.GROUNDS, "Grounds", Icons.Rounded.SportsSoccer),
        NavigationItem(PlayVerseScreen.LEADERBOARD, "Leaderboard", Icons.Rounded.EmojiEvents),
        NavigationItem(PlayVerseScreen.AI_ASSISTANT, "Assistant", Icons.Rounded.Forum),
        NavigationItem(PlayVerseScreen.PROFILE, "Sports Pass", Icons.Rounded.QrCode)
    )

    PlayVerseTheme {
        Scaffold(
            bottomBar = {
                if (currentScreen != PlayVerseScreen.WELCOME) {
                    PlayVerseBottomNavigation(
                        tabs = tabs,
                        currentScreen = currentScreen,
                        onTabSelected = { viewModel.switchScreen(it) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = if (currentScreen == PlayVerseScreen.WELCOME) 0.dp else innerPadding.calculateBottomPadding()
                    )
            ) {
                // Background subtle ambient radial glowing canvas
                AmbientGlowBackground()

                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(250))
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        PlayVerseScreen.WELCOME -> WelcomeScreen(
                            onEnterApp = { viewModel.switchScreen(PlayVerseScreen.DASHBOARD) }
                        )
                        PlayVerseScreen.DASHBOARD -> DashboardScreen(viewModel)
                        PlayVerseScreen.TEAMS -> TeamsScreen(viewModel)
                        PlayVerseScreen.GROUNDS -> GroundsScreen(viewModel)
                        PlayVerseScreen.LEADERBOARD -> LeaderboardScreen(viewModel)
                        PlayVerseScreen.AI_ASSISTANT -> AiAssistantScreen(viewModel)
                        PlayVerseScreen.PROFILE -> ProfileScreen(viewModel)
                    }
                }
            }
        }
    }
}

// Data class for bottom navigation
data class NavigationItem(
    val screen: PlayVerseScreen,
    val title: String,
    val icon: ImageVector
)

// Ambient subtle design glow for Stripe/Linear look
@Composable
fun AmbientGlowBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Top-right soft indigo glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricIndigo.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(width * 0.8f, height * 0.15f),
                radius = width * 0.7f
            )
        )

        // Bottom-left soft green glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(TurfGreen.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(width * 0.15f, height * 0.85f),
                radius = width * 0.6f
            )
        )
    }
}

// 1. WELCOME / SPLASH SCREEN
@Composable
fun WelcomeScreen(onEnterApp: () -> Unit) {
    // Rotation infinite animation for background crest
    val infiniteTransition = rememberInfiniteTransition(label = "WelcomeRotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "CrestRotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        // Large rotating geometric sports badge icon
        Box(
            modifier = Modifier
                .size(180.dp)
                .drawBehind {
                    // Draw outer tech gear rings
                    drawCircle(
                        color = ElectricIndigo.copy(alpha = 0.25f),
                        radius = size.width * 0.45f,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                floatArrayOf(20f, 15f), 0f
                            )
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Stylized athletic shield crest rendering on canvas
            Canvas(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
            ) {
                val width = size.width
                val height = size.height

                // Draw solid background circle
                drawCircle(color = Slate800, radius = width * 0.45f)

                // Draw central turf accent V
                val path = Path().apply {
                    moveTo(width * 0.25f, height * 0.35f)
                    lineTo(width * 0.5f, height * 0.75f)
                    lineTo(width * 0.75f, height * 0.35f)
                    lineTo(width * 0.65f, height * 0.35f)
                    lineTo(width * 0.5f, height * 0.60f)
                    lineTo(width * 0.35f, height * 0.35f)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(ElectricIndigo, TurfGreen),
                        start = Offset(0f, 0f),
                        end = Offset(width, height)
                    )
                )

                // Outer ring
                drawCircle(
                    color = TurfGreen.copy(alpha = 0.5f),
                    radius = width * 0.45f,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Central golden hovering badge star
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = AmberWarning,
                modifier = Modifier
                    .size(32.dp)
                    .offset(y = (-55).dp)
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Title and branding
        Text(
            text = "PlayVerse",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("app_title")
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "The Operating System for Campus Sports.",
            style = MaterialTheme.typography.titleMedium,
            color = TurfGreen,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Muted details
        Text(
            text = "Founder: AARUTH GRAHIS A.S.\nManage teams, book turfs, coordinate brackets & chat with AI.",
            style = MaterialTheme.typography.bodyMedium,
            color = Slate400,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        // Apple & Linear style glassmorphism action button
        Button(
            onClick = onEnterApp,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, TurfGreen.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .testTag("enter_app_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Step Inside PlayVerse",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// 2. DASHBOARD HUB
@Composable
fun DashboardScreen(viewModel: SportsViewModel) {
    val matches by viewModel.matches.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()

    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Bento Header Block
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CAMPUS OS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = ElectricIndigo
                    )
                    Text(
                        text = "PlayVerse",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Profile Avatar with Status indicator
                Box(modifier = Modifier.size(44.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(ElectricIndigo, TurfGreen)
                                ),
                                shape = CircleShape
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AG",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Green Status dot
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFF22C55E), CircleShape)
                            .border(2.dp, Slate900, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }
        }

        // 2. Primary Hero Card: Upcoming or Live Match (col-span-2)
        item {
            if (matches.isNotEmpty()) {
                val match = matches.first()
                val isLive = match.status == MatchStatus.LIVE

                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("match_hero_card")
                ) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = match.tournamentName.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${match.teamA} vs. ${match.teamB}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Main Arena • Court 04",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.4f)
                                    )
                                }

                                // Live Badge
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isLive) LiveRose.copy(alpha = 0.15f) else ElectricIndigo.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(100.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isLive) LiveRose.copy(alpha = 0.3f) else ElectricIndigo.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(100.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isLive) "LIVE NOW" else "UPCOMING",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLive) LiveRose else ElectricIndigo,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Overlapping team badges
                                    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(ElectricIndigo, CircleShape)
                                                .border(2.dp, Slate800, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(match.teamA.first().toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(TurfGreen, CircleShape)
                                                .border(2.dp, Slate800, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(match.teamB.first().toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = "142 Joined",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Button(
                                    onClick = { viewModel.switchScreen(PlayVerseScreen.LEADERBOARD) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                    shape = RoundedCornerShape(100.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("Watch", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                EmptyStateCard(message = "No matches scheduled today")
            }
        }

        // 3. Row of two small square Bento Stats Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Rank Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "RANK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "#04",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricIndigo
                            )
                            Text(
                                text = "+2",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TurfGreen,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }

                // Teams Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "TEAMS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${teams.size}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Total",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Two-Column Bento Layout (Tall Card on Left, Two Squares on Right)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tall Card: Live Activity Feed (Left)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(180.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ACTIVITY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Activity 1
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(28.dp)
                                        .background(ElectricIndigo, RoundedCornerShape(100.dp))
                                )
                                Column {
                                    Text("Goal Scored", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("2m ago", fontSize = 9.sp, color = Color.White.copy(alpha = 0.3f))
                                }
                            }
                            
                            // Activity 2
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(28.dp)
                                        .background(TurfGreen, RoundedCornerShape(100.dp))
                                )
                                Column {
                                    Text("Match Won", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("1h ago", fontSize = 9.sp, color = Color.White.copy(alpha = 0.3f))
                                }
                            }
                        }
                    }
                }

                // Square Card Column (Right)
                Column(
                    modifier = Modifier.weight(1.3f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gradient Card: Rent Ground
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clickable { viewModel.switchScreen(PlayVerseScreen.GROUNDS) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(ElectricIndigo, Color(0xFF1D4ED8))
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "BOOKING",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.8f),
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "Rent Ground",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                        .align(Alignment.End),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Open Events Card (Alternative Square)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Slate600),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "EVENTS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.4f),
                                letterSpacing = 1.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("3 Open", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                // Minimal overlapping boxes
                                Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                                    Box(modifier = Modifier.size(16.dp).background(Color(0xFF404040), RoundedCornerShape(4.dp)))
                                    Box(modifier = Modifier.size(16.dp).background(Color(0xFF525252), RoundedCornerShape(4.dp)))
                                    Box(modifier = Modifier.size(16.dp).background(Color(0xFF737373), RoundedCornerShape(4.dp)))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Global Leaderboard Sneak Peek Card (col-span-2)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.switchScreen(PlayVerseScreen.LEADERBOARD) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF171717), RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Leaderboard",
                                tint = AmberWarning,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Leaderboard",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "You are in the top 5%",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Go to Standings",
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Available Grounds Section
        item {
            SectionTitle(title = "Available Grounds Today", actionLabel = "Book Turf") {
                viewModel.switchScreen(PlayVerseScreen.GROUNDS)
            }
        }

        // Available grounds slots (Take top 2)
        items(bookings.take(2)) { ground ->
            GroundCardItem(
                ground = ground,
                onGroundSelect = {
                    viewModel.selectGround(ground)
                    viewModel.switchScreen(PlayVerseScreen.GROUNDS)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// 3. TEAMS SCREEN
@Composable
fun TeamsScreen(viewModel: SportsViewModel) {
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val selectedTeam by viewModel.selectedTeam.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 16.dp)) {
                    Text(
                        text = "Campus Teams",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Create or join squads to enter campus brackets",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }

            items(teams) { team ->
                TeamCardItem(
                    team = team,
                    onJoinClick = { viewModel.joinTeam(team.id) },
                    onCardClick = { viewModel.selectTeam(team) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp)) // Padding for FAB overlap
            }
        }

        // FAB to create a new team
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = TurfGreen,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("create_team_fab")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Create Team")
        }

        // Selected Team detail sheet (Dialog overlay)
        selectedTeam?.let { team ->
            TeamDetailDialog(
                team = team,
                onDismiss = { viewModel.selectTeam(null) },
                onJoin = { viewModel.joinTeam(team.id) }
            )
        }

        // Create Team Dialog Form
        if (showCreateDialog) {
            CreateTeamDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, sport, description ->
                    viewModel.createNewTeam(name, sport, description, "AARUTH GRAHIS A.S.")
                    showCreateDialog = false
                }
            )
        }
    }
}

// 4. GROUNDS SCREEN
@Composable
fun GroundsScreen(viewModel: SportsViewModel) {
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val selectedGround by viewModel.selectedGround.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 16.dp)) {
                    Text(
                        text = "Ground Booking",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Select high-fidelity turfs and book hourly blocks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }

            items(bookings) { ground ->
                GroundCardItem(
                    ground = ground,
                    onGroundSelect = { viewModel.selectGround(ground) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Selected Ground scheduler overlay dialog
        selectedGround?.let { ground ->
            GroundBookingDialog(
                ground = ground,
                onDismiss = { viewModel.selectGround(null) },
                onBookSlot = { slot ->
                    viewModel.bookGroundSlot(ground.id, slot)
                }
            )
        }
    }
}

// 5. LEADERBOARD SCREEN
@Composable
fun LeaderboardScreen(viewModel: SportsViewModel) {
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                Text(
                    text = "Leaderboard",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = "Tournament bracket champions and player MVPs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate400
                )
            }
        }

        // Table Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("RANK & PLAYER", style = MaterialTheme.typography.labelMedium, color = Slate400, modifier = Modifier.weight(1.8f))
                Text("TEAM", style = MaterialTheme.typography.labelMedium, color = Slate400, modifier = Modifier.weight(1.2f))
                Text("POINTS", style = MaterialTheme.typography.labelMedium, color = Slate400, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            }
        }

        items(leaderboard) { entry ->
            LeaderboardItemRow(entry = entry)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Slate700),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = TurfGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Leaderboard compiles weekly based on tournament goals, runs scored, match MVP performance, and fair play indices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }
        }
    }
}

// 6. AI ASSISTANT / CHAT SCREEN
@Composable
fun AiAssistantScreen(viewModel: SportsViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val lyzrApiKey by viewModel.lyzrApiKey.collectAsStateWithLifecycle()
    var userMessageText by remember { mutableStateOf("") }
    var showKeyConfig by remember { mutableStateOf(false) }
    var tempKeyInput by remember { mutableStateOf(lyzrApiKey) }
    
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PlayVerse Assistant",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Powered by Lyzr AI Sports Agent",
                    style = MaterialTheme.typography.labelMedium,
                    color = TurfGreen
                )
            }

            // Key config button
            IconButton(
                onClick = { showKeyConfig = !showKeyConfig },
                modifier = Modifier
                    .background(Slate800, RoundedCornerShape(12.dp))
                    .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = "Configure API Key",
                    tint = if (lyzrApiKey.contains("sk-def")) Slate400 else TurfGreen
                )
            }
        }

        // Key Configuration Panel Dropdown
        AnimatedVisibility(visible = showKeyConfig) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Slate700),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Configure Lyzr API Key",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter your secret Lyzr API key to route conversations directly to your agent ID: 6a530f04270fb031f22dc68f.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    TextField(
                        value = tempKeyInput,
                        onValueChange = { tempKeyInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Slate900,
                            unfocusedContainerColor = Slate900,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        placeholder = { Text("sk-...", color = Slate400) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.setLyzrApiKey(tempKeyInput)
                            showKeyConfig = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurfGreen),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save Secret Token")
                    }
                }
            }
        }

        // Chat Bubble list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                reverseLayout = false,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chatMessages) { msg ->
                    ChatBubble(message = msg)
                }
            }
        }

        // Input Box Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = userMessageText,
                onValueChange = { userMessageText = it },
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Slate700, RoundedCornerShape(24.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Slate800,
                    unfocusedContainerColor = Slate800,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(24.dp),
                placeholder = { Text("Ask PlayVerse Assistant...", color = Slate400) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (userMessageText.isNotBlank()) {
                        viewModel.sendChatMessage(userMessageText)
                        userMessageText = ""
                        keyboardController?.hide()
                    }
                }),
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(10.dp))

            IconButton(
                onClick = {
                    if (userMessageText.isNotBlank()) {
                        viewModel.sendChatMessage(userMessageText)
                        userMessageText = ""
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(ElectricIndigo, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Send,
                    contentDescription = "Send",
                    tint = Color.White
                )
            }
        }
    }
}

// 7. PROFILE SCREEN / SPORTS PASS
@Composable
fun ProfileScreen(viewModel: SportsViewModel) {
    val userBookings by viewModel.userBookings.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                Text(
                    text = "Sports Pass",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = "Digital student credentials for ground access",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate400
                )
            }
        }

        // Digital NFC / QR Pass Ticket Card (Apple Wallet Look)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .border(
                        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(ElectricIndigo, TurfGreen))),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Slate800, Slate900)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Pass Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "PLAYVERSE PASS",
                                style = MaterialTheme.typography.titleMedium,
                                color = TurfGreen,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Icon(
                                imageVector = Icons.Rounded.SportsBaseball,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                        // QR Code Grid simulated on Canvas
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val sizePx = size.width
                                val blockSize = sizePx / 10

                                // Draw simulated QR codes squares
                                for (i in 0..9) {
                                    for (j in 0..9) {
                                        // Random noise resembling QR Code
                                        if ((i + j) % 2 == 0 || (i * j) % 3 == 1 || (i == 0 && j == 0) || (i == 9 && j == 9) || (i == 0 && j == 9) || (i == 9 && j == 0)) {
                                            if (i in 3..6 && j in 3..6) continue // Clear inner
                                            drawRect(
                                                color = Slate900,
                                                topLeft = Offset(i * blockSize, j * blockSize),
                                                size = androidx.compose.ui.geometry.Size(blockSize, blockSize)
                                            )
                                        }
                                    }
                                }
                                // Draw center accent badge
                                drawCircle(
                                    color = ElectricIndigo,
                                    radius = sizePx * 0.12f,
                                    center = Offset(sizePx / 2, sizePx / 2)
                                )
                            }
                        }

                        // User credentials footer
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "AARUTH GRAHIS A.S.",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text("ID: PV-2026-98", style = MaterialTheme.typography.labelMedium, color = Slate400)
                                Text("CRICKET MVP", style = MaterialTheme.typography.labelMedium, color = TurfGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Booked Slots History segment
        item {
            Text(
                "My Registered Bookings",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (userBookings.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No active bookings",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Booked courts or turfs appear here with access codes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate400,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(userBookings) { booking ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Slate700),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(TurfGreen.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventAvailable,
                                    contentDescription = null,
                                    tint = TurfGreen
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(booking, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("Campus Sports Pass Authorized", style = MaterialTheme.typography.labelMedium, color = Slate400)
                            }
                        }
                        
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Authorized",
                            tint = TurfGreen
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ---------------- SUB-COMPONENTS ----------------

// Bottom navigation custom premium bar with capsule highlighter
@Composable
fun PlayVerseBottomNavigation(
    tabs: List<NavigationItem>,
    currentScreen: PlayVerseScreen,
    onTabSelected: (PlayVerseScreen) -> Unit
) {
    NavigationBar(
        containerColor = Slate900,
        tonalElevation = 8.dp,
        modifier = Modifier
            .border(0.5.dp, Slate700, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        tabs.forEach { tab ->
            val isSelected = currentScreen == tab.screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab.screen) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = if (isSelected) TurfGreen else Slate400
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Slate400
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Slate800
                ),
                modifier = Modifier.testTag("nav_tab_${tab.screen.name.lowercase()}")
            )
        }
    }
}

// Blinking LIVE match card or static cards
@Composable
fun MatchRowCard(match: SportMatch) {
    val isLive = match.status == MatchStatus.LIVE

    // Blinking opacity for LIVE matches
    val liveAlpha by if (isLive) {
        val infiniteTransition = rememberInfiniteTransition(label = "BlinkTransition")
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "BlinkingDot"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Slate800),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, if (isLive) TurfGreen.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Tournament & Status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.tournamentName,
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate400,
                    fontWeight = FontWeight.Bold
                )

                // Match Status chip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .background(
                            color = when (match.status) {
                                MatchStatus.LIVE -> LiveRose.copy(alpha = 0.15f)
                                MatchStatus.UPCOMING -> ElectricIndigo.copy(alpha = 0.15f)
                                MatchStatus.COMPLETED -> Slate700.copy(alpha = 0.3f)
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    if (isLive) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(LiveRose.copy(alpha = liveAlpha))
                        )
                    }
                    Text(
                        text = match.statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = when (match.status) {
                            MatchStatus.LIVE -> LiveRose
                            MatchStatus.UPCOMING -> ElectricIndigo
                            MatchStatus.COMPLETED -> Slate400
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scoreboard grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Team A info
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(ElectricIndigo.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(match.teamA.first().toString(), color = ElectricIndigo, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = match.teamA,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Match Score values
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = match.scoreA,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isLive) TurfGreen else Color.White,
                        fontWeight = FontWeight.Black
                    )
                    Text("-", style = MaterialTheme.typography.titleMedium, color = Slate400)
                    Text(
                        text = match.scoreB,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isLive) TurfGreen else Color.White,
                        fontWeight = FontWeight.Black
                    )
                }

                // Team B info
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = match.teamB,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(TurfGreen.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(match.teamB.first().toString(), color = TurfGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Empty state placeholder
@Composable
fun EmptyStateCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Slate800),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.HourglassEmpty,
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = Slate400)
        }
    }
}

// Section subheader row
@Composable
fun SectionTitle(title: String, actionLabel: String, onActionClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = TurfGreen,
            modifier = Modifier
                .clickable { onActionClick() }
                .padding(vertical = 4.dp)
        )
    }
}

// Teams list item card
@Composable
fun TeamCardItem(team: Team, onJoinClick: () -> Unit, onCardClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Slate800),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("team_card_${team.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = when (team.logoAccent) {
                                    "Red" -> LiveRose.copy(alpha = 0.2f)
                                    "Blue" -> ElectricIndigo.copy(alpha = 0.2f)
                                    "Green" -> TurfGreen.copy(alpha = 0.2f)
                                    else -> AmberWarning.copy(alpha = 0.2f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = team.name.first().toString(),
                            fontWeight = FontWeight.Bold,
                            color = when (team.logoAccent) {
                                "Red" -> LiveRose
                                "Blue" -> ElectricIndigo
                                "Green" -> TurfGreen
                                else -> AmberWarning
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(team.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(team.sport, style = MaterialTheme.typography.labelMedium, color = TurfGreen)
                    }
                }

                // Ranking spot badge
                Text(
                    text = "RANK #${team.rank}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmberWarning,
                    modifier = Modifier
                        .background(AmberWarning.copy(alpha = 0.15f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = team.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate400,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team capacity
                Text(
                    text = "Roster: ${team.membersCount} / ${team.maxMembers} Players",
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate400
                )

                // Join button action
                if (team.isJoinable) {
                    Button(
                        onClick = onJoinClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                        shape = RoundedCornerShape(100.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("Join Team", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                } else {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(100.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("Roster Full", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

// Grounds scheduler card
@Composable
fun GroundCardItem(ground: GroundBooking, onGroundSelect: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Slate800),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onGroundSelect() }
            .testTag("ground_card_${ground.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Title row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (ground.sport.lowercase()) {
                            "football" -> Icons.Rounded.SportsSoccer
                            "basketball" -> Icons.Rounded.SportsBasketball
                            "cricket" -> Icons.Rounded.SportsCricket
                            else -> Icons.Rounded.SportsTennis
                        },
                        contentDescription = null,
                        tint = TurfGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(ground.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(ground.location, style = MaterialTheme.typography.labelMedium, color = Slate400)
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Rounded.Star, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(ground.rating.toString(), style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Slots info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Open Slots Today: ${ground.availableSlots.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ground.availableSlots.isEmpty()) LiveRose else TurfGreen,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = onGroundSelect,
                    colors = ButtonDefaults.buttonColors(containerColor = if (ground.availableSlots.isEmpty()) Slate700 else TurfGreen),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = if (ground.availableSlots.isEmpty()) "Full today" else "Book Slot",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// Leaderboard list item row
@Composable
fun LeaderboardItemRow(entry: PlayerLeaderboard) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Slate800, RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left info (Rank + Name)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1.8f)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        color = when (entry.rank) {
                            1 -> AmberWarning
                            2 -> Color(0xFFC0C0C0) // Silver
                            3 -> Color(0xFFCD7F32) // Bronze
                            else -> Slate700
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.rank.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (entry.rank <= 3) Slate900 else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(entry.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(entry.sport, style = MaterialTheme.typography.labelMedium, color = Slate400)
            }
        }

        // Team info
        Text(
            text = entry.teamName,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate400,
            modifier = Modifier.weight(1.2f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Point count + trend arrow
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = entry.points,
                style = MaterialTheme.typography.titleMedium,
                color = TurfGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (entry.trendUp) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                contentDescription = null,
                tint = if (entry.trendUp) TurfGreen else LiveRose,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// Chat screen bubble items
@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.sender == ChatSender.USER

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) ElectricIndigo else Slate800
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 16.dp
            ),
            border = BorderStroke(1.dp, if (isUser) TurfGreen.copy(alpha = 0.3f) else Slate700),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        }
    }
}

// --- MODAL / DIALOG SHEETS ---

// Team details Dialog
@Composable
fun TeamDetailDialog(team: Team, onDismiss: () -> Unit, onJoin: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate700),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(ElectricIndigo.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = team.name.first().toString(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricIndigo
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(team.name, style = MaterialTheme.typography.displayMedium, color = Color.White, textAlign = TextAlign.Center)
                Text(team.sport, style = MaterialTheme.typography.titleMedium, color = TurfGreen, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = team.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate400,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Divider(color = Slate700)

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("CAPTAIN", style = MaterialTheme.typography.labelMedium, color = Slate400)
                        Text(team.captainName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("ROSTER SIZE", style = MaterialTheme.typography.labelMedium, color = Slate400)
                        Text("${team.membersCount} / ${team.maxMembers} Players", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close")
                    }

                    if (team.isJoinable) {
                        Button(
                            onClick = {
                                onJoin()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurfGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Request Invite", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// Create New Team Dialog Form
@Composable
fun CreateTeamDialog(onDismiss: () -> Unit, onCreate: (String, String, String) -> Unit) {
    var teamName by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf("Football") }
    var description by remember { mutableStateOf("") }

    val sportsOptions = listOf("Football", "Cricket", "Basketball", "Badminton", "Volleyball")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate700),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Form New Squad", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))

                // Name field
                Text("Team Name", style = MaterialTheme.typography.labelLarge, color = TurfGreen)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    modifier = Modifier.fillMaxWidth().testTag("team_name_input"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Slate900,
                        unfocusedContainerColor = Slate900,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    placeholder = { Text("e.g. Red Devils", color = Slate400) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Sport selection
                Text("Select Sport", style = MaterialTheme.typography.labelLarge, color = TurfGreen)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sportsOptions.take(3).forEach { option ->
                        val active = sport == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) TurfGreen else Slate900, RoundedCornerShape(8.dp))
                                .clickable { sport = option }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(option, color = if (active) Slate900 else Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Description
                Text("Team Motto / Pitch", style = MaterialTheme.typography.labelLarge, color = TurfGreen)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Slate900,
                        unfocusedContainerColor = Slate900,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    placeholder = { Text("Motto, roster criteria, practice schedule...", color = Slate400) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Slate700),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (teamName.isNotBlank() && description.isNotBlank()) {
                                onCreate(teamName, sport, description)
                            }
                        },
                        enabled = teamName.isNotBlank() && description.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f).testTag("save_team_button")
                    ) {
                        Text("Form Team", color = Color.White)
                    }
                }
            }
        }
    }
}

// Ground booking scheduler Dialog
@Composable
fun GroundBookingDialog(ground: GroundBooking, onDismiss: () -> Unit, onBookSlot: (String) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate700),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(ground.name, style = MaterialTheme.typography.displayMedium, color = Color.White)
                Text(ground.location, style = MaterialTheme.typography.labelLarge, color = Slate400)

                Spacer(modifier = Modifier.height(16.dp))
                Text("Select Hour Slot Today", style = MaterialTheme.typography.titleMedium, color = TurfGreen, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                if (ground.availableSlots.isEmpty()) {
                    Text(
                        "Fully booked for today! Try again tomorrow morning.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = LiveRose,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ground.availableSlots) { slot ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Slate900, RoundedCornerShape(12.dp))
                                    .border(1.dp, Slate700, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onBookSlot(slot)
                                        onDismiss()
                                    }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(slot, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(
                                    "BOOK",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TurfGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate700),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
