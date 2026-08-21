package com.example.chess.board;

public record Piece(PieceType type, Color color) {

    public char charSymbol() {
        char base = switch (type) {
            case PAWN -> 'P';
            case KNIGHT -> 'N';
            case BISHOP -> 'B';
            case ROOK -> 'R';
            case QUEEN -> 'Q';
            case KING -> 'K';
        };
        return color == Color.WHITE ? base : Character.toLowerCase(base);
    }
}
