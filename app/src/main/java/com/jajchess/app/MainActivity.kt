package com.jajchess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip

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

    var selectedSquare by remember {
        mutableStateOf<Pair<Int, Int>?>(null)
    }

    val pieces = listOf(
        listOf("♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"),
        List(8) { "♟" },
        List(8) { "" },
        List(8) { "" },
        List(8) { "" },
        List(8) { "" },
        List(8) { "♙" },
        listOf("♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖")
    )

    val darkBackground = Color(0xFF101318)
    val gold = Color(0xFFD6B56D)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = darkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "JAJ CHESS",
                    color = gold,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "YOUR CHESS. YOUR WAY.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    letterSpacing = 3.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "YOUR GAME",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Choose a square to explore the board",
                    color = Color.Gray,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    for (row in 0..7) {
                        Row(
                            modifier = Modifier.weight(1f)
                        ) {
                            for (col in 0..7) {

                                val isLight = (row + col) % 2 == 0
                                val isSelected =
                                    selectedSquare == Pair(row, col)

                                val squareColor = when {
                                    isSelected -> gold
                                    isLight -> Color(0xFFE8DCC4)
                                    else -> Color(0xFF77966B)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(squareColor)
                                        .clickable {
                                            selectedSquare = Pair(row, col)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {

                                    val piece = pieces[row][col]

                                    Text(
                                        text = piece,
                                        fontSize = 29.sp,
                                        color = if (row < 2) {
                                            Color(0xFF202020)
                                        } else {
                                            Color.White
                                        },
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = {
                        selectedSquare = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = gold,
                        contentColor = darkBackground
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "NEW GAME",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        selectedSquare = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "PLAY VS AI",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "JAJ CHESS  •  VERSION 1.0",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}
