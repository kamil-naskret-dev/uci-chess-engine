package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegalMoveFilterTest {

    private final MoveGenerator generator = new MoveGenerator();
    private final LegalMoveFilter filter = new LegalMoveFilter();

    @Test
    void move_leavingKingInCheck_isFiltered() {
        // White king on e1, white rook on e2 (pinned — moving it exposes king to black rook on e8)
        Board board = new Board();
        Square kingSquare = new Square(0, 4);  // e1
        Square rookSquare = new Square(1, 4);  // e2
        Square attackerSquare = new Square(7, 4); // e8

        board.setPiece(kingSquare, new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(rookSquare, new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(attackerSquare, new Piece(PieceType.ROOK, Color.BLACK));

        List<Move> pseudo = generator.generateMoves(board, rookSquare);
        List<Move> legal = filter.filterLegal(board, Color.WHITE, pseudo);

        // Rook can only move along the e-file (stays between king and attacker)
        assertTrue(legal.stream().allMatch(m -> m.to().col() == 4));
        // Moving off the e-file is illegal — exposes king
        assertFalse(legal.stream().anyMatch(m -> m.to().col() != 4));
    }

    @Test
    void move_blockingCheck_isLegal() {
        // White king on e1 in check from black rook on e8, white rook on a5 can block on e5
        Board board = new Board();
        Square kingSquare = new Square(0, 4);    // e1
        Square blockingRook = new Square(4, 0);  // a5
        Square attackerSquare = new Square(7, 4); // e8

        board.setPiece(kingSquare, new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(blockingRook, new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(attackerSquare, new Piece(PieceType.ROOK, Color.BLACK));

        List<Move> pseudo = generator.generateMoves(board, blockingRook);
        List<Move> legal = filter.filterLegal(board, Color.WHITE, pseudo);

        // Moving to e5 (row=4, col=4) blocks the check — must be legal
        assertTrue(legal.stream().anyMatch(m -> m.to().equals(new Square(4, 4))));
    }

    @Test
    void kingMove_intoCheck_isFiltered() {
        // White king on e1, black rook on f8 — king cannot move to f1
        Board board = new Board();
        Square kingSquare = new Square(0, 4);    // e1
        Square attackerSquare = new Square(7, 5); // f8

        board.setPiece(kingSquare, new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(attackerSquare, new Piece(PieceType.ROOK, Color.BLACK));

        List<Move> pseudo = generator.generateMoves(board, kingSquare);
        List<Move> legal = filter.filterLegal(board, Color.WHITE, pseudo);

        // f1 (row=0, col=5) is covered by the rook on f8 — illegal
        assertFalse(legal.stream().anyMatch(m -> m.to().equals(new Square(0, 5))));
    }
}
