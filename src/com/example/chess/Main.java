package com.example.chess;

import com.example.chess.board.Board;

public class Main {
    public static void main(String[] args) {
        Board board = new Board();
        board.setupStartingPosition();
        board.printBoard();
    }
}
