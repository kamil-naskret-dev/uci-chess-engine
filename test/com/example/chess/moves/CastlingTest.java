package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastlingTest {

    private final MoveGenerator generator = new MoveGenerator();
    private final MoveExecutor  executor  = new MoveExecutor();

    private Board boardWithKingsideSetup(Color color) {
        Board board = new Board();
        int row = color == Color.WHITE ? 0 : 7;
        board.setPiece(new Square(row, 4), new Piece(PieceType.KING, color));
        board.setPiece(new Square(row, 7), new Piece(PieceType.ROOK, color));
        if (color == Color.BLACK) board.switchSideToMove();
        // manually set castling right
        board.setupFromFen(color == Color.WHITE
                ? "8/8/8/8/8/8/8/4K2R w K - 0 1"
                : "4k2r/8/8/8/8/8/8/8 b k - 0 1");
        return board;
    }

    private Board boardWithQueensideSetup(Color color) {
        board.setupFromFen(color == Color.WHITE
                ? "8/8/8/8/8/8/8/R3K3 w Q - 0 1"
                : "r3k3/8/8/8/8/8/8/8 b q - 0 1");
        return board;
    }

    private Board board = new Board();

    @Test
    void whiteKingside_generatesMove() {
        board.setupFromFen("8/8/8/8/8/8/8/4K2R w K - 0 1");
        Square king = new Square(0, 4);
        List<Move> moves = generator.generateMoves(board, king);
        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(0, 6))));
    }

    @Test
    void whiteQueenside_generatesMove() {
        board.setupFromFen("8/8/8/8/8/8/8/R3K3 w Q - 0 1");
        Square king = new Square(0, 4);
        List<Move> moves = generator.generateMoves(board, king);
        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(0, 2))));
    }

    @Test
    void castling_notGenerated_whenRightMissing() {
        board.setupFromFen("8/8/8/8/8/8/8/4K2R w - - 0 1");
        Square king = new Square(0, 4);
        List<Move> moves = generator.generateMoves(board, king);
        assertFalse(moves.stream().anyMatch(m -> m.to().equals(new Square(0, 6))));
    }

    @Test
    void castling_notGenerated_whenPathBlocked() {
        board.setupFromFen("8/8/8/8/8/8/8/4KN1R w K - 0 1");
        Square king = new Square(0, 4);
        List<Move> moves = generator.generateMoves(board, king);
        assertFalse(moves.stream().anyMatch(m -> m.to().equals(new Square(0, 6))));
    }

    @Test
    void castling_notGenerated_whenKingInCheck() {
        // Black rook on e8 gives check to white king on e1
        board.setupFromFen("4r3/8/8/8/8/8/8/4K2R w K - 0 1");
        Square king = new Square(0, 4);
        List<Move> moves = generator.generateMoves(board, king);
        assertFalse(moves.stream().anyMatch(m -> m.to().equals(new Square(0, 6))));
    }

    @Test
    void castling_notGenerated_whenTransitSquareAttacked() {
        // Black rook on f8 attacks f1 (transit square for kingside)
        board.setupFromFen("5r2/8/8/8/8/8/8/4K2R w K - 0 1");
        Square king = new Square(0, 4);
        List<Move> moves = generator.generateMoves(board, king);
        assertFalse(moves.stream().anyMatch(m -> m.to().equals(new Square(0, 6))));
    }

    @Test
    void executeKingsideCastling_movesKingAndRook() {
        board.setupFromFen("8/8/8/8/8/8/8/4K2R w K - 0 1");
        executor.applyMove(board, new Move(new Square(0, 4), new Square(0, 6)));

        assertEquals(PieceType.KING, board.getPiece(new Square(0, 6)).type());
        assertEquals(PieceType.ROOK, board.getPiece(new Square(0, 5)).type());
        assertNull(board.getPiece(new Square(0, 4)));
        assertNull(board.getPiece(new Square(0, 7)));
    }

    @Test
    void executeQueensideCastling_movesKingAndRook() {
        board.setupFromFen("8/8/8/8/8/8/8/R3K3 w Q - 0 1");
        executor.applyMove(board, new Move(new Square(0, 4), new Square(0, 2)));

        assertEquals(PieceType.KING, board.getPiece(new Square(0, 2)).type());
        assertEquals(PieceType.ROOK, board.getPiece(new Square(0, 3)).type());
        assertNull(board.getPiece(new Square(0, 4)));
        assertNull(board.getPiece(new Square(0, 0)));
    }

    @Test
    void kingMove_clearsBothCastlingRights() {
        board.setupFromFen("8/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        executor.applyMove(board, new Move(new Square(0, 4), new Square(0, 3)));
        assertFalse(board.canCastle(Color.WHITE, true));
        assertFalse(board.canCastle(Color.WHITE, false));
    }

    @Test
    void rookMove_clearsOneSideCastlingRight() {
        board.setupFromFen("8/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        executor.applyMove(board, new Move(new Square(0, 7), new Square(0, 6)));
        assertFalse(board.canCastle(Color.WHITE, true));
        assertTrue(board.canCastle(Color.WHITE, false));
    }
}
