package com.example.chess.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BoardTest {

    @Test
    void startingPosition_placesWhitePawnsOnRow1() {
        Board board = new Board();
        board.setupStartingPosition();

        for (int col = 0; col < 8; col++) {
            Piece piece = board.getPiece(1, col);
            assertEquals(PieceType.PAWN, piece.type());
            assertEquals(Color.WHITE, piece.color());
        }
    }

    @Test
    void startingPosition_placesBlackPawnsOnRow6() {
        Board board = new Board();
        board.setupStartingPosition();

        for (int col = 0; col < 8; col++) {
            Piece piece = board.getPiece(6, col);
            assertEquals(PieceType.PAWN, piece.type());
            assertEquals(Color.BLACK, piece.color());
        }
    }

    @Test
    void startingPosition_placesBackRankInCorrectOrder() {
        Board board = new Board();
        board.setupStartingPosition();

        PieceType[] expectedOrder = {
                PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
                PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };

        for (int col = 0; col < 8; col++) {
            assertEquals(expectedOrder[col], board.getPiece(0, col).type());
            assertEquals(Color.WHITE, board.getPiece(0, col).color());

            assertEquals(expectedOrder[col], board.getPiece(7, col).type());
            assertEquals(Color.BLACK, board.getPiece(7, col).color());
        }
    }

    @Test
    void startingPosition_middleRowsAreEmpty() {
        Board board = new Board();
        board.setupStartingPosition();

        for (int row = 2; row <= 5; row++) {
            for (int col = 0; col < 8; col++) {
                assertNull(board.getPiece(row, col));
            }
        }
    }
}
