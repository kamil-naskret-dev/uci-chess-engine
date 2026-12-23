package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;

import java.util.ArrayList;
import java.util.List;

public class MoveGenerator {

    private static final int[][] KNIGHT_OFFSETS = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    private static final int[][] KING_OFFSETS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1}, {0, 1},
            {1, -1}, {1, 0}, {1, 1}
    };

    private static final int[][] ROOK_DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };

    private static final int[][] BISHOP_DIRECTIONS = {
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    private static final int[][] QUEEN_DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    public List<Move> generateAllMoves(Board board, Color color) {
        List<Move> allMoves = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Square square = new Square(row, col);
                Piece piece = board.getPiece(square);
                if (piece != null && piece.color() == color) {
                    allMoves.addAll(generateMoves(board, square));
                }
            }
        }
        return allMoves;
    }

    public List<Move> generateMoves(Board board, Square from) {
        Piece piece = board.getPiece(from);
        if (piece == null) {
            return List.of();
        }

        return switch (piece.type()) {
            case PAWN -> pawnMoves(board, from, piece.color());
            case KNIGHT -> leapMoves(board, from, piece.color(), KNIGHT_OFFSETS);
            case KING -> leapMoves(board, from, piece.color(), KING_OFFSETS);
            case ROOK -> slideMoves(board, from, piece.color(), ROOK_DIRECTIONS);
            case BISHOP -> slideMoves(board, from, piece.color(), BISHOP_DIRECTIONS);
            case QUEEN -> slideMoves(board, from, piece.color(), QUEEN_DIRECTIONS);
        };
    }

    private static final PieceType[] PROMOTION_PIECES = {
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
    };

    private List<Move> pawnMoves(Board board, Square from, Color color) {
        List<Move> moves = new ArrayList<>();
        int direction = (color == Color.WHITE) ? 1 : -1;
        int startRow = (color == Color.WHITE) ? 1 : 6;
        int promotionRow = (color == Color.WHITE) ? 7 : 0;

        int oneStepRow = from.row() + direction;
        if (isInBounds(oneStepRow, from.col()) && board.getPiece(new Square(oneStepRow, from.col())) == null) {
            addPawnMove(moves, from, new Square(oneStepRow, from.col()), promotionRow);

            int twoStepRow = from.row() + 2 * direction;
            if (from.row() == startRow && board.getPiece(new Square(twoStepRow, from.col())) == null) {
                moves.add(new Move(from, new Square(twoStepRow, from.col())));
            }
        }

        for (int deltaCol : new int[]{-1, 1}) {
            int captureCol = from.col() + deltaCol;
            if (!isInBounds(oneStepRow, captureCol)) {
                continue;
            }
            Piece target = board.getPiece(new Square(oneStepRow, captureCol));
            if (target != null && target.color() != color) {
                addPawnMove(moves, from, new Square(oneStepRow, captureCol), promotionRow);
            }
        }

        return moves;
    }

    private void addPawnMove(List<Move> moves, Square from, Square to, int promotionRow) {
        if (to.row() == promotionRow) {
            for (PieceType piece : PROMOTION_PIECES) {
                moves.add(new Move(from, to, piece));
            }
        } else {
            moves.add(new Move(from, to));
        }
    }

    private List<Move> leapMoves(Board board, Square from, Color color, int[][] offsets) {
        List<Move> moves = new ArrayList<>();
        for (int[] offset : offsets) {
            int row = from.row() + offset[0];
            int col = from.col() + offset[1];
            if (!isInBounds(row, col)) {
                continue;
            }
            Piece target = board.getPiece(new Square(row, col));
            if (target == null || target.color() != color) {
                moves.add(new Move(from, new Square(row, col)));
            }
        }
        return moves;
    }

    private List<Move> slideMoves(Board board, Square from, Color color, int[][] directions) {
        List<Move> moves = new ArrayList<>();
        for (int[] direction : directions) {
            int row = from.row() + direction[0];
            int col = from.col() + direction[1];

            while (isInBounds(row, col)) {
                Piece target = board.getPiece(new Square(row, col));
                if (target == null) {
                    moves.add(new Move(from, new Square(row, col)));
                } else {
                    if (target.color() != color) {
                        moves.add(new Move(from, new Square(row, col)));
                    }
                    break;
                }
                row += direction[0];
                col += direction[1];
            }
        }
        return moves;
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE;
    }
}
