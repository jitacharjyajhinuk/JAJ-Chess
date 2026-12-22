package com.jajchess.app

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessRulesTest {
    private fun board(fen: String): Board = Board().apply { loadFromFen(fen) }

    @Test
    fun bareKingsAreDeadPosition() {
        assertTrue(isDeadPosition(board("4k3/8/8/8/8/8/8/4K3 w - - 0 1")))
    }

    @Test
    fun loneBishopOrKnightIsDeadPosition() {
        assertTrue(isDeadPosition(board("4k3/8/8/8/8/8/8/2B1K3 w - - 0 1")))
        assertTrue(isDeadPosition(board("4k3/8/8/8/8/8/8/2N1K3 w - - 0 1")))
    }

    @Test
    fun twoKnightsAgainstBareKingAreNotAutomaticallyDead() {
        assertFalse(isDeadPosition(board("4k3/8/8/8/8/8/8/1N2K1N1 w - - 0 1")))
    }

    @Test
    fun bishopsOnSameSquareColourAreDeadPosition() {
        assertTrue(isDeadPosition(board("5b1k/8/8/8/8/8/8/2B1K3 w - - 0 1")))
    }

    @Test
    fun bishopsOnOppositeSquareColoursAreNotAutomaticallyDead() {
        assertFalse(isDeadPosition(board("7k/5b2/8/8/8/8/8/2B1K3 w - - 0 1")))
    }

    @Test
    fun bishopVersusKnightIsNotAutomaticallyDead() {
        assertFalse(isDeadPosition(board("4k1n1/8/8/8/8/8/8/2B1K3 w - - 0 1")))
    }

    @Test
    fun clonedBoardPreservesHistoryForIntendedThreefoldClaim() {
        val position = Board()
        listOf("Nf3", "Nf6", "Ng1", "Ng8", "Nf3", "Nf6", "Ng1")
            .forEach { assertTrue(position.doMove(it)) }

        val candidate = position.clone()
        assertTrue(candidate.doMove("Ng8"))
        assertTrue(candidate.isRepetition(3))
        assertFalse(position.isRepetition(3))
    }

    @Test
    fun intendedQuietMoveCanCompleteFiftyMoveClaim() {
        val position = board("4k2r/8/8/8/8/8/8/R3K3 w - - 99 51")
        val candidate = position.clone()

        assertTrue(candidate.doMove("Ra2"))
        assertTrue(candidate.halfMoveCounter >= 100)
        assertTrue(position.halfMoveCounter == 99)
    }

    @Test
    fun checkmateTakesPriorityAtSeventyFiveMoveThreshold() {
        val position = board("7k/6Q1/6K1/8/8/8/8/8 b - - 150 76")
        assertTrue(position.isMated)
        assertTrue(position.halfMoveCounter >= 150)
    }

    @Test
    fun standardStartingPositionHasTwentyLegalMoves() {
        assertTrue(Board().legalMoves().size == 20)
    }

    @Test
    fun kingsideCastlingMovesBothKingAndRook() {
        val position = board("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")

        assertTrue(position.doMove("O-O"))
        assertTrue(position.getPiece(Square.G1) == Piece.WHITE_KING)
        assertTrue(position.getPiece(Square.F1) == Piece.WHITE_ROOK)
        assertTrue(position.getPiece(Square.E1) == Piece.NONE)
        assertTrue(position.getPiece(Square.H1) == Piece.NONE)
    }

    @Test
    fun enPassantCapturesThePassedPawn() {
        val position = board("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")

        assertTrue(position.doMove("exd6"))
        assertTrue(position.getPiece(Square.D6) == Piece.WHITE_PAWN)
        assertTrue(position.getPiece(Square.D5) == Piece.NONE)
        assertTrue(position.getPiece(Square.E5) == Piece.NONE)
    }

    @Test
    fun pawnPromotionOffersAllFourPieceChoices() {
        val position = board("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val promotionMoves = position.legalMoves().filter {
            it.from == Square.A7 && it.to == Square.A8 && it.promotion != Piece.NONE
        }

        assertTrue(promotionMoves.size == 4)
    }

    @Test
    fun foolsMateIsRecognisedAsCheckmate() {
        val position = Board()
        listOf("f3", "e5", "g4", "Qh4").forEach {
            assertTrue(position.doMove(it))
        }

        assertTrue(position.isMated)
    }

    @Test
    fun stalemateFenIsRecognised() {
        val position = board("7k/5K2/6Q1/8/8/8/8/8 b - - 0 1")

        assertTrue(position.isStaleMate)
        assertTrue(position.legalMoves().isEmpty())
    }

    @Test
    fun queensideCastlingMovesBothKingAndRook() {
        val position = board("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertTrue(position.doMove("O-O-O"))
        assertTrue(position.getPiece(Square.C1) == Piece.WHITE_KING)
        assertTrue(position.getPiece(Square.D1) == Piece.WHITE_ROOK)
        assertTrue(position.getPiece(Square.E1) == Piece.NONE)
        assertTrue(position.getPiece(Square.A1) == Piece.NONE)
    }

    @Test
    fun blackKingsideCastlingMovesBothKingAndRook() {
        val position = board("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1")
        assertTrue(position.doMove("O-O"))
        assertTrue(position.getPiece(Square.G8) == Piece.BLACK_KING)
        assertTrue(position.getPiece(Square.F8) == Piece.BLACK_ROOK)
        assertTrue(position.getPiece(Square.E8) == Piece.NONE)
        assertTrue(position.getPiece(Square.H8) == Piece.NONE)
    }

    @Test
    fun pawnCapturePromotionOffersAllFourPieceChoices() {
        val position = board("1r2k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val promotionMoves = position.legalMoves().filter {
            it.from == Square.A7 && it.to == Square.B8 && it.promotion != Piece.NONE
        }
        assertTrue(promotionMoves.size == 4)
    }

    @Test
    fun blackQueensideCastlingMovesBothKingAndRook() {
        val board = Board()
        board.loadFromFen("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1")

        assertTrue(board.doMove("O-O-O"))
        assertEquals(Piece.BLACK_KING, board.getPiece(Square.C8))
        assertEquals(Piece.BLACK_ROOK, board.getPiece(Square.D8))
        assertEquals(Piece.NONE, board.getPiece(Square.E8))
        assertEquals(Piece.NONE, board.getPiece(Square.A8))
    }

    @Test
    fun pawnMoveResetsFiftyMoveCounter() {
        val board = Board()
        board.loadFromFen("4k3/8/8/8/8/8/P7/4K3 w - - 99 50")

        assertTrue(board.doMove("a3"))
        assertEquals(0, board.halfMoveCounter)
    }

    @Test
    fun castlingThroughAttackedSquareIsNotLegal() {
        val position = Board()
        position.loadFromFen("k4r2/8/8/8/8/8/8/4K2R w K - 0 1")

        val illegalCastle = position.legalMoves().any {
            it.from == Square.E1 && it.to == Square.G1
        }
        assertFalse(illegalCastle)
    }

    @Test
    fun enPassantThatExposesOwnKingIsNotLegal() {
        val position = Board()
        position.loadFromFen("k7/8/8/4KPpr/8/8/8/8 w - g6 0 1")

        val illegalEnPassant = position.legalMoves().any {
            it.from == Square.F5 && it.to == Square.G6
        }
        assertFalse(illegalEnPassant)
    }

    @Test
    fun undoCastlingRestoresKingRookAndCastlingRights() {
        val position = board("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")

        assertTrue(position.doMove("O-O"))
        position.undoMove()

        assertEquals(Piece.WHITE_KING, position.getPiece(Square.E1))
        assertEquals(Piece.WHITE_ROOK, position.getPiece(Square.H1))
        assertEquals(Piece.NONE, position.getPiece(Square.F1))
        assertEquals(Piece.NONE, position.getPiece(Square.G1))
        assertTrue(position.legalMoves().any { it.from == Square.E1 && it.to == Square.G1 })
    }

    @Test
    fun undoEnPassantRestoresBothPawns() {
        val position = board("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")

        assertTrue(position.doMove("exd6"))
        position.undoMove()

        assertEquals(Piece.WHITE_PAWN, position.getPiece(Square.E5))
        assertEquals(Piece.BLACK_PAWN, position.getPiece(Square.D5))
        assertEquals(Piece.NONE, position.getPiece(Square.D6))
    }

    @Test
    fun undoPromotionRestoresOriginalPawn() {
        val position = board("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val promotion = position.legalMoves().first {
            it.from == Square.A7 && it.to == Square.A8 && it.promotion == Piece.WHITE_KNIGHT
        }

        assertTrue(position.doMove(promotion))
        assertEquals(Piece.WHITE_KNIGHT, position.getPiece(Square.A8))
        position.undoMove()

        assertEquals(Piece.WHITE_PAWN, position.getPiece(Square.A7))
        assertEquals(Piece.NONE, position.getPiece(Square.A8))
    }

    @Test
    fun undoCaptureRestoresCapturedPieceAndHalfMoveCounter() {
        val position = board("4k3/8/8/8/8/8/r7/R3K3 w - - 37 20")
        val capture = position.legalMoves().first {
            it.from == Square.A1 && it.to == Square.A2
        }

        assertTrue(position.doMove(capture))
        assertEquals(Piece.WHITE_ROOK, position.getPiece(Square.A2))
        assertEquals(Piece.NONE, position.getPiece(Square.A1))
        assertEquals(0, position.halfMoveCounter)

        position.undoMove()

        assertEquals(Piece.WHITE_ROOK, position.getPiece(Square.A1))
        assertEquals(Piece.BLACK_ROOK, position.getPiece(Square.A2))
        assertEquals(37, position.halfMoveCounter)
    }

    @Test
    fun undoCheckmateRestoresPlayablePosition() {
        val position = Board()
        listOf("f3", "e5", "g4", "Qh4").forEach {
            assertTrue(position.doMove(it))
        }
        assertTrue(position.isMated)

        position.undoMove()

        assertFalse(position.isMated)
        assertEquals(Piece.BLACK_QUEEN, position.getPiece(Square.D8))
        assertEquals(Piece.NONE, position.getPiece(Square.H4))
        assertTrue(position.legalMoves().isNotEmpty())
    }

    @Test
    fun undoBlackPromotionRestoresOriginalPawn() {
        val position = board("4k3/8/8/8/8/8/p7/4K3 b - - 0 1")
        val promotion = position.legalMoves().first {
            it.from == Square.A2 && it.to == Square.A1 && it.promotion == Piece.BLACK_KNIGHT
        }

        assertTrue(position.doMove(promotion))
        assertEquals(Piece.BLACK_KNIGHT, position.getPiece(Square.A1))
        position.undoMove()

        assertEquals(Piece.BLACK_PAWN, position.getPiece(Square.A2))
        assertEquals(Piece.NONE, position.getPiece(Square.A1))
        assertEquals(Side.BLACK, position.sideToMove)
    }

    @Test
    fun undoDoublePawnMoveRestoresEnPassantOpportunityAndTurn() {
        val position = Board()

        assertTrue(position.doMove("e4"))
        assertEquals(Square.E3, position.enPassantTarget)
        position.undoMove()

        assertEquals(Piece.WHITE_PAWN, position.getPiece(Square.E2))
        assertEquals(Piece.NONE, position.getPiece(Square.E4))
        assertEquals(Side.WHITE, position.sideToMove)
        assertTrue(position.legalMoves().any {
            it.from == Square.E2 && it.to == Square.E4
        })
    }
}
