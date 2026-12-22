package com.jajchess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF101318)
private val CardColor = Color(0xFF1B2029)
private val Blue = Color(0xFF168BFF)
private val Gold = Color(0xFFE5BD70)
private val White = Color(0xFFF4F6FA)
private val Muted = Color(0xFF9AA4B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JAJChessApp()
        }
    }
}

@Composable
fun JAJChessApp() {
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedMode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (selectedMode == "Local Multiplayer" || selectedMode == "Local Play") {
                ChessGameScreen(onBack = { selectedMode = "" })
            } else if (selectedMode.isNotEmpty()) {
                CategoryDetails(
                    title = selectedMode,
                    onBack = { selectedMode = "" }
                )
            } else {
                when (selectedTab) {
                    "Home" -> HomeScreen(
                        onPlay = { selectedTab = "Play" },
                        onFeature = { selectedMode = it }
                    )
                    "Play" -> PlayScreen(
                        onSelectMode = { selectedMode = it }
                    )
                    "Learn" -> SimpleSection(
                        "Chess Academy",
                        "Learn. Improve. Master.",
                        "🎓"
                    )
                    "History" -> SimpleSection(
                        "Game History",
                        "Your chess journey starts here.",
                        "📜"
                    )
                    "Settings" -> SimpleSection(
                        "Settings",
                        "Personalise your chess experience.",
                        "⚙️"
                    )
                }
            }
        }

        if (selectedMode != "Local Multiplayer" && selectedMode != "Local Play") {
            BottomNavigation(
                selectedTab = selectedTab,
                onSelect = {
                    selectedTab = it
                    selectedMode = ""
                }
            )
        }
    }
}
@Composable
fun HomeScreen(
    onPlay: () -> Unit,
    onFeature: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("♞", fontSize = 34.sp, color = Gold)

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    "JAJ CHESS",
                    color = White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "YOUR CHESS. YOUR WORLD.",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            "WELCOME TO",
            color = Blue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Text(
            "Your Chess\nJourney Begins.",
            color = White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 39.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Play, learn, solve and master the game.",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPlay() },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Blue)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("♟", fontSize = 35.sp, color = White)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "PLAY CHESS",
                    color = White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Choose your opponent and begin.",
                    color = White,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "EXPLORE MODES  →",
                    color = White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "EXPLORE JAJ CHESS",
            color = Gold,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                "♞", "Play vs AI", "Coming soon",
                Modifier.weight(1f)
            ) {
                onFeature("Play vs AI")
            }

            FeatureCard(
                "♟", "Local Play", "Play together",
                Modifier.weight(1f)
            ) {
                onFeature("Local Play")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                "🎓", "Academy", "Learn chess",
                Modifier.weight(1f)
            ) {
                onFeature("Academy")
            }

            FeatureCard(
                "🧩", "Puzzles", "Solve challenges",
                Modifier.weight(1f)
            ) {
                onFeature("Puzzle Centre")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardColor),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    "YOUR CHESS JOURNEY",
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Every master was once a beginner.",
                    color = White,
                    fontSize = 15.sp
                )

                Text(
                    "Start your journey with JAJ Chess.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
@Composable
fun PlayScreen(
    onSelectMode: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "GAME CENTRE",
            color = Blue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Choose Your Battle",
            color = White,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your next chess adventure awaits.",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        FeaturedGameCard(
            icon = "🤖",
            title = "PLAY VS AI",
            description = "Offline chess engine opponent — planned.",
            badge = "COMING SOON"
        ) {
            onSelectMode("Play vs AI")
        }

        Spacer(modifier = Modifier.height(14.dp))

        FeaturedGameCard(
            icon = "🌐",
            title = "ONLINE MULTIPLAYER",
            description = "Online multiplayer — planned.",
            badge = "COMING SOON"
        ) {
            onSelectMode("Online Multiplayer")
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            "MORE GAME MODES",
            color = Gold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SmallGameCard(
                "♟",
                "Local\nMultiplayer",
                Modifier.weight(1f)
            ) {
                onSelectMode("Local Multiplayer")
            }

            SmallGameCard(
                "♜",
                "Chess960",
                Modifier.weight(1f)
            ) {
                onSelectMode("Chess960")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SmallGameCard(
            "♛",
            "Chess Variants",
            Modifier.fillMaxWidth()
        ) {
            onSelectMode("Chess Variants")
        }
    }
}

@Composable
fun FeaturedGameCard(
    icon: String,
    title: String,
    description: String,
    badge: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 35.sp)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    badge,
                    color = Blue,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    title,
                    color = White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    description,
                    color = Muted,
                    fontSize = 11.sp
                )
            }

            Text("→", color = Gold, fontSize = 25.sp)
        }
    }
}

@Composable
fun SmallGameCard(
    icon: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 27.sp)

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                title,
                color = White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
@Composable
fun FeatureCard(
    icon: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text(icon, fontSize = 27.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                title,
                color = White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                description,
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun CategoryDetails(
    title: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp)
    ) {
        Text(
            "← BACK",
            color = Blue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(modifier = Modifier.height(45.dp))

        Text("♞", color = Gold, fontSize = 55.sp)

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            title,
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "This feature is part of the JAJ Chess development journey.",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "COMING SOON",
            color = Gold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SimpleSection(
    title: String,
    subtitle: String,
    icon: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 55.sp)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            title,
            color = White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            subtitle,
            color = Muted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BottomNavigation(
    selectedTab: String,
    onSelect: (String) -> Unit
) {
    val tabs = listOf("Home", "Play", "Learn", "History", "Settings")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardColor)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEach { tab ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    when (tab) {
                        "Home" -> "⌂"
                        "Play" -> "♟"
                        "Learn" -> "▤"
                        "History" -> "◷"
                        else -> "⚙"
                    },
                    color = if (selectedTab == tab) Blue else Muted,
                    fontSize = 21.sp
                )

                Text(
                    tab,
                    color = if (selectedTab == tab) Blue else Muted,
                    fontSize = 10.sp,
                    fontWeight = if (selectedTab == tab) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}
