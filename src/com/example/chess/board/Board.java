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
        clearBoard();
        sideToMove = Color.WHITE;

        for (int col = 0; col < SIZE; col++) {
            squares[WHITE_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.WHITE);
            squares[BLACK_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.BLACK);
        }

        placeBackRank(WHITE_BACK_RANK, Color.WHITE);
        placeBackRank(BLACK_BACK_RANK, Color.BLACK);
    }

    public void setupFromFen(String fen) {
        String[] fields = fen.split("\\s+");
        if (fields.length < 2) {
            return;
        }

        clearBoard();
        parsePiecePlacement(fields[0]);
        sideToMove = fields[1].equals("b") ? Color.BLACK : Color.WHITE;
    }

    private void clearBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                squares[row][col] = null;
            }
        }
    }

    private void parsePiecePlacement(String placement) {
        String[] ranks = placement.split("/");
        if (ranks.length != SIZE) {
            return;
        }

        for (int i = 0; i < SIZE; i++) {
            int row = SIZE - 1 - i; // FEN starts from rank 8 (row 7)
            int col = 0;
            for (char c : ranks[i].toCharArray()) {
                if (Character.isDigit(c)) {
                    col += c - '0';
                } else {
                    Piece piece = fenCharToPiece(c);
                    if (piece != null && col < SIZE) {
                        squares[row][col] = piece;
                    }
                    col++;
                }
            }
        }
    }

    private Piece fenCharToPiece(char c) {
        Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
        PieceType type = switch (Character.toLowerCase(c)) {
            case 'p' -> PieceType.PAWN;
            case 'n' -> PieceType.KNIGHT;
            case 'b' -> PieceType.BISHOP;
            case 'r' -> PieceType.ROOK;
            case 'q' -> PieceType.QUEEN;
            case 'k' -> PieceType.KING;
            default -> null;
        };
        return type != null ? new Piece(type, color) : null;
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
