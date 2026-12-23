package com.example.chess.search;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.Piece;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import com.example.chess.moves.LegalMoveFilter;
import com.example.chess.moves.Move;
import com.example.chess.moves.MoveExecutor;
import com.example.chess.moves.MoveGenerator;
import com.example.chess.rules.CheckDetector;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchEngineTest {

    private final SearchEngine engine = new SearchEngine();

    @Test
    void engine_capturesHangingQueen() {
        // White rook a5, black queen a1 (undefended) — rook should take
        Board board = new Board();
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));  // e1
        board.setPiece(new Square(4, 0), new Piece(PieceType.ROOK, Color.WHITE));  // a5
        board.setPiece(new Square(7, 4), new Piece(PieceType.KING, Color.BLACK));  // e8
        board.setPiece(new Square(0, 0), new Piece(PieceType.QUEEN, Color.BLACK)); // a1 — hanging

        Move best = engine.bestMove(board, Color.WHITE);

        assertNotNull(best);
        assertEquals(new Square(0, 0), best.to()); // Ra1 — capture queen
    }

    @Test
    void engine_doesNotWalkIntoLosingTrade() {
        // White rook a1 can capture black knight a8, but black rook b8 recaptures — net loss
        Board board = new Board();
        board.setPiece(new Square(0, 4), new Piece(PieceType.KING, Color.WHITE));   // e1
        board.setPiece(new Square(0, 0), new Piece(PieceType.ROOK, Color.WHITE));   // a1
        board.setPiece(new Square(7, 7), new Piece(PieceType.KING, Color.BLACK));   // h8
        board.setPiece(new Square(7, 0), new Piece(PieceType.KNIGHT, Color.BLACK)); // a8 — defended
        board.setPiece(new Square(7, 1), new Piece(PieceType.ROOK, Color.BLACK));   // b8 — defends knight

        Move best = engine.bestMove(board, Color.WHITE);

        assertNotNull(best);
        // Capturing a8 loses rook (500) for knight (320) — engine must avoid it
        assertEquals(false, best.to().equals(new Square(7, 0)));
    }

    @Test
    void engine_findsCheckmate_inOne() {
        // White king g6, white queen h5, black king h8 — many queen moves give forced mate
        // Test verifies the engine plays a move that immediately checkmates (not a specific square)
        Board board = new Board();
        board.setPiece(new Square(5, 6), new Piece(PieceType.KING, Color.WHITE));   // g6
        board.setPiece(new Square(4, 7), new Piece(PieceType.QUEEN, Color.WHITE));  // h5
        board.setPiece(new Square(7, 7), new Piece(PieceType.KING, Color.BLACK));   // h8

        Move best = engine.bestMove(board, Color.WHITE);
        assertNotNull(best);

        Board afterMove = board.copy();
        new MoveExecutor().applyMove(afterMove, best);
        List<Move> blackResponses = new LegalMoveFilter().filterLegal(afterMove, Color.BLACK,
                new MoveGenerator().generateAllMoves(afterMove, Color.BLACK));

        assertTrue(blackResponses.isEmpty(), "Engine should play an immediate checkmate move");
        assertTrue(new CheckDetector().isInCheck(afterMove, Color.BLACK), "Black king must be in check");
    }
}
