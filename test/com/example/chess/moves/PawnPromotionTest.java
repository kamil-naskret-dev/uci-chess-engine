package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PawnPromotionTest {

    private final MoveGenerator generator = new MoveGenerator();
    private final MoveExecutor executor = new MoveExecutor();

    @Test
    void whitePawn_onSeventhRank_generates4PromotionMoves() {
        Board board = new Board();
        Square pawnSquare = new Square(6, 4); // e7
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(4, moves.size());
        assertTrue(moves.stream().anyMatch(m -> m.promotion() == PieceType.QUEEN));
        assertTrue(moves.stream().anyMatch(m -> m.promotion() == PieceType.ROOK));
        assertTrue(moves.stream().anyMatch(m -> m.promotion() == PieceType.BISHOP));
        assertTrue(moves.stream().anyMatch(m -> m.promotion() == PieceType.KNIGHT));
        assertTrue(moves.stream().allMatch(m -> m.to().equals(new Square(7, 4))));
    }

    @Test
    void blackPawn_onSecondRank_generates4PromotionMoves() {
        Board board = new Board();
        Square pawnSquare = new Square(1, 3); // d2
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.BLACK));
        board.switchSideToMove();

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(4, moves.size());
        assertTrue(moves.stream().allMatch(m -> m.to().equals(new Square(0, 3))));
        assertTrue(moves.stream().anyMatch(m -> m.promotion() == PieceType.QUEEN));
    }

    @Test
    void applyPromotion_pawnBecomesQueen() {
        Board board = new Board();
        Square pawnSquare = new Square(6, 4);   // e7
        Square targetSquare = new Square(7, 4); // e8
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));

        boolean applied = executor.applyMove(board, new Move(pawnSquare, targetSquare, PieceType.QUEEN));

        assertTrue(applied);
        Piece promoted = board.getPiece(targetSquare);
        assertEquals(PieceType.QUEEN, promoted.type());
        assertEquals(Color.WHITE, promoted.color());
    }

    @Test
    void applyPromotion_captureAndPromote() {
        Board board = new Board();
        Square pawnSquare = new Square(6, 4);    // e7
        Square captureSquare = new Square(7, 5); // f8 — enemy piece
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(captureSquare, new Piece(PieceType.ROOK, Color.BLACK));

        boolean applied = executor.applyMove(board, new Move(pawnSquare, captureSquare, PieceType.KNIGHT));

        assertTrue(applied);
        Piece promoted = board.getPiece(captureSquare);
        assertEquals(PieceType.KNIGHT, promoted.type());
        assertEquals(Color.WHITE, promoted.color());
    }

    @Test
    void normalPawnMove_notOnPromotionRank_hasNullPromotion() {
        Board board = new Board();
        Square pawnSquare = new Square(4, 4); // e5
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(1, moves.size());
        assertEquals(null, moves.get(0).promotion());
    }
}
