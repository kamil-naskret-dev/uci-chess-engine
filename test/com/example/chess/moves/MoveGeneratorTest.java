package com.example.chess.moves;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveGeneratorTest {

    private final MoveGenerator generator = new MoveGenerator();

    private static boolean movesTo(List<Move> moves, int row, int col) {
        return moves.stream().anyMatch(move -> move.to().equals(new Square(row, col)));
    }

    @Test
    void rook_slidesThroughEmptySquares_stopsBeforeOwnPiece_capturesEnemy() {
        Board board = new Board();
        Square rookSquare = new Square(3, 3);
        board.setPiece(rookSquare, new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(new Square(3, 6), new Piece(PieceType.PAWN, Color.BLACK)); // enemy to the right
        board.setPiece(new Square(0, 3), new Piece(PieceType.PAWN, Color.WHITE)); // own piece below

        List<Move> moves = generator.generateMoves(board, rookSquare);

        assertEquals(12, moves.size());
        assertTrue(movesTo(moves, 3, 4));
        assertTrue(movesTo(moves, 3, 5));
        assertTrue(movesTo(moves, 3, 6)); // capture included
        assertFalse(movesTo(moves, 3, 7)); // nothing beyond a capture
        assertTrue(movesTo(moves, 1, 3)); // square right before own piece
        assertFalse(movesTo(moves, 0, 3)); // own piece's square excluded
    }

    @Test
    void bishop_slidesDiagonally_stopsBeforeOwnPiece_capturesEnemy() {
        Board board = new Board();
        Square bishopSquare = new Square(3, 3);
        board.setPiece(bishopSquare, new Piece(PieceType.BISHOP, Color.WHITE));
        board.setPiece(new Square(6, 6), new Piece(PieceType.PAWN, Color.BLACK)); // enemy up-right
        board.setPiece(new Square(1, 1), new Piece(PieceType.PAWN, Color.WHITE)); // own piece down-left

        List<Move> moves = generator.generateMoves(board, bishopSquare);

        assertEquals(10, moves.size());
        assertTrue(movesTo(moves, 6, 6)); // capture included
        assertFalse(movesTo(moves, 7, 7)); // nothing beyond a capture
        assertTrue(movesTo(moves, 2, 2)); // square right before own piece
        assertFalse(movesTo(moves, 1, 1)); // own piece's square excluded
    }

    @Test
    void queen_combinesRookAndBishopMoves() {
        Board board = new Board();
        Square queenSquare = new Square(3, 3);
        board.setPiece(queenSquare, new Piece(PieceType.QUEEN, Color.WHITE));

        List<Move> moves = generator.generateMoves(board, queenSquare);

        assertTrue(movesTo(moves, 3, 7)); // straight line (rook-like)
        assertTrue(movesTo(moves, 6, 6)); // diagonal (bishop-like)
    }

    @Test
    void knight_jumpsOverPieces_cannotLandOnOwnPiece_capturesEnemy() {
        Board board = new Board();
        Square knightSquare = new Square(4, 4);
        board.setPiece(knightSquare, new Piece(PieceType.KNIGHT, Color.WHITE));
        board.setPiece(new Square(6, 5), new Piece(PieceType.PAWN, Color.WHITE)); // own piece on a target square
        board.setPiece(new Square(2, 5), new Piece(PieceType.PAWN, Color.BLACK)); // enemy on a target square

        List<Move> moves = generator.generateMoves(board, knightSquare);

        assertEquals(7, moves.size());
        assertFalse(movesTo(moves, 6, 5));
        assertTrue(movesTo(moves, 2, 5));
    }

    @Test
    void king_movesOneSquareInAnyDirection_cannotLandOnOwnPiece_capturesEnemy() {
        Board board = new Board();
        Square kingSquare = new Square(4, 4);
        board.setPiece(kingSquare, new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(new Square(4, 5), new Piece(PieceType.PAWN, Color.WHITE)); // own piece
        board.setPiece(new Square(5, 5), new Piece(PieceType.PAWN, Color.BLACK)); // enemy

        List<Move> moves = generator.generateMoves(board, kingSquare);

        assertEquals(7, moves.size());
        assertFalse(movesTo(moves, 4, 5));
        assertTrue(movesTo(moves, 5, 5));
    }

    @Test
    void whitePawn_singleStepOnly_whenNotOnStartingRow() {
        Board board = new Board();
        Square pawnSquare = new Square(4, 4);
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(1, moves.size());
        assertTrue(movesTo(moves, 5, 4));
    }

    @Test
    void whitePawn_canDoubleStep_fromStartingRow() {
        Board board = new Board();
        Square pawnSquare = new Square(1, 3);
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(2, moves.size());
        assertTrue(movesTo(moves, 2, 3));
        assertTrue(movesTo(moves, 3, 3));
    }

    @Test
    void whitePawn_doubleStepBlocked_whenSquareTwoAheadIsOccupied() {
        Board board = new Board();
        Square pawnSquare = new Square(1, 3);
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(new Square(3, 3), new Piece(PieceType.PAWN, Color.BLACK));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(1, moves.size());
        assertTrue(movesTo(moves, 2, 3));
        assertFalse(movesTo(moves, 3, 3));
    }

    @Test
    void whitePawn_cannotMoveForward_whenBlockedDirectlyAhead_evenByEnemy() {
        Board board = new Board();
        Square pawnSquare = new Square(1, 3);
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(new Square(2, 3), new Piece(PieceType.PAWN, Color.BLACK));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertTrue(moves.isEmpty());
    }

    @Test
    void whitePawn_capturesDiagonally_onlyWhenEnemyPresent() {
        Board board = new Board();
        Square pawnSquare = new Square(4, 4);
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(new Square(5, 3), new Piece(PieceType.PAWN, Color.BLACK)); // enemy, capturable
        board.setPiece(new Square(5, 5), new Piece(PieceType.PAWN, Color.WHITE)); // own piece, not capturable

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(2, moves.size()); // forward + one capture
        assertTrue(movesTo(moves, 5, 3));
        assertFalse(movesTo(moves, 5, 5));
    }

    @Test
    void blackPawn_movesDownward() {
        Board board = new Board();
        Square pawnSquare = new Square(6, 3);
        board.setPiece(pawnSquare, new Piece(PieceType.PAWN, Color.BLACK));

        List<Move> moves = generator.generateMoves(board, pawnSquare);

        assertEquals(2, moves.size());
        assertTrue(movesTo(moves, 5, 3));
        assertTrue(movesTo(moves, 4, 3));
    }
}
