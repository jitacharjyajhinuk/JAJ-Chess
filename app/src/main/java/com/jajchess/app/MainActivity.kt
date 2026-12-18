package com.jajchess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF101318)
private val SurfaceDark = Color(0xFF191F29)
private val Blue = Color(0xFF168BFF)
private val Gold = Color(0xFFE5BD70)
private val Muted = Color(0xFF929BAA)
private val White = Color(0xFFF4F6FA)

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
    var selectedTab by remember { mutableIntStateOf(0) }

    MaterialTheme {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceDark
                ) {
                    val tabs = listOf(
                        "⌂" to "Home",
                        "♟" to "Play",
                        "♔" to "Learn",
                        "▤" to "History",
                        "⚙" to "Settings"
                    )

                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Text(tab.first, fontSize = 22.sp)
                            },
                            label = {
                                Text(tab.second, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Blue,
                                selectedTextColor = Blue,
                                indicatorColor = Blue.copy(alpha = 0.12f),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->

            when (selectedTab) {
                0 -> HomeScreen(
                    Modifier.padding(padding),
                    onPlay = { selectedTab = 1 }
                )

                1 -> PlayScreen(Modifier.padding(padding))

                2 -> SimpleSection(
                    "JAJ Chess Academy",
                    "Learn, practise and improve.",
                    listOf(
                        "Beginner Lessons",
                        "Intermediate Lessons",
                        "Advanced Lessons",
                        "Chess Tactics",
                        "Endgame Training"
                    ),
                    Modifier.padding(padding)
                )

                3 -> SimpleSection(
                    "Game History",
                    "Your previous games will appear here.",
                    listOf("No games played yet"),
                    Modifier.padding(padding)
                )

                else -> SimpleSection(
                    "Settings",
                    "Customise your chess experience.",
                    listOf(
                        "App Appearance",
                        "Chessboard Themes",
                        "Chess Piece Designs",
                        "Sound Settings",
                        "Animation Settings",
                        "Player Profile"
                    ),
                    Modifier.padding(padding)
                )
            }
        }
    }
}

// HOME SCREEN

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onPlay: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        Blue.copy(alpha = 0.15f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("♞", color = Gold, fontSize = 29.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "JAJ CHESS",
                    color = White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Text(
                    "YOUR CHESS. YOUR WORLD.",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp
                )
            }

            Text("●", color = Gold, fontSize = 22.sp)
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "WELCOME BACK",
            color = Blue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(7.dp))

        Text(
            "Ready to make\nyour next move?",
            color = White,
            fontSize = 29.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Your next chess adventure starts here.",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPlay() },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF142B43)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Text("♟", color = Gold, fontSize = 40.sp)

                Spacer(Modifier.height(12.dp))

                Text(
                    "PLAY CHESS",
                    color = White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "Challenge yourself. Every move matters.",
                    color = Color(0xFFB6C5D8),
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        "CHOOSE GAME MODE  →",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        SectionTitle("QUICK ACCESS", "Explore JAJ Chess")

        Spacer(Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                "♞", "Play vs AI", "Challenge AI",
                Modifier.weight(1f), onPlay
            )

            FeatureCard(
                "♙", "Local Play", "Play with friends",
                Modifier.weight(1f), onPlay
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                "♔", "Academy", "Learn chess",
                Modifier.weight(1f), {}
            )

            FeatureCard(
                "✦", "Puzzles", "Train your mind",
                Modifier.weight(1f), {}
            )
        }

        Spacer(Modifier.height(28.dp))

        SectionTitle("YOUR JOURNEY", "Track your progress")

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("♟", color = Gold, fontSize = 32.sp)

                Spacer(Modifier.width(15.dp))

                Column {
                    Text(
                        "Your chess journey begins",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Play your first game to start tracking progress.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "JAJ CHESS  •  YOUR CHESS. YOUR WORLD.",
            color = Muted,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(20.dp))
    }
}

