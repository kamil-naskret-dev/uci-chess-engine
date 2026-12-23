package com.example.chess.rules;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import com.example.chess.moves.Move;
import com.example.chess.moves.MoveGenerator;

import java.util.List;

public class CheckDetector {

    private final MoveGenerator moveGenerator = new MoveGenerator();

    public boolean isInCheck(Board board, Color color) {
        Square kingSquare = findKing(board, color);
        if (kingSquare == null) {
            return false;
        }

        List<Move> opponentMoves = moveGenerator.generateAllAttacks(board, color.opposite());
        return opponentMoves.stream().anyMatch(move -> move.to().equals(kingSquare));
    }

    public boolean isSquareAttacked(Board board, Square square, Color byColor) {
        List<Move> opponentMoves = moveGenerator.generateAllAttacks(board, byColor);
        return opponentMoves.stream().anyMatch(m -> m.to().equals(square));
    }

    private Square findKing(Board board, Color color) {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Square square = new Square(row, col);
                Piece piece = board.getPiece(square);
                if (piece != null && piece.type() == PieceType.KING && piece.color() == color) {
                    return square;
                }
            }
        }
        return null;
    }
}
