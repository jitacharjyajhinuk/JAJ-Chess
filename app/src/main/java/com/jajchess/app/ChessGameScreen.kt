package com.jajchess.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

private val ChessBackground = Color(0xFF101318)
private val ChessCard = Color(0xFF1B2029)
private val ChessBlue = Color(0xFF168BFF)
private val ChessGold = Color(0xFFE5BD70)
private val ChessText = Color(0xFFF4F6FA)
private val ChessMuted = Color(0xFF9AA4B2)
private val LightSquare = Color(0xFFE7E3D8)
private val DarkSquare = Color(0xFF66849A)
private val SelectedSquare = Color(0xFFDBB85D)
private val LegalSquare = Color(0xFF69B889)

private fun isDeadPosition(board: Board): Boolean {
    val whiteBishops = board.getBitboard(Piece.WHITE_BISHOP).countOneBits()
    val blackBishops = board.getBitboard(Piece.BLACK_BISHOP).countOneBits()
    val whiteKnights = board.getBitboard(Piece.WHITE_KNIGHT).countOneBits()
    val blackKnights = board.getBitboard(Piece.BLACK_KNIGHT).countOneBits()
    val whiteOther = board.getBitboard(Side.WHITE).countOneBits() - 1
    val blackOther = board.getBitboard(Side.BLACK).countOneBits() - 1
    val totalMinorPieces = whiteBishops + blackBishops + whiteKnights + blackKnights
    val totalOtherPieces = whiteOther + blackOther

    // No non-king pieces, or exactly one bishop/knight in total.
    if (totalOtherPieces == 0) return true
    if (totalOtherPieces == 1) return totalMinorPieces == 1

    // Two knights against a bare king cannot produce checkmate.
    if (totalOtherPieces == 2 &&
        ((whiteKnights == 2 && blackOther == 0) || (blackKnights == 2 && whiteOther == 0))
    ) return true

    // Bishops only, with every bishop confined to the same square colour.
    if (totalOtherPieces == 2 && whiteBishops + blackBishops == 2) {
        val bishopSquares = (0..63).map { Square.squareAt(it) }.filter {
            board.getPiece(it) == Piece.WHITE_BISHOP || board.getPiece(it) == Piece.BLACK_BISHOP
        }
        return bishopSquares.all { it.isLightSquare } || bishopSquares.all { !it.isLightSquare }
    }
    return false
}

private data class ChessGameState(
    val board: Board = Board(),
    val selected: Square? = null,
    val legalMoves: List<Move> = emptyList(),
    val lastMove: Move? = null,
    val moveStack: List<Move> = emptyList(),
    val moveHistory: List<String> = emptyList(),
    val promotionMoves: List<Move> = emptyList(),
    val drawClaimed: Boolean = false,
    val revision: Int = 0
)

