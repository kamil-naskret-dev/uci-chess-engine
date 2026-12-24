package com.example.chess.search;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.moves.LegalMoveFilter;
import com.example.chess.moves.Move;
import com.example.chess.moves.MoveExecutor;
import com.example.chess.moves.MoveGenerator;
import com.example.chess.rules.CheckDetector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchEngine {

    public static final int DEPTH = 3;

    private static final int MATE_SCORE      = 100_000;
    private static final int INF             = Integer.MAX_VALUE / 2;
    private static final int PROMOTION_SCORE = 20_000;
    private static final int MVV_LVA_FACTOR  = 10;

    private final MoveGenerator   moveGenerator = new MoveGenerator();
    private final LegalMoveFilter legalFilter   = new LegalMoveFilter();
    private final MoveExecutor    moveExecutor  = new MoveExecutor();
    private final CheckDetector   checkDetector = new CheckDetector();
    private final Evaluator       evaluator     = new Evaluator();

    public Move bestMove(Board board, Color color) {
        List<Move> legal = legalMoves(board, color);
        if (legal.isEmpty()) {
            return null;
        }

        sortMoves(legal, board);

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

        sortMoves(legal, board);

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

    private void sortMoves(List<Move> moves, Board board) {
        moves.sort(Comparator.comparingInt((Move m) -> moveScore(m, board)).reversed());
    }

    private int moveScore(Move move, Board board) {
        if (move.promotion() != null) {
            return PROMOTION_SCORE;
        }
        Piece victim = board.getPiece(move.to());
        if (victim != null) {
            Piece attacker = board.getPiece(move.from());
            return pieceValue(victim.type()) * MVV_LVA_FACTOR - pieceValue(attacker.type());
        }
        return 0;
    }

    private int pieceValue(PieceType type) {
        return switch (type) {
            case PAWN   -> Evaluator.PAWN_VALUE;
            case KNIGHT -> Evaluator.KNIGHT_VALUE;
            case BISHOP -> Evaluator.BISHOP_VALUE;
            case ROOK   -> Evaluator.ROOK_VALUE;
            case QUEEN  -> Evaluator.QUEEN_VALUE;
            case KING   -> Evaluator.QUEEN_VALUE * MVV_LVA_FACTOR; // king capture shouldn't occur
        };
    }

    private List<Move> legalMoves(Board board, Color color) {
        return new ArrayList<>(legalFilter.filterLegal(board, color, moveGenerator.generateAllMoves(board, color)));
    }
}
