# uci-chess-engine

A chess engine written in plain Java (no build tools, no external dependencies), speaking the [UCI (Universal Chess Interface)](https://en.wikipedia.org/wiki/Universal_Chess_Interface) protocol over stdin/stdout. This means the engine itself never draws a board or handles a mouse click — it plugs straight into any existing free UCI-compatible GUI (e.g. [Arena Chess GUI](http://www.playwitharena.de/), [CuteChess](https://cutechess.com/)) for actually playing a game.

## Status

Work in progress — learning project. Current stage: project scaffolding.

Planned build stages:
1. Board and piece representation + console print
2. Pseudo-legal move generation per piece type
3. Applying moves to board state
4. UCI protocol skeleton (`uci` / `isready` / `position` / `go` / `quit`) — first point a real GUI can connect
5. Check detection, filtering to fully-legal moves
6. Checkmate / stalemate detection
7. First full end-to-end game via Arena/CuteChess

Deferred for later (post-MVP): castling, en passant, pawn promotion, draw rules (50-move, repetition, dead position), a real move-search AI (evaluation function, minimax, alpha-beta pruning), UCI time controls, PGN save/load.

## Project structure

```
com.example.chess
├── board   -> Board, Square, Piece, PieceType, Color (board state)
├── moves   -> Move, per-piece move generation
├── rules   -> check / checkmate / stalemate detection
├── uci     -> UCI protocol parsing and stdin/stdout communication
└── Main    -> entry point
```

## Building and running

No build tool (Maven/Gradle) — plain `javac`/`java`. Build/run instructions will be added here once the first UCI-connectable version exists (stage 4).

## License

MIT — see [LICENSE](LICENSE).
