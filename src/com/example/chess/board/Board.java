package com.example.chess.board;

public class Board {
    public static final int SIZE = 8;
    private static final int WHITE_PAWN_ROW = 1;
    private static final int BLACK_PAWN_ROW = 6;
    private static final int WHITE_BACK_RANK = 0;
    private static final int BLACK_BACK_RANK = 7;

    private static final PieceType[] BACK_RANK_ORDER = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    };

    private final Piece[][] squares = new Piece[SIZE][SIZE];
    private Color sideToMove = Color.WHITE;

    public Color getSideToMove() {
        return sideToMove;
    }

    public void switchSideToMove() {
        sideToMove = sideToMove.opposite();
    }

    public void setupStartingPosition() {
        for (int col = 0; col < SIZE; col++) {
            squares[WHITE_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.WHITE);
            squares[BLACK_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.BLACK);
        }

        placeBackRank(WHITE_BACK_RANK, Color.WHITE);
        placeBackRank(BLACK_BACK_RANK, Color.BLACK);
    }

    private void placeBackRank(int row, Color color) {
        for (int col = 0; col < SIZE; col++) {
            squares[row][col] = new Piece(BACK_RANK_ORDER[col], color);
        }
    }

    public Piece getPiece(Square square) {
        return squares[square.row()][square.col()];
    }

    public void setPiece(Square square, Piece piece) {
        squares[square.row()][square.col()] = piece;
    }

    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                copy.squares[row][col] = this.squares[row][col];
            }
        }
        copy.sideToMove = this.sideToMove;
        return copy;
    }

    public void printBoard() {
        for (int row = SIZE - 1; row >= 0; row--) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                char symbol = (piece == null) ? '.' : piece.charSymbol();
                System.out.print(symbol);
                if (col < SIZE - 1) {
                    System.out.print(' ');
                }
            }
            System.out.println();
        }
    }
}
