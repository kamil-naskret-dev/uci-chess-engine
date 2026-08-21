package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Piece;

import java.util.List;

public class MoveExecutor {

    private final MoveGenerator moveGenerator = new MoveGenerator();

    public boolean applyMove(Board board, Move move) {
        Piece piece = board.getPiece(move.from());
        if (piece == null || piece.color() != board.getSideToMove()) {
            return false;
        }

        List<Move> pseudoLegalMoves = moveGenerator.generateMoves(board, move.from());
        if (!pseudoLegalMoves.contains(move)) {
            return false;
        }

        board.setPiece(move.to(), piece);
        board.setPiece(move.from(), null);
        board.switchSideToMove();
        return true;
    }
}
