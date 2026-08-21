package com.example.chess.board;

public class Board {
    private static final int BOARD_SIZE = 8;
    private static final int WHITE_PAWN_ROW = 1;
    private static final int BLACK_PAWN_ROW = 6;
    private static final int WHITE_BACK_RANK = 0;
    private static final int BLACK_BACK_RANK = 7;

    private static final PieceType[] BACK_RANK_ORDER = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    };

    private final Piece[][] squares = new Piece[BOARD_SIZE][BOARD_SIZE];

    public void setupStartingPosition() {
        for (int col = 0; col < BOARD_SIZE; col++) {
            squares[WHITE_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.WHITE);
            squares[BLACK_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.BLACK);
        }

        placeBackRank(WHITE_BACK_RANK, Color.WHITE);
        placeBackRank(BLACK_BACK_RANK, Color.BLACK);
    }

    private void placeBackRank(int row, Color color) {
        for (int col = 0; col < BOARD_SIZE; col++) {
            squares[row][col] = new Piece(BACK_RANK_ORDER[col], color);
        }
    }

    public Piece getPiece(int row, int col) {
        return squares[row][col];
    }

    public void printBoard() {
        for (int row = BOARD_SIZE - 1; row >= 0; row--) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = squares[row][col];
                char symbol = (piece == null) ? '.' : piece.charSymbol();
                System.out.print(symbol);
                if (col < BOARD_SIZE - 1) {
                    System.out.print(' ');
                }
            }
            System.out.println();
        }
    }
}
