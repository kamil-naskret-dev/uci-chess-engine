package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnPassantTest {

    private final MoveGenerator generator = new MoveGenerator();
    private final MoveExecutor  executor  = new MoveExecutor();

    @Test
    void enPassant_generatedAfterDoublePush() {
        // White pawn e5, black pawn moves d7→d5 (double push) → white can capture en passant on d6
        Board board = new Board();
        board.setPiece(new Square(4, 4), new Piece(PieceType.PAWN, Color.WHITE)); // e5
        board.setPiece(new Square(4, 3), new Piece(PieceType.PAWN, Color.BLACK)); // d5 (after double push)
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(new Square(7, 4), new Piece(PieceType.KING, Color.BLACK));
        board.setEnPassantTarget(new Square(5, 3)); // d6

        List<Move> moves = generator.generateMoves(board, new Square(4, 4));
        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(5, 3))));
    }

    @Test
    void enPassant_notGenerated_whenTargetNull() {
        Board board = new Board();
        board.setPiece(new Square(4, 4), new Piece(PieceType.PAWN, Color.WHITE)); // e5
        board.setPiece(new Square(4, 3), new Piece(PieceType.PAWN, Color.BLACK)); // d5

        List<Move> moves = generator.generateMoves(board, new Square(4, 4));
        // No en passant target set — diagonal to d6 not generated
        assertTrue(moves.stream().noneMatch(m -> m.to().equals(new Square(5, 3))));
    }

    @Test
    void executeEnPassant_removesCapturedPawn() {
        Board board = new Board();
        board.setPiece(new Square(4, 4), new Piece(PieceType.PAWN, Color.WHITE)); // e5
        board.setPiece(new Square(4, 3), new Piece(PieceType.PAWN, Color.BLACK)); // d5
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(new Square(7, 4), new Piece(PieceType.KING, Color.BLACK));
        board.setEnPassantTarget(new Square(5, 3)); // d6

        executor.applyMove(board, new Move(new Square(4, 4), new Square(5, 3)));

        assertNull(board.getPiece(new Square(4, 3))); // captured pawn removed
        assertTrue(board.getPiece(new Square(5, 3)).type() == PieceType.PAWN); // white pawn on d6
    }

    @Test
    void doublePush_setsEnPassantTarget() {
        Board board = new Board();
        board.setPiece(new Square(1, 4), new Piece(PieceType.PAWN, Color.WHITE)); // e2
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(new Square(7, 4), new Piece(PieceType.KING, Color.BLACK));

        executor.applyMove(board, new Move(new Square(1, 4), new Square(3, 4))); // e2→e4

        assertTrue(new Square(2, 4).equals(board.getEnPassantTarget())); // e3
    }

    @Test
    void singlePush_clearsEnPassantTarget() {
        Board board = new Board();
        board.setPiece(new Square(1, 4), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(new Square(7, 4), new Piece(PieceType.KING, Color.BLACK));
        board.setEnPassantTarget(new Square(5, 3)); // some previous target

        executor.applyMove(board, new Move(new Square(1, 4), new Square(2, 4))); // e2→e3

        assertNull(board.getEnPassantTarget());
    }
}
