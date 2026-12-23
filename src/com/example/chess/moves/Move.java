package com.example.chess.moves;

import com.example.chess.board.PieceType;
import com.example.chess.board.Square;

public record Move(Square from, Square to, PieceType promotion) {

    public Move(Square from, Square to) {
        this(from, to, null);
    }
}