// PLAY SCREEN

@Composable
fun PlayScreen(modifier: Modifier = Modifier) {

    var selectedCategory by remember {
        mutableStateOf<String?>(null)
    }

    val categories = listOf(
        Triple("♞", "Play vs AI", "Challenge computer opponents."),
        Triple("🌐", "Online Multiplayer", "Play against people worldwide."),
        Triple("♙", "Local Multiplayer", "Play with someone beside you."),
        Triple("🎲", "Chess960", "Discover Fischer Random Chess."),
        Triple("♔", "Chess Variants", "Explore different chess rules.")
    )

    if (selectedCategory != null) {
        CategoryDetails(
            category = selectedCategory!!,
            onBack = { selectedCategory = null },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(26.dp))

        Text(
            "JAJ CHESS",
            color = Gold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Choose Your Game",
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            "Every great chess journey begins with a move.",
            color = Muted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(27.dp))

        Text(
            "FEATURED MODES",
            color = Blue,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(Modifier.height(13.dp))

        FeaturedGameCard(
            icon = "♞",
            title = "PLAY VS AI",
            description = "Challenge intelligent computer opponents.",
            badge = "OFFLINE READY",
            onClick = { selectedCategory = "Play vs AI" }
        )

        Spacer(Modifier.height(13.dp))

        FeaturedGameCard(
            icon = "🌐",
            title = "ONLINE MULTIPLAYER",
            description = "Challenge chess players around the world.",
            badge = "ONLINE",
            onClick = { selectedCategory = "Online Multiplayer" }
        )

        Spacer(Modifier.height(29.dp))

        Text(
            "MORE WAYS TO PLAY",
            color = Gold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(Modifier.height(13.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            SmallGameCard(
                "♙",
                "Local Play",
                "Two players",
                Modifier.weight(1f)
            ) {
                selectedCategory = "Local Multiplayer"
            }

            SmallGameCard(
                "🎲",
                "Chess960",
                "Random setup",
                Modifier.weight(1f)
            ) {
                selectedCategory = "Chess960"
            }
        }

        Spacer(Modifier.height(12.dp))

        SmallGameCard(
            "♔",
            "Chess Variants",
            "Discover different ways to play",
            Modifier.fillMaxWidth()
        ) {
            selectedCategory = "Chess Variants"
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "MORE MODES AND EXPERIENCES COMING SOON",
            color = Muted,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(25.dp))
    }
}

// FEATURED GAME CARD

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
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF192B40)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(icon, fontSize = 37.sp, color = Gold)

                Spacer(Modifier.weight(1f))

                Text(
                    badge,
                    color = Blue,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(15.dp))

            Text(
                title,
                color = White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                description,
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(17.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "EXPLORE MODE",
                    color = Blue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.width(8.dp))

                Text("→", color = Blue, fontSize = 18.sp)
            }
        }
    }
}

// SMALL GAME CARD

@Composable
fun SmallGameCard(
    icon: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Text(icon, color = Gold, fontSize = 29.sp)

            Spacer(Modifier.height(11.dp))

            Text(
                title,
                color = White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                description,
                color = Muted,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "EXPLORE →",
                color = Blue,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// CATEGORY DETAILS

@Composable
fun CategoryDetails(
    category: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            "← BACK",
            color = Blue,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(Modifier.height(35.dp))

        Text(
            "JAJ CHESS",
            color = Gold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            category,
            color = White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Configure your chess experience.",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    "GAME CONFIGURATION",
                    color = Blue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    "This game mode is being developed.",
                    color = White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Its settings and gameplay will be added in the next development stages.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "JAJ CHESS  •  YOUR CHESS. YOUR WORLD.",
            color = Muted,
            fontSize = 9.sp
        )
    }
}

// REUSABLE HOME COMPONENTS

@Composable
fun SectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            title,
            color = Gold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
