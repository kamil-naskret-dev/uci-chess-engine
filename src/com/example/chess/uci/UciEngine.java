package com.example.chess.uci;

import com.example.chess.board.Board;
import com.example.chess.board.Color;
import com.example.chess.board.PieceType;
import com.example.chess.board.Square;
import com.example.chess.moves.LegalMoveFilter;
import com.example.chess.moves.Move;
import com.example.chess.moves.MoveExecutor;
import com.example.chess.moves.MoveGenerator;
import com.example.chess.rules.GameState;
import com.example.chess.rules.GameStateEvaluator;
import com.example.chess.search.SearchEngine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UciEngine {

    private static final int FIFTY_MOVE_RULE_LIMIT     = 100;
    private static final int THREEFOLD_REPETITION_COUNT = 3;
    private static final int UCI_MOVE_LENGTH            = 4;
    private static final int UCI_PROMOTION_LENGTH       = 5;
    private static final int UCI_PROMOTION_CHAR_INDEX   = 4;

    private final Board board = new Board();
    private final MoveGenerator moveGenerator = new MoveGenerator();
    private final MoveExecutor moveExecutor = new MoveExecutor();
    private final LegalMoveFilter legalMoveFilter = new LegalMoveFilter();
    private final GameStateEvaluator gameStateEvaluator = new GameStateEvaluator();
    private final SearchEngine searchEngine = new SearchEngine();
    private final List<String> positionHistory = new ArrayList<>();

    public void run() {
        board.setupStartingPosition();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                handleCommand(line.trim());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleCommand(String command) {
        if (command.equals("uci")) {
            handleUci();
        } else if (command.equals("isready")) {
            System.out.println("readyok");
        } else if (command.equals("ucinewgame")) {
            board.setupStartingPosition();
            positionHistory.clear();
        } else if (command.startsWith("position")) {
            handlePosition(command);
        } else if (command.startsWith("go")) {
            handleGo();
        } else if (command.equals("quit")) {
            System.exit(0);
        }
    }

    private void handleUci() {
        System.out.println("id name uci-chess-engine");
        System.out.println("id author Kamil Naskret");
        System.out.println("uciok");
    }

    private void handlePosition(String command) {
        String[] tokens = command.split("\\s+");

        int movesIndex = -1;
        for (int i = 0; i < tokens.length; i++) {
            if (tokens[i].equals("moves")) {
                movesIndex = i;
                break;
            }
        }

        positionHistory.clear();

        if (tokens.length >= 2 && tokens[1].equals("fen")) {
            int fenEnd = movesIndex != -1 ? movesIndex : tokens.length;
            if (fenEnd >= 8) { // "position" + "fen" + 6 FEN fields
                String fen = String.join(" ", java.util.Arrays.copyOfRange(tokens, 2, fenEnd));
                board.setupFromFen(fen);
            }
        } else {
            board.setupStartingPosition();
        }

        positionHistory.add(board.positionKey());

        if (movesIndex != -1) {
            for (int i = movesIndex + 1; i < tokens.length; i++) {
                moveExecutor.applyMove(board, parseMove(tokens[i]));
                positionHistory.add(board.positionKey());
            }
        }
    }

    private void handleGo() {
        Color sideToMove = board.getSideToMove();
        List<Move> pseudoLegal = moveGenerator.generateAllMoves(board, sideToMove);
        List<Move> legalMoves = legalMoveFilter.filterLegal(board, sideToMove, pseudoLegal);

        if (board.getHalfmoveClock() >= FIFTY_MOVE_RULE_LIMIT) {
            System.out.println("info score cp 0");
            System.out.println("bestmove 0000");
            return;
        }

        String currentKey = board.positionKey();
        if (Collections.frequency(positionHistory, currentKey) >= THREEFOLD_REPETITION_COUNT) {
            System.out.println("info score cp 0");
            System.out.println("bestmove 0000");
            return;
        }

        GameState state = gameStateEvaluator.evaluate(board, sideToMove, legalMoves);
        if (state == GameState.CHECKMATE) {
            System.out.println("info score mate 0");
            System.out.println("bestmove 0000");
            return;
        }
        if (state == GameState.STALEMATE) {
            System.out.println("bestmove 0000");
            return;
        }

        Move chosen = searchEngine.bestMove(board, sideToMove);
        System.out.println("bestmove " + formatMove(chosen));
    }

    private Move parseMove(String uciMove) {
        Square from = parseSquare(uciMove.substring(0, 2));
        Square to = parseSquare(uciMove.substring(2, UCI_MOVE_LENGTH));
        PieceType promotion = uciMove.length() == UCI_PROMOTION_LENGTH
                ? charToPromotion(uciMove.charAt(UCI_PROMOTION_CHAR_INDEX)) : null;
        return new Move(from, to, promotion);
    }

    private PieceType charToPromotion(char c) {
        return switch (c) {
            case 'q' -> PieceType.QUEEN;
            case 'r' -> PieceType.ROOK;
            case 'b' -> PieceType.BISHOP;
            case 'n' -> PieceType.KNIGHT;
            default -> null;
        };
    }

    private Square parseSquare(String square) {
        int col = square.charAt(0) - 'a';
        int row = square.charAt(1) - '1';
        return new Square(row, col);
    }

    private String formatMove(Move move) {
        String base = formatSquare(move.from()) + formatSquare(move.to());
        if (move.promotion() == null) {
            return base;
        }
        char promoChar = switch (move.promotion()) {
            case QUEEN  -> 'q';
            case ROOK   -> 'r';
            case BISHOP -> 'b';
            case KNIGHT -> 'n';
            default     -> '?';
        };
        return base + promoChar;
    }

    private String formatSquare(Square square) {
        char file = (char) ('a' + square.col());
        char rank = (char) ('1' + square.row());
        return "" + file + rank;
    }
}
