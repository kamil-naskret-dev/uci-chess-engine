package com.example.chess.search;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.moves.LegalMoveFilter;
import com.example.chess.moves.Move;
import com.example.chess.moves.MoveExecutor;
import com.example.chess.moves.MoveGenerator;
import com.example.chess.rules.CheckDetector;

import java.util.List;

public class SearchEngine {

    public static final int DEPTH = 3;

    private static final int MATE_SCORE = 100_000;
    private static final int INF        = Integer.MAX_VALUE / 2;

    private final MoveGenerator  moveGenerator  = new MoveGenerator();
    private final LegalMoveFilter legalFilter   = new LegalMoveFilter();
    private final MoveExecutor   moveExecutor   = new MoveExecutor();
    private final CheckDetector  checkDetector  = new CheckDetector();
    private final Evaluator      evaluator      = new Evaluator();

    public Move bestMove(Board board, Color color) {
        List<Move> legal = legalMoves(board, color);
        if (legal.isEmpty()) {
            return null;
        }

        Move best = null;
        int bestScore = -INF;

        for (Move move : legal) {
            Board copy = board.copy();
            moveExecutor.applyMove(copy, move);
            int score = -negamax(copy, color.opposite(), DEPTH - 1, -INF, -bestScore);
            if (score > bestScore || best == null) {
                bestScore = score;
                best = move;
            }
        }

        return best;
    }

    private int negamax(Board board, Color color, int depth, int alpha, int beta) {
        List<Move> legal = legalMoves(board, color);

        if (legal.isEmpty()) {
            // Higher remaining depth = shallower mate = shorter distance from root = preferred
            return checkDetector.isInCheck(board, color) ? -(MATE_SCORE + depth) : 0;
        }

        if (depth == 0) {
            return evaluator.evaluateFor(board, color);
        }

        int best = -INF;
        for (Move move : legal) {
            Board copy = board.copy();
            moveExecutor.applyMove(copy, move);
            int score = -negamax(copy, color.opposite(), depth - 1, -beta, -alpha);
            best = Math.max(best, score);
            alpha = Math.max(alpha, score);
            if (alpha >= beta) {
                break; // beta cutoff
            }
        }
        return best;
    }

    private List<Move> legalMoves(Board board, Color color) {
        return legalFilter.filterLegal(board, color, moveGenerator.generateAllMoves(board, color));
    }
}
