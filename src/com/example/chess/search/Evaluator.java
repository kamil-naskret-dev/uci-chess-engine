package com.example.chess.search;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;

public class Evaluator {

    public static final int PAWN_VALUE   = 100;
    public static final int KNIGHT_VALUE = 320;
    public static final int BISHOP_VALUE = 330;
    public static final int ROOK_VALUE   = 500;
    public static final int QUEEN_VALUE  = 900;

    /**
     * Returns material score from WHITE's perspective.
     * Positive = white is ahead, negative = black is ahead.
     */
    public int evaluate(Board board) {
        int score = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPiece(new Square(row, col));
                if (piece == null) {
                    continue;
                }
                int value = pieceValue(piece.type());
                score += piece.color() == Color.WHITE ? value : -value;
            }
        }
        return score;
    }

    /** Returns score from the perspective of the given color. */
    public int evaluateFor(Board board, Color color) {
        int raw = evaluate(board);
        return color == Color.WHITE ? raw : -raw;
    }

    private int pieceValue(PieceType type) {
        return switch (type) {
            case PAWN   -> PAWN_VALUE;
            case KNIGHT -> KNIGHT_VALUE;
            case BISHOP -> BISHOP_VALUE;
            case ROOK   -> ROOK_VALUE;
            case QUEEN  -> QUEEN_VALUE;
            case KING   -> 0; // king is never captured — not counted in material
        };
    }
}
