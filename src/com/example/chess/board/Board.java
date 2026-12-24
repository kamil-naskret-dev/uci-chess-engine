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

    private boolean whiteKingside  = false;
    private boolean whiteQueenside = false;
    private boolean blackKingside  = false;
    private boolean blackQueenside = false;

    private Square enPassantTarget = null;
    private int halfmoveClock = 0;

    // --- side to move ---

    public Color getSideToMove() { return sideToMove; }

    public void switchSideToMove() { sideToMove = sideToMove.opposite(); }

    // --- castling rights ---

    public boolean canCastle(Color color, boolean kingside) {
        if (color == Color.WHITE) return kingside ? whiteKingside : whiteQueenside;
        else                      return kingside ? blackKingside : blackQueenside;
    }

    public void clearCastlingRight(Color color, boolean kingside) {
        if (color == Color.WHITE) { if (kingside) whiteKingside = false; else whiteQueenside = false; }
        else                      { if (kingside) blackKingside  = false; else blackQueenside  = false; }
    }

    public void clearAllCastlingRights(Color color) {
        clearCastlingRight(color, true);
        clearCastlingRight(color, false);
    }

    // --- en passant ---

    public Square getEnPassantTarget() { return enPassantTarget; }

    public void setEnPassantTarget(Square target) { enPassantTarget = target; }

    // --- halfmove clock ---

    public int getHalfmoveClock() { return halfmoveClock; }

    public void setHalfmoveClock(int clock) { halfmoveClock = clock; }

    // --- piece access ---

    public Piece getPiece(Square square) {
        return squares[square.row()][square.col()];
    }

    public void setPiece(Square square, Piece piece) {
        squares[square.row()][square.col()] = piece;
    }

    // --- setup ---

    public void setupStartingPosition() {
        clearBoard();
        sideToMove    = Color.WHITE;
        whiteKingside = whiteQueenside = blackKingside = blackQueenside = true;
        enPassantTarget = null;
        halfmoveClock = 0;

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
        whiteKingside = whiteQueenside = blackKingside = blackQueenside = false;
        enPassantTarget = null;

        parsePiecePlacement(fields[0]);
        sideToMove = fields[1].equals("b") ? Color.BLACK : Color.WHITE;

        if (fields.length >= 3) parseCastlingRights(fields[2]);
        if (fields.length >= 4) parseEnPassant(fields[3]);
        halfmoveClock = 0;
        if (fields.length >= 5) {
            try { halfmoveClock = Integer.parseInt(fields[4]); } catch (NumberFormatException ignored) {}
        }
    }

    private void parseCastlingRights(String castling) {
        if (castling.equals("-")) return;
        for (char c : castling.toCharArray()) {
            switch (c) {
                case 'K' -> whiteKingside  = true;
                case 'Q' -> whiteQueenside = true;
                case 'k' -> blackKingside  = true;
                case 'q' -> blackQueenside = true;
            }
        }
    }

    private void parseEnPassant(String ep) {
        if (ep.equals("-") || ep.length() < 2) return;
        int col = ep.charAt(0) - 'a';
        int row = ep.charAt(1) - '1';
        if (col >= 0 && col < SIZE && row >= 0 && row < SIZE) {
            enPassantTarget = new Square(row, col);
        }
    }

    // --- copy ---

    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                copy.squares[row][col] = this.squares[row][col];
            }
        }
        copy.sideToMove      = this.sideToMove;
        copy.whiteKingside   = this.whiteKingside;
        copy.whiteQueenside  = this.whiteQueenside;
        copy.blackKingside   = this.blackKingside;
        copy.blackQueenside  = this.blackQueenside;
        copy.enPassantTarget = this.enPassantTarget;
        copy.halfmoveClock   = this.halfmoveClock;
        return copy;
    }

    // --- helpers ---

    private void clearBoard() {
        for (int row = 0; row < SIZE; row++)
            for (int col = 0; col < SIZE; col++)
                squares[row][col] = null;
    }

    private void placeBackRank(int row, Color color) {
        for (int col = 0; col < SIZE; col++)
            squares[row][col] = new Piece(BACK_RANK_ORDER[col], color);
    }

    private void parsePiecePlacement(String placement) {
        String[] ranks = placement.split("/");
        if (ranks.length != SIZE) return;

        for (int i = 0; i < SIZE; i++) {
            int row = SIZE - 1 - i;
            int col = 0;
            for (char c : ranks[i].toCharArray()) {
                if (Character.isDigit(c)) {
                    col += c - '0';
                } else {
                    Piece piece = fenCharToPiece(c);
                    if (piece != null && col < SIZE) squares[row][col] = piece;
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
            default  -> null;
        };
        return type != null ? new Piece(type, color) : null;
    }

    public String positionKey() {
        StringBuilder sb = new StringBuilder();
        for (int row = SIZE - 1; row >= 0; row--) {
            int empty = 0;
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                if (piece == null) {
                    empty++;
                } else {
                    if (empty > 0) { sb.append(empty); empty = 0; }
                    sb.append(piece.charSymbol());
                }
            }
            if (empty > 0) sb.append(empty);
            if (row > 0) sb.append('/');
        }
        sb.append(' ').append(sideToMove == Color.WHITE ? 'w' : 'b');
        sb.append(' ');
        String castling = (whiteKingside ? "K" : "") + (whiteQueenside ? "Q" : "")
                        + (blackKingside ? "k" : "") + (blackQueenside ? "q" : "");
        sb.append(castling.isEmpty() ? "-" : castling);
        sb.append(' ');
        if (enPassantTarget != null) {
            sb.append((char) ('a' + enPassantTarget.col()));
            sb.append((char) ('1' + enPassantTarget.row()));
        } else {
            sb.append('-');
        }
        return sb.toString();
    }

    public void printBoard() {
        for (int row = SIZE - 1; row >= 0; row--) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                char symbol = (piece == null) ? '.' : piece.charSymbol();
                System.out.print(symbol);
                if (col < SIZE - 1) System.out.print(' ');
            }
            System.out.println();
        }
    }
}
