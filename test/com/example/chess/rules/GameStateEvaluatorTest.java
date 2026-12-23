package com.example.chess.rules;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import com.example.chess.moves.LegalMoveFilter;
import com.example.chess.moves.MoveGenerator;
import com.example.chess.moves.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameStateEvaluatorTest {

    private final MoveGenerator generator = new MoveGenerator();
    private final LegalMoveFilter filter = new LegalMoveFilter();
    private final GameStateEvaluator evaluator = new GameStateEvaluator();

    private GameState evaluate(Board board, Color color) {
        List<Move> legal = filter.filterLegal(board, color,
                generator.generateAllMoves(board, color));
        return evaluator.evaluate(board, color, legal);
    }

    @Test
    void ongoing_whenLegalMovesExist() {
        Board board = new Board();
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(new Square(7, 4), new Piece(PieceType.KING, Color.BLACK));

        assertEquals(GameState.ONGOING, evaluate(board, Color.WHITE));
    }

    @Test
    void checkmate_backRankMate() {
        // Black king on a8, white rooks on a1 and b1 — back rank mate
        Board board = new Board();
        board.setPiece(new Square(7, 0), new Piece(PieceType.KING, Color.BLACK));  // a8
        board.setPiece(new Square(0, 0), new Piece(PieceType.ROOK, Color.WHITE));  // a1
        board.setPiece(new Square(0, 1), new Piece(PieceType.ROOK, Color.WHITE));  // b1
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));  // e1
        board.switchSideToMove();

        assertEquals(GameState.CHECKMATE, evaluate(board, Color.BLACK));
    }

    @Test
    void stalemate_kingWithNoMoves_notInCheck() {
        // Black king on a8, white queen on b6, white king on c6 — stalemate
        Board board = new Board();
        board.setPiece(new Square(7, 0), new Piece(PieceType.KING, Color.BLACK));   // a8
        board.setPiece(new Square(5, 1), new Piece(PieceType.QUEEN, Color.WHITE));  // b6
        board.setPiece(new Square(5, 2), new Piece(PieceType.KING, Color.WHITE));   // c6
        board.switchSideToMove();

        assertEquals(GameState.STALEMATE, evaluate(board, Color.BLACK));
    }
}
