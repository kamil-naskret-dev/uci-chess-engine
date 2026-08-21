package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveExecutorTest {

    private final MoveExecutor executor = new MoveExecutor();

    @Test
    void legalMove_relocatesPiece_andSwitchesSideToMove() {
        Board board = new Board();
        Square from = new Square(1, 4);
        Square to = new Square(3, 4);
        board.setPiece(from, new Piece(PieceType.PAWN, Color.WHITE));

        boolean applied = executor.applyMove(board, new Move(from, to));

        assertTrue(applied);
        assertNull(board.getPiece(from));
        assertEquals(PieceType.PAWN, board.getPiece(to).type());
        assertEquals(Color.BLACK, board.getSideToMove());
    }

    @Test
    void legalMove_capturesEnemyPiece() {
        Board board = new Board();
        Square from = new Square(3, 3);
        Square to = new Square(3, 6);
        board.setPiece(from, new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(to, new Piece(PieceType.PAWN, Color.BLACK));

        boolean applied = executor.applyMove(board, new Move(from, to));

        assertTrue(applied);
        assertEquals(PieceType.ROOK, board.getPiece(to).type());
        assertEquals(Color.WHITE, board.getPiece(to).color());
    }

    @Test
    void illegalMove_notInPseudoLegalMoves_isRejected_boardUnchanged() {
        Board board = new Board();
        Square from = new Square(0, 0);
        Square to = new Square(5, 5); // rook cannot move diagonally
        board.setPiece(from, new Piece(PieceType.ROOK, Color.WHITE));

        boolean applied = executor.applyMove(board, new Move(from, to));

        assertFalse(applied);
        assertNull(board.getPiece(to));
        assertEquals(PieceType.ROOK, board.getPiece(from).type());
        assertEquals(Color.WHITE, board.getSideToMove());
    }

    @Test
    void move_whenNotThatColorsTurn_isRejected() {
        Board board = new Board();
        Square from = new Square(6, 4);
        Square to = new Square(4, 4);
        board.setPiece(from, new Piece(PieceType.PAWN, Color.BLACK));
        // board.getSideToMove() is WHITE by default, but this is a black piece

        boolean applied = executor.applyMove(board, new Move(from, to));

        assertFalse(applied);
        assertNull(board.getPiece(to));
        assertEquals(PieceType.PAWN, board.getPiece(from).type());
    }

    @Test
    void move_fromEmptySquare_isRejected() {
        Board board = new Board();
        Square from = new Square(4, 4);
        Square to = new Square(5, 4);

        boolean applied = executor.applyMove(board, new Move(from, to));

        assertFalse(applied);
        assertEquals(Color.WHITE, board.getSideToMove());
    }

    @Test
    void sequentialMoves_alternateTurns() {
        Board board = new Board();
        board.setupStartingPosition();

        boolean whiteMove = executor.applyMove(board, new Move(new Square(1, 4), new Square(3, 4))); // e2-e4
        boolean blackMove = executor.applyMove(board, new Move(new Square(6, 4), new Square(4, 4))); // e7-e5

        assertTrue(whiteMove);
        assertTrue(blackMove);
        assertEquals(Color.WHITE, board.getSideToMove());
        assertEquals(PieceType.PAWN, board.getPiece(new Square(3, 4)).type());
        assertEquals(PieceType.PAWN, board.getPiece(new Square(4, 4)).type());
        assertNull(board.getPiece(new Square(1, 4)));
        assertNull(board.getPiece(new Square(6, 4)));
    }
}
