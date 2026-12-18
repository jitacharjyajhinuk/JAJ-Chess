package com.jajchess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
                    containerColor = SurfaceDark,
                    contentColor = White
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
                                Text(
                                    tab.first,
                                    fontSize = 22.sp
                                )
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
                    modifier = Modifier.padding(padding),
                    onPlay = { selectedTab = 1 }
                )

                1 -> SimpleSection(
                    "Choose Your Game",
                    "Select how you want to play.",
                    listOf(
                        "Play vs AI",
                        "Local Multiplayer",
                        "Online Multiplayer",
                        "Chess960",
                        "Chess Variants"
                    ),
                    Modifier.padding(padding)
                )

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

        Spacer(modifier = Modifier.height(22.dp))

        // Header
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
                Text(
                    "♞",
                    color = Gold,
                    fontSize = 29.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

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

            Text(
                "●",
                color = Gold,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Welcome
        Text(
            "WELCOME BACK",
            color = Blue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            "Ready to make\nyour next move?",
            color = White,
            fontSize = 29.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Your next chess adventure starts here.",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Main Play Card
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
                Text(
                    "♟",
                    color = Gold,
                    fontSize = 40.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "PLAY CHESS",
                    color = White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    "Challenge yourself. Every move matters.",
                    color = Color(0xFFB6C5D8),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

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

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("QUICK ACCESS", "Explore JAJ Chess")

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                "♞",
                "Play vs AI",
                "Challenge AI",
                Modifier.weight(1f),
                onPlay
            )

            FeatureCard(
                "♙",
                "Local Play",
                "Play with friends",
                Modifier.weight(1f),
                onPlay
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                "♔",
                "Academy",
                "Learn chess",
                Modifier.weight(1f)
            ) {}

            FeatureCard(
                "✦",
                "Puzzles",
                "Train your mind",
                Modifier.weight(1f)
            ) {}
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("YOUR JOURNEY", "Track your progress")

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "♟",
                    color = Gold,
                    fontSize = 32.sp
                )

                Spacer(modifier = Modifier.width(15.dp))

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

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            "JAJ CHESS  •  YOUR CHESS. YOUR WORLD.",
            color = Muted,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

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
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            subtitle,
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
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
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Text(
                icon,
                color = Blue,
                fontSize = 29.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                title,
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                description,
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun SimpleSection(
    title: String,
    subtitle: String,
    items: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(25.dp))

        Text(
            title,
            color = White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            subtitle,
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        items.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item,
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "›",
                        color = Blue,
                        fontSize = 25.sp
                    )
                }
            }
        }
    }
}
