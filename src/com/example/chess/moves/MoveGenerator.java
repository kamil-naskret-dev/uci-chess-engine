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

    private static final PieceType[] PROMOTION_PIECES = {
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
    };

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** All pseudo-legal moves for a color (includes castling). */
    public List<Move> generateAllMoves(Board board, Color color) {
        return collectMoves(board, color, true);
    }

    /** All attack moves for a color (excludes castling — used for attack detection). */
    public List<Move> generateAllAttacks(Board board, Color color) {
        return collectMoves(board, color, false);
    }

    /** Pseudo-legal moves for one piece (includes castling for king). */
    public List<Move> generateMoves(Board board, Square from) {
        return movesFromSquare(board, from, true);
    }

    // -------------------------------------------------------------------------
    // Internal
    // -------------------------------------------------------------------------

    private List<Move> collectMoves(Board board, Color color, boolean includeCastling) {
        List<Move> all = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Square sq = new Square(row, col);
                Piece piece = board.getPiece(sq);
                if (piece != null && piece.color() == color) {
                    all.addAll(movesFromSquare(board, sq, includeCastling));
                }
            }
        }
        return all;
    }

    private List<Move> movesFromSquare(Board board, Square from, boolean includeCastling) {
        Piece piece = board.getPiece(from);
        if (piece == null) return List.of();

        return switch (piece.type()) {
            case PAWN   -> pawnMoves(board, from, piece.color());
            case KNIGHT -> leapMoves(board, from, piece.color(), KNIGHT_OFFSETS);
            case KING   -> kingMoves(board, from, piece.color(), includeCastling);
            case ROOK   -> slideMoves(board, from, piece.color(), ROOK_DIRECTIONS);
            case BISHOP -> slideMoves(board, from, piece.color(), BISHOP_DIRECTIONS);
            case QUEEN  -> slideMoves(board, from, piece.color(), QUEEN_DIRECTIONS);
        };
    }

    // -------------------------------------------------------------------------
    // Pawn
    // -------------------------------------------------------------------------

    private List<Move> pawnMoves(Board board, Square from, Color color) {
        List<Move> moves = new ArrayList<>();
        int direction    = (color == Color.WHITE) ? 1 : -1;
        int startRow     = (color == Color.WHITE) ? 1 : 6;
        int promotionRow = (color == Color.WHITE) ? 7 : 0;
        int oneStepRow   = from.row() + direction;

        if (isInBounds(oneStepRow, from.col()) && board.getPiece(new Square(oneStepRow, from.col())) == null) {
            addPawnMove(moves, from, new Square(oneStepRow, from.col()), promotionRow);
            int twoStepRow = from.row() + 2 * direction;
            if (from.row() == startRow && board.getPiece(new Square(twoStepRow, from.col())) == null) {
                moves.add(new Move(from, new Square(twoStepRow, from.col())));
            }
        }

        for (int deltaCol : new int[]{-1, 1}) {
            int captureCol = from.col() + deltaCol;
            if (!isInBounds(oneStepRow, captureCol)) continue;
            Square target = new Square(oneStepRow, captureCol);
            Piece targetPiece = board.getPiece(target);
            if (targetPiece != null && targetPiece.color() != color) {
                addPawnMove(moves, from, target, promotionRow);
            } else if (target.equals(board.getEnPassantTarget())) {
                moves.add(new Move(from, target));
            }
        }

        return moves;
    }

    private void addPawnMove(List<Move> moves, Square from, Square to, int promotionRow) {
        if (to.row() == promotionRow) {
            for (PieceType piece : PROMOTION_PIECES) moves.add(new Move(from, to, piece));
        } else {
            moves.add(new Move(from, to));
        }
    }

    // -------------------------------------------------------------------------
    // King
    // -------------------------------------------------------------------------

    private List<Move> kingMoves(Board board, Square from, Color color, boolean includeCastling) {
        List<Move> moves = leapMoves(board, from, color, KING_OFFSETS);
        if (includeCastling) moves.addAll(castlingMoves(board, from, color));
        return moves;
    }

    private List<Move> castlingMoves(Board board, Square kingSquare, Color color) {
        List<Move> moves = new ArrayList<>();
        int row = kingSquare.row();

        // King must not currently be in check
        if (isAttacked(board, kingSquare, color.opposite())) return moves;

        // Kingside: e→g, transit f
        if (board.canCastle(color, true)) {
            Square transit  = new Square(row, 5);
            Square kingSide = new Square(row, 6);
            Square rookSq   = new Square(row, 7);
            if (isEmpty(board, transit) && isEmpty(board, kingSide)
                    && hasRook(board, rookSq, color)
                    && !isAttacked(board, transit, color.opposite())) {
                moves.add(new Move(kingSquare, kingSide));
            }
        }

        // Queenside: e→c, transit d, b must be empty
        if (board.canCastle(color, false)) {
            Square transit   = new Square(row, 3);
            Square queenSide = new Square(row, 2);
            Square betweenSq = new Square(row, 1);
            Square rookSq    = new Square(row, 0);
            if (isEmpty(board, transit) && isEmpty(board, queenSide) && isEmpty(board, betweenSq)
                    && hasRook(board, rookSq, color)
                    && !isAttacked(board, transit, color.opposite())) {
                moves.add(new Move(kingSquare, queenSide));
            }
        }

        return moves;
    }

    /** Check whether a square is attacked by the given color (using attack moves, no castling). */
    private boolean isAttacked(Board board, Square square, Color byColor) {
        return generateAllAttacks(board, byColor).stream().anyMatch(m -> m.to().equals(square));
    }

    private boolean isEmpty(Board board, Square sq) {
        return board.getPiece(sq) == null;
    }

    private boolean hasRook(Board board, Square sq, Color color) {
        Piece p = board.getPiece(sq);
        return p != null && p.type() == PieceType.ROOK && p.color() == color;
    }

    // -------------------------------------------------------------------------
    // Knight / generic leap
    // -------------------------------------------------------------------------

    private List<Move> leapMoves(Board board, Square from, Color color, int[][] offsets) {
        List<Move> moves = new ArrayList<>();
        for (int[] offset : offsets) {
            int row = from.row() + offset[0];
            int col = from.col() + offset[1];
            if (!isInBounds(row, col)) continue;
            Piece target = board.getPiece(new Square(row, col));
            if (target == null || target.color() != color) {
                moves.add(new Move(from, new Square(row, col)));
            }
        }
        return moves;
    }

    // -------------------------------------------------------------------------
    // Sliding pieces
    // -------------------------------------------------------------------------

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
                    if (target.color() != color) moves.add(new Move(from, new Square(row, col)));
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
