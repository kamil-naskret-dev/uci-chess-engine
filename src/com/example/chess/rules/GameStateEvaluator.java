package com.example.chess.rules;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.moves.Move;

import java.util.List;

public class GameStateEvaluator {

    private final CheckDetector checkDetector = new CheckDetector();

    public GameState evaluate(Board board, Color color, List<Move> legalMoves) {
        if (!legalMoves.isEmpty()) {
            return GameState.ONGOING;
        }
        return checkDetector.isInCheck(board, color) ? GameState.CHECKMATE : GameState.STALEMATE;
    }
}
