package com.jajchess.app

import com.github.bhlangonijr.chesslib.Board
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
}
