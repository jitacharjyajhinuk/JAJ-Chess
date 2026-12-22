package com.jajchess.app

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square

/**
 * Conservative checks for common FIDE dead-position cases.
 *
 * This recognises bare kings, a single bishop/knight, and two bishops
 * confined to the same square colour. It intentionally does not claim
 * to solve every possible dead position.
 */
internal fun isDeadPosition(board: Board): Boolean {
    val whiteBishops = board.getBitboard(Piece.WHITE_BISHOP).countOneBits()
    val blackBishops = board.getBitboard(Piece.BLACK_BISHOP).countOneBits()
    val whiteKnights = board.getBitboard(Piece.WHITE_KNIGHT).countOneBits()
    val blackKnights = board.getBitboard(Piece.BLACK_KNIGHT).countOneBits()
    val whiteOther = board.getBitboard(Side.WHITE).countOneBits() - 1
    val blackOther = board.getBitboard(Side.BLACK).countOneBits() - 1
    val totalMinorPieces = whiteBishops + blackBishops + whiteKnights + blackKnights
    val totalOtherPieces = whiteOther + blackOther

    if (totalOtherPieces == 0) return true
    if (totalOtherPieces == 1) return totalMinorPieces == 1

    // Two knights versus a bare king is not automatically a dead position.
    if (totalOtherPieces == 2 && whiteBishops + blackBishops == 2) {
        val bishopSquares = (0..63).map { Square.squareAt(it) }.filter {
            board.getPiece(it) == Piece.WHITE_BISHOP || board.getPiece(it) == Piece.BLACK_BISHOP
        }
        return bishopSquares.all { it.isLightSquare } || bishopSquares.all { !it.isLightSquare }
    }
    return false
}
