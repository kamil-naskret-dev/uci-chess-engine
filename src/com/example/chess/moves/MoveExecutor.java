package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;

import java.util.List;

public class MoveExecutor {

    private static final int KING_KINGSIDE_COL      = 6;
    private static final int ROOK_KINGSIDE_TO_COL   = 5;
    private static final int ROOK_QUEENSIDE_TO_COL  = 3;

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

        executMove(board, move, piece);
        return true;
    }

    private void executMove(Board board, Move move, Piece piece) {
        boolean isCastling  = isCastling(piece, move);
        boolean isEnPassant = isEnPassant(board, piece, move);
        boolean isCapture   = board.getPiece(move.to()) != null || isEnPassant;

        if (piece.type() == PieceType.PAWN || isCapture) {
            board.setHalfmoveClock(0);
        } else {
            board.setHalfmoveClock(board.getHalfmoveClock() + 1);
        }

        // move piece (handle promotion)
        Piece placed = move.promotion() != null ? new Piece(move.promotion(), piece.color()) : piece;
        board.setPiece(move.to(), placed);
        board.setPiece(move.from(), null);

        // castling: also move the rook
        if (isCastling) {
            boolean kingside = move.to().col() == KING_KINGSIDE_COL;
            int row = move.from().row();
            Square rookFrom = new Square(row, kingside ? 7 : 0);
            Square rookTo   = new Square(row, kingside ? ROOK_KINGSIDE_TO_COL : ROOK_QUEENSIDE_TO_COL);
            board.setPiece(rookTo, board.getPiece(rookFrom));
            board.setPiece(rookFrom, null);
        }

        // en passant: remove the captured pawn
        if (isEnPassant) {
            int capturedRow = move.from().row(); // same rank as the capturing pawn
            board.setPiece(new Square(capturedRow, move.to().col()), null);
        }

        updateCastlingRights(board, piece, move);
        updateEnPassantTarget(board, piece, move);
        board.switchSideToMove();
    }

    private boolean isCastling(Piece piece, Move move) {
        return piece.type() == PieceType.KING
                && Math.abs(move.to().col() - move.from().col()) == 2;
    }

    private boolean isEnPassant(Board board, Piece piece, Move move) {
        if (piece.type() != PieceType.PAWN) {
            return false;
        }
        if (move.from().col() == move.to().col()) {
            return false; // straight move
        }
        return board.getPiece(move.to()) == null; // diagonal to empty square = en passant
    }

    private void updateCastlingRights(Board board, Piece piece, Move move) {
        // King moves — lose both rights
        if (piece.type() == PieceType.KING) {
            board.clearAllCastlingRights(piece.color());
            return;
        }

        // Rook moves from its starting square — lose that side's right
        if (piece.type() == PieceType.ROOK) {
            clearRookCastlingRight(board, move.from());
        }

        // Enemy rook captured on its starting square — lose that side's right
        clearRookCastlingRight(board, move.to());
    }

    private void clearRookCastlingRight(Board board, Square square) {
        if (square.row() == 0 && square.col() == 0) {
            board.clearCastlingRight(Color.WHITE, false);
        }
        if (square.row() == 0 && square.col() == 7) {
            board.clearCastlingRight(Color.WHITE, true);
        }
        if (square.row() == 7 && square.col() == 0) {
            board.clearCastlingRight(Color.BLACK, false);
        }
        if (square.row() == 7 && square.col() == 7) {
            board.clearCastlingRight(Color.BLACK, true);
        }
    }

    private void updateEnPassantTarget(Board board, Piece piece, Move move) {
        if (piece.type() == PieceType.PAWN
                && Math.abs(move.to().row() - move.from().row()) == 2) {
            // double push — target is the skipped square
            int epRow = (move.from().row() + move.to().row()) / 2;
            board.setEnPassantTarget(new Square(epRow, move.from().col()));
        } else {
            board.setEnPassantTarget(null);
        }
    }
}
