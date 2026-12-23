package com.example.chess.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class BoardFenTest {

    @Test
    void startingPositionFen_matchesSetupStartingPosition() {
        Board fromFen = new Board();
        fromFen.setupFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        Board fromSetup = new Board();
        fromSetup.setupStartingPosition();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Square sq = new Square(row, col);
                assertEquals(fromSetup.getPiece(sq), fromFen.getPiece(sq),
                        "Mismatch at row=" + row + " col=" + col);
            }
        }
        assertEquals(Color.WHITE, fromFen.getSideToMove());
    }

    @Test
    void fen_setsBlackToMove() {
        Board board = new Board();
        board.setupFromFen("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");

        assertEquals(Color.BLACK, board.getSideToMove());
    }

    @Test
    void fen_midGamePosition_correctPiecePlacement() {
        // After 1.e4 e5 2.Nf3
        Board board = new Board();
        board.setupFromFen("rnbqkb1r/pppp1ppp/5n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3");

        // White knight on f3 (row=2, col=5)
        Piece whiteKnight = board.getPiece(new Square(2, 5));
        assertNotNull(whiteKnight);
        assertEquals(PieceType.KNIGHT, whiteKnight.type());
        assertEquals(Color.WHITE, whiteKnight.color());

        // Black knight on f6 (row=5, col=5)
        Piece blackKnight = board.getPiece(new Square(5, 5));
        assertNotNull(blackKnight);
        assertEquals(PieceType.KNIGHT, blackKnight.type());
        assertEquals(Color.BLACK, blackKnight.color());

        // e2 pawn moved — square empty
        assertNull(board.getPiece(new Square(1, 4)));

        // e4 has white pawn
        Piece e4Pawn = board.getPiece(new Square(3, 4));
        assertNotNull(e4Pawn);
        assertEquals(PieceType.PAWN, e4Pawn.type());
    }

    @Test
    void fen_tooShort_isIgnoredSilently() {
        Board board = new Board();
        board.setupFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR"); // missing side-to-move

        // Board should remain empty (clearBoard was called but sideToMove fallback to WHITE)
        assertEquals(Color.WHITE, board.getSideToMove());
    }
}
