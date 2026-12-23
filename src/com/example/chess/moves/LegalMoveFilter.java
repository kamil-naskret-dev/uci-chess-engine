package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.rules.CheckDetector;

import java.util.List;

public class LegalMoveFilter {

    private final MoveExecutor moveExecutor = new MoveExecutor();
    private final CheckDetector checkDetector = new CheckDetector();

    public List<Move> filterLegal(Board board, Color color, List<Move> pseudoLegal) {
        return pseudoLegal.stream()
                .filter(move -> isLegal(board, color, move))
                .toList();
    }

    private boolean isLegal(Board board, Color color, Move move) {
        Board copy = board.copy();
        moveExecutor.applyMove(copy, move);
        return !checkDetector.isInCheck(copy, color);
    }
}