@Composable
fun ChessGameScreen(onBack: () -> Unit) {
    var game by remember { mutableStateOf(ChessGameState()) }
    var showTestPositions by remember { mutableStateOf(false) }
    var showDrawClaimMoves by remember { mutableStateOf(false) }
    val board = game.board
    val legalMoves = board.legalMoves()
    // FIDE claimable draws must not end the game automatically.
    val isAutomaticDraw = board.isStaleMate || isDeadPosition(board) ||
        board.isRepetition(5) || board.halfMoveCounter >= 150
    val isFinished = board.isMated || isAutomaticDraw || game.drawClaimed
    val canClaimDraw = !isFinished && (board.isRepetition(3) || board.halfMoveCounter >= 100)
    // FIDE also allows a claim before a legal move that would create the third
    // repetition or complete 50 moves without a pawn move or capture.
    val claimByIntendedMoves = if (isFinished) emptyList() else legalMoves.filter { move ->
        val candidateBoard = board.clone()
        candidateBoard.doMove(move) && !candidateBoard.isMated &&
            !candidateBoard.isStaleMate && !isDeadPosition(candidateBoard) &&
            !candidateBoard.isRepetition(5) &&
            candidateBoard.halfMoveCounter < 150 &&
            (candidateBoard.isRepetition(3) || candidateBoard.halfMoveCounter >= 100)
    }
    val status = when {
        board.isMated -> if (board.sideToMove == Side.WHITE) "Checkmate — Black wins" else "Checkmate — White wins"
        game.drawClaimed -> "Draw — claimed by player"
        board.isStaleMate -> "Draw — Stalemate"
        isDeadPosition(board) -> "Draw — insufficient material"
        board.isRepetition(5) -> "Draw — fivefold repetition"
        board.halfMoveCounter >= 150 -> "Draw — 75-move rule"
        canClaimDraw -> "Draw may be claimed"
        board.isKingAttacked -> if (board.sideToMove == Side.WHITE) "White is in check" else "Black is in check"
        board.sideToMove == Side.WHITE -> "White to move"
        else -> "Black to move"
    }

    if (showDrawClaimMoves) {
        AlertDialog(
            onDismissRequest = { showDrawClaimMoves = false },
            containerColor = ChessCard,
            title = { Text("Claim draw by intended move", color = ChessGold) },
            text = { Text("Choose the legal move you declare. The move will not be played.", color = ChessText) },
            confirmButton = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    claimByIntendedMoves.forEach { move ->
                        val promotion = when (move.promotion) {
                            Piece.WHITE_QUEEN, Piece.BLACK_QUEEN -> " = Queen"
                            Piece.WHITE_ROOK, Piece.BLACK_ROOK -> " = Rook"
                            Piece.WHITE_BISHOP, Piece.BLACK_BISHOP -> " = Bishop"
                            Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT -> " = Knight"
                            else -> ""
                        }
                        Button(
                            onClick = {
                                game = game.copy(drawClaimed = true, selected = null, legalMoves = emptyList())
                                showDrawClaimMoves = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${move.from} → ${move.to}$promotion", color = Color.White)
                        }
                    }
                }
            }
        )
    }

    if (game.promotionMoves.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { game = game.copy(promotionMoves = emptyList()) },
            containerColor = ChessCard,
            title = { Text("Choose promotion", color = ChessGold) },
            text = { Text("Select the piece for your pawn.", color = ChessText) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    game.promotionMoves.forEach { move ->
                        val label = when (move.promotion) {
                            Piece.WHITE_QUEEN, Piece.BLACK_QUEEN -> "Queen"
                            Piece.WHITE_ROOK, Piece.BLACK_ROOK -> "Rook"
                            Piece.WHITE_BISHOP, Piece.BLACK_BISHOP -> "Bishop"
                            Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT -> "Knight"
                            else -> "Piece"
                        }
                        Button(
                            onClick = {
                                board.doMove(move)
                                game = game.copy(
                                    board = board,
                                    lastMove = move,
                                    moveStack = game.moveStack + move,
                                    moveHistory = game.moveHistory + "${move.from}–${move.to}=$label",
                                    promotionMoves = emptyList(),
                                    revision = game.revision + 1
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(label, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChessBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "← BACK",
                color = ChessBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onBack() }
            )
            Spacer(Modifier.weight(1f))
            Text("JAJ CHESS", color = ChessGold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Spacer(Modifier.height(14.dp))
        Text("LOCAL MULTIPLAYER", color = ChessBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(5.dp))
        Text("Your Chessboard", color = ChessText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = ChessCard),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(13.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(status, color = if (board.isKingAttacked || isFinished) ChessGold else ChessText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text("White pieces start at the bottom", color = ChessMuted, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, ChessGold, RoundedCornerShape(3.dp))
                .padding(2.dp)
        ) {
            for (rank in 7 downTo 0) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (file in 0..7) {
                        val square = Square.squareAt(rank * 8 + file)
                        val piece = board.getPiece(square)
                        val isSelected = game.selected == square
                        val isLegalTarget = game.legalMoves.any { it.to == square }
                        val isLastMove = game.lastMove?.from == square || game.lastMove?.to == square
                        val squareColor = when {
                            isSelected -> SelectedSquare
                            isLastMove -> if ((rank + file) % 2 == 0) Color(0xFFC5C18B) else Color(0xFF879C75)
                            (rank + file) % 2 == 0 -> LightSquare
                            else -> DarkSquare
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(squareColor)
                                .clickable {
                                    if (isFinished) return@clickable
                                    val selected = game.selected
                                    if (selected != null && game.legalMoves.any { it.to == square }) {
                                        val candidateMoves = game.legalMoves.filter { it.to == square }
                                        val promotionChoices = candidateMoves.filter { it.promotion != Piece.NONE }
                                        if (promotionChoices.isNotEmpty()) {
                                            game = game.copy(
                                                selected = null,
                                                legalMoves = emptyList(),
                                                promotionMoves = promotionChoices
                                            )
                                        } else {
                                            val chosenMove = candidateMoves.first()
                                            board.doMove(chosenMove)
                                            game = game.copy(
                                                board = board,
                                                selected = null,
                                                legalMoves = emptyList(),
                                                lastMove = chosenMove,
                                                moveStack = game.moveStack + chosenMove,
                                                moveHistory = game.moveHistory + "${chosenMove.from}–${chosenMove.to}",
                                                revision = game.revision + 1
                                            )
                                        }
                                    } else if (piece != Piece.NONE && piece.pieceSide == board.sideToMove) {
                                        val fromMoves = legalMoves.filter { it.from == square }
                                        game = game.copy(
                                            selected = if (fromMoves.isEmpty()) null else square,
                                            legalMoves = fromMoves
                                        )
                                    } else {
                                        game = game.copy(selected = null, legalMoves = emptyList())
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLegalTarget && piece == Piece.NONE) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .background(LegalSquare, RoundedCornerShape(50))
                                )
                            }
                            if (isLegalTarget && piece != Piece.NONE) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                        .border(3.dp, LegalSquare, RoundedCornerShape(50))
                                )
                            }
                            if (piece != Piece.NONE) {
                                Text(
                                    piece.fanSymbol,
                                    color = if (piece.pieceSide == Side.WHITE) Color(0xFFFFFEF8) else Color(0xFF171A20),
                                    fontSize = 29.sp,
                                    lineHeight = 32.sp
                                )
                            }
                            if (file == 0) {
                                Text(
                                    (rank + 1).toString(),
                                    modifier = Modifier.align(Alignment.TopStart).padding(2.dp),
                                    color = if ((rank + file) % 2 == 0) DarkSquare else LightSquare,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (rank == 0) {
                                Text(
                                    ('a' + file).toString(),
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp),
                                    color = if ((rank + file) % 2 == 0) DarkSquare else LightSquare,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (game.moveHistory.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ChessCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("MOVE HISTORY", color = ChessGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    game.moveHistory.chunked(2).forEachIndexed { index, pair ->
                        Text(
                            "${index + 1}. " + pair.joinToString("    "),
                            color = ChessText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (claimByIntendedMoves.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { showDrawClaimMoves = true },
                colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Claim Draw by Intended Move", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (canClaimDraw) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { game = game.copy(drawClaimed = true, selected = null, legalMoves = emptyList()) },
                colors = ButtonDefaults.buttonColors(containerColor = ChessGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Claim Draw", color = ChessBackground, fontWeight = FontWeight.Bold)
            }
        }

        if (isFinished) {
            Spacer(Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = ChessCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("GAME OVER", color = ChessGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        when {
                            board.isMated -> if (board.sideToMove == Side.WHITE) "Black wins!" else "White wins!"
                            game.drawClaimed -> "Draw claimed."
                            board.isStaleMate -> "Draw by stalemate."
                            board.isInsufficientMaterial -> "Draw by insufficient material."
                            board.isRepetition(5) -> "Draw by fivefold repetition."
                            board.halfMoveCounter >= 150 -> "Draw by the 75-move rule."
                            else -> "The game is drawn."
                        },
                        color = ChessText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { game = ChessGameState() },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Play Again", color = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { showTestPositions = !showTestPositions },
            colors = ButtonDefaults.buttonColors(containerColor = ChessCard),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (showTestPositions) "Hide Test Positions" else "Developer Test Positions", color = ChessGold)
        }
        if (showTestPositions) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ChessCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Temporary rule-testing tools", color = ChessGold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Load a prepared position to check game-ending rules.", color = ChessMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("7k/5K2/6Q1/8/8/8/8/8 b - - 0 1")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Stalemate Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("4k2r/8/8/8/8/8/8/R3K3 w - - 100 51")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load 50-Move Claim Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Insufficient Material Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("4k3/8/8/8/8/8/8/1N2K1N1 w - - 0 1")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Two Knights vs King Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("5b1k/8/8/8/8/8/8/2B1K3 w - - 0 1")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Same-Colour Bishops Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("7k/5b2/8/8/8/8/8/2B1K3 w - - 0 1")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Opposite-Colour Bishops Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("4k1n1/8/8/8/8/8/8/2B1K3 w - - 0 1")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Bishop vs Knight Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            val repetitionMoves = listOf(
                                "Nf3", "Nf6", "Ng1", "Ng8",
                                "Nf3", "Nf6", "Ng1", "Ng8"
                            )
                            repetitionMoves.forEach { testBoard.doMove(it) }
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Threefold Repetition Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("4k2r/8/8/8/8/8/8/R3K3 w - - 99 51")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Intended 50-Move Claim Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("4k2r/8/8/8/8/8/8/R3K3 w - - 150 76")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load 75-Move Automatic Draw Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            testBoard.loadFromFen("7k/6Q1/6K1/8/8/8/8/8 b - - 150 76")
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Checkmate-at-75-Move Test", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val testBoard = Board()
                            val repetitionMoves = listOf(
                                "Nf3", "Nf6", "Ng1", "Ng8",
                                "Nf3", "Nf6", "Ng1", "Ng8",
                                "Nf3", "Nf6", "Ng1", "Ng8",
                                "Nf3", "Nf6", "Ng1", "Ng8"
                            )
                            repetitionMoves.forEach { testBoard.doMove(it) }
                            game = ChessGameState(board = testBoard)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Load Fivefold Repetition Test", color = Color.White)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { game = ChessGameState() },
                colors = ButtonDefaults.buttonColors(containerColor = ChessBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("New Game", color = Color.White)
            }
            Button(
                onClick = {
                    if (game.moveStack.isNotEmpty() && board.backup.isNotEmpty()) {
                        board.undoMove()
                        val remainingStack = game.moveStack.dropLast(1)
                        game = game.copy(
                            board = board,
                            selected = null,
                            legalMoves = emptyList(),
                            lastMove = remainingStack.lastOrNull(),
                            moveStack = remainingStack,
                            moveHistory = game.moveHistory.dropLast(1),
                            promotionMoves = emptyList(),
                            revision = game.revision + 1
                        )
                    }
                },
                enabled = game.moveStack.isNotEmpty() && board.backup.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = ChessCard),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Undo", color = ChessText)
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "Tap a piece, then tap a highlighted destination. Special moves and promotion are handled by the chess rules library.",
            color = ChessMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(18.dp))
    }
}
